# CVNSS4.0 Rules

## Attribution

CVNSS4.0 (Chu Viet Nhanh So So 4.0) is credited to Kieu Truong Lam and Tran Tu Binh, Certificate No. 1850/2020/QTG, dated 25/03/2020, issued by the Copyright Office of Vietnam.

## Principle

CVNSS4.0 is a one-way mapping from compact ASCII raw input to standard Vietnamese Unicode output. The user types short codes; the system converts to proper Vietnamese.

## Official Examples

| Raw (CVNSS4.0) | Unicode Output | Notes |
|---|---|---|
| chaol | chào | tone huyền = 'l' |
| banr | bạn | tone nặng = 'r' |
| dusx | đước | đ='d', ươ='us', tone sắc='x' |
| dush | được | đ='d', ươ='us', tone hỏi→nặng pattern |
| chuw | chữ | ư='uw', tone ngã implied |
| wias | nghĩa | 'w'=ngh, ia, tone ngã='s'→context |

## Core Rules (R01–R20)

### R01 — Show Raw While Typing
While composing, display raw CVNSS4.0 in the editor. Never show Unicode until commit.

### R02 — Unicode Is Candidate Only
Vietnamese Unicode appears only in the suggestion strip before commit.

### R03 — Commit At Boundary Only
Convert and commit only when user triggers a boundary: Space, Enter, punctuation, or explicit candidate selection.

### R04 — Single Token Per Commit
Each boundary commits exactly one token. Never commit multiple tokens at once.

### R05 — No Partial Conversion
Either the full raw token converts, or it passes through as raw. No half-converted text.

### R06 — Never Commit Raw And Unicode Together
The committed text is either Unicode (conversion succeeded) or raw (conversion failed/protected). Never both concatenated.

### R07 — Ledger Records Every Commit
After each successful conversion commit, save (raw, unicode, delimiter) in LastCommitLedger.

### R08 — Backspace Restores Raw (Two-Step)
First backspace removes delimiter. Second backspace removes Unicode and restores raw composing.

### R09 — Ledger Validates Before Restore
Before restoring raw, verify that text before cursor matches ledger unicode. If mismatch, invalidate.

### R10 — NFC Normalization Required
Compare strings using Unicode NFC normalization. Different normalization forms of the same text must match.

### R11 — UTF-16 Length For deleteSurroundingText
Android's deleteSurroundingText uses UTF-16 char count. Use String.length(), not codePointCount.

### R12 — Long-Press Backspace No Reopen Raw
Continuous backspace (long-press/repeat) deletes normally. It must not repeatedly reopen previous raw tokens.

### R13 — Dictionary Strict Mode
In VI strict mode, only official CVNSS4.0 pairs from the unified dictionary are valid. Legacy aliases (evkmacro) are disabled by default.

### R14 — English Name Guard
Protect brand names (Samsung, Google, etc.) and proper nouns from accidental CVNSS conversion.

### R15 — Protected Token Detector
Email, URL, OTP, and mixed alphanumeric tokens are never converted.

### R16 — Capitalization Preservation
If raw input starts with uppercase, output Unicode also starts with uppercase.

### R17 — All-Caps Preservation
If raw input is ALL CAPS, output Unicode is also ALL CAPS.

### R18 — No Legacy Override In Strict Mode
Non-canonical legacy codes (duocx, duocj) must not silently override official CVNSS4.0 mappings.

### R19 — No Cloud In Core Pipeline
The conversion pipeline must work entirely offline. No network call in the critical typing path.

### R20 — Invalidate On Unsafe Selection Change
If cursor moves outside composing region (external selection, paste, app navigation), invalidate ledger and reset composer.

## FST Priority Chain

```
1. ProtectedTokenDetector.isProtected() → RAW (no conversion)
2. EnglishNameGuard.shouldProtect() → RAW (brand/name protection)
3. VietnameseSyllableValidator.isLikelyCvnss() → must pass
4. CvnssFstRuntime.lookup() → FST_STRICT (highest priority)
5. StaticDictionary.lookup() → DICTIONARY
6. CvnssRuleTable.lookup() → FORMULA_FALLBACK
7. No match → RAW_SAFE (passthrough)
```

## Ranking Weights

| Source | Weight Bonus |
|---|---|
| FST_STRICT | +120 |
| DICTIONARY | +100 |
| FORMULA_FALLBACK | +80 |
| DICTIONARY_PREFIX | +50 |
| RAW_SAFE | -5 |
| PROTECTED_TOKEN | -100 |
