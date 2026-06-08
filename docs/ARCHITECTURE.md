# BilaKey Architecture

Version: 1.4.0 Open Core

## Overview

BilaKey is a layered Android IME with strict separation between raw input composing, candidate generation, and text commit. This document maps the 10-layer architecture.

## Layer Diagram

```
┌─────────────────────────────────────────────────────────────┐
│  Layer 1: Android IME Shell                                  │
│  BilaKeyImeService (lifecycle only)                          │
├─────────────────────────────────────────────────────────────┤
│  Layer 2: Input Intent Router                                │
│  BilaKeyInputLogic + BilaKeyStateMachine                     │
├─────────────────────────────────────────────────────────────┤
│  Layer 3: Composer                                           │
│  BilaKeyComposer (raw buffer, no conversion, no IC)          │
├─────────────────────────────────────────────────────────────┤
│  Layer 4: Candidate Engine                                   │
│  CvnssOneWayConverter + CvnssStrictPipeline + FST Runtime    │
├─────────────────────────────────────────────────────────────┤
│  Layer 5: Intelligence Layer                                 │
│  AutocorrectPolicy + ContextScorer + UserDictionary          │
├─────────────────────────────────────────────────────────────┤
│  Layer 6: Candidate Ranker                                   │
│  CandidateRanker + CandidateFusionEngine                     │
├─────────────────────────────────────────────────────────────┤
│  Layer 7: Commit Controller                                  │
│  BilaKeyCommitController (sole commit authority)             │
├─────────────────────────────────────────────────────────────┤
│  Layer 8: Backspace Controller                               │
│  BilaKeyBackspaceController + LastCommitLedger               │
├─────────────────────────────────────────────────────────────┤
│  Layer 9: Keyboard View                                      │
│  BilaKeyKeyboardView + LayoutEngine + TouchProcessor         │
├─────────────────────────────────────────────────────────────┤
│  Layer 10: Privacy & Guard Rails                             │
│  ProtectedTokenDetector + Logger + Telemetry                 │
└─────────────────────────────────────────────────────────────┘
```

## Layer Details

### Layer 1 — Android IME Shell

| Item | Detail |
|------|--------|
| Responsibility | Android lifecycle, View creation, callback routing |
| Classes | `BilaKeyImeService` |
| Inputs | Android system callbacks (`onCreate`, `onCreateInputView`, `onStartInput`, `onUpdateSelection`) |
| Outputs | Delegates to Layer 2 and Layer 9 |
| Rule | Must not convert text. Must not call `commitText` directly. |

### Layer 2 — Input Intent Router

| Item | Detail |
|------|--------|
| Responsibility | Route key events to correct handler based on mode/state |
| Classes | `BilaKeyInputLogic`, `BilaKeyStateMachine` |
| Inputs | Key events from Layer 9 |
| Outputs | Calls to CommitController methods |
| Rule | Dispatches only. Does not convert or commit. |

**State Machine Modes:**
- `VI` — CVNSS4.0 mode (raw composing → Unicode commit)
- `EN` — English mode (raw ASCII passthrough)
- `TE` — Telex/VNI reserved (isolated, does not interfere with VI)

**Protected Field Detection:**
- Password, email, URL, OTP, numeric, datetime fields force EN mode
- No conversion, no learning, no logging

### Layer 3 — Composer

| Item | Detail |
|------|--------|
| Responsibility | Hold raw CVNSS4.0 buffer |
| Classes | `BilaKeyComposer` |
| Inputs | Characters from Layer 2 |
| Outputs | Raw string for candidate generation |
| Rule | Never converts. Never touches InputConnection. Never knows about Android. |

### Layer 4 — Candidate Engine

| Item | Detail |
|------|--------|
| Responsibility | Convert raw CVNSS4.0 token to Vietnamese Unicode candidates |
| Classes | `CvnssOneWayConverter`, `CvnssStrictPipeline`, `CvnssRuleTable`, `CvnssFstRuntime`, `StaticDictionary` |
| Inputs | Raw token string |
| Outputs | List of `Candidate` objects with source and confidence |
| Rule | Pure function. No Android API. No side effects. |

**Pipeline Guard Chain:**
```
ProtectedTokenDetector → EnglishNameGuard → VietnameseSyllableValidator → ALLOW
```

**Source Priority:**
1. FST_STRICT (exact match in compiled transducer)
2. DICTIONARY (exact match in unified primary TSV)
3. FORMULA_FALLBACK (rule-derived conversion)
4. RAW_SAFE (passthrough)

### Layer 5 — Intelligence Layer

| Item | Detail |
|------|--------|
| Responsibility | Context-aware scoring, autocorrect decisions, user adaptation |
| Classes | `AutocorrectPolicy`, `ContextScorer`, `MarkovScorer`, `UserDictionary`, `ScoringEngine` |
| Inputs | Candidates from Layer 4, previous context |
| Outputs | Scored candidates, autocorrect decision |
| Status | Foundation implemented, bigram model scaffolded |

### Layer 6 — Candidate Ranker

| Item | Detail |
|------|--------|
| Responsibility | Final ranking and deduplication of candidates |
| Classes | `CandidateRanker`, `CandidateRouter`, `CandidateFusionEngine`, `RankingEngine` |
| Inputs | Scored candidates from Layer 5 |
| Outputs | Ordered candidate list for suggestion strip |
| Rule | FST_STRICT always outranks DICTIONARY. Protected always returns raw. |

### Layer 7 — Commit Controller

| Item | Detail |
|------|--------|
| Responsibility | Sole authority for text commit transactions |
| Classes | `BilaKeyCommitController`, `SafeCommitLayer` |
| Inputs | Commit decision from Layer 5/6, boundary trigger from Layer 2 |
| Outputs | `commitText()` / `setComposingText()` / `finishComposingText()` via InputConnection |
| Rule | Only class permitted to call InputConnection commit methods. |

**Transaction Boundaries:**
- Space → commit current token + space delimiter
- Enter → commit current token + newline
- Punctuation → commit current token + punctuation character
- Candidate tap → commit selected candidate text
- Mode switch → commit raw passthrough (no conversion)

### Layer 8 — Backspace Controller

| Item | Detail |
|------|--------|
| Responsibility | Handle backspace tap and long-press with raw restore |
| Classes | `BilaKeyBackspaceController`, `LastCommitLedger` |
| Inputs | Backspace press/release events |
| Outputs | Delete operations, raw restore to composing |

**Two-Step Restore:**
1. First backspace after commit: delete delimiter (space)
2. Second backspace: delete committed Unicode, restore raw to composing

**Long-Press Behavior:**
- Continuous delete at accelerating rate
- Does NOT reopen previous raw tokens
- Does NOT corrupt ledger

### Layer 9 — Keyboard View

| Item | Detail |
|------|--------|
| Responsibility | Rendering, touch processing, layout measurement |
| Classes | `BilaKeyKeyboardView`, `BilaKeyLayoutEngine`, `BilaKeyCanvasRenderer`, `BilaKeyTouchProcessor`, `BilaKeyKey` |
| Inputs | Touch events, state/theme/suggestions |
| Outputs | Key events to Layer 1 (via Listener interface) |
| Rule | No conversion. No commit. UI only. |

### Layer 10 — Privacy & Guard Rails

| Item | Detail |
|------|--------|
| Responsibility | Prevent data leaks, enforce protected field policy |
| Classes | `ProtectedTokenDetector`, `EnglishNameGuard`, `Logger`, `Telemetry`, `PerformanceMonitor` |
| Rule | Release builds never log raw input. Protected fields never learn/suggest/convert. |

## Package Structure

```
com.bilakey
├── ime/          — Layer 1-3, 7-8: IME service, logic, composer, commit, backspace, ledger
├── engine/       — Layer 4: CVNSS converter, pipeline, rules, tokenizer, validators
├── engine/fst/   — Layer 4: FST compiler, runtime, nodes, candidates
├── suggest/      — Layer 5-6: Candidates, ranker, router, dictionary, scoring
├── decision/     — Layer 5-6: Fusion engine, ranking engine, scoring engine
├── linguistic/   — Layer 4-5: Graph search, recovery, spatial matrix, touch engine
├── keyboard/     — Layer 9: View, renderer, layout, touch, gesture, keys
├── output/       — Layer 7: SafeCommitLayer
├── runtime/      — Infrastructure: EventBus, JobScheduler, MemoryManager, Telemetry
├── settings/     — UI: MainActivity, Settings, Privacy, About
├── theme/        — UI: ThemeManager, ThemeModel, BuiltinThemes, ThemeStorage
└── util/         — Utilities: Logger, UnicodeUtils, DeviceProfile, PerformanceMonitor
```

## Data Flow: Normal Typing

```
User taps 'c' 'h' 'a' 'o' 'l' [Space]

1. TouchProcessor detects key 'c' → Listener.onKey(key_c)
2. ImeService.onKey → InputLogic.handleKey → CommitController.handleCharacter('c')
3. StateMachine confirms VI mode, not protected
4. Composer.append('c') → rawBuffer = "c"
5. ICM.setComposing("c") → user sees "c" underlined
6. Repeat for 'h','a','o','l' → rawBuffer = "chaol", composing shows "chaol"
7. CandidateRouter.suggestions("chaol") → [Candidate("chào", FST_STRICT, 1.15)]
8. SuggestionStrip shows "chào"

9. User taps Space
10. CommitController.handleSpace() → commitCurrentToken(" ", true)
11. converter.convert("chaol") → Candidate("chào", FST_STRICT)
12. ICM.commit("chào ") → replaces composing "chaol" with "chào "
13. Ledger.save(raw="chaol", unicode="chào", delimiter=" ")
14. Composer.reset()
15. Editor shows: "chào "
```

## Data Flow: Backspace Restore

```
After "chào " is committed:

1. User taps Backspace
2. BackspaceController → CommitController.handleBackspaceOnce(allowReopen=true)
3. Not composing, check ledger: valid, status=COMMITTED, hasDelimiter=true
4. ICM.beforeCursor(96) ends with " " (delimiter match)
5. ICM.deleteBeforeCursor(1) → removes space
6. Ledger.markDelimiterDeleted()
7. Editor shows: "chào"

8. User taps Backspace again
9. Ledger status=DELIMITER_DELETED, beforeCursor ends with "chào" (unicode match)
10. ICM.deleteBeforeCursor(4) → removes "chào"
11. Composer.setRawForReopen("chaol")
12. ICM.setComposing("chaol") → user sees "chaol" underlined
13. Ledger.invalidate()
14. Editor shows: "chaol" (composing, editable)
```
