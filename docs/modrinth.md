# yacc – yet another copycat

**Roofs, doors and filter blocks that look like any block.** yacc adds blocks whose faces take the texture of any block you put into them: roofs in three pitches, with corners, caps and skylights, which also fit together where different pitches meet; doors of any size and shape that swing open around their hinges; and filter blocks that let only the entities you choose pass.

> This is an early version. Expect rough edges, and please report bugs and ideas on GitHub.

## Features

- **Three pitches**: the 45° roof, the steep roof (1:2) and the wide roof (2:1). Steep and wide roofs consist of a lower and an upper half.
- **Corners like stairs**: inner and outer corners form by themselves, upside-down roofs make overhangs and ceilings, and roofs can be waterlogged.
- **Mixed corners**: a steep roof against a 45° roof, a wide roof against a steep roof – the parts at the eaves of all roof types form corners with each other.
- **Top roofs** finish roofs of odd width and take their shape from the roofs around them: ridge, hip end, pyramid, ridge corner, T junction or crossing.
- **Shingled roofs**: every roof block also comes with two rows of overlapping tiles per block and overlapping ridge tiles on the hips of outer corners.
- **Skylights**: the roof with window is a diagonal pane with a slim frame that shows any glass, stained glass or glass pane and lets light through.
- **Three skins per roof**: slope, bottom and side. Each face can be turned, and you can choose between the side and the top texture of the skin block (bark or end grain of a log). Grass and leaves keep their colour, glowstone glows.
- **Doors of any shape**: hinges and extensions build doors up to 16 × 16 blocks, also round ones. They swing open by hand or redstone, as one wing or two, or up and down as garage doors and drawbridges.
- **Door skins**: any full block, or a door, trapdoor, glass pane or iron bars. A door skin shows its lower half at the bottom and its upper half above.
- **Filter blocks**: a block that lets players, mobs, items or projectiles of your choice pass and stops all others – only calves, only your friends, no arrows. Mobs see a solid block and never plan a path through it. Redstone can invert it.
- **No other mods needed.** If Create is installed, its andesite alloy works in the recipes too.

## How to use

1. Craft **granite alloy** (two copper nuggets and two granite) or **stone alloy** (two smooth stone and two iron nuggets).
2. Cut the alloy in a **stonecutter** into the block you need: two roof blocks, three door blocks or one filter block per alloy.
3. Place the roofs like stairs. Corners and top roofs shape themselves.
4. For a door, place a **door hinge** against a block (the hinge sits on that side), then **door extensions** next to it. A second hinge on the opposite side makes two wings. Right-click the door with an empty hand, or power it with redstone, to open it.
5. **Right-click** a face with any full block to give it that block's texture.
6. **Shift-right-click** with an empty hand opens the dialog: skins, rotation of the block, rotation and choice of the textures. The dialog of a filter block also holds its filter settings.
7. **Shift-left-click** with an empty hand, or right-click with any wrench, turns the texture of a face. Shift-right-click with a wrench turns the block.

## Configuration

`config/yacc.properties`: `skinWhitelist`, `skinBlacklist` and `doorSkins` (block IDs and `#tags`), `lightFromSkins`, `enableWrench`, `enableGraniteAlloy`, `enableStoneAlloy`, `maxDoorSize`.

## Loaders

NeoForge and Fabric (with Fabric API) for Minecraft 1.21.1. Newer Minecraft versions are coming next.

yacc must be installed on the server and on every client. Source code and license (BSD 3-Clause): https://github.com/joernott/minecraft-yacc
