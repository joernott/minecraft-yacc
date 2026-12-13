# Changelog

All notable changes of the yacc mod. The section of a version is also its changelog on Modrinth and CurseForge.

## 0.7.0

Ridges on roofs of even width, connected textures, and a much smaller footprint.

- **Ridges on even roofs**: two shingled roofs of the same kind that meet back to back carry a ridge, so roofs of even width, which have no top roof, get their ridge too, and the hips of a hipped roof end in it. Each of the two blocks carries one half, with its own ridge skin.
- **Skinned blocks keep their skin**: right-clicking a face that already shows a skin with a block no longer replaces the skin; the click is used normally. The fill of the paintbrush (sneaking while left-clicking) paints only blocks without any skin and passes the others. A plain left-click with the brush still repaints a block, and the clean brush still cleans all connected blocks.
- **Connected textures**: skins whose textures connect, like the casings and the framed glass of Create or the blocks of Rechiseled and Connected Glass (mods using Fusion), connect along roofs at the same height. On NeoForge and Fabric, in all supported versions of Minecraft.
- **Hit boxes like stairs and slabs**: the 45° roof has the hit boxes of a stair, the wide roof those of a slab and a full block, the steep roof those of a full block and a vertical slab, whatever the slope looks like. Light and hidden faces still follow the real shape. No mobs spawn on roofs.
- **Fewer block states**: 22,832 instead of 87,696 (-74 %). Top roofs keep their shape in one property; top roofs of older worlds take their shape from the roofs around them again when they are loaded. Doors no longer store their bottom row and, in extensions, the hinge style; existing doors keep their look. Computing the shapes at the start takes a tenth of the time, and all models share one cache.

## 0.6.0

Skins for every face, lightning rods, anchors, weather vanes, the paintbrush, elevators and anchor slabs.

- **Elevator**: jump on an elevator block to get to the next elevator above it, crouch to get to the next one below; mounts come along. Without camouflage it shows an up/down arrow on each side.
- **Anchor slab**: a bottom or top slab with the anchor of the roofs in its middle, for a lightning rod or weather vane on top or a lantern below.
- **Paintbrush**: right-click a yacc block to pick up its camouflage (the skins of all faces with their rotation and texture choice, and the link), left-click another yacc block to paint it, with the skins taken from your inventory and the replaced ones given back. Right-clicking an ordinary block loads it for all faces. Sneaking while left-clicking paints all connected blocks of the same kind (roofs, doors, ...), at most `brushFloodLimit` (256). A clean (white) brush removes the camouflage; shift-right-click cleans the brush. A brush in the off hand paints the blocks you place.
- **Create**: on NeoForge 1.21.1 the paintbrush also picks up and paints the copycats of Create (and of mods built on them, like Copycats+). Create stays optional.
- **A skin for every face**: roofs have the slots slope, bottom, back, left, right, ridge (shingled roofs) and anchor; doors front, back, edge and hinge; filter blocks their six faces.
- **Link**: a new block is linked: its first skin covers all faces. The link button in the dialog (two chain links) switches it off, so that each face can get its own skin; switching it on again gives the other skins back. Blocks of older versions keep their look.
- **Skins from the off hand**: a yacc block placed with a block in the off hand gets it as skin, taken from the inventory first. A door block that joins a door takes the skin of the door, if you have one of it.
- **Hinges**: own skin (dark iron while empty) and three styles, set in the dialog for the whole door: none, small (the knuckles) and large (bands across 3/4 of the door).
- **Lightning rod**: a copycat of Minecraft's lightning rod; it attracts lightning and gives a redstone signal when it is struck.
- **Anchors**: every roof block (except the window roof) can get a square anchor in its middle, for a lightning rod on top or a lantern below.
- **Weather vanes**: rods with a cross, crescent, eight-pointed star, rooster, cow, pig, sheep, horse, wolf, cat, fox, rabbit, fish, filled circle, pentagram, star of David or creeper head on top, facing one of four directions. The rod ends inside the figure; the figures can be clicked to give them a skin. The figures fill the width of the block; the animals are the side views of Minecraft's animals. **Weather vane poles** carry a vane several blocks high.
- Empty hinges, rods and figures are solid dark iron instead of the see-through frame.
- The light tests wait in real time; the shapes of all block states are computed in advance on all cores.

## 0.5.0

Newer Minecraft versions.

- yacc is now available for Minecraft **1.21.11, 26.1.2, 26.2 and 26.3**, on NeoForge and Fabric, with all blocks: roofs, doors and filter blocks.
- From Minecraft 1.21.9 on, the granite alloy is made from Minecraft's copper nuggets; yacc has its own copper nugget only on 1.21.1.
- Since Minecraft 1.21.2 light depends on the block state only: a filter block lets light through when its skin is see-through or glowing, or when it has none.

## 0.4.0

Fabric.

- yacc is now also available for **Fabric** on Minecraft 1.21.1 (with Fabric API), with all blocks of the NeoForge version: roofs, doors and filter blocks, skins with tints and light, the dialog, recipes and the configuration.

## 0.3.0

The filter block, and the first version on Modrinth and CurseForge.

- **Filter block**: a full block with one skin that lets some entities pass and stops the others. Mobs never plan a path through it, so it works as a trap or an obstacle.
- **Filter settings** in the dialog of the block, next to its skin: whether matching entities pass or are stopped; a list of entity types (`cow`, `minecraft:zombie`, entities of other mods) and player names; the kinds player, hostile, neutral, friendly, projectile, item and vehicle; and the ages child and adult. An entity matches if all three groups agree, so "cow" and "child" let only calves through. A redstone signal can invert the filter.
- Only the player who placed a filter block and operators can change its settings. With "All connected blocks", every change applies to all filter blocks connected to it.
- Light passes a filter block like its skin block; inside it there is no suffocation overlay.
- **Recipe**: one filter block per alloy in the stonecutter.
- **Redstone**: a signal at one filter block reaches all filter blocks connected to it, so that a wall of filter blocks switches as a whole.
- Doors: open doors keep the texture of the closed door (a drawbridge of logs shows the bark, not the end grain), and doors no longer flicker before they reach their open or closed position. Extensions in one line with a hinge show its knuckles, too.
- See-through and glowing skins: through a glass roof you see the block below it, and glowstone on the underside of a roof lights the space below. Faces of filter blocks and doors against other blocks no longer flicker.
- New textures for the copper nugget and the alloys.

## 0.2.0

Doors.

- **Scalable doors of any shape**: door hinges and door extensions form doors from a single block up to 16 × 16 blocks (configurable), in any connected shape – also round. A door starts with a hinge placed against a block; extensions join it in its plane, also when placed against a wall or the floor next to it. Refused placements say why.
- **Swinging doors**: right-click any block of a door with an empty hand, or give it a redstone signal. The whole door swings a quarter turn around its hinge, animated, and its blocks really move: the open door has collision where it stands, its old place is free. It only needs free space where it ends up.
- **Two wings**: a second hinge on the opposite side makes the door open in the middle; with an odd width the middle block is split (hinge – extension – hinge opens into two wings of 1.5 blocks).
- **Garage doors and drawbridges**: hinges at the top or bottom edge make doors that swing up or down.
- **Door skins**: one skin per door block, used on both sides. Besides full blocks, door blocks accept doors, trapdoors, glass panes and iron bars (tag `yacc:door_skins` and the new setting `doorSkins`). A door skin shows its lower half on the bottom row and its upper half above; rotating its texture cycles through the rotations of both halves. See-through skins stay see-through.
- The dialog (or a wrench while sneaking) turns the whole door around its hinge, if there is space.
- **Recipes**: three door blocks per alloy in the stonecutter.

## 0.1.0

The first version: roofs.

- **Roofs in three pitches**: the 45° roof, the steep roof (1:2, a lower and an upper half on top of each other) and the wide roof (2:1, a lower and an upper half next to each other). All of them form inner and outer corners like stairs, can be placed upside down and waterlogged.
- **Mixed corners**: the parts at the eaves of different roof types form corners with each other, e.g. a steep roof against a 45° roof.
- **Top roofs**: caps for roofs of odd width in all three pitches. They take their shape from the roofs that lead up to them: ridge, hip end, pyramid, L corner, T junction and crossing.
- **Roof with window**: a skylight for 45° roofs: a diagonal pane with a frame as thick as a door around any glass or glass pane. It lets light through.
- **Shingled roofs**: every roof block also comes shingled, with two rows of overlapping tiles per block and raised hips on outer corners.
- **Skins**: every roof has the skins slope, bottom and side. Right-click a face with a block to put it on that face, or open the dialog with shift-right-click and an empty hand. Textures turn with shift-left-click, any wrench, or in the dialog, which also switches between the side and the top texture of the skin (e.g. bark or end grain). Glowing skins emit light.
- Empty skins are see-through wireframes of metal scaffolding.
- **Recipes**: cut granite alloy or stone alloy (or Create's andesite alloy, if Create is installed) in a stonecutter: two roof blocks per alloy. A wrench, alloys and copper nuggets for Minecraft 1.21.1.
- **Configuration** in `config/yacc.properties`: skins allowed and forbidden in addition to the rules of the mod, light from skins, and switches for the wrench and the alloys.
