# BilaKey v1.2.0 CleanLayer Core

BilaKey v1.2.0 follows the expert council recommendation: do not clone the full LabanKey model. Keep the useful IME layering idea, but split the system into smaller, stricter, testable layers.

## Core rule

- `BilaKeyImeService` only talks to Android IME lifecycle.
- `BilaKeyInputLogic` only dispatches key intent.
- `BilaKeyComposer` only stores raw CVNSS.
- `CvnssOneWayConverter` only converts raw token to Unicode/candidates.
- `BilaKeyCommitController` is the only commit transaction owner.
- `BilaKeyBackspaceController` owns repeat/haptic deletion.
- `LastCommitLedger` owns reopen-after-Space correction.
- `SuggestionStripController` owns candidate presentation.

## Raw composing policy

While typing, the text field shows raw CVNSS. Unicode output appears in the suggestion strip and is committed only after Space, punctuation, Enter or selecting a candidate.

Example:

```text
duocx        -> composing shows duocx
suggestion   -> đước
Space        -> đước 
Backspace    -> đước
Backspace    -> duocx
```

## Why this is safer

This prevents early conversion, raw+Unicode duplication, ghost candidate commit, and the classic IME boundary bug where a new word deletes the previous committed word.
