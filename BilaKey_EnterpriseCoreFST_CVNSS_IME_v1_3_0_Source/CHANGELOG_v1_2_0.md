# Changelog v1.2.0

- Added `BilaKeyComposer` for raw CVNSS composing state.
- Added `LastCommitLedger` for reopen-after-Space correction.
- Added explicit IME states: IDLE, COMPOSING_RAW, SHOWING_CANDIDATES, COMMITTED_UNICODE, AFTER_DELETE_DELIMITER, REOPEN_RAW_FOR_EDIT, ENG_COMPOSING.
- Added `ConversionResult` for engine traceability.
- Added `SuggestionStripController` to separate Unicode preview from composing text.
- Added `BilaKeyGestureProcessor` placeholder but disabled gestures by default for deterministic typing.
- Added `ContextScorer` placeholder for future Markov/context ranking without changing core IME.
- Added `ThemeStorage` and `PrivacySettingsFragment`.
- Fixed Java newline literal issues in Enter/autocap handling.
- Updated version to BilaKey 1.2.0 CleanLayer Core.
