# Changelog v1.2.3 Google-Grade CoreSpec

- Added Tri-Stream architecture: VI / EN / TE.
- Added `bilakey_cvnss_rule_core.js` implementing R01-R20 Pipeline-Filter-Action typing law.
- Added Java mirrors: `CoreRuleIds`, `ConversionTrace`, `TelexVniCompatEngine`.
- Hardened touch processing for high refresh rate screens and Samsung gesture navigation.
- Updated icon vector to professional red (`#B00020`).
- Updated build gate to validate JS rule core, tri-stream enum and red icon.
- Preserved CVNSS raw composing policy: raw in editor, Unicode in suggestions, boundary commits only.

Note: TE is intentionally isolated and conservative in v1.2.3. It does not auto-convert by default.
