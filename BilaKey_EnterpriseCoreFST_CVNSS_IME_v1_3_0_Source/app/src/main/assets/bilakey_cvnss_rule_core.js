/*!
 * BilaKey CVNSS Rule Core v1.2.3 Google-Grade CoreSpec
 * Pipeline-Filter-Action core for CVNSS4.0 IME typing control.
 * Offline-first. No network. No user-data storage. Production logging disabled by default.
 */
(function(root, factory) {
  if (typeof module === 'object' && module.exports) module.exports = factory();
  else root.BilaKeyCvnssRuleCore = factory();
}(typeof globalThis !== 'undefined' ? globalThis : this, function() {
  'use strict';

  const VERSION = '1.2.4';
  const CORESPEC_HASHES = Object.freeze({ officialConverter: '490e8abf4d6f1e1e32698ad262e1a83e9b7e7334021e0963f50d13570a11e8bd', officialMacro: '37850fd096048b4006485e1fcea32f07d752052c1b95dcac1ad7a8cbdc6f1378' });
  const BilaKeyMode = Object.freeze({ VI: 'VI_CVNSS', EN: 'EN_STRICT_ASCII', TE: 'TELEX_VNI_ISOLATED' });
  const ShiftState = Object.freeze({ LOWER: 'LOWER', SHIFT_ONCE: 'SHIFT_ONCE', CAPS_LOCK: 'CAPS_LOCK' });
  const ImeState = Object.freeze({ IDLE: 'IDLE', COMPOSING_RAW: 'COMPOSING_RAW', SHOWING_CANDIDATES: 'SHOWING_CANDIDATES', COMMITTED_UNICODE: 'COMMITTED_UNICODE', AFTER_DELETE_DELIMITER: 'AFTER_DELETE_DELIMITER', REOPEN_RAW_FOR_EDIT: 'REOPEN_RAW_FOR_EDIT', ENG_COMPOSING: 'ENG_COMPOSING', TE_COMPOSING: 'TE_COMPOSING' });
  const KeyType = Object.freeze({ CHAR: 'CHAR', NUMBER: 'NUMBER', SPACE: 'SPACE', ENTER: 'ENTER', BACKSPACE: 'BACKSPACE', PUNCTUATION: 'PUNCTUATION', SHIFT: 'SHIFT', MODE_SWITCH: 'MODE_SWITCH', SUGGESTION: 'SUGGESTION', SYMBOL: 'SYMBOL', EMOJI: 'EMOJI' });
  const ActionType = Object.freeze({ SET_COMPOSING_RAW: 'SET_COMPOSING_RAW', SHOW_CANDIDATES: 'SHOW_CANDIDATES', COMMIT_TEXT: 'COMMIT_TEXT', DELETE_BEFORE_CURSOR: 'DELETE_BEFORE_CURSOR', CLEAR_COMPOSING: 'CLEAR_COMPOSING', SWITCH_MODE: 'SWITCH_MODE', SET_SHIFT: 'SET_SHIFT', NO_OP: 'NO_OP', INVALIDATE_LEDGER: 'INVALIDATE_LEDGER' });
  const ConversionSource = Object.freeze({ DICTIONARY: 'DICTIONARY', FORMULA_FALLBACK: 'FORMULA_FALLBACK', RULE_FALLBACK: 'RULE_FALLBACK', RAW_SAFE: 'RAW_SAFE', PROTECTED_EMAIL: 'PROTECTED_EMAIL', PROTECTED_URL: 'PROTECTED_URL', PROTECTED_PASSWORD: 'PROTECTED_PASSWORD', PROTECTED_OTP: 'PROTECTED_OTP', ENGLISH_NAME: 'ENGLISH_NAME', UNKNOWN_RAW: 'UNKNOWN_RAW' });
  const CandidateType = Object.freeze({ CVNSS: 'CVNSS', RAW: 'RAW', DICTIONARY: 'DICTIONARY', FORMULA: 'FORMULA', TELEX: 'TELEX', PROTECTED: 'PROTECTED' });

  const RULE_IDS = Object.freeze([
    'R01_SHOW_RAW_WHILE_TYPING', 'R02_SHOW_UNICODE_ONLY_IN_CANDIDATES', 'R03_SPACE_COMMITS_UNICODE',
    'R04_PUNCTUATION_COMMITS_UNICODE', 'R05_ENTER_COMMITS_OR_ACTION', 'R06_NEVER_COMMIT_RAW_AND_UNICODE_TOGETHER',
    'R07_COMPOSER_HOLDS_RAW_ONLY', 'R08_ENGINE_NEVER_TOUCHES_INPUT_CONNECTION', 'R09_COMMIT_IS_TRANSACTION',
    'R10_LAST_COMMIT_LEDGER_REQUIRED', 'R11_BACKSPACE_AFTER_SPACE_TWO_STEP', 'R12_LONG_PRESS_BACKSPACE_NO_REOPEN_RAW',
    'R13_VI_MODE_CVNSS_ONLY', 'R14_EN_MODE_RAW_ENGLISH_NAMES', 'R15_PROTECTED_FIELDS_ARE_RAW_ONLY',
    'R16_SHIFT_MUST_NOT_BREAK_CVNSS', 'R17_AUTOCAP_CONTEXT_AWARE', 'R18_RANK_CANDIDATES_BY_CVNSS_CONFIDENCE',
    'R19_TOUCH_NOISE_DEFENSE', 'R20_INVALIDATE_ON_UNSAFE_SELECTION_CHANGE'
  ]);

  class Candidate {
    constructor(raw, text, type, score, source, explanation) {
      this.raw = raw || '';
      this.text = text || '';
      this.type = type || CandidateType.RAW;
      this.score = Number(score || 0);
      this.source = source || ConversionSource.UNKNOWN_RAW;
      this.explanation = explanation || '';
    }
  }

  class LastCommitLedger {
    constructor() { this.invalidate(); }
    save(raw, unicode, delimiter) {
      this.raw = raw || '';
      this.unicode = unicode || '';
      this.delimiter = delimiter || '';
      this.unicodeLength = Array.from(this.unicode).length;
      this.timestamp = Date.now();
      this.canReopen = this.delimiter === ' ';
      this.valid = !!this.raw && !!this.unicode;
      this.delimiterDeleted = false;
    }
    invalidate() { this.raw = ''; this.unicode = ''; this.delimiter = ''; this.unicodeLength = 0; this.timestamp = 0; this.canReopen = false; this.valid = false; this.delimiterDeleted = false; }
    canReopenNow(maxAgeMs = 30000) { return this.valid && this.canReopen && (Date.now() - this.timestamp) <= maxAgeMs; }
    markDelimiterDeleted() { this.delimiterDeleted = true; }
  }

  class BilaKeyContext {
    constructor() {
      this.mode = BilaKeyMode.VI;
      this.shiftState = ShiftState.LOWER;
      this.imeState = ImeState.IDLE;
      this.rawBuffer = '';
      this.candidates = [];
      this.lastCommitLedger = new LastCommitLedger();
      this.fieldInfo = { isPassword: false, isEmail: false, isUrl: false, isOtp: false, isPhone: false, isNumber: false, allowAutoCap: true };
      this.flags = { longPressBackspace: false, selectionChangedByUser: false, debug: false, production: true };
      this.previousCommittedText = '';
      this.debugEvents = [];
    }
  }

  class ProtectedTokenDetector {
    static detect(raw, fieldInfo) {
      const s = String(raw || '');
      if (!s) return null;
      if (fieldInfo && fieldInfo.isPassword) return ConversionSource.PROTECTED_PASSWORD;
      if (fieldInfo && fieldInfo.isEmail) return ConversionSource.PROTECTED_EMAIL;
      if (fieldInfo && fieldInfo.isUrl) return ConversionSource.PROTECTED_URL;
      if (/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(s)) return ConversionSource.PROTECTED_EMAIL;
      if (/^(https?:\/\/|www\.|[A-Za-z0-9.-]+\.(com|vn|net|org|edu|gov)).*/i.test(s)) return ConversionSource.PROTECTED_URL;
      if (/^\d{4,8}$/.test(s) && (fieldInfo && (fieldInfo.isOtp || fieldInfo.isPhone || fieldInfo.isNumber))) return ConversionSource.PROTECTED_OTP;
      if (/[\\/@#$_=]/.test(s)) return ConversionSource.RAW_SAFE;
      return null;
    }
  }

  class EnglishNameGuard {
    static shouldProtect(raw, mode) {
      const s = String(raw || '');
      if (!s) return false;
      if (mode === BilaKeyMode.EN) return true;
      if (/^[A-Z][a-z]+(?:[A-Z][a-z]+)*$/.test(s) && !/^(Chaol|Duocx|Duocj)$/i.test(s)) return true;
      if (/^(Samsung|Apple|Android|Google|Zalo|Facebook|YouTube|TikTok|Long|BilaKey)$/i.test(s)) return true;
      return false;
    }
  }

  class CandidateRanker {
    rank(candidates, limit) {
      const weighted = (c) => {
        let s = c.score || 0;
        if (c.source === ConversionSource.DICTIONARY) s += 100;
        if (c.source === ConversionSource.FORMULA_FALLBACK) s += 80;
        if (c.type === CandidateType.RAW) s += 10;
        if (String(c.source).startsWith('PROTECTED')) s -= 100;
        return s;
      };
      const seen = new Set();
      return (candidates || []).filter(c => c && c.text && !seen.has(c.text) && seen.add(c.text))
        .sort((a, b) => weighted(b) - weighted(a))
        .slice(0, limit || 4);
    }
  }

  class CvnssConverterAdapter {
    constructor(dictionary) { this.dictionary = Object.assign({}, CvnssConverterAdapter.defaultDictionary(), dictionary || {}); this.ranker = new CandidateRanker(); }
    static defaultDictionary() { return { chaol: 'chào', banr: 'bạn', chuw: 'chữ', wias: 'nghĩa', dusx: 'đước', dush: 'được', homy: 'hôm', nay: 'nay' }; }
    convert(raw, context) {
      raw = String(raw || '');
      const protectedSource = ProtectedTokenDetector.detect(raw, context.fieldInfo);
      if (protectedSource) return this._result(raw, raw, protectedSource, 1, true, 'protected token');
      if (EnglishNameGuard.shouldProtect(raw, context.mode)) return this._result(raw, raw, ConversionSource.ENGLISH_NAME, 1, true, 'English/name guard');
      const lower = raw.toLocaleLowerCase('vi-VN');
      if (Object.prototype.hasOwnProperty.call(this.dictionary, lower)) return this._result(raw, applyCase(raw, this.dictionary[lower]), ConversionSource.DICTIONARY, .99, false, 'exact dictionary hit');
      const formula = this.formulaFallback(lower);
      if (formula && formula !== lower) return this._result(raw, applyCase(raw, formula), ConversionSource.FORMULA_FALLBACK, .78, false, 'formula fallback');
      return this._result(raw, raw, ConversionSource.UNKNOWN_RAW, .1, false, 'raw fallback');
    }
    formulaFallback(lower) { return this.dictionary[lower] || null; }
    suggest(raw, context, limit) {
      if (!raw) return [];
      const r = this.convert(raw, context);
      const out = [];
      if (!r.protected) out.push(new Candidate(raw, r.best, r.source === ConversionSource.DICTIONARY ? CandidateType.DICTIONARY : CandidateType.FORMULA, r.confidence, r.source, r.explanation));
      out.push(new Candidate(raw, raw, CandidateType.RAW, .1, ConversionSource.RAW_SAFE, 'raw CVNSS fallback'));
      return this.ranker.rank(out, limit || 4);
    }
    trace(raw, context) { return this.convert(raw, context); }
    _result(raw, best, source, confidence, protectedToken, explanation) { return { raw, best, candidates: [best], source, confidence, protected: !!protectedToken, explanation }; }
  }

  class BilaKeyRuleEngine {
    constructor(context, converter) { this.ctx = context || new BilaKeyContext(); this.converter = converter || new CvnssConverterAdapter(); }
    handleKey(key) {
      const ctx = this.ctx;
      if (ctx.flags.selectionChangedByUser) this.invalidateUnsafeState(); // R20
      if (isProtectedField(ctx)) return this.handleProtectedField(key); // R15
      if (key.type === KeyType.MODE_SWITCH) return this.handleModeSwitch(); // R13/R14
      if (key.type === KeyType.SHIFT) return this.handleShift(); // R16/R17
      if (key.type === KeyType.BACKSPACE) return this.handleBackspace(!!key.longPress); // R11/R12
      if (key.type === KeyType.NUMBER) return [act(ActionType.COMMIT_TEXT, { text: key.value })];
      if (ctx.mode === BilaKeyMode.EN || ctx.mode === BilaKeyMode.TE) return this.handleRawStream(key);
      return this.handleVietnameseCvnss(key);
    }
    handleVietnameseCvnss(key) {
      const ctx = this.ctx;
      if (key.type === KeyType.SPACE) return this.commitCurrentToken(' '); // R03
      if (key.type === KeyType.PUNCTUATION) return this.commitCurrentToken(key.value || ''); // R04
      if (key.type === KeyType.ENTER) return this.commitCurrentToken('\n'); // R05
      if (key.type === KeyType.SUGGESTION) return this.commitSuggestion(key.candidate);
      if (key.type === KeyType.CHAR) {
        const ch = this.applyShiftToChar(key.value || '');
        ctx.rawBuffer += ch; // R07
        ctx.imeState = ImeState.SHOWING_CANDIDATES;
        ctx.candidates = this.converter.suggest(ctx.rawBuffer, ctx, 4); // R02/R18
        return [act(ActionType.SET_COMPOSING_RAW, { text: ctx.rawBuffer }), act(ActionType.SHOW_CANDIDATES, { candidates: ctx.candidates })]; // R01
      }
      return [act(ActionType.NO_OP)];
    }
    commitCurrentToken(delimiter) {
      const ctx = this.ctx;
      if (!ctx.rawBuffer) return [act(ActionType.COMMIT_TEXT, { text: delimiter })];
      const raw = ctx.rawBuffer;
      const r = this.converter.convert(raw, ctx);
      const text = r.best + delimiter; // R06
      ctx.rawBuffer = '';
      ctx.candidates = [];
      ctx.lastCommitLedger.save(raw, r.best, delimiter); // R10
      ctx.imeState = ImeState.COMMITTED_UNICODE;
      if (/[.!?\n]\s*$/.test(text) && ctx.fieldInfo.allowAutoCap) ctx.shiftState = ShiftState.SHIFT_ONCE; // R17
      return [act(ActionType.CLEAR_COMPOSING), act(ActionType.COMMIT_TEXT, { text }), act(ActionType.SHOW_CANDIDATES, { candidates: [] })]; // R09
    }
    commitSuggestion(candidate) {
      if (!candidate) return [act(ActionType.NO_OP)];
      const ctx = this.ctx;
      const raw = ctx.rawBuffer;
      ctx.rawBuffer = ''; ctx.candidates = [];
      ctx.lastCommitLedger.save(raw, candidate.text, '');
      ctx.imeState = ImeState.COMMITTED_UNICODE;
      return [act(ActionType.CLEAR_COMPOSING), act(ActionType.COMMIT_TEXT, { text: candidate.text }), act(ActionType.SHOW_CANDIDATES, { candidates: [] })];
    }
    handleBackspace(longPress) {
      const ctx = this.ctx;
      if (longPress) return [act(ActionType.DELETE_BEFORE_CURSOR, { count: 1 })]; // R12
      if (ctx.rawBuffer) {
        ctx.rawBuffer = ctx.rawBuffer.slice(0, -1);
        ctx.candidates = this.converter.suggest(ctx.rawBuffer, ctx, 4);
        return [act(ActionType.SET_COMPOSING_RAW, { text: ctx.rawBuffer }), act(ActionType.SHOW_CANDIDATES, { candidates: ctx.candidates })];
      }
      const led = ctx.lastCommitLedger;
      if (led.canReopenNow() && !led.delimiterDeleted) { led.markDelimiterDeleted(); ctx.imeState = ImeState.AFTER_DELETE_DELIMITER; return [act(ActionType.DELETE_BEFORE_CURSOR, { count: Array.from(led.delimiter).length })]; }
      if (led.canReopenNow() && led.delimiterDeleted) { ctx.rawBuffer = led.raw; ctx.candidates = this.converter.suggest(ctx.rawBuffer, ctx, 4); const n = led.unicodeLength; led.invalidate(); ctx.imeState = ImeState.REOPEN_RAW_FOR_EDIT; return [act(ActionType.DELETE_BEFORE_CURSOR, { count: n }), act(ActionType.SET_COMPOSING_RAW, { text: ctx.rawBuffer }), act(ActionType.SHOW_CANDIDATES, { candidates: ctx.candidates })]; }
      return [act(ActionType.DELETE_BEFORE_CURSOR, { count: 1 })];
    }
    handleRawStream(key) { const v = key.value || (key.type === KeyType.SPACE ? ' ' : key.type === KeyType.ENTER ? '\n' : ''); return v ? [act(ActionType.COMMIT_TEXT, { text: this.applyShiftToChar(v) })] : [act(ActionType.NO_OP)]; }
    handleProtectedField(key) { if (key.type === KeyType.BACKSPACE) return [act(ActionType.DELETE_BEFORE_CURSOR, { count: 1 })]; return [act(ActionType.COMMIT_TEXT, { text: key.value || (key.type === KeyType.SPACE ? ' ' : '') })]; }
    handleModeSwitch() { const ctx = this.ctx; if (ctx.rawBuffer) { const raw = ctx.rawBuffer; ctx.rawBuffer = ''; ctx.candidates = []; ctx.lastCommitLedger.invalidate(); return [act(ActionType.CLEAR_COMPOSING), act(ActionType.COMMIT_TEXT, { text: raw }), this._cycleModeAction(), act(ActionType.SHOW_CANDIDATES, { candidates: [] })]; } return [this._cycleModeAction()]; }
    _cycleModeAction() { const order = [BilaKeyMode.VI, BilaKeyMode.EN, BilaKeyMode.TE]; const i = order.indexOf(this.ctx.mode); this.ctx.mode = order[(i + 1) % order.length]; this.ctx.imeState = this.ctx.mode === BilaKeyMode.VI ? ImeState.IDLE : this.ctx.mode === BilaKeyMode.EN ? ImeState.ENG_COMPOSING : ImeState.TE_COMPOSING; return act(ActionType.SWITCH_MODE, { mode: this.ctx.mode }); }
    handleShift() { const ctx = this.ctx; ctx.shiftState = ctx.shiftState === ShiftState.LOWER ? ShiftState.SHIFT_ONCE : ctx.shiftState === ShiftState.SHIFT_ONCE ? ShiftState.CAPS_LOCK : ShiftState.LOWER; return [act(ActionType.SET_SHIFT, { shift: ctx.shiftState })]; }
    applyShiftToChar(ch) { const ctx = this.ctx; if (!ch) return ch; if (ctx.shiftState === ShiftState.CAPS_LOCK) return ch.toLocaleUpperCase('vi-VN'); if (ctx.shiftState === ShiftState.SHIFT_ONCE) { ctx.shiftState = ShiftState.LOWER; return ch.toLocaleUpperCase('vi-VN'); } return ch; }
    invalidateUnsafeState() { this.ctx.rawBuffer = ''; this.ctx.candidates = []; this.ctx.lastCommitLedger.invalidate(); this.ctx.imeState = ImeState.IDLE; this.ctx.flags.selectionChangedByUser = false; }
  }

  function isProtectedField(ctx) { const f = ctx.fieldInfo || {}; return !!(f.isPassword || f.isEmail || f.isUrl || f.isOtp || f.isPhone || f.isNumber); }
  function act(type, payload) { return Object.assign({ type }, payload || {}); }
  function isAllUpper(s) { return /\p{L}/u.test(s) && s === s.toLocaleUpperCase('vi-VN'); }
  function applyCase(source, value) { if (!value) return value; if (isAllUpper(source)) return value.toLocaleUpperCase('vi-VN'); if (/^[A-ZÀ-Ỵ]/u.test(source)) return value[0].toLocaleUpperCase('vi-VN') + value.slice(1); return value; }

  function demo() {
    const e = new BilaKeyRuleEngine();
    const keys = 'dusx'.split('').map(v => ({ type: KeyType.CHAR, value: v })).concat([{ type: KeyType.SPACE, value: ' ' }, { type: KeyType.BACKSPACE }, { type: KeyType.BACKSPACE }]);
    return keys.map(k => e.handleKey(k));
  }

  return Object.freeze({ VERSION, CORESPEC_HASHES, RULE_IDS, BilaKeyMode, ShiftState, ImeState, KeyType, ActionType, ConversionSource, CandidateType, Candidate, LastCommitLedger, BilaKeyContext, CvnssConverterAdapter, CandidateRanker, BilaKeyRuleEngine, demo });
}));
