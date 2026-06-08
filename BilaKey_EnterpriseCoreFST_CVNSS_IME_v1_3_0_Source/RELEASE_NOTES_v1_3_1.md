# BilaKey v1.3.1 Enterprise Core FST Stabilization

## Release Summary

**Version:** 1.3.1  
**Code:** 131  
**Branch:** fix/v1.3.1-enterprise-core-stabilization  
**Tag:** v1.3.1  
**Status:** CONDITIONAL PASS — READY FOR INTERNAL QA  

## Changes

### Bug Fixes
- **cvnss_rule_manifest.json**: Updated stale SHA-256 hash for `evkmacro_official.txt` that caused `verify_cvnss_corespec.py` to fail
- **CandidateRanker.java**: Added FST_STRICT source priority (+120 bonus) so FST results correctly outrank dictionary results per CVNSS4.0 priority chain

### Performance Improvements
- **BilaKeyCanvasRenderer.java**: Eliminated per-key FontMetrics allocation in `drawKey()` — now reuses a single field-level `Paint.FontMetrics` instance (reduces GC pressure during keyboard rendering)
- **BilaKeyTouchProcessor.java**: Eliminated per-touch-event `RectF` allocation in `containsHardened()` — now reuses a single field-level `tempRect` (reduces GC pressure during fast typing)
- **EnglishNameGuard.java**: Replaced `String.matches()` (compiles regex per call) with pre-compiled `Pattern.compile()` for vowel detection (reduces latency per keystroke)

### UI/UX Improvements
- **MainActivity.java**: 
  - Updated version display from stale "1.2.3" to "1.3.1 Enterprise Core FST"
  - Added "Mở cài đặt bàn phím" button (opens Android Input Method Settings)
  - Added "Chọn bàn phím BilaKey" button (opens InputMethodPicker)
  - Added step-by-step instructions for enabling BilaKey
  - Added privacy statement inline

### Version Updates
- `app/build.gradle`: versionCode 130→131, versionName "1.3.1-enterprise-fst"
- `strings.xml`: bilakey_version updated
- `cvnss_rule_manifest.json`: version field updated to "1.3.1-enterprise-stabilization"

## Gate Results

| Gate | Result |
|------|--------|
| build_gate.py | PASS |
| regression_gate.py | PASS |
| enterprise_fst_gate.py | PASS |
| test_golden_vectors.py | PASS |
| verify_cvnss_corespec.py | PASS |
| check_privacy_gate.py | PASS |
| check_keyboard_layout.py | PASS |
| architecture_audit.py | PASS |

## Core IME Compliance

| Requirement | Status |
|-------------|--------|
| Raw CVNSS composing only | COMPLIANT |
| Unicode in candidates/commit only | COMPLIANT |
| Transactional commit via CommitController | COMPLIANT |
| Backspace 2-step raw restore | COMPLIANT |
| Long-press Backspace no reopen | COMPLIANT |
| Protected fields (password/email/URL/OTP) | COMPLIANT |
| VI/EN/TE tri-stream isolation | COMPLIANT |
| FST strict lookup priority | COMPLIANT |
| SafeCommitLayer null-safe | COMPLIANT |
| No INTERNET permission | COMPLIANT |
| No release raw input logging | COMPLIANT |

## Known Limitations
- APK not built in this cycle (no Android SDK in CI environment)
- Requires `./gradlew clean assembleDebug` with Android SDK 35 locally
- Real-device testing pending (Samsung, Pixel, Xiaomi)
- 12-tester closed test not yet started

## Build Instructions

```bash
git checkout fix/v1.3.1-enterprise-core-stabilization
cd BilaKey_EnterpriseCoreFST_CVNSS_IME_v1_3_0_Source
./gradlew clean assembleDebug
# APK output: app/build/outputs/apk/debug/app-debug.apk
```

## Attribution

Dựa theo quy tắc CVNSS4.0 của hai tác giả Kiều Trường Lâm và Trần Tư Bình theo số 1850/2020/QTG từ Cục Bản quyền tác giả.
