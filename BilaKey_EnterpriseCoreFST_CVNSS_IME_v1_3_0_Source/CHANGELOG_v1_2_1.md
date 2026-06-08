# BilaKey v1.2.3 Closed-Test Stability Patch

Mục tiêu: sửa các lỗi P0/P1 được nêu trong kiểm thử độc lập để đủ điều kiện đưa vào closed testing 12 tester.

## Sửa lỗi chính
- Fix Java escape trong `ProtectedTokenDetector` để tránh lỗi build.
- Thêm `EnglishNameGuard` bảo vệ tên riêng/thương hiệu/thuật ngữ khi gõ lẫn tiếng Việt.
- Thêm `onUpdateSelection` invalidation: khi người dùng chạm con trỏ, paste, chọn text hoặc đổi field, composer và ledger không còn giữ trạng thái cũ nguy hiểm.
- Mode switch VI/EN trở thành transaction boundary: đang composing thì giữ raw, commit raw an toàn rồi mới đổi mode.
- Long-press Backspace không tự reopen raw CVNSS; chỉ tap Backspace lần 2 mới mở raw để sửa.
- Hàng số dùng `NUMBER` key type, commit trực tiếp, không đưa vào composer.
- Nâng touch debounce và drag-cancel để giảm bấm nhầm/bấm nhanh/lộn phím trên Samsung và máy Android phổ biến.
- Nâng `CandidateRanker` theo source weight: DICTIONARY > FORMULA > PREFIX > RAW.

## Test bắt buộc
- `duocx Space -> đước `
- `duocx Space Backspace Backspace -> duocx`
- Giữ Backspace sau `đước `: xóa Unicode bình thường, không bật lại raw bất ngờ.
- Đang gõ `duocx`, bấm EN: không sót composing, raw được giữ an toàn.
- Email/password/URL: không convert, không suggestion.
- Samsung/gesture navigation: hàng dưới không vỡ, không lộn phím.
