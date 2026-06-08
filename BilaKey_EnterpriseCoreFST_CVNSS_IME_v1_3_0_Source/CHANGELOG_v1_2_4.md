# BilaKey v1.2.4 — Dictionary Consistency Patch

## Mục tiêu

Chuẩn hóa lại toàn bộ từ điển BilaKey để nhất quán với **CVNSS4.0 Rule Spec**. Từ điển runtime không còn được phép chứa các override trái luật trong VI strict mode.

## Thay đổi chính

1. Thêm bộ từ điển hợp nhất:
   - `cvnss4_unified_primary.tsv`
   - `cvnss4_unified_candidates.tsv`
   - `cvnss4_unified_primary.json`
   - `cvnss4_unified_candidates.json`
   - `cvnss4_unified_conflicts.json`
   - `evkmacro_compat_aliases.tsv`
   - `cvnss4_unified_manifest.json`

2. Hợp nhất dữ liệu từ:
   - CVNSS/CVSS rows
   - primary dictionary
   - array dictionary
   - frequency dictionary
   - evkmacro
   - official `cvnss4_0_converter.pro.v4_1`

3. Chính sách mới:
   - CVNSS4.0 Rule Spec là nguồn gốc.
   - evkmacro chỉ được nạp vào strict dictionary khi khớp quy tắc CVNSS4.0.
   - macro alias không chính tắc được đưa vào `evkmacro_compat_aliases.tsv` và tắt mặc định.

4. Sửa các override thử nghiệm cũ:
   - `đước` chính tắc là `dusx`.
   - `được` chính tắc là `dush`.
   - Không còn hard-code `duocx -> đước`, `duocj -> được` trong strict VI mode.

5. Android runtime:
   - `StaticDictionary` nạp `cvnss4_unified_primary.tsv`.
   - Candidate strip dùng `cvnss4_unified_candidates.tsv`.
   - `CvnssRuleTable` không còn override legacy trái luật.

## Số liệu hợp nhất

- Unique raw keys: 89,650
- Candidate rows: 90,789
- Conflict keys: 1,130
- Compatibility aliases: 14,088
- evkmacro source pairs: 31,715

## Ghi công

Dựa theo quy tắc CVNSS4.0 của hai tác giả Kiều Trường Lâm và Trần Tư Bình theo số 1850/2020/QTG từ Cục Bản quyền tác giả.
