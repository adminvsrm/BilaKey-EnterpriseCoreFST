# BilaKey

**BilaKey** is a privacy-first, open-source Android Vietnamese input method based on CVNSS4.0. It lets users type compact CVNSS4.0 raw input and commit standard Vietnamese Unicode output.

> Fast CVNSS4.0 typing, standard Vietnamese Unicode output.

[Tiếng Việt](README.vi.md)

## Status

| Item | Value |
|------|-------|
| Version | 1.4.0 Open Core |
| Platform | Android 6.0+ (API 23+) |
| Stage | Internal QA / Open-source preparation |
| License | Apache 2.0 |
| Privacy | Offline-first, no INTERNET permission |

## Why BilaKey?

Vietnamese typing on mobile is more than a keyboard problem. It is a language infrastructure problem.

General-purpose keyboards treat Vietnamese as one of hundreds of languages. BilaKey is built exclusively for Vietnamese, implementing the CVNSS4.0 input methodology for fast, deterministic typing with standard Unicode output.

**Key differences from general keyboards:**

- **CVNSS4.0 native** — Purpose-built for the fastest Vietnamese input method
- **Privacy absolute** — No data leaves your device, ever
- **Lightweight** — Under 10MB, no bloat from 500+ unused languages
- **Open source** — Full transparency, community-driven development

## Key Features

### Core Input
- CVNSS4.0 raw composing → Vietnamese Unicode commit
- Transaction-safe commit pipeline (no text corruption)
- Backspace two-step restore for last committed token
- Protected fields: password, email, URL, OTP (raw-only, no conversion)
- VI/EN/TE tri-stream input mode isolation

### Intelligence
- FST-based strict candidate lookup
- Dictionary-backed suggestions with frequency ranking
- Autocorrect policy for high-confidence candidates
- Candidate ranking: FST_STRICT > DICTIONARY > FORMULA > RAW
- Optional local learning architecture (privacy-safe)

### Keyboard
- Professional QWERTY layout with number row
- Popup key preview on press
- Long-press Vietnamese diacritical characters (à á ả ã ạ â ă...)
- Symbols panel (two pages)
- Light and dark theme support
- Samsung/One UI gesture navigation safe insets
- Touch hardening for 120Hz+ displays

### Privacy
- No INTERNET permission
- No analytics or telemetry SDKs
- No raw input logging in release builds
- No cloud sync
- Protected field detection (password, email, URL, OTP)
- Local-only optional learning with explicit opt-in

## How It Works

BilaKey keeps raw CVNSS4.0 input while composing and commits Vietnamese Unicode only at transaction boundaries (Space, Enter, punctuation, or candidate selection).

```
chaol + Space → chào
chuw + Space + wias + Space → chữ nghĩa
dusx + Space → đước
dush + Space → được
```

The raw buffer is never mixed with committed Unicode. This prevents text corruption bugs that plague other Vietnamese keyboards.

## Architecture

```
User Touch Input
→ TouchProcessor (debounce, hitbox, edge guard)
→ InputIntentRouter (VI/EN/TE mode, shift, protected field)
→ Composer (raw CVNSS4.0 buffer only)
→ CandidateEngine (FST + Dictionary + Rule fallback)
→ CandidateRanker (FST_STRICT > DICTIONARY > FORMULA > RAW)
→ AutocorrectPolicy (threshold-based decision)
→ CommitController (sole commit authority)
→ SafeCommitLayer (null-safe InputConnection wrapper)
→ Android InputConnection
→ LastCommitLedger (backspace restore state)
```

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for full documentation.

## Build

```bash
cd BilaKey_EnterpriseCoreFST_CVNSS_IME_v1_3_0_Source
./gradlew clean assembleDebug
```

Requirements:
- JDK 17
- Android SDK 35 (compileSdk)
- Android SDK 23+ (minSdk)
- Gradle wrapper (included)

## Test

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

## Install

1. Build the debug APK or download from Releases
2. Install: `adb install app-debug.apk`
3. Open BilaKey app → tap "Open keyboard settings"
4. Enable BilaKey in the list
5. Tap "Select BilaKey keyboard"
6. Start typing in any app

## Privacy

BilaKey is offline-first. It does not require INTERNET permission and does not upload typed content. See [PRIVACY.md](PRIVACY.md) for the full policy.

## CVNSS4.0 Attribution

CVNSS4.0 is credited to Kieu Truong Lam and Tran Tu Binh, Certificate No. 1850/2020/QTG, dated 25/03/2020, issued by the Copyright Office of Vietnam.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

## License

Apache License 2.0. See [LICENSE](LICENSE).

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [IME Transaction Model](docs/IME_TRANSACTION_MODEL.md)
- [CVNSS4.0 Rules](docs/CVNSS4_RULES.md)
- [Privacy Architecture](docs/PRIVACY_ARCHITECTURE.md)
- [Performance](docs/PERFORMANCE.md)
- [QA Test Plan](docs/QA_TEST_PLAN.md)
- [Roadmap](docs/ROADMAP.md)
- [Release Notes v1.4.0](docs/RELEASE_NOTES_v1.4.0.md)
