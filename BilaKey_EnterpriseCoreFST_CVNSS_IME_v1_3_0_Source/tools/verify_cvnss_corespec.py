#!/usr/bin/env python3
from pathlib import Path
import json, hashlib, sys
root = Path(__file__).resolve().parents[1]
assets = root/'app/src/main/assets'
manifest = json.loads((assets/'cvnss_rule_manifest.json').read_text(encoding='utf-8'))
for name, expected in manifest['hashes'].items():
    if name == 'TomGonCongThucCVNSS(8).doc':
        continue
    p = assets/name
    if not p.exists():
        raise SystemExit(f'Missing CoreSpec asset: {name}')
    actual = hashlib.sha256(p.read_bytes()).hexdigest()
    if actual != expected:
        raise SystemExit(f'Checksum mismatch for {name}: {actual} != {expected}')
required = [
    'bilakey-core-spec/RULES_R01_R20_LOCKED.md',
    'bilakey-core-spec/CVNSS4_OFFICIAL_CONVERSION_SPEC.md',
    'bilakey-core-spec/COMMIT_TRANSACTION_SPEC.md',
    'bilakey-core-spec/BACKSPACE_LEDGER_SPEC.md',
    'bilakey-core-spec/PLATFORM_ADAPTER_CONTRACT.md',
    'golden-tests/conversion_cases.json',
    'golden-tests/typing_flow_cases.json',
]
for rel in required:
    if not (root/rel).exists():
        raise SystemExit(f'Missing CoreSpec file: {rel}')
print('CVNSS CoreSpec manifest/checksum PASS')
