# Security Policy

## Reporting a Vulnerability

If you discover a security vulnerability in BilaKey, please report it responsibly:

1. **Do not** open a public GitHub issue for security vulnerabilities
2. Email the maintainers directly (see repository contact information)
3. Include a description of the vulnerability, steps to reproduce, and potential impact
4. Allow reasonable time for a fix before public disclosure

## Security Model

BilaKey is designed with security as a core principle:

### What BilaKey Does NOT Do

- Does not request INTERNET permission
- Does not send typed content to any server
- Does not include analytics or telemetry SDKs
- Does not store raw keystroke logs
- Does not access contacts, location, or other sensitive permissions
- Does not include third-party advertising SDKs
- Does not upload user dictionary content

### Protected Field Behavior

In password, email, URL, OTP, and numeric fields:

- No CVNSS conversion is applied
- No suggestions are shown
- No input history is stored
- No learning occurs
- Raw ASCII characters are committed directly

### Local Data

- User preferences are stored in local SharedPreferences
- Optional local learning uses device-local storage only
- All local data can be cleared from Settings
- No data is exported without explicit user action

### Build Security

- Release builds have `BILAKEY_LOG_RAW_INPUT` set to `false`
- ProGuard/R8 minification is enabled for release builds
- No hardcoded API keys, tokens, or secrets in source

## Supported Versions

| Version | Supported |
|---------|-----------|
| 1.4.x   | Yes       |
| 1.3.x   | Yes       |
| < 1.3   | No        |
