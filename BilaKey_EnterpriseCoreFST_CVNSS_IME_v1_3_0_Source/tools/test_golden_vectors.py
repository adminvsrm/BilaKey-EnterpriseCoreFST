#!/usr/bin/env python3
from pathlib import Path
import json, sys
root = Path(__file__).resolve().parents[1]
conv = json.loads((root/'golden-tests/conversion_cases.json').read_text(encoding='utf-8'))
required_ids = {'CVNSS_001','CVNSS_002','CVNSS_003','CVNSS_004','CVNSS_005','CVNSS_006','PROTECT_001','PROTECT_002','PROTECT_003'}
ids = {c['id'] for c in conv}
missing = required_ids - ids
if missing:
    raise SystemExit('Missing golden conversion cases: ' + ', '.join(sorted(missing)))
for c in conv:
    if c['mode'] == 'VI' and c.get('expected') == c.get('raw'):
        raise SystemExit('VI conversion expected must not equal raw for case ' + c['id'])
    if not c.get('rules'):
        raise SystemExit('Golden case lacks rule tags: ' + c['id'])
flow = json.loads((root/'golden-tests/typing_flow_cases.json').read_text(encoding='utf-8'))
for needed in ['dusx Space','dusx Space Backspace Backspace','chuw Space wias Space']:
    if not any(needed in c.get('sequence','') for c in flow):
        raise SystemExit('Missing typing flow: ' + needed)
print('Golden vectors structure PASS (official CVNSS4.0: đước=dusx, được=dush)')
