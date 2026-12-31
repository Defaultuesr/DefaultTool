#!/usr/bin/env python3
"""从 Android / iOS 源码中提取全部多语言 key（Loc.t / Loc.f / L.t / L.f 的首参）。"""
import json
import pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
PATTERN = r'(?:Loc|L)\.(?:t|f)\("((?:[^"\\]|\\.)*)"'

import re

keys = set()
per_platform = {"android": set(), "ios": set()}

for p in sorted((ROOT / "app/src/main/java").rglob("*.kt")):
    for m in re.finditer(PATTERN, p.read_text(encoding="utf-8")):
        raw = m.group(1)
        # 源码中的转义序列还原为运行期字符串，但保留 \n 为字面 "\n" 两字符以便写入 TSV
        val = raw.replace('\\"', '"').replace("\\\\", "\\").replace("\\n", "\n")
        per_platform["android"].add(val)
for p in sorted((ROOT / "ios").rglob("*.swift")):
    if p.name == "Loc.swift":
        continue
    for m in re.finditer(PATTERN, p.read_text(encoding="utf-8")):
        raw = m.group(1)
        val = raw.replace('\\"', '"').replace("\\\\", "\\").replace("\\n", "\n")
        per_platform["ios"].add(val)

keys = per_platform["android"] | per_platform["ios"]
# TSV 不支持真实换行：统一用 \n 字面表示
encoded = sorted(k.replace("\n", "\\n") for k in keys)
(ROOT / "tools/keys.txt").write_text("\n".join(encoded), encoding="utf-8")
print("android:", len(per_platform["android"]), "ios:", len(per_platform["ios"]), "union:", len(encoded))
print("with %:", sum(1 for k in encoded if "%" in k))
print("with \\n:", sum(1 for k in encoded if "\\n" in k))
(ROOT / "tools/keys_by_platform.json").write_text(
    json.dumps({k: sorted(v) for k, v in per_platform.items()}, ensure_ascii=False, indent=1), encoding="utf-8"
)
