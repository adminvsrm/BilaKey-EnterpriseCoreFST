# BilaKey R01–R20 Locked Rule Spec

Bản v1.2.3 khóa 20 luật lõi của IME CVNSS4.0. Không module nào được bỏ qua rule chain.

| Rule | Luật bắt buộc |
|---|---|
| R01 | Đang gõ luôn hiển thị raw CVNSS trong composing. |
| R02 | Unicode chỉ xuất hiện trong candidate trước khi chốt. |
| R03 | Space là boundary commit Unicode. |
| R04 | Dấu câu là boundary commit Unicode + dấu câu. |
| R05 | Enter commit token trước rồi mới action/newline. |
| R06 | Cấm raw + Unicode trong cùng một commit. |
| R07 | Composer chỉ giữ raw, không convert, không commit. |
| R08 | Engine không được chạm InputConnection. |
| R09 | Commit là atomic transaction. |
| R10 | Mọi commit từ CVNSS phải lưu LastCommitLedger. |
| R11 | Backspace sau Space có 2 bước: xóa delimiter, rồi reopen raw. |
| R12 | Long-press Backspace không tự reopen raw. |
| R13 | VI stream chỉ CVNSS4.0 -> Unicode. |
| R14 | EN stream là Strict ASCII/raw. |
| R15 | Password/email/URL/OTP/code là protected raw-only. |
| R16 | Shift không phá CVNSS/capitalization. |
| R17 | Auto-cap phụ thuộc context, không áp dụng protected fields. |
| R18 | Candidate ranking theo confidence CVNSS/dictionary/context. |
| R19 | Touch phải chống nhiễu: pointer, slop, debounce, stale event. |
| R20 | Selection/paste/field change phải invalidate composer/ledger. |
