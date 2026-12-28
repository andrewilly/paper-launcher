#!/usr/bin/env python3
"""Converte le icone <symbol> del mockup (preview/mockup.html) in Android VectorDrawable.

Uso: python3 tools/svg_to_drawable.py
Sorgente: preview/mockup.html (sprite SVG 24x24, tratto 1.45).
Output: app/src/main/res/drawable/ic_*.xml
"""
from __future__ import annotations

import pathlib
import re
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
MOCKUP = ROOT / "preview" / "mockup.html"
OUT_DIR = ROOT / "app" / "src" / "main" / "res" / "drawable"

# Icone di stato/chrome dell'interfaccia: non sono icone di app.
SKIP = {"i-signal", "i-wifi", "i-battery", "i-chevron-up"}

FILL_NONE = "#00000000"
SOLID = "#000000"


def fmt(v: float) -> str:
    s = f"{v:.4f}".rstrip("0").rstrip(".")
    return s if s else "0"


def circle_path(cx: float, cy: float, r: float) -> str:
    return (
        f"M{fmt(cx - r)} {fmt(cy)}"
        f"a{fmt(r)} {fmt(r)} 0 1 0 {fmt(2 * r)} 0"
        f"a{fmt(r)} {fmt(r)} 0 1 0 {fmt(-2 * r)} 0Z"
    )


def ellipse_path(cx: float, cy: float, rx: float, ry: float) -> str:
    return (
        f"M{fmt(cx - rx)} {fmt(cy)}"
        f"a{fmt(rx)} {fmt(ry)} 0 1 0 {fmt(2 * rx)} 0"
        f"a{fmt(rx)} {fmt(ry)} 0 1 0 {fmt(-2 * rx)} 0Z"
    )


def rect_path(x: float, y: float, w: float, h: float, rx: float) -> str:
    if rx <= 0:
        return f"M{fmt(x)} {fmt(y)}H{fmt(x + w)}V{fmt(y + h)}H{fmt(x)}Z"
    rx = min(rx, w / 2, h / 2)
    return (
        f"M{fmt(x + rx)} {fmt(y)}"
        f"H{fmt(x + w - rx)}"
        f"A{fmt(rx)} {fmt(rx)} 0 0 1 {fmt(x + w)} {fmt(y + rx)}"
        f"V{fmt(y + h - rx)}"
        f"A{fmt(rx)} {fmt(rx)} 0 0 1 {fmt(x + w - rx)} {fmt(y + h)}"
        f"H{fmt(x + rx)}"
        f"A{fmt(rx)} {fmt(rx)} 0 0 1 {fmt(x)} {fmt(y + h - rx)}"
        f"V{fmt(y + rx)}"
        f"A{fmt(rx)} {fmt(rx)} 0 0 1 {fmt(x + rx)} {fmt(y)}Z"
    )


def num(el: ET.Element, name: str, default: float = 0.0) -> float:
    raw = el.attrib.get(name)
    return float(raw) if raw is not None else default


def paths_for(el: ET.Element) -> list[str]:
    tag = el.tag.split("}")[-1]
    if tag == "path":
        return [el.attrib["d"].strip()]
    if tag == "circle":
        cx, cy, r = num(el, "cx"), num(el, "cy"), num(el, "r")
        return [circle_path(cx, cy, r)]
    if tag == "ellipse":
        cx, cy = num(el, "cx"), num(el, "cy")
        return [ellipse_path(cx, cy, num(el, "rx"), num(el, "ry"))]
    if tag == "rect":
        return [
            rect_path(
                num(el, "x"), num(el, "y"), num(el, "width"), num(el, "height"), num(el, "rx")
            )
        ]
    raise ValueError(f"elemento non supportato: {tag}")


def is_solid(el: ET.Element) -> bool:
    return el.attrib.get("fill") == "currentColor" and el.attrib.get("stroke") == "none"


def convert(name: str, body: str) -> str:
    root = ET.fromstring(f'<g xmlns="http://www.w3.org/2000/svg">{body}</g>')
    out: list[str] = [
        '<?xml version="1.0" encoding="utf-8"?>',
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
        '    android:width="24dp"',
        '    android:height="24dp"',
        '    android:viewportWidth="24"',
        '    android:viewportHeight="24">',
    ]
    for el in root:
        for d in paths_for(el):
            if is_solid(el):
                out.append(
                    f'    <path\n'
                    f'        android:fillColor="{SOLID}"\n'
                    f'        android:pathData="{d}" />'
                )
            else:
                out.append(
                    f'    <path\n'
                    f'        android:fillColor="{FILL_NONE}"\n'
                    f'        android:pathData="{d}"\n'
                    f'        android:strokeColor="{SOLID}"\n'
                    f'        android:strokeLineCap="round"\n'
                    f'        android:strokeLineJoin="round"\n'
                    f'        android:strokeWidth="1.45" />'
                )
    out.append("</vector>")
    out.append("")
    return "\n".join(out)


def main() -> None:
    html = MOCKUP.read_text(encoding="utf-8")
    m = re.search(r'<svg class="sprite".*?</svg>', html, re.S)
    if not m:
        raise SystemExit("sprite non trovato in preview/mockup.html")
    sprite = m.group(0)
    symbols = re.findall(r'<symbol id="(i-[a-z-]+)" viewBox="0 0 24 24">(.*?)</symbol>', sprite, re.S)
    if not symbols:
        raise SystemExit("nessun symbol trovato")
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    written = []
    for sid, body in symbols:
        if sid in SKIP:
            continue
        drawable = "ic_" + sid.replace("i-", "", 1).replace("-", "_")
        (OUT_DIR / f"{drawable}.xml").write_text(convert(sid, body), encoding="utf-8")
        written.append(drawable)
    print(f"scritte {len(written)} icone in {OUT_DIR.relative_to(ROOT)}")
    print(", ".join(written))


if __name__ == "__main__":
    main()
