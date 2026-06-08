#!/usr/bin/env python3
from pathlib import Path
import re, sys
root = Path(__file__).resolve().parents[1]
required = [
 'app/src/main/java/com/bilakey/ime/BilaKeyImeService.java',
 'app/src/main/java/com/bilakey/ime/BilaKeyInputLogic.java',
 'app/src/main/java/com/bilakey/ime/BilaKeyComposer.java',
 'app/src/main/java/com/bilakey/ime/BilaKeyStateMachine.java',
 'app/src/main/java/com/bilakey/ime/BilaKeyCommitController.java',
 'app/src/main/java/com/bilakey/ime/BilaKeyBackspaceController.java',
 'app/src/main/java/com/bilakey/ime/BilaKeyInputConnectionManager.java',
 'app/src/main/java/com/bilakey/ime/LastCommitLedger.java',
 'app/src/main/java/com/bilakey/keyboard/BilaKeyKeyboardView.java',
 'app/src/main/java/com/bilakey/keyboard/BilaKeyCanvasRenderer.java',
 'app/src/main/java/com/bilakey/keyboard/BilaKeyLayoutEngine.java',
 'app/src/main/java/com/bilakey/keyboard/BilaKeyKey.java',
 'app/src/main/java/com/bilakey/keyboard/BilaKeyTouchProcessor.java',
 'app/src/main/java/com/bilakey/keyboard/BilaKeyGestureProcessor.java',
 'app/src/main/java/com/bilakey/keyboard/BilaKeySafeInsets.java',
 'app/src/main/java/com/bilakey/engine/CvnssOneWayConverter.java',
 'app/src/main/java/com/bilakey/engine/CvnssRuleTable.java',
 'app/src/main/java/com/bilakey/engine/CvnssTokenizer.java',
 'app/src/main/java/com/bilakey/engine/VietnameseSyllableValidator.java',
 'app/src/main/java/com/bilakey/engine/ProtectedTokenDetector.java',
 'app/src/main/java/com/bilakey/engine/EnglishNameGuard.java',
 'app/src/main/java/com/bilakey/engine/CapitalizationGuard.java',
 'app/src/main/java/com/bilakey/engine/ConversionResult.java',
 'app/src/main/java/com/bilakey/engine/CoreRuleIds.java',
 'app/src/main/java/com/bilakey/engine/ConversionTrace.java',
 'app/src/main/java/com/bilakey/engine/TelexVniCompatEngine.java',
 'app/src/main/java/com/bilakey/suggest/Candidate.java',
 'app/src/main/java/com/bilakey/suggest/CandidateRouter.java',
 'app/src/main/java/com/bilakey/suggest/CandidateRanker.java',
 'app/src/main/java/com/bilakey/suggest/StaticDictionary.java',
 'app/src/main/java/com/bilakey/suggest/UserDictionary.java',
 'app/src/main/java/com/bilakey/suggest/MarkovScorer.java',
 'app/src/main/java/com/bilakey/suggest/ContextScorer.java',
 'app/src/main/java/com/bilakey/suggest/SuggestionStripController.java',
 'app/src/main/assets/bilakey_universal_pairs.tsv',
 'app/src/main/assets/bilakey_cvnss_rule_core.js',
 'CLOSED_TEST_12_TESTERS_PLAN.md',
 'app/src/main/assets/cvnss_rule_manifest.json',
 'app/src/main/assets/cvnss4_unified_primary.tsv',
 'app/src/main/assets/cvnss4_unified_candidates.tsv',
 'app/src/main/assets/cvnss4_unified_manifest.json',
 'app/src/main/assets/evkmacro_compat_aliases.tsv',
 'app/src/main/assets/cvnss4_0_converter.pro.v4_1.official.js',
 'app/src/main/assets/evkmacro_official.txt',
 'app/src/main/assets/cvnss4_official_pairs.tsv',
 'bilakey-core-spec/RULES_R01_R20_LOCKED.md',
 'golden-tests/conversion_cases.json',
 'app/src/main/java/com/bilakey/engine/RuleSpecVersion.java',
 'app/src/main/java/com/bilakey/engine/CvnssStrictPipeline.java',
]
missing = [p for p in required if not (root/p).exists()]
if missing:
    raise SystemExit('Missing required files: ' + ', '.join(missing))
commit = (root/'app/src/main/java/com/bilakey/ime/BilaKeyCommitController.java').read_text(encoding='utf-8')
if 'icm.setComposing(composer.raw())' not in commit:
    raise SystemExit('FAIL: raw CVNSS composing policy missing')
if 'commitCurrentToken(" ", true)' not in commit:
    raise SystemExit('FAIL: Space commit transaction missing')
if 'LastCommitLedger' not in commit:
    raise SystemExit('FAIL: LastCommitLedger not wired')
for p in (root/'app/src/main/java').rglob('*.java'):
    s = p.read_text(encoding='utf-8')
    # catch accidental multiline string/char literals from code generation
    if re.search(r'"\n\s*"', s) or re.search(r"'\n\s*'", s):
        raise SystemExit(f'FAIL: suspicious raw newline literal in {p}')
manifest = (root/'app/src/main/AndroidManifest.xml').read_text(encoding='utf-8')
if 'android.permission.BIND_INPUT_METHOD' not in manifest:
    raise SystemExit('FAIL: missing BIND_INPUT_METHOD')

protected = (root/'app/src/main/java/com/bilakey/engine/ProtectedTokenDetector.java').read_text(encoding='utf-8')
if '\\\\.' not in protected or 'raw.contains("\\\\")' not in protected:
    raise SystemExit('FAIL: ProtectedTokenDetector Java escaping not fixed')
commit = (root/'app/src/main/java/com/bilakey/ime/BilaKeyCommitController.java').read_text(encoding='utf-8')
if 'handleBackspaceOnce(boolean allowReopenRaw)' not in commit:
    raise SystemExit('FAIL: Backspace reopen guard missing')
if 'prepareForModeSwitch()' not in commit:
    raise SystemExit('FAIL: Mode-switch transaction boundary missing')
service = (root/'app/src/main/java/com/bilakey/ime/BilaKeyImeService.java').read_text(encoding='utf-8')
if 'onUpdateSelection' not in service:
    raise SystemExit('FAIL: onUpdateSelection invalidation missing')
logic = (root/'app/src/main/java/com/bilakey/ime/BilaKeyInputLogic.java').read_text(encoding='utf-8')
if 'case NUMBER' not in logic:
    raise SystemExit('FAIL: number row direct commit missing')


rule_core = (root/'app/src/main/assets/bilakey_cvnss_rule_core.js').read_text(encoding='utf-8')
for rid in ['R01_SHOW_RAW_WHILE_TYPING','R06_NEVER_COMMIT_RAW_AND_UNICODE_TOGETHER','R12_LONG_PRESS_BACKSPACE_NO_REOPEN_RAW','R20_INVALIDATE_ON_UNSAFE_SELECTION_CHANGE']:
    if rid not in rule_core:
        raise SystemExit('FAIL: missing rule id in JS core: ' + rid)
state = (root/'app/src/main/java/com/bilakey/ime/BilaKeyStateMachine.java').read_text(encoding='utf-8')
if 'InputMode { VI, EN, TE }' not in state:
    raise SystemExit('FAIL: Tri-stream mode enum missing')
icon = (root/'app/src/main/res/drawable/ic_bilakey.xml').read_text(encoding='utf-8')
if '#003BB5' not in icon and '#B00020' not in icon:
    raise SystemExit('FAIL: professional BilaKey icon color not set')

static_dict = (root/'app/src/main/java/com/bilakey/suggest/StaticDictionary.java').read_text(encoding='utf-8')
if 'cvnss4_unified_primary.tsv' not in static_dict or 'evkmacro_compat_aliases.tsv' not in static_dict:
    raise SystemExit('FAIL: unified dictionary policy not wired in StaticDictionary')
rule_table = (root/'app/src/main/java/com/bilakey/engine/CvnssRuleTable.java').read_text(encoding='utf-8')
if 'duocx' in rule_table or 'duocj' in rule_table:
    raise SystemExit('FAIL: legacy non-canonical duocx/duocj overrides still present')
if 'dusx' not in rule_table or 'dush' not in rule_table:
    raise SystemExit('FAIL: official CVNSS examples dush/dusx missing')

print('BilaKey v1.3.0 Enterprise Core FST build gate PASS')
