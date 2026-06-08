# BilaKey v1.1.9

- Repackage về `com.bilakey`.
- Tái cấu trúc theo IME / keyboard / engine / suggest / settings / theme / util.
- Sửa lỗi early conversion của v1.1.8: không còn hiện `đu/đũ` khi đang gõ token dài như `duocx`.
- Raw CVNSS là composing text; Unicode nằm ở suggestion strip.
- Backspace sau Space mở lại toàn bộ raw CVNSS để sửa.
- Backspace long-press có haptic và repeat nhanh.
- Touch processor chống bấm nhầm, bấm nhanh, multi-touch noise.
- Layout adaptive cho Samsung: side padding, bottom inset, key gap an toàn.
- Ghi công CVNSS4.0 trong README/About/strings.
