#!/usr/bin/env python3
"""把源码中的简体中文文案包裹为多语言查表调用。

用法:
    python3 tools/wrap_i18n.py          # 执行替换并输出报告
    python3 tools/wrap_i18n.py --dry    # 只统计不修改

规则:
    Kotlin: 纯文本中文字符串 -> Loc.t("...")；含 $ 插值的跳过（人工处理）
    Swift : 纯文本中文字符串 -> L.t("...")  ；含 \\( 插值的跳过（人工处理）
"""
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
CJK = re.compile(r'[\u4e00-\u9fff]')
DRY = "--dry" in sys.argv

SKIP_SWIFT_PREFIX = ("L.t(", "L.f(", "L.s(")
SKIP_KT_PREFIX = ("Loc.t(", "Loc.f(")


def scan(text, quote, escapes, interpolation, prefix_check, wrap_prefix, skip_multiline=False):
    """返回 (替换后的文本, 被包裹的 key 列表, 被跳过的插值 key 列表)"""
    out = []
    keys = []
    skipped = []
    i = 0
    n = len(text)
    while i < n:
        c = text[i]
        # 行注释
        if text.startswith("//", i):
            j = text.find("\n", i)
            j = n if j < 0 else j
            out.append(text[i:j])
            i = j
            continue
        # 块注释
        if text.startswith("/*", i):
            j = text.find("*/", i + 2)
            j = n if j < 0 else j + 2
            out.append(text[i:j])
            i = j
            continue
        # 多行字符串
        if text.startswith('"""', i):
            j = text.find('"""', i + 3)
            j = n if j < 0 else j + 3
            out.append(text[i:j])
            i = j
            continue
        if c == quote:
            # 找字符串结束
            j = i + 1
            while j < n:
                if text[j] == "\\":
                    j += 2
                    continue
                if text[j] == quote:
                    break
                if text[j] == "\n":
                    break
                j += 1
            if j >= n or text[j] != quote:
                out.append(c)
                i += 1
                continue
            raw = text[i:j + 1]
            inner = raw[1:-1]
            has_cjk = bool(CJK.search(inner))
            has_interp = (interpolation in inner) if interpolation else False
            before = text[max(0, i - 24):i]
            already = any(before.rstrip().endswith(p) for p in prefix_check)
            if has_cjk and not already:
                if has_interp:
                    skipped.append(inner)
                    out.append(raw)
                else:
                    keys.append(inner)
                    out.append(f'{wrap_prefix}({raw})')
            else:
                out.append(raw)
            i = j + 1
            continue
        out.append(c)
        i += 1
    return "".join(out), keys, skipped


def process_kotlin(path):
    text = path.read_text(encoding="utf-8")
    new, keys, skipped = scan(text, '"', True, "$", SKIP_KT_PREFIX, "Loc.t")
    if keys and not DRY:
        if "import com.defaultuesr.defaulttool.i18n.Loc" not in new:
            # 插到 package 行之后
            new = re.sub(r"(package\s+[\w.]+\s*\n)", r"\1\nimport com.defaultuesr.defaulttool.i18n.Loc\n", new, count=1)
        path.write_text(new, encoding="utf-8")
    return keys, skipped


def process_swift(path):
    text = path.read_text(encoding="utf-8")
    new, keys, skipped = scan(text, '"', True, "\\(", SKIP_SWIFT_PREFIX, "L.t")
    if keys and not DRY:
        path.write_text(new, encoding="utf-8")
    return keys, skipped


def main():
    report = {"android": {"keys": [], "interp": []}, "ios": {"keys": [], "interp": []}}
    for p in sorted((ROOT / "app/src/main/java").rglob("*.kt")):
        if "showcase" in p.parts:
            continue  # 组件展厅为开发演示内容，保留中文原文
        keys, skipped = process_kotlin(p)
        report["android"]["keys"] += keys
        report["android"]["interp"] += [{"file": p.name, "text": s} for s in skipped]
    for p in sorted((ROOT / "ios").rglob("*.swift")):
        keys, skipped = process_swift(p)
        report["ios"]["keys"] += keys
        report["ios"]["interp"] += [{"file": p.name, "text": s} for s in skipped]
    out = ROOT / "tools/i18n_report.json"
    out.write_text(json.dumps(report, ensure_ascii=False, indent=1), encoding="utf-8")
    print("android wrapped keys:", len(report["android"]["keys"]), "unique:", len(set(report["android"]["keys"])))
    print("android interp skipped:", len(report["android"]["interp"]))
    print("ios wrapped keys:", len(report["ios"]["keys"]), "unique:", len(set(report["ios"]["keys"])))
    print("ios interp skipped:", len(report["ios"]["interp"]))
    print("union unique:", len(set(report["android"]["keys"]) | set(report["ios"]["keys"])))


if __name__ == "__main__":
    main()
