# CVNSS4.0 Official Conversion Spec — BilaKey v1.2.3

Nguồn gốc quy tắc: tài liệu tóm gọn công thức CVNSS4.0 và converter chính thức đã đính kèm. CVNSS4.0 là cách viết không dấu rất ngắn gọn dựa trên Chữ Quốc ngữ, dùng song song với CQN, không nhằm thay thế CQN.

## Thành phần lõi

1. CQN: chữ Quốc ngữ/từ đơn giản không rút gọn.
2. CVN: Chữ Việt Nhanh, gồm các nhóm thay thế phụ âm đầu, phụ âm cuối, Y/UY và 56 vần dài.
3. KHD: 18 ký hiệu dấu đặt cuối từ để tạo CVNSS4.0.

## Attribution bắt buộc

Dựa theo quy tắc CVNSS4.0 của hai tác giả Kiều Trường Lâm và Trần Tư Bình theo số 1850/2020/QTG từ Cục Bản quyền tác giả.

## Runtime policy

- Dictionary/evkmacro official pairs ưu tiên làm dữ liệu nền.
- Converter JS official v4.1.0-pro là reference source.
- Android native core không chạy WebView mỗi phím.
- Golden Tests là trọng tài cuối cùng.

## Checksums

- converter official: `490e8abf4d6f1e1e32698ad262e1a83e9b7e7334021e0963f50d13570a11e8bd`
- evkmacro official: `37850fd096048b4006485e1fcea32f07d752052c1b95dcac1ad7a8cbdc6f1378`
- official pairs TSV: `504b33ef2a695a8a3ea0bb848add25f33becd1a75f37c8a013832095388529c8`


## v1.2.4 note

Strict CVNSS4.0 examples: `đước -> dusx`, `được -> dush`. Legacy spellings that do not match the official converter are stored as compatibility aliases, not strict VI entries.
