# Concept review (2026-11-29)

This file lists the problems found in [concept.md](concept.md) and the questions that had to be answered before the sprints of the [implementation plan](implementation_plan.md) could start. Each question came with a proposal. **All questions were answered on 2026-11-29**; the answers are in the [Decisions](implementation_plan.md#decisions) of the plan and in the concept.

## 1. Spelling and naming

| # | Location | Problem | Proposal |
|---|---|---|---|
| 1 | Title / first sentence | The title says "yacc", the text says "Yac". | Name **yacc** (yet another copycat), mod ID `yacc`, package `de.joernott.yacc`. |
| 2 | Text | Typos: "shhould", "skkinnable", "up ti a half slab", "alos", "Copycats Plus additions". | Fix during task 0.1. |
| 3 | Door section | "an odd number of blocks (e.g. heh)": the example is missing. | "(e.g. 3 or 5 blocks wide)". |
| 4 | Filter section | "whether it is blocking or letting through the entities. on its filter list": a stray full stop. | "whether it blocks the entities on its filter lists or lets them through". |

## 2. Roof blocks

| # | Question | Proposal |
|---|---|---|
| R1 | A 45° roof has five visible faces: the slope, the bottom, the vertical back and two triangular sides. The concept names three skins (slope, bottom, side). Which skin goes on the back face? | The **side** skin covers both triangles and the back. Bottom and slope get their own skins. |
| R2 | Can all roof blocks also be placed upside down (`half=top`, like stairs) for overhangs and ceilings? The top roof's "placed in the lower/upper half" sounds like it. | Yes. All roof blocks get a `half` property, set like stairs (clicked face or upper half of a side). |
| R3 | The rule for the top roof's shape is unclear. On an odd-width roof, the ridge block sits **next to** the roof blocks at the same height, not above or below them. | The top roof takes its shape from the roof blocks next to it at the same height (same `half`) and updates when those neighbours change, like stairs do. |
| R4 | The concept allows only two (^) or four (pyramid) slopes. Real roofs also need a ridge end with 3 slopes (hip end), L corners, T junctions and crossings of ridges. | Shapes for the top roof: `ridge` (2), `hip_end` (3), `pyramid` (4), `ridge_corner`, `ridge_t`, `ridge_cross`. Do the basic three first (sprint 5) and the junctions afterwards. |
| R5 | Corners: should they be a block state of each roof block (`shape = straight / inner_left / inner_right / outer_left / outer_right`, like stairs) or separate blocks? | Block state, like stairs. One item per roof type. |
| R6 | Do corners where **different** roof types meet need support, e.g. a steep roof against a 45° roof, or a 45° roof against a wide roof? | Not in the first release. Mixed corners become a later sprint if you need them while building. |
| R7 | Inner and outer corners have two slope faces. Do they share one slope skin? | Yes. The number of skins does not depend on the shape. |
| R8 | Roof with window: is the window in the slope (skylight) or in the back face (dormer)? Can the glass skin take panes and stained glass? | A skylight in the slope. The glass skin takes any glass or pane block and is rendered translucent. |
| R9 | Collision: Minecraft collision shapes are made of boxes. Should players walk up roofs smoothly? | Collision is built from steps of 1/8 block. Players can walk up 45° and wide roofs (step height 0.6). Steep roofs cannot be climbed, like stairs that are too steep. |
| R10 | Waterlogging? | Yes, for all roof blocks, as with stairs. |

## 3. Skins (all copycat blocks)

| # | Question | Proposal |
|---|---|---|
| S1 | Shift-left-click with an empty hand rotates a texture, but left-click also starts breaking the block. In creative mode it breaks the block at once. | With an empty hand while sneaking, left-click rotates the texture and the block cannot be broken that way. To break it, release sneak or hold any item. Alternative: rotate the texture in the dialog or with a wrench item. |
| S2 | Can a skin also be applied by right-clicking a face with a block item (as in Create and Copycats+), or only through the dialog? | Both. Right-clicking a face with a block puts one item of that block into the slot of that face. |
| S3 | Which blocks are allowed as skins? | Blocks whose model is a full cube and that have no block entity. Glass slots also accept panes. Door blocks have their own list (D7). A data tag `yacc:skin_blacklist` and a tag `yacc:skin_whitelist` let modpacks change the list. |
| S4 | Skin blocks with special behaviour: does a glowstone skin emit light, does a redstone block skin give a signal, does a slime block skin bounce? | Only the texture is copied, except light: the block emits the light level of its brightest skin (configurable). |
| S5 | Texture rotation: steps of 90°? For blocks such as logs, can you also choose which face of the skin block is used (end grain or bark)? | Rotation in 90° steps. The dialog also offers a choice between the skin block's side and top texture. |
| S6 | Survival recipes are missing from the concept. | Recipes made from vanilla materials only, e.g. 1 copper ingot + 2 paper → 6 roofs. They are defined during the sprint that adds the block. |
| S7 | Are skins kept when the block is picked with Ctrl + middle mouse button, and dropped when it is broken? | Broken: block and skin items are dropped. Ctrl + pick block: the item keeps its skins (creative only). |

## 4. Scalable door

| # | Question | Proposal |
|---|---|---|
| D1 | How is a door opened? Right-click, redstone, both? Is there a lock? | Right-click with an empty hand and a redstone signal at any block of the door. No lock in the first version. |
| D2 | How does a door wider than one block open? (a) The whole panel swings around the hinge like a giant door and needs free space in front of it. (b) Each block swings within its own block space like a vanilla door (folding shutters). | (a) looks right but needs free space checks, an animated renderer and temporary collision blocks. (b) is simple and robust. Proposal: (a) with an animated renderer, and the door does not open if the space it swings through is not free. Please decide. |
| D3 | How thick is a door block: 3/16 like vanilla doors, or a full block? | 3/16, like vanilla doors. |
| D4 | Must the door be a rectangle? What happens if extension blocks form an L shape? | A door only works when its blocks form a complete rectangle that is one block thick. Otherwise it shows a "not complete" particle and does not open. Maximum size is configurable (default 16 × 16). |
| D5 | What happens when a hinge is broken? | The door stays in one piece as long as one hinge remains. If the last hinge is broken, the extension blocks remain but cannot open until a new hinge is placed at the edge. |
| D6 | Hinges "up and down": a door with a hinge at the top edge swings upwards (garage door), at the bottom edge downwards (drawbridge)? | Yes, exactly that. |
| D7 | Doors, trapdoors, panes and iron bars as skins: how is a two-block-tall door texture mapped onto the door? | Each block uses the texture of the skin block. For a door skin, the lower door half is shown on the bottom row and the upper half on all rows above it. Trapdoors, panes and bars use their own texture. The shape of the panel stays 3/16 and solid. |
| D8 | Front and back of a door block: one skin or two? | One skin per block for both sides. |
| D9 | Is `facing` a property of a single door block or of the whole door? | Of the whole door. Changing it in the dialog of one block rotates the whole door, if there is space. |

## 5. Filter block

| # | Question | Proposal |
|---|---|---|
| F1 | "Block family": is it only the full block, or also slabs, stairs, panes? | First only the full block. More shapes later, reusing the skin system. |
| F2 | How do the two lists combine? Example: "zombie" in the entity list and "child" in the category list. Does it match baby zombies only (AND) or all zombies and all children (OR)? | OR: an entity matches if it is on the entity list or belongs to one of the categories. |
| F3 | Category definitions: "hostile" (monster), "neutral" (wolf, enderman, iron golem: they can be both), "friendly" (animals, villagers), "child", "adult". Players are missing. Are items, arrows, minecarts and boats entities that should be filtered? | Categories: `player`, `hostile`, `neutral`, `friendly`, `child`, `adult`, `projectile`, `item`, `vehicle`. Players can also be added by name. |
| F4 | Who may change the settings? On servers, one player could build traps for another. | The player who placed the block (owner) and operators. |
| F5 | Should mobs know they can walk through? Otherwise they path around the block. | Yes, pathfinding treats the block as open for the entities that may pass. |
| F6 | Light and view: is the block solid for light? What does a player see inside it? | It blocks light like its skin block. Inside it, the player does not get the suffocation overlay. |

## 6. Technical questions

| # | Question | Proposal |
|---|---|---|
| T1 | NeoForge first, Fabric later: should the project be set up with Stonecutter for several loaders and versions from the start, as c0de is? | Yes. Stonecutter like c0de, but only the node `1.21.1-neoforge` is active until the Fabric sprint. The shape geometry lives in a module `core` without Minecraft classes, so it can be tested with JUnit and reused by Fabric. |
| T2 | License? Create, Copycats+ and Macaw's Roofs are only inspiration. No code or assets are copied from them. | BSD 3-Clause, like c0de. |
| T3 | Publishing? | Modrinth, environment "client and server". |
| T4 | Languages? | `en_us` and `de_de`. |
| T5 | Development environment: does yacc reuse the c0de rules (sprint branches, VM 192.168.178.103 for Docker test servers, prompt log `docs/zz_prompts.md`, ✅ tracking)? | Yes, all of them. |
