# Changelog v1.3.1

## [1.3.1] - 2026-06-08

### Fixed
- `cvnss_rule_manifest.json` checksum for `evkmacro_official.txt` was stale; updated to match actual file SHA-256
- `CandidateRanker` did not prioritize FST_STRICT source; added +120 weight bonus so FST results rank above DICTIONARY (+100) per CVNSS4.0 conversion priority chain

### Improved
- `BilaKeyCanvasRenderer`: Reuse single `Paint.FontMetrics` field instead of allocating per key per frame
- `BilaKeyTouchProcessor`: Reuse single `RectF tempRect` field instead of allocating per touch event
- `EnglishNameGuard`: Pre-compile vowel detection regex Pattern (was using `String.matches()` which recompiles every call)

### Changed
- `MainActivity`: Added IME enable/select buttons with user-facing Vietnamese instructions; updated version display to 1.3.1
- Version bumped: versionCode 131, versionName "1.3.1-enterprise-fst"
- `cvnss_rule_manifest.json` version field updated to "1.3.1-enterprise-stabilization"

### Security
- No new permissions added
- No INTERNET permission present
- No raw input logging in release builds
- Protected field detection unchanged and working

### Not Changed (Core IME Invariants Preserved)
- BilaKeyImeService lifecycle-only contract
- BilaKeyComposer raw-buffer-only contract
- BilaKeyCommitController as sole commit authority
- BilaKeyBackspaceController 2-step restore with ledger
- LastCommitLedger invalidation on cursor/selection/paste/field changes
- CvnssStrictPipeline guard chain (Protected → EnglishName → Validator → Allow)
- FST Runtime standalone from InputConnection
- CVNSS4.0 Rule Table with official canonical mappings (dusx→đước, dush→được, chaol→chào, chuw→chữ, wias→nghĩa)
