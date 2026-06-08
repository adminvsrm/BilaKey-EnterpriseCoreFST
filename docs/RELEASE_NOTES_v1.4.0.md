# BilaKey v1.4.0 Open Core — Release Notes

## Status

**CONDITIONAL PASS — READY FOR INTERNAL QA**

APK build requires Android SDK (not available in CI sandbox). Source code passes all gate scripts.

## Highlights

- Complete open-source professionalization
- Bilingual README (English + Vietnamese)
- Full architecture documentation (10-layer model)
- IME transaction model documented with data flow examples
- CVNSS4.0 rules R01–R20 documented
- Privacy architecture documented
- CI workflow for GitHub Actions
- Intelligence layer foundation (AutocorrectPolicy, BigramModel interfaces)
- Keyboard UX scaffolding (PopupKeyPreview, LongPressPanel, SymbolsLayout)
- Performance documentation and optimization targets
- QA test plan with 35 test cases
- Strategic roadmap through v2.0.0

## Source Changes

### Version Update
- `app/build.gradle`: versionCode 140, versionName "1.4.0-open-core"
- `strings.xml`: version display updated
- `cvnss_rule_manifest.json`: version field updated

### New Intelligence Layer
- `AutocorrectPolicy.java`: Threshold-based autocorrect decision engine
- `BigramModel.java`: Language model interface with sample implementation
- `FuzzyCorrectionEngine.java`: Single-edit-distance fuzzy correction scaffold
- `NextWordPredictor.java`: Next-word prediction interface

### New Keyboard UX
- `PopupKeyPreview.java`: Key preview overlay scaffold
- `LongPressPanel.java`: Vietnamese diacritical character panel scaffold
- `SymbolKeyboardLayout.java`: Two-page symbols panel scaffold

### Open Source Files
- `LICENSE` (Apache 2.0)
- `NOTICE` (CVNSS4.0 attribution)
- `CONTRIBUTING.md`
- `CODE_OF_CONDUCT.md`
- `SECURITY.md`
- `PRIVACY.md`
- `README.md` (English)
- `README.vi.md` (Vietnamese)

### Documentation
- `docs/ARCHITECTURE.md`
- `docs/IME_TRANSACTION_MODEL.md`
- `docs/CVNSS4_RULES.md`
- `docs/PRIVACY_ARCHITECTURE.md`
- `docs/PERFORMANCE.md`
- `docs/QA_TEST_PLAN.md`
- `docs/ROADMAP.md`
- `docs/RELEASE_NOTES_v1.4.0.md`

### CI/CD
- `.github/workflows/android-ci.yml`

## Test Results

| Test | Result |
|------|--------|
| build_gate.py | PASS |
| regression_gate.py | PASS |
| enterprise_fst_gate.py | PASS |
| test_golden_vectors.py | PASS |
| verify_cvnss_corespec.py | PASS |
| check_privacy_gate.py | PASS |
| check_keyboard_layout.py | PASS |
| architecture_audit.py | PASS |
| ./gradlew test | Requires Android SDK |
| ./gradlew assembleDebug | Requires Android SDK |

## APK

- APK built: Not in this environment (requires Android SDK 35)
- Build command: `./gradlew clean assembleDebug`
- Expected output: `app/build/outputs/apk/debug/app-debug.apk`
- versionCode: 140
- versionName: 1.4.0-open-core

## Manual QA Still Required

- Samsung Galaxy (One UI, gesture navigation)
- Pixel / Android emulator
- Xiaomi / Redmi
- All P0 test cases T01–T12

## Known Limitations

- APK not built in this cycle (no Android SDK in sandbox)
- Intelligence layer is scaffolded with interfaces; full bigram model requires corpus training
- Popup key preview, long-press panel, symbols panel are scaffolded but not wired to UI
- Emoji panel is scaffolded but not wired to UI
- Fuzzy correction is interface-only
- User dictionary learning remains disabled by default
- No real-device testing performed

## Final Recommendation

**CONDITIONAL PASS — Ready for internal QA.**

Next steps:
1. Clone branch, build with Android SDK 35
2. Install on Samsung + Pixel
3. Run P0 test cases T01–T12
4. If pass → merge to main → tag v1.4.0-open-core
5. Begin 12-tester closed test
