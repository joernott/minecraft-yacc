#!/usr/bin/env python3
"""Writes the textures of yacc as 16 x 16 PNG files (pixel art drawn in code, no image library needed).

Usage: py scripts/generate_textures.py
"""
import struct
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TEXTURES = ROOT / "src/main/resources/assets/yacc/textures"


def png(path, pixels):
    """Writes 16 rows of 16 RGBA tuples (None = transparent) as PNG."""
    raw = b""
    for row in pixels:
        raw += b"\x00"
        for pixel in row:
            raw += bytes(pixel if pixel is not None else (0, 0, 0, 0))

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)

    header = struct.pack(">IIBBBBB", len(pixels[0]), len(pixels), 8, 6, 0, 0, 0)
    data = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)


def rgb(hex_color, alpha=255):
    value = int(hex_color.lstrip("#"), 16)
    return (value >> 16 & 0xFF, value >> 8 & 0xFF, value & 0xFF, alpha)


def from_map(rows, palette):
    return [[palette[c] for c in row] for row in rows]


def copycat_base():
    """The texture of empty skin slots: metal scaffolding, a riveted steel frame with crossed braces over a dark
    background (task 9.10)."""
    outline = rgb("#3a3e43")
    frame_light = rgb("#c4c9ce")
    frame = rgb("#9ea4aa")
    frame_dark = rgb("#6c7278")
    back = rgb("#2b2f34")
    back_light = rgb("#34393f")
    brace = rgb("#8a9096")
    brace_light = rgb("#b2b8be")
    rivet = rgb("#e2e6ea")
    pixels = []
    for y in range(16):
        row = []
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                pixel = outline
            elif y == 1 or x == 1:
                pixel = frame_light
            elif y == 14 or x == 14:
                pixel = frame_dark
            elif y == 2 or x == 2 or y == 13 or x == 13:
                pixel = frame
            elif x == y or x == 15 - y:
                pixel = brace_light
            elif x == y + 1 or x == 14 - y:
                pixel = brace
            else:
                # A faint grid in the background, like the holes of a scaffolding plate
                pixel = back_light if (x % 4 == 0 or y % 4 == 0) else back
            row.append(pixel)
        pixels.append(row)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        pixels[y][x] = rivet
    return pixels


def wrench():
    rows = [
        "................",
        "...........oo...",
        "..........o..o..",
        "..........o.o...",
        ".........ooo....",
        "........oxo.....",
        ".......oxo......",
        "......oxo.......",
        ".....oxo........",
        "....oxo.........",
        "...ccc..........",
        "..cccc..........",
        "..ccc...........",
        "..c.............",
        "................",
        "................",
    ]
    return from_map(rows, {".": None, "o": rgb("#9a9a9a"), "x": rgb("#d0d0d0"), "c": rgb("#c26a3d")})


def ingot(light, mid, dark):
    rows = [
        "................",
        "................",
        "................",
        "................",
        "......llllll....",
        ".....lmmmmmmd...",
        "....lmmmmmmmd...",
        "...lmmmmmmmdd...",
        "..lmmmmmmmdd....",
        "..ldddddddd.....",
        "...dddddddd.....",
        "................",
        "................",
        "................",
        "................",
        "................",
    ]
    return from_map(rows, {".": None, "l": rgb(light), "m": rgb(mid), "d": rgb(dark)})


def nugget():
    rows = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "......lll.......",
        ".....lmmmd......",
        "....lmmmmmd.....",
        "....lmmmmmd.....",
        ".....dmmmd......",
        "......ddd.......",
        "................",
        "................",
        "................",
        "................",
        "................",
    ]
    return from_map(rows, {".": None, "l": rgb("#f3a27b"), "m": rgb("#c26a3d"), "d": rgb("#7d3a1e")})


def logo():
    """The icon of the mod: a house with a steep roof and a skylight, 16 x 16 pixels."""
    rows = [
        "................",
        ".......rr.......",
        "......rRRr......",
        ".....rRRRRr.....",
        "....rRRggRRr....",
        "...rRRRggRRRr...",
        "..rRRRRRRRRRRr..",
        ".rRRRRRRRRRRRRr.",
        "rrrrrrrrrrrrrrrr",
        "..wwwwwwwwwwww..",
        "..wwbbwwwwbbww..",
        "..wwbbwwwwbbww..",
        "..wwwwwddwwwww..",
        "..wwwwwddwwwww..",
        "..wwwwwddwwwww..",
        "gggggggggggggggg",
    ]
    palette = {
        ".": None,
        "r": rgb("#7d3a1e"),
        "R": rgb("#c26a3d"),
        "g": rgb("#6fbf4a"),
        "w": rgb("#e8dcc0"),
        "b": rgb("#7fb6d9"),
        "d": rgb("#6e4436"),
    }
    small = from_map(rows, palette)
    # The skylight in the roof is blue glass, the ground green
    for y, x in ((4, 7), (4, 8), (5, 7), (5, 8)):
        small[y][x] = rgb("#9fd3f0")
    return [[small[y // 16][x // 16] for x in range(256)] for y in range(256)]


def main():
    png(TEXTURES / "block/copycat_base.png", copycat_base())
    png(TEXTURES / "item/wrench.png", wrench())
    png(TEXTURES / "item/granite_alloy.png", ingot("#d9a08a", "#a8705c", "#6e4436"))
    png(TEXTURES / "item/stone_alloy.png", ingot("#d6d6d6", "#a0a0a0", "#646464"))
    png(TEXTURES / "item/copper_nugget.png", nugget())
    icon = logo()
    png(ROOT / "src/main/resources/assets/yacc/icon.png", icon)
    png(ROOT / "docs/images/logo.png", icon)
    # CurseForge needs a logo of at least 400 x 400 pixels
    png(ROOT / "docs/images/logo-400.png", [[icon[y * 256 // 400][x * 256 // 400] for x in range(400)] for y in range(400)])


if __name__ == "__main__":
    main()
