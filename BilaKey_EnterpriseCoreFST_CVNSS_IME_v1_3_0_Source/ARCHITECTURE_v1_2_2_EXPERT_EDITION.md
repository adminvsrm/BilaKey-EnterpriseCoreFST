# BilaKey v1.2.3 Google-Grade CoreSpec — Pipeline-Filter-Action

BilaKey v1.2.3 is organized as a small, strict IME core rather than a full LabanKey clone. The goal is deterministic CVNSS4.0 typing with clean recovery and privacy by design.

## 1. Tri-Stream Architecture

| Stream | Mode | Policy |
|---|---|---|
| VI | CVNSS4.0 | Raw CVNSS in editor, Unicode in candidates, Space/punctuation/Enter commits Unicode. |
| EN | Strict ASCII | No conversion, no CVNSS suggestion, used for English, names, brands, code. |
| TE | Telex/VNI isolated | Reserved compatibility stream. It is isolated so Telex/VNI cannot corrupt CVNSS rules. |

## 2. Core Rule Engine

`app/src/main/assets/bilakey_cvnss_rule_core.js` mirrors the R01-R20 typing laws. It is the reference model for Java/Kotlin porting and debugging.

Important rules:

- R01: Show raw while typing.
- R02: Unicode only appears in candidates.
- R06: Never commit raw and Unicode together.
- R09: Commit is a transaction.
- R11: Backspace after Space has two steps.
- R12: Long-press Backspace does not reopen raw.
- R15: Protected fields are raw-only.
- R20: Unsafe cursor/selection changes invalidate composer and ledger.

## 3. Ledger Bridge

`LastCommitLedger` stores `[raw, unicode, delimiter]` after a commit. It allows:

```text
duocx Space -> đước 
Backspace   -> đước
Backspace   -> duocx
```

Long-press delete uses `allowReopenRaw=false` to avoid visual jitter.

## 4. Touch Hardening

`BilaKeyTouchProcessor` enforces:

- one active pointer;
- down/up same key;
- duplicate tap debounce;
- slop-based cancel;
- edge gesture guard for Samsung/One UI;
- hitbox shrinking for normal keys;
- no auto-repeat except Backspace.

## 5. Privacy and Protected Inputs

Password, email, URL, number, phone, OTP-like fields are protected. They bypass CVNSS conversion, suggestions and ledger.

## 6. Android integration

Only `BilaKeyCommitController` touches `InputConnection`. Engine and suggestion modules never commit text.
