# Platform Adapter Contract

Core không phụ thuộc Android/iOS/Web/Windows. Adapter chỉ map action:

- SET_COMPOSING_RAW -> InputConnection.setComposingText(raw, 1)
- COMMIT_TEXT -> InputConnection.commitText(text, 1)
- DELETE_BEFORE_CURSOR -> InputConnection.deleteSurroundingText(count, 0)
- CLEAR_COMPOSING -> InputConnection.finishComposingText()
- SHOW_CANDIDATES -> SuggestionStripView.update(candidates)

Adapter không được tự convert, tự rank, hoặc tự sửa mode.
