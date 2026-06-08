# Changelog v1.2.3 Google-Grade CoreSpec

- Khóa CVNSS4.0 Rule Spec làm nguồn luật gốc.
- Bổ sung `cvnss4_0_converter.pro.v4_1.official.js`, `evkmacro_official.txt`, `cvnss4_official_pairs.tsv`.
- Official pairs từ evkmacro được ưu tiên override dictionary runtime.
- Thêm `RuleSpecVersion`, `CvnssStrictPipeline` để mọi token qua protected/name/validator guard trước khi convert.
- Thêm `cvnss_rule_manifest.json` có SHA-256, attribution, rule IDs và release gates.
- Thêm Golden Tests chung cho JS/Android/Web/Desktop sau này.
- Thêm CoreSpec docs: R01-R20, commit transaction, backspace ledger, platform adapter contract.
