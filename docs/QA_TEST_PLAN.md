# QA Test Plan

## Automated Tests

### Gate Scripts (CI-required)

```bash
python3 tools/build_gate.py
python3 tools/regression_gate.py
python3 tools/enterprise_fst_gate.py
python3 tools/test_golden_vectors.py
python3 tools/verify_cvnss_corespec.py
python3 tools/check_privacy_gate.py
python3 tools/check_keyboard_layout.py
python3 tools/architecture_audit.py
```

### Gradle Tests

```bash
./gradlew test
./gradlew assembleDebug
```

## Manual Test Matrix

### Devices

| Device | OS | Priority |
|--------|-----|----------|
| Samsung Galaxy (One UI, gesture nav) | Android 13+ | P0 |
| Pixel / Android Emulator | Android 14 | P0 |
| Xiaomi / Redmi (MIUI/HyperOS) | Android 12+ | P1 |
| Small screen (< 5.5") | Any | P1 |
| Large screen (> 6.5") | Any | P2 |
| Low-end (2GB RAM) | Android 8+ | P2 |

### Apps

| App | Test Focus |
|-----|-----------|
| Messages / SMS | Basic typing, emoji |
| Zalo | Vietnamese messaging |
| Facebook / Messenger | Chat input |
| Gmail | Email compose, address field (protected) |
| Chrome | URL bar (protected), search, web forms |
| Google Docs | Long-form editing |
| Password manager | Protected field behavior |
| Notes app | Multi-paragraph typing |
| Terminal / Code editor | Raw ASCII mode |

## Core Test Cases

### P0 — Must Pass

| ID | Test | Expected |
|----|------|----------|
| T01 | `chaol Space` | "chào " committed |
| T02 | `chuw Space wias Space` | "chữ nghĩa " committed (no text loss) |
| T03 | `dusx Space` | "đước " committed |
| T04 | `dush Space` | "được " committed |
| T05 | `jogb Space Backspace Backspace` | raw "jogb" restored composing |
| T06 | Password field typing | Raw ASCII only, no conversion |
| T07 | Email field typing | Raw ASCII only, no conversion |
| T08 | `https://example.com` in URL bar | Raw only |
| T09 | Long-press Backspace | Continuous delete, no raw reopen loop |
| T10 | VI/EN mode toggle | Clean transition, no text corruption |
| T11 | Space after empty buffer | Single space committed |
| T12 | Punctuation after word | Token committed + punctuation |

### P1 — Should Pass

| ID | Test | Expected |
|----|------|----------|
| T20 | Fast typing 5 words | All words correctly committed |
| T21 | Suggestion strip tap | Selected candidate committed |
| T22 | Theme toggle | Colors change, no crash |
| T23 | Landscape rotation | Layout adapts, no crash |
| T24 | App switch during composing | Composing finishes cleanly |
| T25 | Cursor move during composing | Composer resets, ledger invalidates |
| T26 | Select-all + delete | Clean state, no crash |
| T27 | Paste over composing | Composer resets |
| T28 | Number row keys | Direct commit, no conversion |
| T29 | Samsung bottom row | Not clipped by gesture bar |

### P2 — Nice to Have

| ID | Test | Expected |
|----|------|----------|
| T30 | Symbols panel | All symbols accessible |
| T31 | Long-press 'a' | Popup with à á ả ã ạ â ă |
| T32 | Emoji panel | Grid displays, tap commits |
| T33 | Popup key preview | Shows on press, hides on release |
| T34 | Haptic feedback | Vibrates on key press |
| T35 | Font scale 1.5x | Layout not broken |

## Release Gate

- [ ] All Python gate scripts pass
- [ ] `./gradlew test` passes
- [ ] `./gradlew assembleDebug` builds
- [ ] T01-T12 pass on Samsung device
- [ ] T01-T12 pass on Pixel/emulator
- [ ] No P0 bugs open
- [ ] Privacy gate passes
- [ ] No INTERNET permission in manifest
