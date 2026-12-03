# Concept review for 0.6.0 (2026-12-03)

This file lists the questions about the features of version 0.6.0 (prompt of 2026-12-03 in [zz_prompts.md](zz_prompts.md)) that had to be answered before the sprints of the [implementation plan](implementation_plan.md) could start. Each question came with a proposal. **All questions were answered on 2026-12-03** (Jörn chose A1, L1, W1 and S3; the proposals of the others apply); the answers are in the [Decisions for 0.6.0](implementation_plan.md#decisions-for-060) and the [Decisions](implementation_plan.md#decisions) of the plan and into the [concept](concept.md).

The features:

  - a copycat **lightning rod** with the model and the behaviour of Minecraft's lightning rod;
  - **roofs with anchor**: the roof blocks with a square box in the middle, for a lightning rod on top or a lamp below;
  - **weather vanes**: the rod without the foot, with a figure on top (cross, crescent, eight-pointed star, animal silhouettes);
  - **hinges** with their own textures and three styles (none, small, large);
  - **separate skins for all faces and parts** of every block, with a **link** button in the dialog;
  - **skins from the off hand** when a block is placed.

## 1. Lightning rod

| # | Question | Proposal |
|---|---|---|
| L1 | Minecraft's lightning rod is a rod of 2 × 2 pixels, 12 pixels long, with a knob of 4 × 4 × 4 pixels at its tip. It has no foot. Which part do you mean by the "foot" (for the anchor box and for the weather vanes)? | The **knob** (4 × 4 pixels). The anchor box is 4 × 4 pixels, the weather vane is the rod without the knob. |
| L2 | Placement and orientation? | Like Minecraft's rod: on any face, pointing away from it (`facing` in six directions), waterloggable. |
| L3 | Behaviour? | Like Minecraft's rod: during a thunderstorm it attracts the lightning that strikes within 128 blocks (it is a point of interest of the type lightning rod, like Minecraft's rods), and it gives a redstone signal of 15 for 8 ticks when it is struck. It does not oxidize (it has no copper of its own). |
| L4 | Skins? | Two slots: **rod** and **knob**, linked by default (see S2). |
| L5 | Recipe? | Stonecutter: one lightning rod per alloy, like the other yacc blocks. Copper is part of the granite alloy anyway. |

## 2. Roofs with anchor

| # | Question | Proposal |
|---|---|---|
| A1 | New blocks ("another set of roof blocks") or a setting of the existing roof blocks? New blocks double the 17 roof items. A setting in the dialog (and the wrench) adds the anchor to any roof block, like a block state. | A **setting** "anchor" in the dialog of all roof blocks (block state `anchor`), so every roof type, corner and shingled roof can have one. If you prefer separate items, they would be made in the stonecutter from the roof blocks. |
| A2 | Size and position of the box? | 4 × 4 pixels in the middle of the block, from the roof surface up to the top of the block (16 pixels), so that a lightning rod or a lamp can be placed on its flat top. Upside-down roofs: from the surface down to the bottom of the block, for hanging lamps. |
| A3 | The steep top roof ends in a point; "end in a square instead": does that apply to all top roof shapes where the box sticks out (ridge, hip end, pyramid of all three pitches)? | Yes: where the box reaches the top of the block, the slopes are cut off by the square top of the box. |
| A4 | Skin? | Its own slot **anchor**, linked by default. |
| A5 | Collision? | The box has collision, so that items and players can stand on it and blocks can be placed on it. |

## 3. Weather vanes

| # | Question | Proposal |
|---|---|---|
| W1 | One block with a choice of figure, or one block (item) per figure? | **One block per figure**, cut in the stonecutter from the weather vane (or from the alloy). The figure can also be changed in the dialog. |
| W2 | Do weather vanes turn? Minecraft has no wind. | They don't turn by themselves. They are placed facing one of **16 directions** (like signs and banners); the wrench and the dialog turn them. |
| W3 | Size of the figures? | The rod (2 × 2 pixels) without the knob, standing on the block below. The figure sits at the top, 1 pixel thick (thinner than the rod). Cross and star: 8 pixels wide; crescent: 8 pixels, horns up (like in your picture), on a small ball; animals: about 2/3 of the rod's height (8 pixels), on the tip of the rod. |
| W4 | Which animals? The silhouettes are drawn for yacc (not taken from Minecraft's textures). | Rooster (chicken), cow, pig, sheep, horse, wolf, cat, fox, rabbit and fish (cod). |
| W5 | Do weather vanes attract lightning? | No, only the lightning rod does. |
| W6 | Skins? | Two slots: **rod** and **figure**, linked by default. |
| W7 | Can a weather vane stand on a block below only, or also hang or stick out of walls? | Only upright, on top of a block (a roof with anchor, a lightning rod's position, any block with a solid top). |

## 4. Hinges

| # | Question | Proposal |
|---|---|---|
| H1 | "Hinges should get their own textures": their own skin slot (any block, e.g. iron or gold), or a fixed texture of their own instead of the door's skin? | Their own **skin slot "hinge"**. While it is empty, the hinges show a texture of yacc (dark iron), not the wireframe. |
| H2 | Style "large": bands of 3/4 of the block's width. How many bands per hinge block, and where? | Two bands per hinge block, where the two knuckles are now (at 1/4 and 3/4 of the height), 12 pixels long and 2 pixels high, on the front of the panel, starting at the hinge edge. Doors that swing up or down get vertical bands. |
| H3 | Where is the style chosen, per hinge block or per door? | Per door: the dialog of any hinge block sets it for all hinges of the door. Default: small (the current hinges). |
| H4 | Do extensions in line with a hinge (task 13.12) show the bands, too? | Yes, like the knuckles now. |

## 5. Skins per face and part

| # | Question | Proposal |
|---|---|---|
| S1 | Which slots does each block get? | Roofs: **slope, bottom, back, left, right**, and the specials **ridge** (the tiles on hips and ridges of shingled roofs), **anchor**. Window roof: as roofs plus **glass**. Doors: **front, back, edge, hinge**. Filter block: the six faces **top, bottom, north, south, west, east** (relative to the block). Lightning rod: **rod, knob**. Weather vane: **rod, figure**. |
| S2 | "Link" button: does it link all slots of a block, or can single slots be unlinked? | One **link** button per block, above the slots (two chain links). While it is on, the first slot is the only one shown and its skin is used for all faces; the other slots are greyed out. It is on for new blocks, so the first skin covers the whole block. |
| S3 | What happens to the items when the link is switched off or on? | Off: the other slots start empty, so each face can get its own skin; the first slot keeps its item. On: the items of the other slots go back to the player (or drop, if the inventory is full), and the first skin covers all faces again. |
| S4 | Right-click a face with a block: which slot gets it? | Linked: the first slot (all faces). Not linked: the slot of the clicked face. |
| S5 | Worlds from 0.5.0: roofs have the slots slope, bottom and side. | They load with the link off: slope and bottom keep their skins, the side skin goes into back, left and right (one item is kept, the other two slots show the same skin without extra items). |
| S6 | Texture rotation and the alternate texture (bark/end grain): per slot as now? | Yes, per slot; linked slots share them. |

## 6. Skins from the off hand

| # | Question | Proposal |
|---|---|---|
| O1 | Which block of the off hand is used? | The block in the off hand slot (one stack). The skin is applied to the first slot, with the link on. |
| O2 | "Those in the inventory are consumed before the ones in the off hand": in which order? | First the main inventory (from the last slot to the first, so the hotbar is used last), then the off hand. |
| O3 | Creative mode? | Nothing is consumed. |
| O4 | What if the block is not allowed as a skin (e.g. a chest)? | The yacc block is placed without a skin, and nothing is consumed. |
| O5 | Placing a door extension next to a door copies the skin of the door (no off hand needed)? | Yes, an extension takes the skins of the door block it joins, if the off hand is empty; with a block in the off hand, the off hand wins. |

## 7. Order and release

| # | Question | Proposal |
|---|---|---|
| P1 | Order of the sprints? | 16: concept and plan, follow-ups of 0.5.0 (light tests, `fail-fast` of the release); 17: skins per face and the link button; 18: skins from the off hand; 19: hinges (textures, styles); 20: lightning rod; 21: roofs with anchor; 22: weather vanes; 23: release 0.6.0. |
| P2 | Minecraft versions and loaders? | All ten nodes of 0.5.0. |
