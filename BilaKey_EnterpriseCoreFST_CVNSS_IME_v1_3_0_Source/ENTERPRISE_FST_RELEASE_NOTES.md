# Release Notes — BilaKey v1.3.0 Enterprise Core FST

Package name: `com.bilakey`  
IME service: `com.bilakey/.ime.BilaKeyImeService`  
Primary purpose: Android IME for CVNSS4.0 → Vietnamese Unicode.

## What to test first

1. IME appears after install.
2. `chaol Space → chào `.
3. `chuw Space wias Space → chữ nghĩa `.
4. `jogb Space Backspace Backspace → jogb` if dictionary supports `jogb`.
5. Long-press Backspace deletes normally and does not reopen raw.
6. Email/URL/password fields do not convert and do not show suggestions.
7. Samsung gesture navigation: bottom row not clipped.

## Important

This source package includes an FST/trie runtime implementation as a buildable architecture foundation. A future version can replace it with a minimized binary FST for lower memory use.
