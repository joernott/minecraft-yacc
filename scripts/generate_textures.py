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
    """The texture of empty skin slots: a wireframe of metal scaffolding, a riveted steel frame with crossed braces
    (tasks 9.10, 9.11)."""
    outline = rgb("#3a3e43")
    frame_light = rgb("#c4c9ce")
    frame = rgb("#9ea4aa")
    frame_dark = rgb("#6c7278")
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
                # See-through between the frame and the braces: a wireframe like the copycats of Create (task 9.11)
                pixel = None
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


PAINTBRUSH = [
    "................",
    "...........d....",
    "..........dbd...",
    ".........dbBbd..",
    "........dbBbBbd.",
    "........mdbBbd..",
    "........Mmdbd...",
    ".......wwMmd....",
    "......wWw.......",
    ".....wWw........",
    "....wWw.........",
    "...wWw..........",
    "..wWw...........",
    "..ww............",
    "................",
    "................",
]


def paintbrush_handle():
    """The handle of the paintbrush (sprint 24): wood with a metal ferrule; the bristles are a layer of their own."""
    return from_map(PAINTBRUSH, {".": None, "d": None, "b": None, "B": None, "m": rgb("#8a8f96"),
                                 "M": rgb("#c9ced6"), "w": rgb("#6b4a2b"), "W": rgb("#8f6538")})


def paintbrush_bristles():
    """The square bristles of the paintbrush, light grey: the item tints them with the color of its first skin."""
    return from_map(PAINTBRUSH, {".": None, "m": None, "M": None, "w": None, "W": None,
                                 "d": rgb("#c4c4c4"), "b": rgb("#f6f6f6"), "B": rgb("#dedede")})


def elevator_arrow():
    """The up/down arrow on the sides of bare elevators (sprint 28): see-through around a light arrow with a dark
    outline, so that it shows on the wireframe."""
    rows = [
        "................",
        ".......oo.......",
        "......oxxo......",
        ".....oxxxxo.....",
        "....oxxxxxxo....",
        "....oooxxooo....",
        "......oxxo......",
        "......oxxo......",
        "......oxxo......",
        "......oxxo......",
        "....oooxxooo....",
        "....oxxxxxxo....",
        ".....oxxxxo.....",
        "......oxxo......",
        ".......oo.......",
        "................",
    ]
    return from_map(rows, {".": None, "o": rgb("#2b2f36"), "x": rgb("#e8d36a")})


def ingot(highlight, light, mid, dark, outline, speck_light, speck_dark):
    """An alloy (task 13.15): a thick bar seen from above at an angle, its top lighter than its front and its end
    shaded, made of mottled stone like an alloy of crushed stone and metal."""
    rows = [
        "................",
        "................",
        "................",
        "................",
        ".....oooooooooo.",
        "....ohhhllllllo.",
        "...ohllllllllldo",
        "..ohlllllllllddo",
        ".ommmmmmmmmmmddo",
        ".ommmmmmmmmmmddo",
        ".ommmmmmmmmmmdo.",
        ".odddddddddddo..",
        "..oooooooooooo..",
        "................",
        "................",
        "................",
    ]
    palette = {".": None, "o": rgb(outline), "h": rgb(highlight), "l": rgb(light), "m": rgb(mid), "d": rgb(dark)}
    pixels = from_map(rows, palette)
    # Specks of the stone in the metal: a fixed pattern, lighter on the dark parts and darker on the light ones
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c in "lm" and (x * 5 + y * 3) % 7 == 0:
                pixels[y][x] = rgb(speck_dark)
            elif c in "md" and (x * 3 + y * 5) % 8 == 1:
                pixels[y][x] = rgb(speck_light)
    return pixels


def nugget():
    """A copper nugget shaped like the nuggets of Minecraft (task 13.15): a lump with a smaller lump on top."""
    rows = [
        "................",
        "................",
        "................",
        "................",
        "................",
        ".........ooo....",
        "........ohlmo...",
        ".....ooooldmo...",
        "....ohhlmoddo...",
        "...ohlmmmmooo...",
        "...olmmmmmmdo...",
        "...olmmmmmddo...",
        "....odmmmddo....",
        ".....oddddo.....",
        "......oooo......",
        "................",
    ]
    palette = {
        ".": None,
        "o": rgb("#5a2a14"),
        "h": rgb("#ffc9a8"),
        "l": rgb("#f3a27b"),
        "m": rgb("#c26a3d"),
        "d": rgb("#8f4524"),
    }
    return from_map(rows, palette)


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


def dark_iron():
    """The texture of empty hinges, rods and figures (sprint 19, task 23.3): hammered dark iron with a few rivets."""
    dark = rgb("#2b2c30")
    iron = rgb("#3e4046")
    light = rgb("#575a61")
    rivet = rgb("#8a8e96")
    rivet_shadow = rgb("#1e1f22")
    pixels = []
    for y in range(16):
        row = []
        for x in range(16):
            # A hammered surface: a fixed pattern of lighter and darker dents
            n = (x * 7 + y * 13 + (x * y) % 5) % 11
            row.append(light if n == 0 else dark if n in (3, 8) else iron)
        pixels.append(row)
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12), (7, 7)):
        pixels[y][x] = rivet
        pixels[y + 1][x + 1] = rivet_shadow
    return pixels


def main():
    png(TEXTURES / "block/dark_iron.png", dark_iron())
    png(TEXTURES / "block/elevator_arrow.png", elevator_arrow())
    png(TEXTURES / "block/copycat_base.png", copycat_base())
    png(TEXTURES / "item/wrench.png", wrench())
    png(TEXTURES / "item/paintbrush.png", paintbrush_handle())
    png(TEXTURES / "item/paintbrush_bristles.png", paintbrush_bristles())
    png(
        TEXTURES / "item/granite_alloy.png",
        ingot("#f0c4b0", "#d9a08a", "#b37a64", "#8a5442", "#4a2a20", "#e8b8a2", "#7a4636"),
    )
    png(
        TEXTURES / "item/stone_alloy.png",
        ingot("#e8ece8", "#c4c8c4", "#a0a4a0", "#787c78", "#3a3c3a", "#bcc0bc", "#686c68"),
    )
    png(TEXTURES / "item/copper_nugget.png", nugget())
    icon = logo()
    png(ROOT / "src/main/resources/assets/yacc/icon.png", icon)
    png(ROOT / "docs/images/logo.png", icon)
    # CurseForge needs a logo of at least 400 x 400 pixels
    png(ROOT / "docs/images/logo-400.png", [[icon[y * 256 // 400][x * 256 // 400] for x in range(400)] for y in range(400)])


if __name__ == "__main__":
    main()
