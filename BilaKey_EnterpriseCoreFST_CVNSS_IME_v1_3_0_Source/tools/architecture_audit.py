#!/usr/bin/env python3
from pathlib import Path
import json, re
root = Path(__file__).resolve().parents[1]
files=[p for p in root.rglob('*') if p.is_file() and '.gradle/' not in str(p)]
summary={}
for p in files:
    ext=p.suffix or '<none>'
    summary[ext]=summary.get(ext,0)+1
java=list((root/'app/src/main/java').rglob('*.java'))
classes=[]; packages={}
for p in java:
    s=p.read_text(encoding='utf-8', errors='ignore')
    m=re.search(r'^package\s+([\w.]+);', s, re.M)
    pkg=m.group(1) if m else '<default>'
    packages.setdefault(pkg, {'files':0,'classes':0})['files']+=1
    for cm in re.finditer(r'\b(public\s+)?(final\s+)?(class|interface|enum)\s+(\w+)', s):
        classes.append({'class':cm.group(4),'kind':cm.group(3),'package':pkg,'file':str(p.relative_to(root))})
        packages[pkg]['classes']+=1
ic_usage=[]
for p in java:
    s=p.read_text(encoding='utf-8', errors='ignore')
    if any(x in s for x in ['commitText','setComposingText','deleteSurroundingText','finishComposingText']):
        ic_usage.append(str(p.relative_to(root)))
report={
 'summary': {'totalFiles':len(files),'javaFiles':len(java),'classes':len(classes),'packages':len(packages),'filesByExtension':summary},
 'packages':packages,
 'classes':classes,
 'inputConnectionUsages':ic_usage,
 'assets':[str(p.relative_to(root)) for p in (root/'app/src/main/assets').rglob('*') if p.is_file()] if (root/'app/src/main/assets').exists() else []
}
out=root/'architecture_report.json'
out.write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps(report['summary'],ensure_ascii=False,indent=2))
print('architecture_report.json written')
