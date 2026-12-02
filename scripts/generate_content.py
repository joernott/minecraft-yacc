#!/usr/bin/env python3
"""Writes the data and resource files of the yacc blocks: block states, models, loot tables, tags, the stonecutter
recipes and the block names in the language files. All yacc blocks share one model (the neutral texture); the mod
replaces it with the copycat model, which builds the shape from core.

Usage: py scripts/generate_content.py   (CI fails if the committed files differ from the generated ones)
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RESOURCES = ROOT / "src/main/resources"

# id: (English name, German name, alloy count per stonecutter recipe or None for no recipe)
BLOCKS = {
    "test_cube": ("Test Cube", "Testwürfel", None),
    "roof": ("Roof", "Dach", 2),
    "window_roof": ("Roof with Window", "Dach mit Fenster", 2),
    "top_roof": ("Top Roof", "Dachfirst", 2),
    "steep_roof_lower": ("Steep Roof, Lower Half", "Steildach, untere Hälfte", 2),
    "steep_roof_upper": ("Steep Roof, Upper Half", "Steildach, obere Hälfte", 2),
    "steep_top_roof": ("Steep Top Roof", "Steildachfirst", 2),
    "wide_roof_lower": ("Wide Roof, Lower Half", "Flachdach, untere Hälfte", 2),
    "wide_roof_upper": ("Wide Roof, Upper Half", "Flachdach, obere Hälfte", 2),
    "wide_top_roof": ("Wide Top Roof", "Flachdachfirst", 2),
    "shingled_roof": ("Shingled Roof", "Schindeldach", 2),
    "shingled_top_roof": ("Shingled Top Roof", "Schindeldachfirst", 2),
    "shingled_steep_roof_lower": ("Shingled Steep Roof, Lower Half", "Schindel-Steildach, untere Hälfte", 2),
    "shingled_steep_roof_upper": ("Shingled Steep Roof, Upper Half", "Schindel-Steildach, obere Hälfte", 2),
    "shingled_steep_top_roof": ("Shingled Steep Top Roof", "Schindel-Steildachfirst", 2),
    "shingled_wide_roof_lower": ("Shingled Wide Roof, Lower Half", "Schindel-Flachdach, untere Hälfte", 2),
    "shingled_wide_roof_upper": ("Shingled Wide Roof, Upper Half", "Schindel-Flachdach, obere Hälfte", 2),
    "shingled_wide_top_roof": ("Shingled Wide Top Roof", "Schindel-Flachdachfirst", 2),
    "door_hinge": ("Door Hinge", "Türangel", 3),
    "door_extension": ("Door Extension", "Türverlängerung", 3),
    "filter_block": ("Filter Block", "Filterblock", 1),
}

# The alloys that are cut into yacc blocks; Create's andesite alloy only if Create is installed
ALLOYS = {
    "granite_alloy": ("yacc:granite_alloy", None),
    "stone_alloy": ("yacc:stone_alloy", None),
    "andesite_alloy": ("create:andesite_alloy", {"type": "neoforge:mod_loaded", "modid": "create"}),
}


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    text = json.dumps(data, indent=2, ensure_ascii=False) + "\n"
    if not path.exists() or path.read_text(encoding="utf-8") != text:
        path.write_text(text, encoding="utf-8", newline="\n")


def main():
    assets = RESOURCES / "assets/yacc"
    data = RESOURCES / "data"
    write(assets / "models/block/copycat.json", {
        "parent": "minecraft:block/block",
        "textures": {"particle": "yacc:block/copycat_base"},
        # The wireframe of empty skins is see-through, also on the items
        "render_type": "minecraft:cutout",
    })
    for block, (_, _, count) in BLOCKS.items():
        write(assets / f"blockstates/{block}.json", {"variants": {"": {"model": "yacc:block/copycat"}}})
        write(assets / f"models/item/{block}.json", {"parent": "yacc:block/copycat"})
        conditions = [{"condition": "minecraft:survives_explosion"}]
        if block.startswith("door_"):
            # The copy of the split middle block of an open door drops nothing (sprint 11)
            conditions.append({
                "condition": "minecraft:inverted",
                "term": {
                    "condition": "minecraft:block_state_property",
                    "block": f"yacc:{block}",
                    "properties": {"part": "half_copy"},
                },
            })
        write(data / f"yacc/loot_table/blocks/{block}.json", {
            "type": "minecraft:block",
            "pools": [{
                "rolls": 1,
                "entries": [{"type": "minecraft:item", "name": f"yacc:{block}"}],
                "conditions": conditions,
            }],
        })
        if count:
            for alloy, (item, condition) in ALLOYS.items():
                recipe = {
                    "type": "minecraft:stonecutting",
                    "ingredient": {"item": item},
                    "result": {"id": f"yacc:{block}", "count": count},
                }
                if condition:
                    recipe = {
                        "neoforge:conditions": [condition],
                        "fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": [condition["modid"]]}],
                        **recipe,
                    }
                write(data / f"yacc/recipe/{block}_from_{alloy}.json", recipe)
    blocks = [f"yacc:{block}" for block in BLOCKS]
    write(data / "minecraft/tags/block/mineable/axe.json", {"values": blocks})
    write(data / "minecraft/tags/block/mineable/pickaxe.json", {"values": blocks})
    for language, index in (("en_us", 0), ("de_de", 1)):
        path = assets / f"lang/{language}.json"
        names = json.loads(path.read_text(encoding="utf-8"))
        for block, entry in BLOCKS.items():
            names[f"block.yacc.{block}"] = entry[index]
        write(path, names)
    # The old model of the test cube (sprint 2) is replaced by the shared one
    old = assets / "models/block/test_cube.json"
    if old.exists():
        old.unlink()


if __name__ == "__main__":
    main()
