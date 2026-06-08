# Commit Transaction Spec

Sai tuyệt đối: `ic.setComposingText(convert(raw), 1)`.

Đúng:

1. Khi đang gõ: `setComposingText(raw, 1)`.
2. Candidate strip hiển thị Unicode.
3. Boundary Space/dấu câu/Enter:
   - beginBatchEdit
   - commitText(unicode + delimiter, 1) để thay composing raw
   - finishComposingText
   - endBatchEdit
   - save LastCommitLedger(raw, unicode, delimiter)
   - clear composer

Không module nào ngoài CommitController được gọi InputConnection commit/set/delete.
