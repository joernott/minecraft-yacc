# Concept review: ridges of even roofs, skinned blocks, connected textures, performance

Review of the prompt of 2026-12-13 for version 0.7.0. It has four parts: a ridge on shingled roofs of even width, skinned blocks that keep their skin, connected textures, and the performance of the mod. The proposals below are implemented in sprints 34–37 of the [implementation plan](implementation_plan.md); the questions at the end are open.

## 1 Ridges on roofs of even width

A roof of odd width ends in a row of top roofs, and shingled top roofs carry ridge tiles. A roof of even width has no top roofs: its two highest rows of roof blocks meet back to back, and nothing covers the edge between them. On a hipped roof the ridge tiles of the hips run up to the top and end there.

| # | Question | Proposal |
|---|---|---|
| E1 | Which blocks form a ridge? | Two blocks of the *same* shingled roof block, the same way up, whose high sides meet. An inner corner is high on two sides and can carry two ridges (where two ridges of an L-shaped roof meet). |
| E2 | Which roof types? | All whose slope still rises at the high side: 45° roof, upper half of the steep roof, both halves of the wide roof (two lower halves meet at half height). Not the lower half of the steep roof: it is flat at the top, two of them form a plateau. |
| E3 | Who draws the ridge? | Each of the two blocks draws the half on its side of the edge, with its own ridge skin. The tiles look like those of top roofs: two per block, each wider at its western or northern end. |
| E4 | A block state? | No. The block looks at its neighbour when it is drawn (and when it is clicked, so the ridge can be clicked to give it a skin). A new block state would have doubled the states of the shingled roofs, against part 4. |

How even roofs are built: a roof forms a corner only with a roof behind or in front of it that faces across (like stairs). The corners of a top layer of two rows are therefore placed like a pinwheel, each block facing the next one.

## 2 Skinned blocks keep their skin

| # | Question | Proposal |
|---|---|---|
| K1 | Right-click with a block on a face that shows a skin | Nothing is changed; the click is used normally, so the block in the hand is placed against the roof. A face without a skin still takes the block as skin. This is decided per face: on a block whose link is off, an empty face can be skinned while the others keep theirs. |
| K2 | How is a skin replaced then? | In the dialog, with the paintbrush (left-click), or by taking the skin out first. |
| K3 | Sneak + left-click with the brush (fill) | Paints only the connected blocks that have no skin at all. Blocks with a skin are passed (the fill goes on behind them) but not changed; this includes the clicked block. |
| K4 | Left-click with the brush | Unchanged: it repaints the clicked block. |
| K5 | The clean (white) brush | Its fill still removes the skins of all connected blocks: removing is not reskinning, and there would be no other way to clean a whole roof. |
| K6 | Copycats of Create | The same rule: the fill only paints copycats without a material. |

## 3 Connected textures

Minecraft itself has no connected textures. Blocks of other mods have them (Create's casings, framed glass and layered stone; resource packs with Fusion or Continuity): their model looks at the neighbours and picks a texture without a border towards a neighbour of the same kind. A yacc block so far takes only the plain texture of its skin block, so such skins show their border on every block.

| # | Question | Proposal |
|---|---|---|
| C1 | What connects? | The faces of a yacc block show the texture that the *model of the skin block* gives at this place, as if the neighbouring yacc blocks were blocks of their skin. Nothing is drawn by yacc itself: a skin without connected textures looks as before. |
| C2 | Which neighbours? | First step: roof blocks at the same height (north, east, south, west, and the diagonals between them, which the models need for the corners of a face). Blocks above and below are treated as not connected. The 45° roof continues diagonally upwards, where no model looks; its rows therefore connect along the row only. |
| C3 | How? | yacc blocks answer the question "what do you look like on this side" of NeoForge (`getAppearance`) with their skin block. The model of the skin block is asked for its quads at the position of the yacc block; from the quad it returns, yacc takes the part of the texture atlas it shows instead of the whole texture. |
| C4 | Loaders and versions | NeoForge, all versions (sprint 37: only NeoForge 1.21.1 so far, see Q5). Tested with Create on NeoForge 1.21.1 (Create exists only there). On Fabric the models draw through the renderer API, where taking their quads is much more work; Fabric follows if it is needed. |

## 4 Performance

Measured on NeoForge 1.21.1 in the development environment (render check line `benchmark`), on one thread:

| | 0.6.0 |
|---|---|
| Block states of all yacc blocks | 87,696 |
| of these: six top roofs | 49,152 (8,192 each) |
| ten roofs and the window roof | 17,600 (1,600 each) |
| two door blocks | 20,736 |
| all other blocks | 208 |
| Different shapes | 21,955 |
| Computing the shapes (faces and boxes) | 5.5 s |
| Minecraft's caches of the block states (collision, occlusion per side, sturdy faces) | 4.8 s |

For comparison: Minecraft 1.21.1 has about 27,000 block states. Every state costs memory (the state, its cache with shapes per side, its model) on servers and clients, and time when the game starts and whenever tags are reloaded.

### Findings and proposals

| # | Finding | Proposal | Effect |
|---|---|---|---|
| P1 | The hit boxes follow the slopes in steps of 1/8 block (not 1/16): up to 36 boxes per block. Minecraft computes from them, for every state, the shape of six sides and 18 sturdiness checks. | Hit boxes of half blocks, as proposed: a cell of half a block is solid if the roof fills at least a fifth of it. This gives the stair for the 45° roof, slab and full block for the halves of the wide roof, full block and vertical slab for the halves of the steep roof, and slabs for most top roofs. Collision and outline use the same boxes. | Shapes of at most 2 × 2 × 2 cells instead of 8 × 8 × 8 |
| P2 | Light and hidden faces need the real shape: with half-block boxes a wide roof would hide the face of the block in front of it (a hole in the wall), and light would pass where the roof is closed. | The occlusion shape stays fine (1/8), separate from the hit boxes. It now counts a cell as soon as the roof reaches into it, so the underside of plain wide roofs is closed for light too (it was open at the eaves). | Correct light and faces |
| P3 | The top roof has eight booleans (four sloped sides, four low corners): 256 combinations, of which only 47 can occur (a corner is low only between two sides that don't slope). | One property `form` with the 47 forms. Old worlds: the form of a top roof follows from the roofs around it, so top roofs of older versions are recomputed once when they are loaded. | 49,152 → 9,024 states |
| P4 | Every roof has `partner` with five profiles; lower halves and the 45° roof can only meet three of them, upper halves only their own. The window roof never forms a corner and has no anchor, but carries `shape`, `partner` and `anchor`. | `partner` only with the profiles a block can meet; none for upper halves; the window roof without `shape`, `partner` and `anchor`. The names and values stay, so old worlds load unchanged. | 17,600 → 7,072 states |
| P5 | The shapes are computed completely (all faces) for every state when the game starts, also on servers, although only the boxes are needed then. | Boxes and faces separately: the boxes at the start, the faces when a block is first drawn or clicked. | Most of the 5.5 s |
| P6 | Every block state has its own model with its own quad cache of up to 20,000 entries: no common limit. | One cache for all yacc models, with one limit. | Bounded memory |
| P7 | Mobs could spawn on roofs that are full blocks for the collision now. | No mob spawns on yacc roofs. | As before |
| P8 | The doors have 20,736 states: hinge style (3), knuckles (5), bottom row (2) and the states of open doors multiply. | Not in this version: hinge style, knuckles and bottom row would have to move into the block entity, with a migration of existing doors, and the open doors of saved worlds must not break. | Would save about 18,000 states |

After P1–P7: about 37,000 states (−58 %), of which the doors are 20,736.

### Result (sprint 36)

Measured the same way after P1–P7:

After sprint 39 (doors, answer to Q3) there are 22,832 states and 5,739 shapes; the shapes take 0.3 s, the caches of the block states 0.6 s, the quads 4.5–4.8 s / 0.2 s. The table shows the state after sprint 36.

| | 0.6.0 | 0.7.0 |
|---|---|---|
| Block states of all yacc blocks | 87,696 | 37,040 |
| of these: six top roofs | 49,152 | 9,024 |
| ten roofs and the window roof | 17,600 | 7,072 |
| two door blocks | 20,736 | 20,736 |
| Different shapes | 21,955 | 9,291 |
| Computing the shapes (0.7.0: the boxes only) | 5.5 s | 0.5 s |
| Minecraft's caches of the block states | 4.8 s | 1.0 s |
| Quads of all states with stone bricks: built / from the cache | 8.0 s / 0.8 s | 5.5–6.4 s / 0.3–0.4 s |

Not every visible part of a roof lies inside its hit boxes: where a roof fills less than a fifth of a cell (the tip of a steep pyramid), it reaches out of them and can't be clicked there.

### What changes for players (P1)

  - Walking on roofs feels like walking on stairs and slabs. 45° and wide roofs can still be walked up (steps of half a block); steep roofs cannot, as before.
  - On the lower half of a wide roof one stands up to half a block above the visible slope at the eaves; the upper half of a wide roof and the lower half of a steep roof are full blocks. Blocks placed on them (torches, weather vanes) stand on the block, not on the slope. Anchors remain the way to put something onto the slope.
  - The outline of a roof block shows the boxes, not the slope. Nearly every visible part of a roof lies inside its outline (see the result above).

## Answers (2026-12-13)

| # | Answer | Consequence |
|---|---|---|
| Q1 | Yes: the connected textures of skin blocks from other mods. | Sprint 37 stands. |
| Q2 | Create, and the mods of Supermartijn642 that connect textures with Fusion: Rechiseled, Rechiseled: Create, Connected Glass. | Sprint 40: connected textures with Fusion, on NeoForge and Fabric. |
| Q5 | The mods of Supermartijn642. | Sprint 40: the versions of Minecraft for which Fusion exists. |
| Q3 | Now, while the mod is in alpha. | Sprint 39: the states of the doors. |
| Q4 | The clean brush cleans: its fill works on skinned blocks. | As built in sprint 35. |

Result (sprint 40): connected textures work on all ten nodes, with Create (NeoForge 1.21.1) and with Fusion (Rechiseled, Connected Glass; all nodes). See [Connected textures](concept.md#connected-textures-070).

## Open questions

| # | Question |
|---|---|
| Q1 | Connected textures: is the reading of C1 right (the connected textures of skin blocks from other mods like Create), or did you mean textures drawn by yacc itself? |
| Q2 | Connected textures on Fabric (C4): needed? Which mod provides the textures there? |
| Q5 | Connected textures on NeoForge 1.21.11 and newer: the models work differently there (parts instead of quads with model data), and Create does not exist for these versions. Which mod with connected textures should yacc be tested with? |
| Q3 | Doors (P8): reduce their states in a later version, with the migration this needs? |
| Q4 | Fill with the clean brush (K5): should it also leave skinned blocks alone? |
