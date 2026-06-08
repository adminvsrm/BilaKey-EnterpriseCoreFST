# Dictionary Unification Audit — BilaKey v1.2.4

## Nguyên tắc kiểm toán

BilaKey không xem mọi macro là CVNSS4.0 chính thức. Luồng VI strict chỉ nhận những cặp `raw -> Unicode` có thể suy ra từ quy tắc CVNSS4.0 hoặc khớp với official converter.

## Thứ tự nguồn dữ liệu

1. `EVKMACRO_CANONICAL`
2. `CVNSS_PRIMARY`
3. `CVNSS_FREQ`
4. `CVNSS_ARRAY`
5. `CVSS_PRIMARY`
6. `CVSS_ARRAY`
7. `ROWS_CVNSS`

## Chính sách evkmacro

evk macro được chia thành 2 nhóm:

- **Canonical**: khớp quy tắc CVNSS4.0 → được nạp vào strict dictionary.
- **Compatibility alias**: không khớp quy tắc CVNSS4.0 → lưu riêng trong `evkmacro_compat_aliases.tsv`, tắt mặc định.

Ví dụ:

```text
chaol -> chào   = canonical
chuw  -> chữ    = canonical
wias  -> nghĩa  = canonical
4a    -> cha    = macro alias, không phải canonical CVNSS4.0
```

## Ví dụ chính tắc quan trọng

```text
đước -> dusx
được -> dush
chào -> chaol
chữ  -> chuw
nghĩa -> wias
```

Do đó các chuỗi kiểu `duocx`, `duocj` không được hard-code là strict CVNSS4.0 trong bản v1.2.4.

## Lý do thay đổi

Nếu strict dictionary chấp nhận cả alias không chính tắc, người dùng sẽ thấy một chữ có nhiều kiểu gõ không kiểm soát được, làm hỏng trục thiết kế:

```text
CVNSS4.0 Rule Spec là gốc
Dictionary là dữ liệu chung
Golden Tests là trọng tài
```

## File kiểm chứng

- `app/src/main/assets/cvnss4_unified_manifest.json`
- `app/src/main/assets/cvnss_rule_manifest.json`
- `app/src/main/assets/cvnss4_unified_conflicts.json`
- `app/src/main/assets/evkmacro_compat_aliases.tsv`
