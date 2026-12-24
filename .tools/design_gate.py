#!/usr/bin/env python3
"""设计统一门禁（design_gate，批 5 入仓，2026-12-25）。

目的：规范从文档变成代码约束。新增违规即 FAIL；存量违规进
基线 JSON（.tools/design_gate_baseline.json，逐规则+逐文件计数），
只减不增（沿用 .tools/settings_gate.py 模式：首冻 --accept-new，
其后 --update 只允许下调，新增文件/计数上调即 FAIL）。

判定域：shared/ui 生产源集（_source 口径，测试源集除外）。
app/ 页面层暂不在判定域（登记：后续扩容需整体重冻并记录前后数字）。

规则：
  R1 硬编码颜色：Color(0x...) 只允许在真源层（ui/theme、ui/md3、
     ui/md3host、ui/components）与登记例外文件出现。
  R2 硬编码圆角：RoundedCornerShape(<数字>.dp) 页面层禁止，
     走 Md3Theme 形状阶梯 / 组件 Defaults。
  R3 硬编码字号：fontSize = <数字>.sp 页面层禁止，
     走 Md3Theme.textStyles 角色。
  R4 重复组件：ui/page 下 private fun *Slider*/*Field*/*Row* 等
     私有包装原语即报（封装真源在 components/md3host）。
  R5 原始色：Color.White/Black 作容器/内容面（真源层与登记
     例外除外，存量进基线）。
  R6 自绘图标：components/md3/md3host/theme 外 drawLine/drawPath
     即报（图标走库规矩的机器检查）。

例外登记（理由必填，无理由不放行）：
  - EXEMPT_FILES 逐文件/目录登记（见下，每条带理由）；
  - 行内注释 `// design-gate:exempt <理由>`，理由为空不放行。
例外只豁免 R1/R2/R3/R5，R4/R6 不豁免。

用法：
  python .tools/design_gate.py                        # 校验（exit 0 = PASS）
  python .tools/design_gate.py --detail               # 逐条打印命中
  python .tools/design_gate.py --update --accept-new  # 首冻基线（基线缺失时）
  python .tools/design_gate.py --update               # 下调基线
"""

import argparse
import json
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import _source  # noqa: E402

BASELINE = Path(__file__).resolve().parent / "design_gate_baseline.json"

# R1/R2/R3/R5/R6 允许出现字面量的目录（真源层）
TOKEN_OWNER = ("ui/theme/", "ui/md3/", "ui/md3host/", "ui/components/")
# 登记例外：恒深面/自有体系（逐条登记理由，新增需评审）
EXEMPT_FILES = {
    "/ui/player/": "播放器恒深面：视频上白字/黑 scrim/面板色为登记例外，不跟随浅深主题",
    "DetailStyle2.kt": "详情样式二自有配色体系（登记保留，不并入全站色板）",
}

RULES = [
    ("R1-color", re.compile(r"Color\(0x[0-9A-Fa-f]{6,8}\)")),
    ("R2-radius", re.compile(r"RoundedCornerShape\(\s*[0-9]")),
    ("R3-fontsize", re.compile(r"fontSize\s*=\s*[0-9]")),
    ("R5-rawcolor", re.compile(r"Color\.(White|Black)\b")),
    ("R6-canvas-icon", re.compile(r"\b(drawLine|drawPath)\s*\(")),
]
# R4：页面层私自包装原语
R4 = re.compile(
    r"private\s+fun\s+\w*(Slider|TextField|InputField|Switch|Chip|Menu|Dialog|Sheet|Row|Card)\w*\s*\("
)
EXEMPT_LINE = re.compile(r"design-gate:exempt\s+(\S.*)$")


def scan():
    for reason in EXEMPT_FILES.values():
        assert reason.strip(), "EXEMPT_FILES 例外必须登记理由"
    hits = []  # (rule, relpath, lineno, text)
    for path in _source.iter_source_files():
        rel = _source.rel(path)
        if not rel.startswith("shared/ui/"):
            continue
        owner = any(s in rel for s in TOKEN_OWNER)
        exempt = any(k in rel for k in EXEMPT_FILES)
        raw_lines = path.read_text(encoding="utf-8", errors="replace").splitlines()
        code_lines = _source.code_projection("\n".join(raw_lines)).splitlines()
        for i, (raw, line) in enumerate(zip(raw_lines, code_lines), 1):
            if EXEMPT_LINE.search(raw):
                continue
            for name, pat in RULES:
                if not pat.search(line):
                    continue
                if name in ("R1-color", "R2-radius", "R3-fontsize", "R5-rawcolor") and (
                    owner or exempt
                ):
                    continue
                if name == "R6-canvas-icon" and owner:
                    continue
                hits.append((name, rel, i, raw.strip()[:100]))
            if "/ui/page/" in rel and R4.search(line):
                hits.append(("R4-dup-component", rel, i, raw.strip()[:100]))
    return hits


def summarize(hits):
    rules = {}
    files = {}
    for name, rel, _lineno, _text in hits:
        rules[name] = rules.get(name, 0) + 1
        key = f"{name}|{rel}"
        files[key] = files.get(key, 0) + 1
    return {"rules": dict(sorted(rules.items())), "files": dict(sorted(files.items()))}


def load_baseline():
    if not BASELINE.is_file():
        return None
    return json.loads(BASELINE.read_text(encoding="utf-8"))


def worse_than(current, baseline):
    """只减不增：任一规则总数或逐文件计数超过基线（含新增键）即列出。"""
    problems = []
    for name, count in current["rules"].items():
        allowed = baseline.get("rules", {}).get(name, 0)
        if count > allowed:
            problems.append(f"{name} 总数 {count} > 基线 {allowed}")
    for key, count in current["files"].items():
        allowed = baseline.get("files", {}).get(key, 0)
        if count > allowed:
            problems.append(f"{key} {count} > 基线 {allowed}")
    return problems


def main():
    parser = argparse.ArgumentParser(description="设计统一门禁")
    parser.add_argument("--detail", action="store_true", help="逐条打印命中")
    parser.add_argument("--update", action="store_true", help="下调基线")
    parser.add_argument(
        "--accept-new", action="store_true", help="基线缺失时允许首冻"
    )
    args = parser.parse_args()

    hits = scan()
    current = summarize(hits)
    baseline = load_baseline()
    print(f"design_gate: hits={len(hits)} rules={current['rules']}")

    if args.detail:
        for name, rel, lineno, text in hits:
            print(f"  {name} {rel}:{lineno} {text}")

    if args.update:
        if baseline is None:
            if not args.accept_new:
                print("FAIL 基线缺失，首冻需 --update --accept-new")
                return 1
        else:
            problems = worse_than(current, baseline)
            if problems:
                print("FAIL 基线只减不增：")
                for item in problems:
                    print(f"  - {item}")
                return 1
        BASELINE.write_text(
            json.dumps(current, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8",
            newline="\n",
        )
        print(f"BASELINE UPDATED: {current['rules']}")
        return 0

    if baseline is None:
        print("FAIL 基线缺失，先 --update --accept-new 首冻")
        return 1
    problems = worse_than(current, baseline)
    if problems:
        print("FAIL 新增设计违规（修掉或登记例外，理由必填）：")
        for item in problems:
            print(f"  - {item}")
        return 1
    print("PASS")
    return 0


if __name__ == "__main__":
    sys.exit(main())
