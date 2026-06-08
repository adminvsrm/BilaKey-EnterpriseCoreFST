#!/usr/bin/env python3
from pathlib import Path
import sys, re
root = Path(__file__).resolve().parents[1]
required = [
    'app/src/main/java/com/bilakey/engine/fst/CvnssFstRuntime.java',
    'app/src/main/java/com/bilakey/runtime/EventBus.java',
    'app/src/main/java/com/bilakey/runtime/TransactionManager.java',
    'app/src/main/java/com/bilakey/linguistic/CvnssParser.java',
    'app/src/main/java/com/bilakey/decision/CandidateFusionEngine.java',
    'app/src/main/java/com/bilakey/output/SafeCommitLayer.java',
    'ARCHITECTURE_v1_3_0_ENTERPRISE_CORE_FST.md'
]
missing = [p for p in required if not (root/p).exists()]
if missing:
    print('Missing enterprise FST files:', missing)
    sys.exit(1)
text = (root/'app/src/main/java/com/bilakey/engine/CvnssTokenizer.java').read_text(encoding='utf-8')
if "EMPTY_CHAR_SENTINEL" in text or "BROKEN_STRING_SENTINEL" in text:
    print('Tokenizer still contains broken Java literal')
    sys.exit(1)
commit = (root/'app/src/main/java/com/bilakey/ime/BilaKeyCommitController.java').read_text(encoding='utf-8')
if 'setComposing(composer.raw())' not in commit or 'tryReopenLastToken' not in commit:
    print('Raw restore policy missing')
    sys.exit(1)
print('BilaKey v1.3.0 enterprise_fst_gate PASS')
