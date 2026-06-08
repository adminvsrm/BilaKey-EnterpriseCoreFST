# BilaKey

**BilaKey** là bộ gõ tiếng Việt mã nguồn mở cho Android, ưu tiên quyền riêng tư, hoạt động offline và dựa trên quy tắc CVNSS4.0. BilaKey cho phép người dùng gõ dạng CVNSS4.0 rút gọn và xuất ra tiếng Việt Unicode chuẩn.

> Gõ nhanh bằng CVNSS4.0, xuất chuẩn tiếng Việt Unicode.

[English](README.md)

## Trạng thái

| Mục | Giá trị |
|-----|---------|
| Phiên bản | 1.4.0 Open Core |
| Nền tảng | Android 6.0+ (API 23+) |
| Giai đoạn | Kiểm thử nội bộ / Chuẩn hóa mã nguồn mở |
| Giấy phép | Apache 2.0 |
| Quyền riêng tư | Offline-first, không yêu cầu quyền INTERNET |

## Vì sao cần BilaKey?

Bộ gõ là cửa ngõ đầu tiên để con người bước vào thế giới số. Với tiếng Việt, bộ gõ không chỉ là bàn phím, mà còn là lớp chuyển đổi ngôn ngữ, lớp bảo vệ dữ liệu cá nhân và lớp hạ tầng cho xử lý tiếng Việt trong tương lai.

Các bộ gõ đa năng xem tiếng Việt là một trong hàng trăm ngôn ngữ. BilaKey được xây dựng riêng cho tiếng Việt, triển khai phương pháp nhập CVNSS4.0 để gõ nhanh, xác định và xuất ra Unicode chuẩn.

**Khác biệt chính:**

- **CVNSS4.0 gốc** — Được xây dựng riêng cho phương pháp nhập tiếng Việt nhanh nhất
- **Bảo mật tuyệt đối** — Không có dữ liệu nào rời khỏi thiết bị
- **Nhẹ** — Dưới 10MB, không phình to bởi hàng trăm ngôn ngữ không dùng
- **Mã nguồn mở** — Minh bạch hoàn toàn, phát triển bởi cộng đồng

## Tính năng chính

### Nhập liệu cốt lõi
- Gõ CVNSS4.0 raw → xuất tiếng Việt Unicode chuẩn
- Cơ chế commit an toàn (không nuốt chữ, không dính chữ)
- Backspace hai bước để sửa lại từ vừa commit
- Bảo vệ ô mật khẩu, email, URL, OTP (chỉ xuất raw, không convert)
- Ba chế độ nhập: VI / EN / TE tách biệt hoàn toàn

### Thông minh
- Tra cứu ứng viên bằng FST (Finite State Transducer)
- Gợi ý từ điển với xếp hạng tần suất
- Chính sách autocorrect cho ứng viên có độ tin cậy cao
- Thứ tự ưu tiên: FST_STRICT > TỪ ĐIỂN > CÔNG THỨC > RAW
- Kiến trúc học thói quen cục bộ, tôn trọng quyền riêng tư

### Bàn phím
- Bố cục QWERTY chuyên nghiệp với hàng số
- Popup phím khi nhấn
- Long-press ký tự có dấu tiếng Việt (à á ả ã ạ â ă...)
- Bảng ký hiệu (hai trang)
- Giao diện sáng và tối
- Tương thích Samsung/One UI gesture navigation
- Tối ưu chạm cho màn hình 120Hz+

### Quyền riêng tư
- Không yêu cầu quyền INTERNET
- Không SDK phân tích hoặc theo dõi
- Không ghi log nội dung gõ trong bản release
- Không đồng bộ đám mây
- Tự động phát hiện ô nhạy cảm (mật khẩu, email, URL, OTP)
- Học thói quen cục bộ, chỉ bật khi người dùng đồng ý

## Cách hoạt động

Trong lúc gõ, BilaKey giữ raw CVNSS4.0 ở trạng thái composing. Khi người dùng bấm Space, Enter, dấu câu hoặc chọn ứng viên, BilaKey mới chuyển token hiện tại sang Unicode.

```
chaol + Space → chào
chuw + Space + wias + Space → chữ nghĩa
dusx + Space → đước
dush + Space → được
```

Raw buffer không bao giờ trộn lẫn với Unicode đã commit. Điều này ngăn chặn lỗi hỏng text mà các bộ gõ khác thường gặp.

## Kiến trúc

```
Chạm người dùng
→ Bộ xử lý chạm (debounce, hitbox, edge guard)
→ Bộ định tuyến ý định nhập (VI/EN/TE, shift, ô bảo vệ)
→ Bộ soạn raw (chỉ giữ CVNSS4.0 buffer)
→ Bộ sinh ứng viên (FST + Từ điển + Công thức dự phòng)
→ Bộ xếp hạng ứng viên (FST > Từ điển > Công thức > Raw)
→ Chính sách autocorrect (quyết định dựa trên ngưỡng)
→ Bộ điều khiển commit (quyền commit duy nhất)
→ Lớp commit an toàn (InputConnection null-safe)
→ Android InputConnection
→ Sổ cái token vừa commit (trạng thái backspace restore)
```

Xem [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) để biết chi tiết.

## Build

```bash
cd BilaKey_EnterpriseCoreFST_CVNSS_IME_v1_3_0_Source
./gradlew clean assembleDebug
```

Yêu cầu:
- JDK 17
- Android SDK 35 (compileSdk)
- Android SDK 23+ (minSdk)
- Gradle wrapper (đã bao gồm)

## Kiểm thử

```bash
cd BilaKey_EnterpriseCoreFST_CVNSS_IME_v1_3_0_Source

# Gate scripts
python3 tools/build_gate.py
python3 tools/regression_gate.py
python3 tools/enterprise_fst_gate.py
python3 tools/test_golden_vectors.py
python3 tools/verify_cvnss_corespec.py
python3 tools/check_privacy_gate.py
python3 tools/check_keyboard_layout.py
python3 tools/architecture_audit.py

# Gradle
./gradlew test
./gradlew assembleDebug
```

## Cài đặt

1. Build APK debug hoặc tải từ Releases
2. Cài: `adb install app-debug.apk`
3. Mở ứng dụng BilaKey → nhấn "Mở cài đặt bàn phím"
4. Bật BilaKey trong danh sách
5. Nhấn "Chọn bàn phím BilaKey"
6. Bắt đầu gõ trong bất kỳ ứng dụng nào

## Quyền riêng tư

BilaKey ưu tiên offline. Ứng dụng không cần quyền INTERNET và không tải nội dung người dùng lên máy chủ. Xem [PRIVACY.md](PRIVACY.md) để biết chính sách đầy đủ.

## Ghi công CVNSS4.0

CVNSS4.0 được ghi công cho Kiều Trường Lâm và Trần Tư Bình, Giấy chứng nhận số 1850/2020/QTG, ngày 25/03/2020, do Cục Bản quyền tác giả Việt Nam cấp.

## Đóng góp

Xem [CONTRIBUTING.md](CONTRIBUTING.md) để biết hướng dẫn.

## Giấy phép

Apache License 2.0. Xem [LICENSE](LICENSE).

## Tài liệu

- [Kiến trúc](docs/ARCHITECTURE.md)
- [Mô hình giao dịch IME](docs/IME_TRANSACTION_MODEL.md)
- [Quy tắc CVNSS4.0](docs/CVNSS4_RULES.md)
- [Kiến trúc quyền riêng tư](docs/PRIVACY_ARCHITECTURE.md)
- [Hiệu năng](docs/PERFORMANCE.md)
- [Kế hoạch kiểm thử](docs/QA_TEST_PLAN.md)
- [Lộ trình](docs/ROADMAP.md)
- [Ghi chú phát hành v1.4.0](docs/RELEASE_NOTES_v1.4.0.md)
