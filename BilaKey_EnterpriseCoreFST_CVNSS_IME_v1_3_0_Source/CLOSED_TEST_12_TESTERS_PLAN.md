# BilaKey v1.2.3 — 12 Tester Closed-Test Plan

Mục tiêu: bản v1.2.3 phải đủ ổn định để đưa vào closed testing, ưu tiên bắt lỗi gõ thực tế trước khi xin production access.

## Điều kiện tối thiểu cho nhóm tester
- Tối thiểu 12 tester opt-in liên tục 14 ngày.
- Nên mời 15–20 người để dự phòng người rời chương trình.
- Mỗi tester dùng thiết bị Android thật, không chỉ cài rồi bỏ đó.
- Ưu tiên thiết bị: Samsung, Xiaomi, Oppo, Pixel/Vivo/Realme.

## Kịch bản test hằng ngày 5–10 phút
1. Bật BilaKey làm bàn phím mặc định.
2. Test trong Zalo/Messenger/Chrome/Gmail/Notes.
3. Gõ các câu:
   - dusx Space → đước
   - dush Space → được
   - chuw Space wias Space → chữ nghĩa
   - chaol Space banr Space → chào bạn
4. Bấm sai rồi sửa:
   - dusx Space Backspace Backspace → dusx
   - sửa thành dush Space → được
5. Giữ Backspace sau `đước `: phải xóa mượt, không tự bật raw bất ngờ.
6. Đang gõ `dusx`, bấm EN: không mất chữ, không dính composing.
7. Gõ email/password/url: không bị chuyển tiếng Việt.
8. Bấm nhanh hàng dưới: Space, ., VI/EN, Enter, Backspace không lộn phím.
9. Xoay ngang/dọc, kiểm tra bàn phím không vỡ trên Samsung gesture navigation.

## Mẫu phản hồi tester
- Máy Android/model:
- Android version:
- App test:
- Lỗi gặp:
- Gõ chuỗi nào gây lỗi:
- Có ảnh/video không:
- Tần suất: 1 lần / thỉnh thoảng / thường xuyên:
