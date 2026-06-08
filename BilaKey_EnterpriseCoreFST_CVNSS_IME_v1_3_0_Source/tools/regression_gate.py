#!/usr/bin/env python3
from pathlib import Path
import sys, re, subprocess
root=Path(__file__).resolve().parents[1]
# Critical source presence
critical=[
'app/src/main/AndroidManifest.xml','app/src/main/res/xml/method.xml','app/src/main/java/com/bilakey/ime/BilaKeyImeService.java','app/src/main/java/com/bilakey/ime/BilaKeyCommitController.java','app/src/main/java/com/bilakey/ime/BilaKeyBackspaceController.java','app/src/main/java/com/bilakey/ime/LastCommitLedger.java','app/src/main/java/com/bilakey/engine/fst/CvnssFstRuntime.java']
missing=[p for p in critical if not (root/p).exists()]
if missing: raise SystemExit('Missing critical files: '+', '.join(missing))
manifest=(root/'app/src/main/AndroidManifest.xml').read_text(encoding='utf-8')
if 'android.permission.BIND_INPUT_METHOD' not in manifest or 'android.view.InputMethod' not in manifest: raise SystemExit('IME registration broken')
commit=(root/'app/src/main/java/com/bilakey/ime/BilaKeyCommitController.java').read_text(encoding='utf-8')
for needle in ['commitCurrentToken(" ", true)','tryReopenLastToken','handleBackspaceOnce(boolean allowReopenRaw)','UnicodeUtils.nfc']:
    if needle not in commit: raise SystemExit('Missing regression guard in CommitController: '+needle)
ledger=(root/'app/src/main/java/com/bilakey/ime/LastCommitLedger.java').read_text(encoding='utf-8')
for needle in ['unicodeUtf16Length','delimiterUtf16Length','UnicodeUtils.nfc']:
    if needle not in ledger: raise SystemExit('Ledger unsafe: '+needle)
for p in (root/'app/src/main/java').rglob('*.java'):
    s=p.read_text(encoding='utf-8')
    if "c == '''" in s: raise SystemExit('Empty character literal risk in '+str(p))
    if re.search(r'"\n\s*"',s) or re.search(r"'\n\s*'",s): raise SystemExit('Suspicious newline literal in '+str(p))
print('BilaKey regression_gate PASS')
