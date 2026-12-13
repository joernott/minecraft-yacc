# yacc – yet another copycat

yacc (**Y**et **A**nother **C**opy**C**at) is another copycat mod for Minecraft. It is inspired by the copycat blocks of the original Create mod, by [Macaw's Roofs](https://modrinth.com/mod/macaws-roofs), [Create: More Copycats](https://github.com/Bennyboy1695/Create-More-Copycats), its successor [Copycats+](https://github.com/copycats-plus/copycats) and countless others like Create: Extra Copycats, Create: Copyfoxes, [Copycats+ Additions](https://github.com/Agent772/create-copycat-plus-additions) and more. These mods are only inspiration. No code or assets are taken from them.

The mod was developed first for NeoForge and Minecraft 1.21.1; since 0.4.0 it is also available for Fabric (with Fabric API), since 0.5.0 for Minecraft 1.21.1, 1.21.11, 26.1.2, 26.2 and 26.3. It is standalone and does not rely on other mods being present. If Create is installed, its andesite alloy can be used in the recipes (see [Recipes](#recipes)).

The purpose of this mod is to provide more skinnable blocks to build with, starting with roof blocks similar in shape to the ones of Macaw's Roofs. Version 0.6.0 adds a lightning rod, anchors on roofs, weather vanes, hinge styles and separate skins for all faces (see the [concept review for 0.6.0](concept_review_0.6.md)).

  - Mod ID `yacc`, package `de.joernott.yacc`, license BSD 3-Clause.
  - Published on Modrinth and CurseForge, environment "client and server".
  - Languages: English (`en_us`) and German (`de_de`).

## Skins

Every block of this mod is a copycat: it has one or more **skin slots**, and each slot holds a block item (the camouflage block) whose texture is shown on the faces that belong to that slot.

### Slots and the link (0.6.0)

  - Every face and every special part of a block has its own slot: roofs **slope, bottom, back, left, right**, the **ridge** tiles of shingled roofs and the **anchor**; the window roof also **glass**; doors **front, back, edge** and **hinge**; the filter block its six faces **top, bottom, north, south, west, east**; the lightning rod **rod** and **knob**; weather vanes **rod** and **figure**.
  - The dialog has a **link** button above the slots, with two chain links. While it is on, only the first slot is used: its skin covers all faces, and the other slots are greyed out. It is on for new blocks, so the first skin covers the whole block. When it is switched off, the other slots start empty and each face can get its own skin; when it is switched on again, their items go back to the player.
  - Right-clicking a face with a block puts it into the first slot while the block is linked, otherwise into the slot of that face. Texture rotation and the alternate texture are set per slot.
  - Blocks from worlds of 0.5.0 load with the link off; the side skin of roofs covers back, left and right.
  - **Off hand:** when a yacc block is placed while the off hand holds a block that is allowed as a skin, one item of that block becomes the skin of the first slot (linked). It is taken from the main inventory first (from the last slot, so the hotbar comes last) and only then from the off hand. Nothing is used in creative mode. A door block without a block in the off hand takes the first skin of the door it joins, using one item of it from the player (nothing in creative mode).

### Applying and removing skins

  - **Dialog:** shift-right-clicking a yacc block with an empty hand opens a dialog. It shows one slot per skin with its name (e.g. slope, bottom, side). Block items can be put in or taken out. The dialog also sets the block's rotation (its `facing` property). Per slot it sets the texture rotation and which texture of the skin block is used (its side or its top texture, e.g. the bark or the end grain of a log).
  - **Right-click with a block:** right-clicking a face with a block item puts one item of that block into the slot of the clicked face. A face that already shows a skin is left alone (0.7.0): the click is then used normally, e.g. the block in the hand is placed, so that a skinned block is not reskinned by accident. Skins are replaced in the dialog or with the paintbrush.
  - **Rotating a texture:** shift-left-clicking a face with an empty hand rotates the texture of that face by 90°. A block cannot be broken this way. To break it, release sneak or hold any item.
  - **Wrench:** any wrench works with yacc blocks, i.e. every item in the tag `c:tools/wrench`, including the wrenches of other mods. Right-clicking a face with a wrench rotates its texture. Shift-right-clicking with a wrench rotates the block (`facing`). yacc adds its own wrench, which can be turned off in the configuration (it then has no recipe and is not shown in the creative tab).

### Allowed skins

  - Blocks whose model is a full cube and that have no block entity.
  - Glass slots (window roof) also accept glass panes, and door slots accept more blocks (see [Door skins](#door-skins)).
  - Modpacks can change the list with the block tags `yacc:skin_whitelist` and `yacc:skin_blacklist`, and players can do the same with the configuration options `skinWhitelist` and `skinBlacklist` (block IDs and `#tags`). This way, no other mod's author has to support yacc.

### Behaviour of skins

  - Only the look of a skin block is copied (texture, tint like grass and leaves), not its behaviour. A slime block skin doesn't bounce, and a redstone block skin gives no signal.
  - The exception is light: a yacc block emits the light level of its brightest skin. This can be turned off in the configuration.
  - When a yacc block is broken, it drops itself and all its skin items.
  - Ctrl + pick block in creative mode keeps the skins on the picked item.
  - An empty slot shows a see-through wireframe of metal scaffolding, like the copycats of Create. A block hides the faces of its neighbours and blocks light by its shape only while all its skins are opaque and none glows; otherwise it is *clear*, like glass (block state `clear`, task 13.12). Minecraft remembers hidden faces per pair of block states, not per position, so this must be part of the state. Faces of a yacc block against the full face of an opaque neighbour are never drawn, so they don't flicker.

### Connected textures (0.7.0)

Some mods give blocks textures that connect to their neighbours, like the casings and the framed glass of Create, or the blocks of mods that use Fusion (Rechiseled, Rechiseled: Create, Connected Glass): next to each other, the blocks share one frame. A roof with such a skin connects too, on NeoForge and Fabric, in all versions of Minecraft:

  - The faces show the texture that the model of the skin block gives at the place of the roof, as if the roofs around it were blocks of their skins. yacc draws nothing itself: a skin without connected textures looks as before.
  - Only roofs (also top roofs) at the same height count as neighbours, in all eight directions; the blocks above and below and ordinary blocks next to the roof are treated as not connected. So the skin connects along a row of roofs and on the walls of a row, but not from one row of a slope to the next, which lies one block higher.
  - Towards the models of other blocks a roof appears as the skin it shows on that side (the slope from above and from the low side, the back from the high side, and so on), so the roofs connect to each other when they show the same skin there.
  - Technically: roofs answer `getAppearance` (the block extension of NeoForge and of the Fabric API, which Create and Fusion ask on both loaders) with their skin. The model asks the model of the skin for its quads at the position, in a view of the world with only the roofs at the same height, and compares them with the quads of the skin on its own; where they differ, the faces take their texture from them.
  - The model of a skin draws a side of the block as one quad (Create) or as several: Fusion draws every side in four quarters, each with its own part of a texture. Each quad becomes a *piece*: a rectangle of the side and the place on the texture atlas every point of it shows. The faces of the roof are cut along the borders of the pieces (`UvClip` in `core`), so a slope shows the four quarters like the top of a block does.
  - The quads at a position come from different interfaces: NeoForge 1.21.1 `getModelData` and `getQuads`; NeoForge since 1.21.11 `collectParts(level, pos, ...)`; Fabric the renderer API (`emitBlockQuads`, since 1.21.11 `emitQuads`) into a mesh of yacc's own. On NeoForge 1.21.11 the layer of a skin (solid, cutout, translucent) is asked the same way, since Fusion's models name it only there.
  - Tested with `-Pfusion` (Fusion 1.3.17, Rechiseled 1.2.6, Connected Glass 1.1.14 from the Modrinth Maven, development runs only) and `contrib/rendercheck/fusion.txt`; with Create (`-Pcreate`, NeoForge 1.21.1 only) and `contrib/rendercheck/create.txt`. Rechiseled: Create exists for NeoForge 1.21.1 only; its blocks use the same models of Fusion as those of Rechiseled.
  - Not yet: other yacc blocks and connections between the rows of a slope (open questions of the review of 2026-12-13). A skin whose texture is rotated in the dialog connects with the rotated pieces, which fit only by chance.

## Roof blocks

A roof block has three skins: **slope**, **bottom** and **side**. The side skin covers both triangular sides and the vertical back face. The number of skins doesn't depend on the shape of the block, so inner and outer corners use the slope skin for both slopes.

The roof blocks are:

  - **Roof:** 45° slope, 1:1 ratio (one block forward and one block up or down).
  - **Roof with window:** a skylight that fits into a 45° roof: only a diagonal pane under the slope, with a frame as thick and as wide as a door (3/16 block) around the glass. Apart from the edges of the frame, it has no sides and no back. It has an additional **glass** skin for the window, which accepts glass, stained glass, tinted glass and panes. The glass is rendered translucent and lets light through.
  - **Top roof:** two, three or four 45° slopes meeting in the middle. It finishes a roof with an odd width (see [Shape of top roofs](#shape-of-top-roofs)).
  - **Steep roof, lower half:** the bottom part of a roof where two blocks on top of each other form the slope (1:2 ratio). The slope rises from the front edge to the top of the block at half depth. Behind that, the block is full.
  - **Steep roof, upper half:** the second block of the 1:2 slope, from half depth to the back edge.
  - **Steep top roof:** like the top roof, it finishes a steep roof of odd width.
  - **Wide roof, lower half:** the lower part of a 2:1 slope. It fills the bottom of a block, with its slope rising up to half slab height.
  - **Wide roof, upper half:** the second part. It fills the rest of the slope from half slab height to full block height.
  - **Wide top roof:** finishes a wide roof of odd width.

### Anchor (0.6.0)

Every roof block can have an **anchor**: a box of 4 × 4 pixels (the size of the knob of a lightning rod) in the middle of the block, from the roof surface up to the top of the block, or down to its bottom when the roof is upside down. A lightning rod or a weather vane can stand on it, and a lamp can hang from it. It is switched on in the dialog (block state `anchor`), has collision, and has its own slot. The window roof has none, because its glass is in the middle. Top roofs whose slopes would meet above the box end in its square top.

### Shingled roofs

Every roof block above (except the roof with window) also comes in a **shingled** version: the slope is covered by two rows of overlapping tiles per block, like the roofs of Macaw's Roofs. Each row starts 2/16 block above the slope at its lower edge, so that the edges of the rows are visible. The edges always show the side texture of the slope skin, a bit darker, so that they stand out. On outer corners, ridge tiles cover the crease where the two slopes meet, like on a real roof: half cylinders lying on the shingles, one per row, two per block. Each tile is a little wider at its lower end and reaches over the tile below; the first tile of a block starts at the block boundary, wider than the end of the ridge below, so that it looks like it overlaps it. Shingled top roofs have ridge tiles on their hips and on every ridge that falls to both sides, so that the ridges of neighbouring top roofs continue each other. The ridge tiles are lit evenly: Minecraft's smooth lighting gets faces wrong that reach beyond their block. The ridge tiles are only drawn; walking on the roof follows the shingles. Top roofs have one row of tiles on each slope. Shingled and plain roofs belong to the same families: they form corners with each other and lead up to the same top roofs.

**Roofs of even width** (0.7.0) have no top roofs: their two highest rows of blocks meet back to back. Two blocks of the same shingled roof block, the same way up, whose high sides meet carry a ridge along that edge: each block draws the half of the tiles on its side, with its own ridge skin, two tiles per block like the ridges of top roofs. An inner corner is high on two sides and carries a ridge on each side that meets such a roof, so the ridges of an L-shaped roof join. All roofs whose slope still rises at the high side do this (45° roof, upper half of the steep roof, both halves of the wide roof), not the lower half of the steep roof, which is flat at the top. There is no block state for it: the block looks at its neighbour when it is drawn or clicked (its *context*). As with stairs, a roof forms a corner only with a roof behind or in front of it that faces across, so the corners of a top layer of two rows are placed like a pinwheel.

### Placement

  - Roof blocks are placed like stairs: `facing` follows the player's view, and `half` is `top` (upside down) when the player clicks the bottom face of a block or the upper half of a side face. Upside-down roofs are used for overhangs and ceilings.
  - All roof blocks can be waterlogged.

### Corners

When a roof block is placed in a corner, it changes to the matching inner or outer corner, like stairs do. The corner is the block state `shape` (`straight`, `inner_left`, `inner_right`, `outer_left`, `outer_right`) of each roof block, so each roof type has a single item.

Corners also work where **different roof types** meet, e.g. a steep roof against a 45° roof, or a 45° roof against a wide roof. Current roof mods lack this, so mixed corners are part of the first release.

Every roof block has a height profile along its slope: the 45° roof rises from 0 to 1, the lower half of the steep roof reaches 1 at half depth, its upper half starts there, the lower half of the wide roof rises to 0.5 and its upper half from 0.5 to 1. A corner joins the profile of the block with the profile of the roof on the other side of the corner: an outer corner is the lower of both, an inner corner the higher. The block state property `partner` stores the other profile.

| Blocks | Corners with |
|---|---|
| Roof, steep roof lower half, wide roof lower half (and the roof with window as a neighbour) | each other: the parts at the eaves of all roof types form mixed corners |
| Steep roof upper half | only steep roof upper halves |
| Wide roof upper half | only wide roof upper halves |

Upper halves form no mixed corners: they start above the eaves, so they never meet a roof of another type at the same height in a corner.

### Shape of top roofs

A top roof is the cap of a roof of odd width. It slopes down only to the roofs that lead up to it: each of its four sides **slopes** down, and each of its corners is **low** where a roof rises only to that corner (like the inner corner of an L-shaped roof). Everywhere else the cap stays at the height of its ridge. One rule gives all shapes:

| Sloped sides | Low corners | Shape | Use |
|---|---|---|---|
| 2 opposite | | ridge (^ shaped) | the ridge of a gable roof |
| 3 | | hip end | the end of a ridge where it meets a hip |
| 4 | | pyramid | the top of a pyramid roof |
| 2 neighbouring | the one opposite | ridge corner | an L-shaped ridge |
| 1 | the two opposite | T junction | three ridges meet |
| none | all four | crossing | four ridges meet |
| 2 opposite | | one-sided ridge | a roof with tiles on one side only: the side without tiles slopes, too, so the ridge stays |

A side slopes if a roof of the same pitch rises along the whole side facing the cap: a straight roof whose high side faces the cap, or an inner corner, which is high on two sides. A corner is low if a roof rises only to that corner: an inner corner or a straight roof diagonally below the cap, or an outer corner. A side without a roof slopes, too, if no cap next to it continues the ridge in that direction and either a roof leads up on the opposite side or a cap next to the cap continues the ridge across that side: a roof with tiles on one side only keeps its ridge, also in the corner of an L. The corner between two neighbouring caps is low, as their ridges meet there. If nothing leads up to the cap, it slopes to every side without a cap next to it: a lone cap is a pyramid, a row of caps a ridge with hipped ends. The roofs are looked for here:

  1. **Neighbours at the same height:** roofs next to the cap whose high side ends below the top of the block. This happens with wide roofs, whose lower half ends at half height: the cap of an odd-width wide roof sits at the same height as the lower halves and starts at half height.
  2. **Neighbours below (or above):** otherwise the roofs around the block below the cap (for an upside-down cap: above it). A 45° roof reaches the full height of its block at its high side, so its cap always sits one block higher, surrounded by air: a 3 blocks wide roof has roofs on both sides at height y, a full block in the middle at y and the cap above it at y + 1.

The cap continues the pitch of its roofs: the 45° cap is half a block high in the middle, the steep cap a full block, the wide cap a quarter block. Its shape is updated whenever one of these roofs is placed, removed or turned.

### Collision

Collision shapes in Minecraft consist of boxes, so slopes can only be approximated. Since 0.7.0 the hit boxes (collision and outline) of roofs are made of cells of half a block, like stairs and slabs: a cell is solid if the roof fills at least a fifth of it.

| Roof | Hit boxes |
|---|---|
| 45° roof, roof with window | A stair |
| Wide roof | Lower half: a slab; upper half: a full block |
| Steep roof | Lower half: a full block; upper half: a vertical slab at the high side |
| Top roofs | 45° and wide: a slab (the raised wide cap: a full block); steep: a full block, the steep pyramid a slab |
| Corners | The cells that the corner fills to a fifth, e.g. the corner stairs for the 45° roof |

  - Players can walk up 45° roofs and wide roofs (steps of half a block, step height 0.6). Steep roofs cannot be walked up.
  - On the lower half of a wide roof one stands up to half a block above the visible slope. Blocks placed on a roof (torches, carpets) stand on its hit box, not on the slope; anchors remain the way to put something onto the slope.
  - The outline shows the hit boxes, not the slope. A click is assigned to the face of the roof that is nearest to the clicked point. Small parts of a roof can reach out of the hit boxes (the tip of a steep pyramid); they can't be clicked there.
  - Light and hidden faces of neighbours follow the real shape in steps of 1/8 block, separately from the hit boxes: a cell counts as soon as the roof reaches into it in the middle of its column.
  - No mobs spawn on roofs.

The reason is the number of block states (see "Block states" below): Minecraft computes the shape of every side and the sturdiness of every block state from its hit boxes when it starts. Before 0.7.0 the hit boxes followed the slopes in steps of 1/8 block, with up to 36 boxes per block.

### Block states

Every combination of the properties of a block is a block state, and Minecraft builds all of them when it starts, on servers and clients. yacc therefore keeps in the block state only what cannot be avoided (0.7.0: 22,832 states instead of 87,696):

  - **Top roofs** have one property `form` for the sides they slope to and their low corners: 47 forms, because a corner can only be low between two sides that don't slope. Until 0.6.0 these were eight boolean properties (256 combinations). The form follows from the roofs around the cap, so a cap saved by an older version takes it from them again when it is loaded (its block entity has no `format` yet and asks for a tick).
  - **Roofs** know the profile of the roof on the other side of a corner (`partner`) only if they are at the eaves (45° roof, lower halves), with the three profiles they can meet; upper halves only form corners with their own kind. The roof with window never forms a corner and has no anchor, so it has neither `shape`, `partner` nor `anchor`. The names and values that remain are those of 0.6.0, so older worlds load unchanged.
  - What a block takes from its neighbours only for its look is not a block state at all, like the ridge between two shingled roofs back to back.
  - The boxes of a state are computed without its faces; the faces follow when a block is first drawn or clicked. All models share one cache for their quads.
  - **Doors** have 6,528 states instead of 20,736. Whether a door block is in the bottom row of its door (door skins show their lower half there) follows from the block below, and the hinge style an extension shows is that of the hinge in its line: both are asked when the block is drawn. The hinge style of a door is a property of its hinge blocks only; changing it redraws the whole door. Open doors (`open`, `wing`, `part`), the knuckles and `powered` stay in the state: the open doors of saved worlds need them, and the knuckles are passed along a line of blocks by Minecraft's neighbour updates. No migration is needed; doors of 0.6.0 keep their look.

## Scalable door

The scalable door is a multiblock structure made of **hinge blocks** and **extension blocks**. A door can be a single block. Each door block is 3/16 of a block thick, like vanilla doors.

### Building a door

  - The first block placed against another block must be a hinge block.
  - Extension blocks can only be placed next to an existing door block, in the plane of the door. All extension blocks that are placed against an existing door block join that door structure.
  - A door has at most two hinges, on opposite sides of the door (east and west, north and south, top and bottom). If a second hinge is placed, the door opens in the middle between the two hinges.
  - The door doesn't have to be a rectangle. Any connected shape in one plane is allowed, so "round doors" like a giant Hobbit door can be built. A hinge must be on the outermost row or column of the door on its side. The maximum size is configurable (default 16 × 16).
  - Hinges at the top or bottom edge make doors that swing up (garage door) or down (drawbridge).
  - `facing` is a property of the whole door. Changing it in the dialog of one door block rotates the whole door, if there is space for it.
  - If a hinge is broken, the door stays in one piece as long as one hinge remains. If the last hinge is broken, the extension blocks remain but the door cannot open until a new hinge is placed at its edge.

How the mod implements this (sprint 10):

  - A door is not stored anywhere. It consists of all door blocks with the same `facing` that are connected in the plane of the door (sharing an edge), and is found again from the block states when it is needed. Placing a block between two doors joins them, breaking a block can split a door, and the world saves doors without extra data.
  - The panel lies at the back of the block, opposite its `facing`, like vanilla doors. A hinge has two small knuckles on the front of its panel at its **hinge edge** (left, right, bottom or top, seen from the front), where the axis of the door lies.
  - A hinge placed against another block has its hinge edge on the side of that block. A new door faces the player; if the player looks along the wall the hinge is placed against, it faces clockwise of that side. A hinge placed against a door block has its hinge edge on the outer side, away from the door.
  - A block is only placed if the door stays valid; otherwise the player gets a message saying why (no hinge to start with, not in the plane, too many hinges, hinges not opposite, a hinge not at the edge, too large).
  - Changing the `facing` in the dialog (or with a wrench while sneaking) turns the whole door a quarter turn clockwise around the vertical axis through its first hinge (or through the clicked block, if the door has no hinge), with the skins. It only turns if all positions it turns to are free.
  - An extension placed against any block joins a closed door block next to it in the plane of that door (task 11.8), so gaps next to a hinge can be filled by clicking the wall or the floor.

How doors open (sprint 11):

  - Every wing swings a quarter turn forwards (towards the side the door faces) around the axis at its hinge edge, which runs along the middle of the panel. A block at the distance k from the axis ends up in the block k in front of the hinge column (or row), with its panel at the side of the hinge edge: the open door is the closed door turned exactly. The hinge column stays where it is.
  - The blocks really move: the open door has collision at its open positions, and its closed positions are free. Open blocks keep the `facing` of the closed door and store the hinge edge of their wing and whether they are open; closing finds the closed positions again from them.
  - A door with two hinges opens into two wings that meet in the middle. With an odd width, the middle block is split: each wing takes the half next to it, the half panels lie in the back half of their blocks. The left (or bottom) wing owns the split block; the other half is a copy that drops nothing, so splitting creates no items. When the door closes, the halves join again.
  - A door only opens if its open positions are free, and only closes if its closed positions are free; otherwise the player gets a message. The space it passes on its way is not checked (task 11.9): the corners of irregular and round doors pass the corners of the walls around them. Entities in the open panels are pushed out of them.
  - Redstone: a signal at any block of a closed door opens it. When the signal at its blocks (open or closed positions) ends, it closes again; the open door checks this every half second, since its closed positions are empty.
  - Open blocks keep the texture of their closed position: every corner of an open panel takes its texture from the point it was at in the closed door (task 13.11), so a drawbridge of logs shows the bark when it is open, too.
  - The client draws the moving blocks with a block entity renderer, turned around the axis of their wing, for half a second; meanwhile their static models are hidden.
  - An open door cannot be turned in the dialog or extended; close it first.

### Opening a door

  - A door is opened and closed by right-clicking any of its blocks with an empty hand, or by a redstone signal at any of its blocks. There is no lock.
  - The whole door swings around the axis of its hinge like one giant door. The movement is animated.
  - A door only opens if the space it swings through is free. A blocked door does not open, and the player gets a message.
  - A door with two hinges opens into two wings. If the door has an odd width, the middle block is split. Example: hinge – extension – hinge (heh) is a door three blocks wide that opens into two wings of 1.5 blocks each.

### Door skins

  - Each door block has one skin slot, which is used for both sides of the block. Shift-right-clicking with an empty hand opens a dialog where the slot can be filled or emptied, and the `facing` of the door can be changed.
  - Door blocks accept full blocks, doors, trapdoors, glass panes, iron bars and similar blocks (tag `yacc:door_skins`, configurable like the other skin lists).
  - For a door skin, the lower half of the door texture is shown on the bottom row of the door, and the upper half on all rows above. "Rotating" the texture of a door block (shift-left-click or wrench) cycles through the upper and lower door texture as well as the rotations.
  - Trapdoors, panes and iron bars show their own texture. The shape of the door block stays a solid 3/16 panel. See-through skins are rendered with cutout transparency.

### Hinges (0.6.0)

  - The hinges of a door have their own slot **hinge**, which the link doesn't cover (like glass). While it is empty, they show a dark iron texture of yacc.
  - The dialog of a hinge block sets the **hinge style** of the whole door: **none**, **small** (two knuckles, the default) or **large** (two bands of 12 × 2 pixels, 3/4 of the block wide, on the front of the panel at the hinge edge; vertical on garage doors and drawbridges). Extensions in line with a hinge show them too.

## Lightning rod (0.6.0)

A copycat of Minecraft's lightning rod, with its shape: a rod of 2 × 2 pixels and 12 pixels length with a knob of 4 × 4 × 4 pixels at the tip. It is placed on any face of a block and points away from it, and it can be waterlogged. During a thunderstorm it attracts lightning that strikes within 128 blocks, like Minecraft's rod, and gives a redstone signal for 8 ticks when it is struck. It doesn't oxidize. Slots: **rod** and **knob**. Recipe: one rod per alloy in the stonecutter.

## Weather vanes (0.6.0)

A weather vane is the rod of the lightning rod without the knob, standing upright on a block, with a figure at its top that is 1 pixel thick and fills the width of the block, the rod going through it (task 23.3): a **cross** (the rod crossed by a horizontal beam), a **crescent** opening diagonally upwards, an **eight-pointed star**, or the side view of an animal: **rooster, cow, pig, sheep, horse, wolf, cat, fox, rabbit, fish**, a filled **circle**, the outlines of a **pentagram** and a **star of David** (lines of one pixel; lines of two made them unrecognizable), or the head of a **creeper** with holes for its eyes and mouth and a line along its bottom that joins it to the rod. The animals are the side views of Minecraft's models, scaled to the block. The rod ends at the top of the first part of the figure it reaches (in the lower band of the crescent, on the back of an animal); only the cross is crossed by the full rod (task 30.1). The whole figure can be clicked, e.g. to give it a skin, but only the rod has collision (task 31.3). Each figure is its own item (cut in the stonecutter); the dialog can change it. Weather vanes face one of the four directions; they don't turn with the wind and don't attract lightning. Slots: **rod** and **figure**. The **weather vane pole** is the bare rod over the full height of a block: stacked on each other, poles carry a weather vane several blocks high. Empty rods and figures are solid dark iron.

## Paintbrush (0.6.0)

The paintbrush is a thick square brush that copies the camouflage of one block to others ([concept review of the paintbrush](concept_review_0.7.md)). It carries the skin of every slot with its texture rotation and alternate texture, and the link state; it never changes the shape of a block (facing, hinge style, anchor, figure).

  - **Pick up:** right-clicking a yacc block loads its camouflage into the brush. Right-clicking any other block that is allowed as a skin loads that block as the skin of all faces (linked), like an eyedropper. A block without skins makes the brush neutral.
  - **Paint:** left-clicking a yacc block with the brush paints it and never breaks it. Slots with the same name are copied; a slot the brush has no value for gets its first skin if the brush is linked, and stays as it is if not. The skins are taken from the inventory (the off hand last); replaced skins go back into it (or drop if it is full). Slots that can't be paid keep their skin, and a message names what was missing. In creative mode nothing is taken or given back.
  - **Neutral brush:** its bristles are white. Painting with it removes all skins (back into the inventory), resets rotations and alternate textures and links the block.
  - **Off hand:** a block placed with a (not neutral) brush in the off hand is painted like with a left-click; the brush wins over the rule that a block in the off hand becomes the skin.
  - **Fill:** sneaking while left-clicking paints the clicked block and all blocks of the same kind connected to it face to face, at most `brushFloodLimit` blocks. The fill paints only blocks without any skin and passes the others, also the clicked one (0.7.0): a finished roof next to a new one keeps its look, and a plain left-click still repaints a single block. If all connected blocks have a skin, a message says so. The clean brush cleans all connected blocks. Kinds: roofs, doors, filter blocks, lightning rods, weather vanes (with poles).
  - **Reset:** shift-right-clicking with the brush makes it neutral.
  - The bristles show the average color of the first skin; the tooltip lists the skins. Painting makes a brushing sound and particles of the first skin.
  - Recipe: white wool over a yacc alloy over a stick. The brush doesn't stack and doesn't wear out.
  - **Create** (NeoForge 1.21.1, optional): the brush also picks up the material of Create's copycats (and of mods built on them, like Copycats+) and paints them with its first skin, if Create accepts it as material; the item is taken from the inventory and the old one given back. A clean brush removes the material. Sneaking fills connected Create copycats, only those without a material.

## Elevator (0.6.0)

A full block with six face slots like the filter block ([concept review](concept_review_elevator.md)). A player standing on an elevator who **jumps** is teleported onto the next elevator above, one who starts to **crouch** onto the next elevator below, in the same column, without a limit of distance. Elevators where the player doesn't fit (two free blocks, or the height of the mount and its rider) are skipped. Without a target, jumping and crouching work normally. The player lands at the same position within the block, with the same view direction and without fall speed; a cooldown of 10 ticks prevents chains while the key is held, and a soft teleport sound plays at both ends.

  - **Mounts:** a player riding a mount that stands on an elevator takes it along: the mount's jump goes up, crouching goes down (the mount is teleported first; Minecraft then lets the player get off).
  - **Look:** without camouflage, the bare look of the filter block with an up/down arrow in the middle of each side; a side with a skin shows only the skin.
  - The client notices the jump or crouch and asks the server, which checks that the player stands on an elevator.
  - Recipe: one elevator per alloy in the stonecutter.

## Anchor slab (0.6.0)

A bottom or top slab, placed like Minecraft's slabs, with the anchor of the roofs in its middle: a box of 4 × 4 pixels from the top of the bottom slab up to the top of the block, for a lightning rod or weather vane, or from the bottom of the top slab down to the bottom of the block, for a lantern. Slots: **top, bottom, side** and **anchor**. Waterloggable; two anchor slabs per alloy in the stonecutter.

## Filter block

The filter block is a full block with one skin. In addition, it is either intangible (passable) or unpassable for specific entities. Shapes other than the full block (slabs, stairs, panes) may follow later.

### Settings

Shift-right-clicking a filter block with an empty hand opens its dialog. It sets:

  - the skin,
  - the **mode**: the entities that match the filter are blocked (all others pass), or they pass (all others are blocked),
  - the **entity list**: entity types (e.g. cow, zombie) and players by name,
  - the **categories**, in two groups:
    - kind: `player`, `hostile`, `neutral`, `friendly`, `projectile`, `item`, `vehicle`,
    - age: `child`, `adult`,
  - **redstone inversion**: when set, the behaviour of the block is inverted while it is powered by redstone.

Only the player who placed the block (its owner) and operators can change the settings.

### Matching

An entity matches the filter if all of these are true (AND):

  - the entity list is empty, or the entity is of one of the listed types (or is one of the listed players),
  - no kind is selected, or the entity is of one of the selected kinds,
  - no age is selected, or the entity has one of the selected ages.

Within a group, any selected value is enough. This allows filtering only baby cows (entity list: cow, age: child) or only baby zombies (entity list: zombie, age: child).

### Behaviour

  - Mobs always treat the filter block as a solid block when they find their path. They don't know that they could pass. The block serves as a trap or an obstacle.
  - The block blocks light like its skin block.
  - A player inside a filter block doesn't get the suffocation overlay.

How the mod implements this (sprint 13):

  - The collision shape of the block depends on the entity: empty if it may pass, a full block otherwise. Without an entity (pathfinding, `CollisionContext.empty()`) it is always full, and the block is not pathfindable. Projectiles, items and vehicles collide like any entity.
  - Kinds: players are `player`; `Enemy` mobs are `hostile`, `NeutralMob`s `neutral` (an enderman is both); projectiles, item entities and vehicles (boats, minecarts) have their kind; all other living entities (animals, villagers, golems) are `friendly`. Living entities are a `child` or an `adult`; other entities have no age and never match an age.
  - The entity list is one text field: entries with a namespace or that name a Minecraft entity type (`cow`) are entity types, the others player names (compared without case).
  - The settings are part of the block entity and go to every client, which predicts the movement of its player with them.
  - The settings are in the dialog of the block, next to its skin slot (task 13.10): "Block" or "Pass", "Redstone inverts", the entity list, kinds and ages (two buttons per row, green when selected), and "All connected blocks", which applies every change to all filter blocks connected to this one (sharing a face) that the player may change. Every change is saved at once, the entity list when the dialog closes or Enter is pressed. Players who may not change the settings see them read-only; the server checks again.
  - Two filter blocks next to each other draw no faces between them, like glass.
  - A redstone signal sets the property `powered`; with "redstone inverts the filter", the block does the opposite while it is powered.
  - Light: the block passes light like its skin block; an empty block lets all light through.

## Recipes

The recipes follow the copycats of Create: an **alloy** is cut in a stonecutter into the yacc block of choice.

  - **Andesite alloy:** if Create is installed, its andesite alloy can be cut into all yacc blocks.
  - **Granite alloy:** yacc's own alloy. Crafted shapelessly from two copper nuggets and two granite blocks.
  - **Stone alloy:** yacc's own alloy. Crafted shapelessly from two smooth stone and two iron nuggets.

Cutting one alloy yields:

| Result | Count |
|---|---|
| Every roof block | 2 |
| Every door block (hinge, extension) | 3 |
| Filter block | 1 |

Granite alloy and stone alloy can be turned off in the configuration (they then have no recipe and are not shown in the creative tab).

Copper nuggets are part of vanilla Minecraft only from 1.21.9 on. For older versions, yacc adds a copper nugget (9 from a copper ingot and back). The recipes use the tag `c:nuggets/copper`, so the copper nuggets of other mods work too.

## Configuration

| Option | Default | Meaning |
|---|---|---|
| `skinWhitelist` | empty | Additional blocks (IDs or `#tags`) allowed as skins |
| `skinBlacklist` | empty | Blocks (IDs or `#tags`) not allowed as skins |
| `lightFromSkins` | true | yacc blocks emit the light of their brightest skin |
| `enableWrench` | true | The yacc wrench has a recipe and is shown in the creative tab |
| `enableGraniteAlloy` | true | Granite alloy has a recipe and is shown in the creative tab |
| `enableStoneAlloy` | true | Stone alloy has a recipe and is shown in the creative tab |
| `maxDoorSize` | 16 | Maximum width and height of a door in blocks |
| `brushFloodLimit` | 256 | Maximum number of blocks the paintbrush fills with one sneaking left-click |
