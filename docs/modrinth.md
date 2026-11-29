# yacc – yet another copycat

**Roofs that look like any block.** yacc adds roof blocks whose faces take the texture of any block you put into them: roofs in three pitches, with corners, caps and skylights, which also fit together where different pitches meet.

> This is an early version. Expect rough edges, and please report bugs and ideas on GitHub.

## Features

- **Three pitches**: the 45° roof, the steep roof (1:2) and the wide roof (2:1). Steep and wide roofs consist of a lower and an upper half.
- **Corners like stairs**: inner and outer corners form by themselves, upside-down roofs make overhangs and ceilings, and roofs can be waterlogged.
- **Mixed corners**: a steep roof against a 45° roof, a wide roof against a steep roof – the parts at the eaves of all roof types form corners with each other.
- **Top roofs** finish roofs of odd width and take their shape from the roofs around them: ridge, hip end, pyramid, ridge corner, T junction or crossing.
- **Shingled roofs**: every roof block also comes with two rows of overlapping tiles per block and overlapping ridge tiles on the hips of outer corners.
- **Skylights**: the roof with window is a diagonal pane with a slim frame that shows any glass, stained glass or glass pane and lets light through.
- **Three skins per roof**: slope, bottom and side. Each face can be turned, and you can choose between the side and the top texture of the skin block (bark or end grain of a log). Grass and leaves keep their colour, glowstone glows.
- **No other mods needed.** If Create is installed, its andesite alloy works in the recipes too.

## How to use

1. Craft **granite alloy** (two copper nuggets and two granite) or **stone alloy** (two smooth stone and two iron nuggets).
2. Cut the alloy in a **stonecutter** into the roof block you need: two roof blocks per alloy.
3. Place the roofs like stairs. Corners and top roofs shape themselves.
4. **Right-click** a face with any full block to give it that block's texture.
5. **Shift-right-click** with an empty hand opens the dialog: skins, rotation of the block, rotation and choice of the textures.
6. **Shift-left-click** with an empty hand, or right-click with any wrench, turns the texture of a face. Shift-right-click with a wrench turns the block.

## Configuration

`config/yacc.properties`: `skinWhitelist` and `skinBlacklist` (block IDs and `#tags`), `lightFromSkins`, `enableWrench`, `enableGraniteAlloy`, `enableStoneAlloy`.

## Coming next

Scalable doors of any shape (even round ones), and filter blocks that let only certain entities pass.

yacc must be installed on the server and on every client. Source code and license (BSD 3-Clause): https://github.com/joernott/minecraft-yacc
