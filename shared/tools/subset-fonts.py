#!/usr/bin/env python3
"""Rebuild the bundled fonts from the pinned sources in shared/fonts/sources.json.

Run from the repository root with fonttools and brotli at the versions recorded there.
Downloads go to a fresh temporary directory; nothing there is executed.
"""

import hashlib
import json
import shutil
import tempfile
import urllib.request
from pathlib import Path

from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

root = Path(__file__).resolve().parents[2]
sources = json.loads((root / "shared/fonts/sources.json").read_text(encoding="utf-8"))

# Basic Latin, Latin-1 Supplement, Latin Extended-A and common punctuation.
ranges = {
    "latin": "U+0000-017F,U+02BB-02BC,U+02C6,U+02DA,U+02DC,U+0304,U+0308,U+0329,U+2000-206F,U+20AC,U+2122,U+2191,U+2193,U+2212,U+2215,U+FEFF,U+FFFD",
}

faces = [
    {
        "id": "geist",
        "family": "geist",
        "name": "Geist",
        "weight": "400 700",
        "webAxes": {"wght": (400.0, 700.0)},
        "androidInstances": [
            {"id": "regular", "weight": 400, "axes": {"wght": 400.0}},
            {"id": "semibold", "weight": 600, "axes": {"wght": 600.0}},
            {"id": "bold", "weight": 700, "axes": {"wght": 700.0}},
        ],
    },
    {
        "id": "geist-serif",
        "family": "geistserif",
        "name": "Geist Serif",
        "weight": 400,
        "webAxes": {"ELSH": 0.0},
        "androidInstances": [
            {"id": "regular", "weight": 400, "axes": {"ELSH": 0.0}},
        ],
    },
]

# Arial is the fallback face; its metrics are the CSS metrics of the font on the target platforms.
fallback_upm = 2048
fallback_ascent = 1854
fallback_descent = 434
fallback_line_gap = 67


def digest(data):
    return hashlib.sha256(data).hexdigest()


def fetch(url, expected, destination):
    with urllib.request.urlopen(url, timeout=60) as response:
        data = response.read()
    if digest(data) != expected:
        raise SystemExit(f"unexpected SHA-256 for {url}")
    destination.write_bytes(data)
    return data


def unicodes(text):
    codepoints = set()
    for part in text.split(","):
        span = part.strip().removeprefix("U+")
        if "-" in span:
            first, last = span.split("-", 1)
            codepoints.update(range(int(first, 16), int(last, 16) + 1))
        else:
            codepoints.add(int(span, 16))
    return codepoints


def reduce_font(font, codepoints):
    font.recalcTimestamp = False
    options = subset.Options()
    options.layout_features = ["*"]
    options.name_IDs = ["*"]
    options.notdef_glyph = True
    options.notdef_outline = True
    options.recommended_glyphs = True
    subsetter = subset.Subsetter(options=options)
    subsetter.populate(unicodes=codepoints)
    subsetter.subset(font)
    return font


def build_font(source_path, codepoints, axes, flavor):
    # Subset before instancing to preserve the source's sparse metric variation mapping.
    font = reduce_font(TTFont(source_path), codepoints)
    instance = instantiateVariableFont(font, axes, inplace=False, optimize=True)
    instance.flavor = flavor
    return instance


def record(path):
    data = path.read_bytes()
    return {"path": str(path.relative_to(root)), "sha256": digest(data), "bytes": len(data)}


def fallback_metrics(font):
    units = font["head"].unitsPerEm
    ascent = font["hhea"].ascent / units
    descent = abs(font["hhea"].descent) / units
    line_gap = font["hhea"].lineGap / units
    base = (fallback_ascent + fallback_descent) / fallback_upm
    size_adjust = (base / (ascent + descent)) * 100
    return {
        "sizeAdjust": round(size_adjust, 2),
        "ascentOverride": round(ascent / (size_adjust / 100) * 100, 2),
        "descentOverride": round(descent / (size_adjust / 100) * 100, 2),
        "lineGapOverride": round(line_gap / (size_adjust / 100) * 100, 2),
    }


def main():
    work = Path(tempfile.mkdtemp(prefix="octave-fonts-"))
    if any(work.iterdir()):
        raise SystemExit("the download directory is not empty")
    downloaded = {}
    for family, entry in sources["families"].items():
        downloaded[family] = {
            "font": fetch(entry["font"], entry["fontSha256"], work / f"{family}.ttf"),
            "license": fetch(entry["license"], entry["licenseSha256"], work / f"{family}-OFL.txt"),
        }

    codepoints = {name: unicodes(text) for name, text in ranges.items()}
    all_codepoints = set().union(*codepoints.values())
    manifest = {
        "source": {
            "repository": sources["repository"],
            "upstream": sources["upstream"],
            "commits": {
                family: {
                    "distribution": entry["commit"],
                    "upstream": entry["upstreamCommit"],
                }
                for family, entry in sources["families"].items()
            },
            "license": sources["license"],
            "tools": sources["tools"],
        },
        "ranges": ranges,
        "faces": [],
    }

    for face in faces:
        family = face["family"]
        source_path = work / f"{family}.ttf"
        files = {}
        for name, wanted in codepoints.items():
            instance = build_font(source_path, wanted, face["webAxes"], "woff2")
            metrics = fallback_metrics(instance)
            destination = root / "web/public/fonts" / face["id"] / f"{name}.woff2"
            destination.parent.mkdir(parents=True, exist_ok=True)
            instance.save(destination)
            files[name] = record(destination)

        android_files = {}
        for android_instance in face["androidInstances"]:
            instance = build_font(source_path, all_codepoints, android_instance["axes"], None)
            filename = f"{face['id'].replace('-', '_')}_{android_instance['id']}.ttf"
            destination = root / "android/design/src/main/res/font" / filename
            destination.parent.mkdir(parents=True, exist_ok=True)
            instance.save(destination)
            android_files[android_instance["id"]] = {
                "weight": android_instance["weight"],
                **record(destination),
            }

        manifest["faces"].append(
            {
                "id": face["id"],
                "family": family,
                "name": face["name"],
                "weight": face["weight"],
                "fallback": metrics,
                "files": files,
                "android": android_files,
            }
        )

    for family, files in downloaded.items():
        for directory in ("shared/fonts", "android/design/src/main/assets/fonts"):
            destination = root / directory / family
            destination.mkdir(parents=True, exist_ok=True)
            (destination / "OFL.txt").write_bytes(files["license"])
    for face in faces:
        destination = root / "web/public/fonts" / face["id"]
        (destination / "OFL.txt").write_bytes(downloaded[face["family"]]["license"])

    out = root / "shared/fonts/manifest.json"
    out.write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    shutil.rmtree(work)
    web_bytes = sum(item["bytes"] for face in manifest["faces"] for item in face["files"].values())
    android_bytes = sum(item["bytes"] for face in manifest["faces"] for item in face["android"].values())
    android_count = sum(len(face["android"]) for face in manifest["faces"])
    print(f"web: {web_bytes} bytes in {len(manifest['faces']) * len(ranges)} woff2 files")
    print(f"android: {android_bytes} bytes in {android_count} ttf files")


if __name__ == "__main__":
    main()
