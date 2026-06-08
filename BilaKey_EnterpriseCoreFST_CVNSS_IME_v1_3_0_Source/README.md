# BilaKey v1.3.0 Enterprise Core FST

BilaKey is an Android IME focused on **CVNSS4.0 → Vietnamese Unicode** input.

## Golden typing policy

```text
Typing: raw CVNSS is preserved.
Suggestions: Unicode candidates are shown.
Commit: Space / punctuation / Enter commits Unicode.
Correction: Backspace after commit restores raw CVNSS for editing.
Protected fields: password/email/URL remain raw-only.
```

## Architecture

```text
Touch → KeyboardView → InputLogic → Composer → FST/CVNSS Engine → Candidate Router → Commit Controller → InputConnection
Backspace → BackspaceController → LastCommitLedger → Composer restore raw → InputConnection
```

## Version

`1.3.0-enterprise-fst`

## Attribution

Dựa theo quy tắc CVNSS4.0 của hai tác giả Kiều Trường Lâm và Trần Tư Bình theo số 1850/2020/QTG từ Cục Bản quyền tác giả.
