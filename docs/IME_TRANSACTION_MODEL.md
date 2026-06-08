# IME Transaction Model

## Core Principle

```
Raw composing is not committed text.
Committed Unicode is not composing raw.
The boundary must never be blurred.
```

## Transaction Lifecycle

```
IDLE → COMPOSING_RAW → SHOWING_CANDIDATES → COMMITTED_UNICODE → IDLE
                ↑                                      |
                └──── BACKSPACE RESTORE ───────────────┘
```

## Examples

### Basic Commit

```
Input: chaol Space
State: IDLE → COMPOSING_RAW → COMMITTED_UNICODE → IDLE

Timeline:
  t0: keyDown('c') → composer="c", composingText="c"
  t1: keyDown('h') → composer="ch", composingText="ch"
  t2: keyDown('a') → composer="cha", composingText="cha"
  t3: keyDown('o') → composer="chao", composingText="chao"
  t4: keyDown('l') → composer="chaol", composingText="chaol"
  t5: keyDown(SPACE) → BOUNDARY TRIGGER
      → convert("chaol") → "chào" (FST_STRICT)
      → commitText("chào ")
      → finishComposingText()
      → ledger.save(raw="chaol", unicode="chào", delimiter=" ")
      → composer.reset()

Result: "chào " committed to editor
```

### Multi-Word

```
Input: chuw Space wias Space
State: IDLE → COMPOSING → COMMIT → IDLE → COMPOSING → COMMIT → IDLE

Timeline:
  t0-t3: "chuw" composing
  t4: SPACE → commitText("chữ "), ledger.save("chuw","chữ"," ")
  t5-t8: "wias" composing
  t9: SPACE → commitText("nghĩa "), ledger.save("wias","nghĩa"," ")

Result: "chữ nghĩa " committed
Critical: "chữ" is NOT deleted when "nghĩa" is committed
```

### Backspace Two-Step Restore

```
Input: jogb Space Backspace Backspace

Timeline:
  t0-t3: "jogb" composing
  t4: SPACE → commitText("giống "), ledger.save("jogb","giống"," ")
  t5: BACKSPACE (first)
      → ledger.valid=true, status=COMMITTED, hasDelimiter=true
      → deleteBeforeCursor(1) → removes " "
      → ledger.markDelimiterDeleted()
      → editor shows: "giống"
  t6: BACKSPACE (second)
      → ledger.valid=true, status=DELIMITER_DELETED
      → beforeCursor matches "giống"
      → deleteBeforeCursor(5) → removes "giống"
      → composer.setRawForReopen("jogb")
      → setComposingText("jogb")
      → ledger.invalidate()
      → editor shows: "jogb" (composing, editable)

Result: raw "jogb" restored as composing text
```

### Protected Field

```
Input: password123 (in password field)

Timeline:
  t0: onStartInput → EditorInfo type = TYPE_TEXT_VARIATION_PASSWORD
      → StateMachine.rawAsciiField = true
      → StateMachine.inputMode = EN
  t1-t11: Each character committed directly as raw ASCII
      → No conversion
      → No ledger save
      → No suggestion update
      → No learning

Result: "password123" committed as-is, no processing
```

## Anti-Patterns (MUST NOT Happen)

| Anti-Pattern | Description | Risk |
|---|---|---|
| Raw+Unicode mix | committing "chaol" followed by "chào" in same transaction | Double text |
| Stale composing | calling commitText without finishComposingText first | Ghost underline |
| Cross-word delete | deleting previous committed word when backspacing current | Text loss |
| Unguarded commit | calling commitText from random utility class | Architecture break |
| Cursor ignore | not invalidating ledger when cursor moves externally | Wrong restore |
| Selection ignore | not invalidating when user selects/pastes text | Wrong restore |

## Invariants

1. Only `CommitController` and `SafeCommitLayer` may call `commitText()`
2. `Composer` never touches `InputConnection`
3. `CvnssOneWayConverter` never calls `commitText()`
4. `KeyboardView` never converts or commits text
5. `Ledger` invalidates on: cursor move, selection change, paste, field change, timeout
6. Protected fields: no conversion, no learning, no suggestion, no ledger
7. Long-press backspace: continuous delete only, no raw reopen
