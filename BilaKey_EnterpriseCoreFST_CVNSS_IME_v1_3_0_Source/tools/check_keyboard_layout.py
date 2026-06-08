#!/usr/bin/env python3
from pathlib import Path
root=Path(__file__).resolve().parents[1]
layout=(root/'app/src/main/java/com/bilakey/keyboard/BilaKeyLayoutEngine.java').read_text(encoding='utf-8')
touch=(root/'app/src/main/java/com/bilakey/keyboard/BilaKeyTouchProcessor.java').read_text(encoding='utf-8')
need=['measuredHeight','SPACE','BACKSPACE','SHIFT']
for n in need:
    if n not in layout: raise SystemExit('Layout check missing '+n)
for n in ['MIN_DUPLICATE_MS','MOVE_CANCEL_PX','HITBOX_SHRINK_PX','EDGE_GESTURE_GUARD_PX']:
    if n not in touch: raise SystemExit('Touch hardening missing '+n)
print('BilaKey keyboard_layout_gate PASS')
