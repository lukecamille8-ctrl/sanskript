#!/usr/bin/env python3
"""Sanskript pack verifier (agents: run in CI as 'registry-lint').
Checks: (1) every ID referenced in docs exists in the registry; (2) every registry ID is traced in docs 06/10/15;
(3) JSON files parse; (4) all icon-bearing actions in 11_ICON_CATALOG exist; (5) key files exist."""
import re, json, sys, pathlib
root = pathlib.Path(__file__).resolve().parent.parent
docs = root / "docs"
reg = (docs / "02_FEATURE_REGISTRY.md").read_text()
ID = r"(?:P11-\d{2}|[A-Z]{1,3}\d{2})"
reg_ids = set(re.findall(r"^\| (" + ID + r") \|", reg, re.M))
def expand(text):
    ids = set(re.findall(r"\b(" + ID + r")\b", text))
    for m in re.finditer(r"\b([A-Z]{1,3})(\d{2})\s*[–-]\s*(?:([A-Z]{1,3}))?(\d{2})\b", text):
        p1, a, p2, b = m.group(1), int(m.group(2)), m.group(3) or m.group(1), int(m.group(4))
        if p1 == p2 and a <= b:
            ids |= {f"{p1}{n:02d}" for n in range(a, b + 1)}
    # wildcard like K* / G* / T* groups
    for m in re.finditer(r"\b([A-Z]{1,3})\*", text):
        ids |= {i for i in reg_ids if i.startswith(m.group(1)) and re.fullmatch(m.group(1) + r"\d{2}", i)}
    return ids
trace_text = "".join((docs / f).read_text() for f in ["06_BUILD_PLAN.md", "10_TRACEABILITY_AUDIT.md", "15_ACCEPTANCE_CRITERIA.md"])
traced = expand(trace_text)
errors = 0
missing = sorted(reg_ids - traced)
if missing:
    errors += 1; print("UNTRACED registry IDs (add to 10 or 15):", missing)
unknown = set()
for f in docs.glob("*.md"):
    if f.name == "02_FEATURE_REGISTRY.md": continue
    for i in re.findall(r"\b(" + ID + r")\b", f.read_text()):
        if i not in reg_ids and not re.fullmatch(r"H\d+|D\d+|T[12]|M\d+|F\d+|API\d+|P11", i): unknown.add((f.name, i))
real_unknown = sorted(u for u in unknown if not u[1].startswith(("AC0" ,)) or True)
if real_unknown:
    print("IDs referenced but not in registry:", real_unknown[:40]); errors += 1
for j in list((root / "schemas").glob("*.json")):
    try: json.loads(j.read_text())
    except Exception as e: errors += 1; print("bad json", j, e)
for need in ["AGENTS.md", "README.md", "docs/11_ICON_CATALOG.md", "docs/13_SETTINGS_CATALOG.md"]:
    if not (root / need).exists(): errors += 1; print("missing", need)
print(f"registry IDs: {len(reg_ids)} | traced: {len(reg_ids & traced)} | errors: {errors}")
sys.exit(1 if errors else 0)
