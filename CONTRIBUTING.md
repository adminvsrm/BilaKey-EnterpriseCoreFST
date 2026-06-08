# Contributing to BilaKey

Thank you for your interest in contributing to BilaKey! This document provides guidelines for contributing to the project.

## How to Contribute

### Reporting Bugs

- Use GitHub Issues to report bugs
- Include device model, Android version, and steps to reproduce
- Include screenshots or screen recordings if relevant
- Do not include sensitive personal information in bug reports

### Suggesting Features

- Open a GitHub Issue with the "feature request" label
- Describe the use case, not just the solution
- Consider how the feature interacts with CVNSS4.0 core rules

### Submitting Code

1. Fork the repository
2. Create a feature branch from `main`: `git checkout -b feature/your-feature`
3. Make your changes
4. Run all gate tests: `python3 tools/build_gate.py` and other gate scripts
5. Build the project: `./gradlew clean assembleDebug`
6. Commit with clear messages
7. Push to your fork and open a Pull Request

### Code Style

- Java source follows standard Android conventions
- 4-space indentation
- No wildcard imports
- Classes are `final` unless designed for extension
- Public API methods have Javadoc

### Architecture Rules

Before contributing code, understand these non-negotiable rules:

1. **Raw composing only** — Never commit Unicode while user is still composing
2. **Single commit pipeline** — Only `CommitController` and `SafeCommitLayer` may call `commitText()`
3. **Protected fields** — Never convert, learn, or log in password/email/URL/OTP fields
4. **Privacy first** — No INTERNET permission, no cloud sync, no raw input logging
5. **CVNSS4.0 correctness** — Do not modify core conversion rules without explicit justification

### Pull Request Requirements

- [ ] All Python gate scripts pass
- [ ] `./gradlew test` passes
- [ ] `./gradlew assembleDebug` builds successfully
- [ ] No new permissions added without justification
- [ ] No raw input logging in release builds
- [ ] Changes do not break existing golden test vectors
- [ ] PR description explains what and why

## Development Setup

Requirements:
- JDK 17
- Android SDK 35
- Gradle wrapper (included in repository)
- Python 3 for gate scripts

```bash
git clone https://github.com/adminvsrm/BilaKey-EnterpriseCoreFST.git
cd BilaKey-EnterpriseCoreFST/BilaKey_EnterpriseCoreFST_CVNSS_IME_v1_3_0_Source
./gradlew clean assembleDebug
```

## Code of Conduct

This project follows the [Code of Conduct](CODE_OF_CONDUCT.md). By participating, you agree to uphold this code.

## License

By contributing, you agree that your contributions will be licensed under the Apache License 2.0.
