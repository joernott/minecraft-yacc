#!/usr/bin/env python3
"""Writes the data and resource files of the yacc blocks: block states, models, loot tables, tags, the stonecutter
recipes and the block names in the language files. All yacc blocks share one model (the neutral texture); the mod
replaces it with the copycat model, which builds the shape from core.

Files whose format changed between the Minecraft versions go to src/main/versioned/<topic>/<first version>
(sprint 15): the recipes are written in the format of 1.21.1 (the hand-written ones are kept there), and converted
to the format of 1.21.2 (ingredients as IDs and #tags); from 1.21.9 on, the copper nugget and its recipes are
Minecraft's. The item model definitions (assets/yacc/items) exist since 1.21.4.

Usage: py scripts/generate_content.py   (CI fails if the committed files differ from the generated ones)
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RESOURCES = ROOT / "src/main/resources"
VERSIONED = ROOT / "src/main/versioned"

# Recipes of yacc's copper nugget, which Minecraft has itself since 1.21.9
NUGGET_RECIPES = {"copper_nugget.json", "copper_ingot_from_nuggets.json"}

# Items that are not blocks, with the item model of the same name
PLAIN_ITEMS = ["wrench", "granite_alloy", "stone_alloy", "copper_nugget"]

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
    "lightning_rod": ("Lightning Rod", "Blitzableiter", 1),
    "anchor_slab": ("Anchor Slab", "Ankerstufe", 2),
    "elevator": ("Elevator", "Aufzug", 1),
    "weather_vane_pole": ("Weather Vane Pole", "Wetterfahnenstange", 1),
    "weather_vane_cross": ("Weather Vane (Cross)", "Wetterfahne (Kreuz)", 1),
    "weather_vane_crescent": ("Weather Vane (Crescent)", "Wetterfahne (Halbmond)", 1),
    "weather_vane_star": ("Weather Vane (Star)", "Wetterfahne (Stern)", 1),
    "weather_vane_rooster": ("Weather Vane (Rooster)", "Wetterfahne (Hahn)", 1),
    "weather_vane_cow": ("Weather Vane (Cow)", "Wetterfahne (Kuh)", 1),
    "weather_vane_pig": ("Weather Vane (Pig)", "Wetterfahne (Schwein)", 1),
    "weather_vane_sheep": ("Weather Vane (Sheep)", "Wetterfahne (Schaf)", 1),
    "weather_vane_horse": ("Weather Vane (Horse)", "Wetterfahne (Pferd)", 1),
    "weather_vane_wolf": ("Weather Vane (Wolf)", "Wetterfahne (Wolf)", 1),
    "weather_vane_cat": ("Weather Vane (Cat)", "Wetterfahne (Katze)", 1),
    "weather_vane_fox": ("Weather Vane (Fox)", "Wetterfahne (Fuchs)", 1),
    "weather_vane_rabbit": ("Weather Vane (Rabbit)", "Wetterfahne (Hase)", 1),
    "weather_vane_fish": ("Weather Vane (Fish)", "Wetterfahne (Fisch)", 1),
    "weather_vane_circle": ("Weather Vane (Circle)", "Wetterfahne (Kreis)", 1),
    "weather_vane_pentagram": ("Weather Vane (Pentagram)", "Wetterfahne (Pentagramm)", 1),
    "weather_vane_star_of_david": ("Weather Vane (Star of David)", "Wetterfahne (Davidstern)", 1),
    "weather_vane_creeper": ("Weather Vane (Creeper)", "Wetterfahne (Creeper)", 1),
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


def ingredient_1_21_2(value):
    """An ingredient in the format of 1.21.2: an item ID, or a tag with #."""
    if isinstance(value, dict) and set(value) == {"item"}:
        return value["item"]
    if isinstance(value, dict) and set(value) == {"tag"}:
        return "#" + value["tag"]
    if isinstance(value, list):
        return [ingredient_1_21_2(v) for v in value]
    return value


def recipe_1_21_2(recipe):
    """A recipe of 1.21.1 in the format of 1.21.2."""
    converted = dict(recipe)
    if "ingredient" in converted:
        converted["ingredient"] = ingredient_1_21_2(converted["ingredient"])
    if "ingredients" in converted:
        converted["ingredients"] = [ingredient_1_21_2(v) for v in converted["ingredients"]]
    if "key" in converted:
        converted["key"] = {k: ingredient_1_21_2(v) for k, v in converted["key"].items()}
    return converted


def write_versioned_recipes():
    """Converts the recipes of 1.21.1 to the format of 1.21.2, and without the copper nugget for 1.21.9."""
    source = VERSIONED / "recipes/1.21.1/data/yacc/recipe"
    targets = {
        "1.21.2": lambda name: True,
        "1.21.9": lambda name: name not in NUGGET_RECIPES,
    }
    for version, wanted in targets.items():
        target = VERSIONED / f"recipes/{version}/data/yacc/recipe"
        names = set()
        for path in sorted(source.glob("*.json")):
            if wanted(path.name):
                names.add(path.name)
                write(target / path.name, recipe_1_21_2(json.loads(path.read_text(encoding="utf-8"))))
        for old in target.glob("*.json"):
            if old.name not in names:
                old.unlink()


def main():
    assets = RESOURCES / "assets/yacc"
    data = RESOURCES / "data"
    write(assets / "models/block/copycat.json", {
        "parent": "minecraft:block/block",
        "textures": {"particle": "yacc:block/copycat_base", "metal": "yacc:block/dark_iron",
                     "arrow": "yacc:block/elevator_arrow"},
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
                write(VERSIONED / f"recipes/1.21.1/data/yacc/recipe/{block}_from_{alloy}.json", recipe)
    write_versioned_recipes()
    # Item model definitions since 1.21.4: the blocks are drawn by the item model type yacc:copycat
    items = VERSIONED / "item-models/1.21.4/assets/yacc/items"
    for block in BLOCKS:
        write(items / f"{block}.json", {"model": {"type": "yacc:copycat", "block": f"yacc:{block}"}})
    for item in PLAIN_ITEMS:
        write(items / f"{item}.json", {"model": {"type": "minecraft:model", "model": f"yacc:item/{item}"}})
    # The paintbrush (sprint 24): the handle, and the bristles tinted with the color of its first skin (white when
    # neutral); on 1.21.1 the mod registers an item color for tint index 1
    write(assets / "models/item/paintbrush.json", {
        "parent": "minecraft:item/handheld",
        "textures": {"layer0": "yacc:item/paintbrush", "layer1": "yacc:item/paintbrush_bristles"},
    })
    write(items / "paintbrush.json", {"model": {
        "type": "minecraft:model",
        "model": "yacc:item/paintbrush",
        "tints": [{"type": "minecraft:constant", "value": -1}, {"type": "minecraft:dye", "default": -1}],
    }})
    # The copper nugget of Minecraft (since 1.21.9) belongs to the tags of copper nuggets
    nuggets = VERSIONED / "nugget-tags/1.21.9/data/c/tags/item"
    write(nuggets / "nuggets.json", {"values": ["minecraft:copper_nugget"]})
    write(nuggets / "nuggets/copper.json", {"values": ["minecraft:copper_nugget"]})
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
