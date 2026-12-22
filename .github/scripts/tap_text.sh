#!/usr/bin/env bash
# CI helper: tap the first on-screen node whose text (or content-desc) matches, using uiautomator.
# Usage: bash .github/scripts/tap_text.sh "طلب انضمام"
set -euo pipefail
TEXT="${1:?text to tap}"
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
python3 - "$TEXT" <<'PY'
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

want = sys.argv[1]
tree = ET.parse('/tmp/ui.xml')
found = None
for node in tree.iter('node'):
    text = (node.get('text') or '').strip()
    desc = (node.get('content-desc') or '').strip()
    if text == want or desc == want:
        found = node
        break
if found is None:
    print('NOT FOUND:', want)
    for node in tree.iter('node'):
        t = (node.get('text') or '').strip()
        if t:
            print('  visible text:', t[:60])
    sys.exit(0)
m = re.match(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', found.get('bounds', ''))
if not m:
    print('NO BOUNDS for', want)
    sys.exit(0)
x1, y1, x2, y2 = map(int, m.groups())
x, y = (x1 + x2) // 2, (y1 + y2) // 2
subprocess.run(['adb', 'shell', 'input', 'tap', str(x), str(y)], check=False)
print('TAPPED', want, x, y)
PY
