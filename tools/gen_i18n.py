#!/usr/bin/env python3
"""由 i18n/translations.tsv 生成 Android 与 iOS 的多语言 JSON 资源。

TSV 格式（制表符分隔，首行表头）:
    key<TAB>en<TAB>ja<TAB>ko

繁體中文由 OpenCC(s2twp) 从 key 自动转换生成，保证 100% 覆盖。
"""
import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
TSV = ROOT / "i18n/translations.tsv"
OUT_DIRS = [
    ROOT / "app/src/main/assets/i18n",
    ROOT / "ios/DefaultTool/i18n",
]
LANGS = ["en", "ja", "ko"]


def load_tsv():
    tables = {lang: {} for lang in LANGS}
    if not TSV.exists():
        return tables
    for lineno, line in enumerate(TSV.read_text(encoding="utf-8").splitlines(), 1):
        if not line.strip() or line.startswith("#"):
            continue
        parts = line.split("\t")
        if parts[0] == "key":
            continue
        if len(parts) < 4:
            print(f"[warn] line {lineno} has {len(parts)} columns: {parts[0][:30]}")
            continue
        key = parts[0]
        for idx, lang in enumerate(LANGS, start=1):
            value = parts[idx].strip()
            if value:
                tables[lang][key] = value
    return tables


def main():
    tables = load_tsv()
    # 繁體中文：全部 key 自动转换
    import opencc
    cc = opencc.OpenCC("s2twp")
    keys_file = ROOT / "tools/keys.txt"
    all_keys = set()
    if keys_file.exists():
        all_keys |= {k for k in keys_file.read_text(encoding="utf-8").splitlines() if k}
    for tbl in tables.values():
        all_keys |= set(tbl)
    tables["zh-Hant"] = {k: cc.convert(k) for k in all_keys}

    for lang in ["en", "zh-Hant", "ja", "ko"]:
        payload = {k: cc.convert(v) if False else v for k, v in tables[lang].items()}
        text = json.dumps(payload, ensure_ascii=False, indent=0, sort_keys=True)
        for d in OUT_DIRS:
            d.mkdir(parents=True, exist_ok=True)
            (d / f"{lang}.json").write_text(text, encoding="utf-8")
        print(f"{lang}: {len(payload)} entries")

    missing = sorted(k for k in all_keys if k not in tables["en"])
    if missing:
        print(f"\nmissing en translations: {len(missing)}")
        for k in missing[:40]:
            print("  -", k)
    else:
        print("all keys covered")


if __name__ == "__main__":
    main()
