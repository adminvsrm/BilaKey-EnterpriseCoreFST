# Privacy Architecture

## Design Principle

BilaKey is designed with privacy as a structural property, not an afterthought. Privacy is enforced at the architecture level — it cannot be bypassed without modifying core source code.

## Privacy Layers

### Layer 1: No Network Permission

The AndroidManifest does not declare `android.permission.INTERNET`. This is enforced by:
- `tools/check_privacy_gate.py` — CI gate that fails if INTERNET permission is found
- Code review policy in CONTRIBUTING.md

### Layer 2: Protected Field Detection

`BilaKeyStateMachine.onStartInput()` classifies every input field:

```java
sensitiveField = PASSWORD | VISIBLE_PASSWORD | WEB_PASSWORD | NUMBER_PASSWORD
rawAsciiField = sensitiveField | EMAIL | URI | NUMBER | PHONE | DATETIME
```

In protected fields:
- Input mode forced to EN (raw ASCII)
- No CVNSS conversion
- No suggestion generation
- No ledger recording
- No user dictionary learning

### Layer 3: Logging Guard

`Logger.java` implements a privacy-safe logging wrapper:

```java
private static String ReleaseLog(String s) {
    if (BuildConfig.BILAKEY_LOG_RAW_INPUT) return s;
    return s.replaceAll("raw=[^ ]+", "raw=<redacted>");
}
```

- `BILAKEY_LOG_RAW_INPUT` is `false` in release builds
- Debug builds may log raw input for development only
- CI gate verifies this flag is not referenced outside Logger

### Layer 4: Telemetry Scope

`Telemetry.java` measures only:
- Touch-to-pressed latency (milliseconds)
- No text content
- No keystroke sequences
- No user identifiers

### Layer 5: User Dictionary Policy

`UserDictionary.java`:
- Learning is disabled by default
- When enabled, only stores (raw_cvnss, chosen_unicode, frequency)
- Never stores in protected fields
- Never stores sentence context
- All data is local-only
- User can clear all learned data from Settings

### Layer 6: Build Configuration

```groovy
release {
    buildConfigField 'boolean', 'BILAKEY_LOG_RAW_INPUT', 'false'
}
```

## Data Flow Audit

| Data | Stored? | Where? | Encrypted? | Uploaded? |
|------|---------|--------|-----------|-----------|
| Typed text | No | — | — | No |
| Raw CVNSS tokens | No (transient only) | RAM | — | No |
| Committed Unicode | No | — | — | No |
| User preferences | Yes | SharedPreferences | Device encryption | No |
| Theme choice | Yes | SharedPreferences | Device encryption | No |
| Learned words | Optional | Local SQLite | Roadmap: Keystore | No |
| Crash logs | No (no crash SDK) | — | — | No |
| Analytics | No (no SDK) | — | — | No |

## Verification

Run privacy gate:
```bash
python3 tools/check_privacy_gate.py
```

Manual verification:
```bash
grep -R "android.permission.INTERNET" AndroidManifest.xml
grep -R "BILAKEY_LOG_RAW_INPUT" app/src/main/java/  # Should only appear in Logger.java
```
