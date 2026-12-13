# yacc – yet another copycat

**Roofs, doors, filter blocks, lightning rods, weather vanes and elevators that look like any block.** yacc adds blocks whose faces take the texture of any block you put into them: roofs in three pitches, with corners, caps, skylights and anchors, which also fit together where different pitches meet; doors of any size and shape that swing open around their hinges; filter blocks that let only the entities you choose pass; lightning rods and weather vanes for the tops of your roofs; elevators; and a paintbrush that copies the look of one block to others.

Available for **NeoForge** and **Fabric** on Minecraft 1.21.1, 1.21.11, 26.1.2, 26.2 and 26.3.

> yacc is young. Expect rough edges, and please report bugs and ideas on GitHub.

## Features

### Roofs

- **Three pitches**: the 45° roof, the steep roof (1:2) and the wide roof (2:1). Steep and wide roofs consist of a lower and an upper half.
- **Corners like stairs**: inner and outer corners form by themselves, upside-down roofs make overhangs and ceilings, and roofs can be waterlogged.
- **Mixed corners**: a steep roof against a 45° roof, a wide roof against a steep roof – the parts at the eaves of all roof types form corners with each other.
- **Top roofs** finish roofs of odd width and take their shape from the roofs around them: ridge, hip end, pyramid, L corner, T junction or crossing.
- **Shingled roofs**: every roof block also comes with two rows of overlapping tiles per block and overlapping ridge tiles on the hips of outer corners. Where two shingled roofs meet back to back, on roofs of even width, they carry the ridge themselves.
- **Hit boxes like stairs and slabs**: you walk on a 45° roof like on stairs and on a wide roof like on slabs, whatever the slope looks like.
- **Anchors**: any roof block can get a square anchor in its middle, for a lightning rod on top or a lantern below.
- **Skylights**: the roof with window is a diagonal pane with a slim frame that shows any glass, stained glass or glass pane and lets light through.

### Doors

- **Any shape**: door hinges and door extensions build doors from a single block up to 16 × 16 blocks, also round ones.
- **They really swing**: by hand or by redstone, a quarter turn around the hinge, animated. The open door has collision where it stands, and its old place is free.
- **Two wings** with a second hinge on the opposite side; hinges at the top or bottom edge make **garage doors and drawbridges**.
- **Door skins**: any full block, or a door, trapdoor, glass pane or iron bars. A door skin shows its lower half at the bottom and its upper half above. An open door keeps the texture of the closed one.
- **Hinges**: none, small knuckles or large bands across the door, with a skin of their own (dark iron by default).

### Filter blocks

- A full block that lets the entities you choose **pass** and **stops** all others – only calves, only your friends, no arrows.
- Filter by **entity types** (also of other mods) and **player names**, by **kind** (player, hostile, neutral, friendly, projectile, item, vehicle) and by **age** (child, adult).
- Mobs see a solid block and never plan a path through it, so a filter block works as a trap or an obstacle.
- A **redstone** signal inverts the filter and reaches all filter blocks connected to it, so a wall of filter blocks switches as a whole. "All connected blocks" applies a change of the settings to the whole wall.
- Only the player who placed a filter block and operators can change its settings.

### Lightning rod

- A copycat of Minecraft's lightning rod, with its shape and its behaviour: it attracts lightning during thunderstorms and gives a redstone signal when it is struck. Rod and knob take their own skins.

### Weather vanes

- Thin rods with a figure on top: a cross, a crescent, an eight-pointed star, a rooster, cow, pig, sheep, horse, wolf, cat, fox, rabbit or fish, a filled circle, a pentagram, a star of David or a creeper head. The figures fill the width of the block; the animals are the side views of Minecraft's animals. Vanes face one of four directions and stand on any block that carries their middle, like the anchor of a roof, or on weather vane poles, to stand several blocks high.

### Elevator

- **Jump** on an elevator to get to the next elevator above it, **crouch** to get to the next one below – any distance, in the same column. Elevators without room above them are skipped.
- **Mounts** come along: ride a horse onto an elevator and jump.
- A bare elevator shows an up/down arrow on its sides; camouflaged, it looks like any other block.

### Anchor slab

- A bottom or top slab with the anchor of the roofs in its middle: for a lightning rod or weather vane on top, or a lantern hanging below.

### Paintbrush

- **Right-click** a yacc block with the brush to pick up its camouflage: the skins of all faces with their rotation and texture choice, and the link. Right-click an ordinary block to pick it up for all faces.
- **Left-click** another yacc block to paint it. The skins come from your inventory, the replaced ones go back into it; in creative mode nothing is used.
- **Sneak and left-click** to paint all connected blocks of the same kind at once: a whole roof, a whole door. Blocks that already have a skin keep it, so a new part of a roof can be painted without touching the old one.
- A clean (white) brush removes the camouflage; **shift-right-click** cleans the brush. Hold the brush in your off hand, and the blocks you place are painted right away.
- With **Create** (NeoForge 1.21.1) the brush also picks up and paints Create's copycats.

### Skins

- **A skin for every face**: roofs have slope, bottom, back, left, right, ridge tiles and anchor; doors front, back, edge and hinges; filter blocks all six faces. Each face can be turned, and you can choose between the side and the top texture of the skin block (bark or end grain of a log).
- **Link**: a new block is linked, so the first skin covers all faces. Switch the link off in the dialog to give each face its own skin.
- **Off hand**: place a yacc block with a block in your off hand, and it gets that block as its skin right away (taken from your inventory first).
- Grass and leaves keep their colour, glowstone glows and lights its surroundings, and **glass stays see-through**: through a glass roof you see what lies below.
- **Connected textures**: skins whose textures connect, like the casings and the framed glass of Create or the blocks of Rechiseled and Connected Glass (mods using Fusion), connect along roofs at the same height.
- A face that has a skin keeps it when you right-click it with another block; change skins in the dialog or with the paintbrush.
- Blocks without a skin are wireframes of metal scaffolding.

## How to use

1. Craft **granite alloy** (two copper nuggets and two granite) or **stone alloy** (two smooth stone and two iron nuggets). Copper nuggets come from a copper ingot. If Create is installed, its andesite alloy works too.
2. Cut the alloy in a **stonecutter** into the block you need: two roof blocks, three door blocks or one filter block per alloy.
3. Place the roofs like stairs. Corners and top roofs shape themselves.
4. For a door, place a **door hinge** against a block (the hinge sits on that side), then **door extensions** next to it. A second hinge on the opposite side makes two wings. Right-click the door with an empty hand, or power it with redstone, to open it.
5. **Right-click** a face with any full block to give it that block's texture.
6. **Shift-right-click** with an empty hand opens the dialog: skins, rotation of the block, rotation and choice of the textures. The dialog of a filter block also holds its filter settings.
7. **Shift-left-click** with an empty hand, or right-click with any wrench (yacc has one), turns the texture of a face. Shift-right-click with a wrench turns the block or the whole door.
8. Cut **elevators** (one per alloy) and **anchor slabs** (two per alloy) in the stonecutter too.
9. Craft a **paintbrush** (white wool over an alloy over a stick) to copy the look of a block to others: right-click to pick up, left-click to paint, sneak to paint all connected blocks.

## Configuration

`config/yacc.properties`: `skinWhitelist`, `skinBlacklist` and `doorSkins` (block IDs and `#tags`), `lightFromSkins`, `enableWrench`, `enableGraniteAlloy`, `enableStoneAlloy`, `maxDoorSize`, `brushFloodLimit`.

## Loaders and versions

| Loader | Minecraft | Needs |
|---|---|---|
| NeoForge | 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3 | nothing else |
| Fabric | 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3 | Fabric API |

From 1.21.9 on, Minecraft has its own copper nugget; yacc uses it there instead of its own.

yacc must be installed on the server and on every client. Source code and license (BSD 3-Clause): https://github.com/joernott/minecraft-yacc
