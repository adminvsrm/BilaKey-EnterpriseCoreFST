#!/usr/bin/env python3
from pathlib import Path
import sys
root=Path(__file__).resolve().parents[1]
manifest=(root/'app/src/main/AndroidManifest.xml').read_text(encoding='utf-8')
if 'android.permission.INTERNET' in manifest:
    raise SystemExit('FAIL: INTERNET permission present; privacy audit required')
for p in (root/'app/src/main/java').rglob('*.java'):
    s=p.read_text(encoding='utf-8')
    if 'BILAKEY_LOG_RAW_INPUT' in s and 'Logger.java' not in str(p):
        raise SystemExit('FAIL: raw input logging flag referenced outside Logger: '+str(p))
print('BilaKey privacy_gate PASS')
