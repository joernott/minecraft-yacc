# Implementation plan

This plan implements the [yacc concept](concept.md) in sprints. Each sprint has a goal, numbered tasks and a result that can be shown in the game. The questions of the [concept review](concept_review.md) were answered on 2026-11-29 (see [Decisions](#decisions)). The development environment is described in [development_environment.md](development_environment.md).

## Principles

  - **Geometry first, in plain Java.** The module `core` contains the shapes of all blocks without Minecraft classes. For every shape and block state, it computes the faces (polygons), which skin slot each face uses, the UV mapping including texture rotation, and the collision and outline boxes. It is developed test-first with JUnit. The loader code only turns these faces into baked quads and the boxes into `VoxelShape`s. This keeps the Fabric port (sprint 14) small.
  - **One copycat framework for all blocks.** Skin slots, the dialog, skin rules, texture rotation, wrenches, rendering, drops and network sync are built once (sprint 2). Every block family only adds its shapes and its placement logic.
  - **NeoForge 1.21.1 first, prepared for more.** The build uses Stonecutter like c0de. Until sprint 14 only the node `1.21.1-neoforge` is active. Loader-specific code sits behind a small platform interface from the start. Mojang names are used, so later ports don't need a mapping migration.
  - **Standalone.** No dependency on Create or any other mod. Create's andesite alloy is only used in optional recipes. Nothing is copied from the mods named in the concept; they are only inspiration.
  - **Every sprint ends with a working mod.** CI is green, and the result of the sprint can be shown in the game.

## Branching and commits

  - `sprint-0` contains the concept, the review and this plan, and shares its commit with `main`.
  - Every sprint n gets a branch `sprint-n`, created from the tip of `sprint-(n-1)`. It contains exactly the commits of that sprint.
  - Commit messages start with the task they close: `Task 3.2: Collision boxes of the 45° roof`. A commit that closes several tasks names all of them.
  - A defect found in a later sprint is fixed on the branch of the sprint that found it. The commit message names the sprint whose work it corrects.
  - At the end of a sprint, the branch is squash-merged into `main` once CI is green.

## Tracking

  - Completed tasks are marked with ✅ in the column "Done" of their sprint table. A sprint is marked as done in the sprint overview when all of its tasks are done.
  - If an additional task turns out to be necessary to complete a task, it is added below that task with the next level number: an additional task for 2.1 becomes 2.1.1, a second one 2.1.2, an additional task for 2.1.1 becomes 2.1.1.1.

## Definition of done

A task is done when
  - unit tests (`core`) or GameTests (mod) cover the behaviour described in the concept, including the error cases,
  - the block works on a dedicated server with a connected client (dialogs, sync, rendering), checked on the test server of the VM,
  - CI is green,
  - the concept is updated if the implementation required a decision that the concept doesn't cover yet.

## Sprint overview

| Sprint | Goal | Result | Done |
|---|---|---|:---:|
| 0 | Concept and plan | Reviewed concept, implementation plan, answered questions, development environment plan | ✅ |
| 1 | Project skeleton and environment | Empty mod loads on NeoForge 1.21.1; CI, GameTests and the test server on the VM work | ✅ |
| 2 | Copycat framework | A test cube with six skin slots: dialog, skins by right-click, texture rotation, wrenches, rendering, drops; alloys | ✅ |
| 3 | 45° roof | Roof with three skins, placement, upside-down, inner and outer corners, collision, waterlogging, recipes | ✅ |
| 4 | Roof with window | Skylight roof with a translucent glass skin | ✅ |
| 5 | Top roof | Ridge, hip end, pyramid and ridge junctions that finish an odd-width 45° roof | ✅ |
| 6 | Steep roofs (1:2) | Lower half, upper half, steep top roof, corners | ✅ |
| 7 | Wide roofs (2:1) | Lower half, upper half, wide top roof, corners | ✅ |
| 8 | Mixed corners | Corners where different roof types meet | ✅ |
| 9 | Version 0.1.0 | Roof blocks for NeoForge 1.21.1, also shingled; released on GitHub only | ✅ |
| 10 | Door I: structure | Hinge and extension blocks form a door of any shape; skins and dialog | ✅ |
| 11 | Door II: movement | Doors swing open and closed by hand and redstone, animated, split in the middle | ✅ |
| 12 | Door III: special skins, version 0.2.0 | Doors, trapdoors, panes and iron bars as door skins; released on GitHub only | ✅ |
| 13 | Filter block, release 0.3.0 | Block that lets selected entities through or stops them, with redstone inversion; the first version on Modrinth and CurseForge | ✅ |
| 14 | Fabric | All blocks on Fabric 1.21.1 | ✅ |
| 15 | Newer Minecraft versions | yacc for newer 1.21.x versions and 26.x | ✅ |
| 16 | Concept and plan for 0.6.0 | Reviewed features of 0.6.0, answered questions, plan; follow-ups of 0.5.0 | ✅ |
| 17 | Skins per face | Separate skins for all faces and parts of every block, link button in the dialog | ✅ |
| 18 | Skins from the off hand | Placing a yacc block with a block in the off hand applies it as skin | ✅ |
| 19 | Hinges | Own skin slot for hinges, styles none, small and large | ✅ |
| 20 | Lightning rod | A copycat lightning rod that attracts lightning like Minecraft's | ✅ |
| 21 | Roofs with anchor | Anchor box in the middle of every roof block, for rods and lamps | ✅ |
| 22 | Weather vanes | Rods with a cross, crescent, star or animal on top | ✅ |
| 23 | Release 0.6.0 | All features of 0.6.0 on all ten nodes, released | ✅ |
| 24 | Paintbrush | Pick up and paint the camouflage of yacc blocks; eyedropper; neutral brush; fill connected blocks | ✅ |
| 25 | Create copycats | The paintbrush on the copycats of Create (and Copycats+), optional dependency | ✅ |
| 26 | Release 0.7.0 | The paintbrush on all ten nodes; prepared, then merged into 0.6.0 (decision of 2026-12-04) | ✅ |
| 27 | Anchor slab | Version back to 0.6.0; bottom and top slabs with an anchor | ✅ |
| 28 | Elevator | Jump up and crouch down between elevator blocks, with mounts | ✅ |
| 29 | Release 0.6.0 | All features of 0.6.0 on all ten nodes, released | ✅ |
| 30 | Findings, more weather vanes | Rods inside the figures, elevators at the build limit; circle, pentagram, star of David, creeper | ✅ |
| 31 | Weather vane details | Outlines of two pixels, a line under the creeper, figures that can be clicked | ✅ |
| 32 | Outlines of one pixel | Pentagram and star of David with lines of one pixel again | ✅ |
| 33 | Concept and plan for 0.7.0 | Review of ridges, skinned blocks, connected textures and performance; measured baseline; plan | ✅ |
| 34 | Ridges of even roofs | Two shingled roofs back to back carry a ridge | ✅ |
| 35 | Skinned blocks keep their skin | Right-click and the fill of the brush only change blocks without a skin | ✅ |
| 36 | Performance | Hit boxes of half blocks, 58 % fewer block states, faster start | ✅ |
| 37 | Connected textures | Skins with connected textures connect between roof blocks at the same height (NeoForge 1.21.1) | ✅ |
| 38 | Release 0.7.0 | Version 0.7.0 on all ten nodes | |
| 39 | Block states of the doors | The doors have 6,528 block states instead of 20,736, without a migration | ✅ |
| 40 | Connected textures with Fusion | Skins of Rechiseled and Connected Glass connect on roofs, on NeoForge and Fabric | |

## Sprint 0: Concept and plan

| Task | Description | Done |
|---|---|:---:|
| 0.1 | Review the concept and fix the typos ([concept review](concept_review.md), section 1). | ✅ |
| 0.2 | Write the implementation plan (this document). | ✅ |
| 0.3 | Answer the questions of the concept review and write the answers into the concept and into [Decisions](#decisions). | ✅ |
| 0.4 | Git repository on GitHub, BSD 3-Clause license. The mod ID `yacc` is free on Modrinth (checked on 2026-11-29). CurseForge can't be checked automatically; it is checked when the project is created (sprint 9). | ✅ |
| 0.5 | Write the development environment plan [development_environment.md](development_environment.md), based on the one of c0de (same VM, own Docker test server). | ✅ |

## Sprint 1: Project skeleton and environment

**Goal:** an empty mod with the ID `yacc` loads on NeoForge 1.21.1. CI builds and tests every push, and the VM runs a test server.

| Task | Description | Done |
|---|---|:---:|
| 1.1 | Gradle build with Stonecutter, taken from c0de: node `1.21.1-neoforge` active, Fabric prepared in the build scripts but without a node; Mojang mappings with Parchment, Java 21, `neoforge.mods.toml`, package `de.joernott.yacc`, version from Git tags. | ✅ |
| 1.2 | Module `core` (plain Java 21, JUnit 5, no Minecraft dependency), compiled into the mod jar. | ✅ |
| 1.3 | Platform abstraction and mod entry point: registration, networking, menus, client setup. | ✅ |
| 1.4 | Configuration file with all options of the concept. | ✅ |
| 1.5 | Code quality: Spotless, `.editorconfig`, `.gitattributes`, whitespace check, README with build instructions. | ✅ |
| 1.6 | GitHub Actions `build.yml`, Dependabot. | ✅ |
| 1.7 | GameTest setup with one trivial test, run in CI with `runGameTestServer`. | ✅ |
| 1.8 | VM: clone in `~/src/minecraft-yacc`, Docker test server `yacc-1.21.1-neoforge` (port 25580) in `contrib/docker/compose.yaml`, smoke test `contrib/itest/smoke.sh` via RCON and log. | ✅ |
| 1.9 | Creative tab "yacc" and language files `en_us`, `de_de`. | ✅ |

## Sprint 2: Copycat framework

**Goal:** a test cube (only in the development environment) with one skin slot per face shows that every part of the copycat system works. All later blocks are built on this.

| Task | Description | Done |
|---|---|:---:|
| 2.1 | `core`: face model. A shape is a list of faces (polygon, normal, skin slot ID, cull direction). UV projection of a face onto the texture of a skin block, texture rotation in 90° steps, choice of the skin's side or top texture. Unit tests. | ✅ |
| 2.2 | `core`: collision and outline boxes from a shape (stepped approximation of slopes, 1/8 block). Unit tests. | ✅ |
| 2.3 | Block entity `CopycatBlockEntity`: named skin slots (item stack, rotation, texture choice), saving, sync to the client (update packet, `ModelData`), re-render on change. | ✅ |
| 2.4 | Skin rules: full-cube blocks without block entity, tags `yacc:skin_whitelist` and `yacc:skin_blacklist`, configuration options `skinWhitelist` and `skinBlacklist`, extra rules per slot type (glass slot, door slot). | ✅ |
| 2.5 | Dialog: shift-right-click with an empty hand opens a menu with one slot per skin, shown with its name, a control for `facing`, and rotation and texture choice per slot. Server-side validation. | ✅ |
| 2.6 | Interaction in the world: right-click a face with a block puts a skin into the slot of that face; shift-left-click with an empty hand rotates the texture of the clicked face without breaking the block. Finding the slot of the clicked face via `core`. | ✅ |
| 2.7 | Wrenches: every item in `c:tools/wrench` rotates the texture of a face (right-click) or the block (shift-right-click). The yacc wrench with recipe, hidden and without recipe when `enableWrench` is off. | ✅ |
| 2.8 | Rendering: dynamic baked model (`IDynamicBakedModel`) that reads the skins from the `ModelData`, takes sprite and tint of the skin block's quads and builds the faces of the shape from `core`. Tint via a block color handler, ambient occlusion, face culling between yacc blocks and full blocks, the neutral texture for empty slots. | ✅ |
| 2.9 | Light from skins (`lightFromSkins`), drops of the block and all skins, Ctrl + pick block keeps the skins. | ✅ |
| 2.10 | Alloys: granite alloy and stone alloy with their shapeless recipes, the copper nugget (for 1.21.1) and the tag `c:nuggets/copper`; recipe conditions for `enableGraniteAlloy` and `enableStoneAlloy` and for the presence of Create (andesite alloy). The stonecutter recipes of the blocks are added in the sprints of the blocks. | ✅ |
| 2.11 | GameTests: skin rules, drops, dialog validation, wrench; manual test on the VM server with a client. | ✅ |

## Sprint 3: 45° roof

**Goal:** the roof block (1:1) can be built into complete roofs with corners.

| Task | Description | Done |
|---|---|:---:|
| 3.1 | `core`: shapes of the 45° roof for `shape` = straight, inner_left, inner_right, outer_left, outer_right and `half` = bottom, top; skins slope, bottom, side. Unit tests for faces and boxes. | ✅ |
| 3.2 | Block `roof`: properties `facing`, `half`, `shape`, `waterlogged`; placement like stairs; corner detection from the neighbours, also between roofs with different skins. | ✅ |
| 3.3 | Collision and outline shapes from `core`; walking up the roof works. | ✅ |
| 3.4 | Item model with the neutral texture, stonecutter recipes (2 roofs per alloy), loot table, block tags, data generation. | ✅ |
| 3.5 | GameTests: corner detection for all combinations, upside-down placement, waterlogging. | ✅ |

## Sprint 4: Roof with window

**Goal:** a skylight roof whose window shows the glass skin.

| Task | Description | Done |
|---|---|:---:|
| 4.1 | `core`: shape of the window roof (frame in the slope skin, window area in the glass skin) for all `shape` and `half` values. | ✅ |
| 4.2 | Several render types in one block: opaque skins and translucent glass in the same model (`ChunkRenderTypeSet`, quads per render type). | ✅ |
| 4.3 | Glass slot: accepts glass, stained glass, tinted glass and panes. Light passes through the window. | ✅ |
| 4.4 | Recipes, data generation, GameTests. | ✅ |

## Sprint 5: Top roof

**Goal:** odd-width 45° roofs can be finished with a ridge.

| Task | Description | Done |
|---|---|:---:|
| 5.1 | `core`: shapes `ridge`, `hip_end`, `pyramid` (both `half` values); skins slope, bottom, side. | ✅ |
| 5.2 | `core`: the shape rule of the concept as a pure function of the neighbours: roof blocks at the same height first, otherwise the roof blocks around the block below (upside down: above). Unit tests for all neighbour configurations. | ✅ |
| 5.3 | Block `top_roof`: shape at placement and on neighbour changes. | ✅ |
| 5.4 | Ridge junctions `ridge_corner`, `ridge_t`, `ridge_cross`. Done with 5.1: one rule (each side sloped or open) covers all 16 combinations; the block state has the booleans `north`, `east`, `south`, `west`. | ✅ |
| 5.5 | Recipes, data generation, GameTests. | ✅ |

## Sprint 6: Steep roofs (1:2)

**Goal:** steep roofs with corners and ridge.

| Task | Description | Done |
|---|---|:---:|
| 6.1 | `core`: shapes of the steep roof lower half (slope from the front edge to the top at half depth) and upper half, with all corners and both `half` values. | ✅ |
| 6.2 | Blocks `steep_roof_lower` and `steep_roof_upper`; corner detection that only combines matching halves. Placement helper: placing a lower half onto an upper half (or the other way round) aligns `facing`. | ✅ |
| 6.3 | Block `steep_top_roof` with the shapes and rules of sprint 5. | ✅ |
| 6.4 | Recipes, data generation, GameTests. | ✅ |

## Sprint 7: Wide roofs (2:1)

**Goal:** flat roofs with corners and ridge.

| Task | Description | Done |
|---|---|:---:|
| 7.1 | `core`: shapes of the wide roof lower half (slope from 0 to half height) and upper half (from half to full height), with all corners and both `half` values. | ✅ |
| 7.2 | Blocks `wide_roof_lower` and `wide_roof_upper`; corner detection; placement helper as in 6.2. | ✅ |
| 7.3 | Block `wide_top_roof` with the shapes and rules of sprint 5. | ✅ |
| 7.4 | Recipes, data generation, GameTests. | ✅ |

## Sprint 8: Mixed corners

**Goal:** corners also work where different roof types meet.

| Task | Description | Done |
|---|---|:---:|
| 8.1 | Catalogue of the mixed corners: which pairs of roof types (45°, steep, wide; lower/upper halves) can meet in an inner or outer corner, and which shapes they need. Add the list to the concept. | ✅ |
| 8.2 | `core`: geometry of the mixed corners (the slopes of both types meet along a curved or broken edge, built from faces). Unit tests. | ✅ |
| 8.3 | Block state values for the mixed corners and their detection from the neighbours. | ✅ |
| 8.4 | GameTests for all pairs. | ✅ |

## Sprint 9: Version 0.1.0

**Goal:** the roof blocks are finished for NeoForge 1.21.1. Versions before 0.3.0 are only released on GitHub, so that Modrinth and CurseForge don't get development versions (user decision 2026-11-29).

| Task | Description | Done |
|---|---|:---:|
| 9.1 | Test build on the VM server: a house with every roof type, corner and skin combination; fix findings as 9.1.x. Done with the render check on the dedicated server after every sprint (`contrib/rendercheck/blocks.txt`); its findings were fixed in the sprints that found them. | ✅ |
| 9.2 | Performance check: chunk rebuild time with many roof blocks; cache of baked quads per skin combination. Baking all 2788 states of all blocks with skins takes 80 ms, from the cache 10 ms (render check line `benchmark`). | ✅ |
| 9.3 | README, CHANGELOG, screenshots, Modrinth and CurseForge pages (environment "client and server"). Texts in `docs/modrinth.md`, logo in `docs/images/logo.png` (CurseForge: `docs/images/logo-400.png`). | ✅ |
| 9.3.1 | Create the projects on Modrinth and CurseForge, put their IDs into `stonecutter.properties.toml` and store the tokens as repository secrets `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN` (Jörn). Done on 2026-11-29: Modrinth `jj78gtrh`, tokens stored; the numeric CurseForge ID follows in 13.9. | ✅ |
| 9.4 | Release workflow: tag, build, upload to Modrinth and CurseForge with the Mod Publish Plugin. Until 0.3.0 the workflow only creates the GitHub release (9.7); Jörn pushes the tag `v0.1.0`. | ✅ |
| 9.4.1 | The code logged version 0.0.1: the active Stonecutter node compiles from `src`, where `/*$ mod_version*/` only changes with the Gradle task "Refresh active project". Refreshed; a GameTest compares `Yacc.VERSION` with the version of the loaded mod. | ✅ |
| 9.5 | Findings from the screenshots: the roof with window is a diagonal pane only: a frame as thick and as wide as a door (3/16) around the glass; no back and no sides except the edges of the frame. | ✅ |
| 9.6 | Findings from the screenshots: a shingled version of every roof block: two rows of overlapping tiles per block (like Macaw's Roofs), with raised edges on the hips of outer corners. | ✅ |
| 9.8 | Findings of the first manual test: the items of the yacc blocks have no icons in the inventory and the creative tab (the model gave items the quads of the empty base model). | ✅ |
| 9.9 | Findings of the first manual test: a skin replaced by right-click goes back to the player also in creative mode. | ✅ |
| 9.10 | Findings of the first manual test: empty skin slots look like metal scaffolding, like the copycats of Create. | ✅ |
| 9.11 | Findings of the second manual test: empty skins are transparent wireframes like the copycats of Create, visible from inside too. | ✅ |
| 9.12 | Findings of the second manual test: the edges of the shingles (between the rows, on the sides of the blocks and of the ridges) always show the side texture of the slope skin, darker for contrast. | ✅ |
| 9.13 | Findings of the second manual test: the ridges on the hips of shingled outer corners are wider (steep roof), higher (all roofs) and as wide on all pitches; they consist of two overlapping parts per block like the shingles and reach the top of the block, so that they overlap the ridge below without a gap. | ✅ |
| 9.14 | Findings of the second manual test: shingled upper halves of the steep roof had a raised square in outer corners where the block is empty. | ✅ |
| 9.15 | Findings of the third manual test: the ridges are separate half-cylinder tiles lying on the crease of the flat shingles (no longer part of the surface, so the shingles meet their neighbours and have no triangles). Two tiles per block, each wider at its lower end; the first one reaches over the block boundary onto the ridge below. Shingled top roofs get ridge tiles on their hips and along their open sides. The ridges are only drawn; the collision is that of the shingles. | ✅ |
| 9.16 | Findings of the fourth manual test: ridge tiles are lit without ambient occlusion (they reach beyond their block, where smooth lighting extrapolates dark or red colours) and lie on the shingles instead of the plain slope (no more flickering where their ends met the gable). Faces beyond the block keep their texture instead of having it squeezed onto the edge of the texture, where neighbouring textures bled in (the red and grey band on steep caps). The first tile starts at the block boundary. Top roofs slope only to the roofs that lead up to them: inner corners count on both high sides, roofs that rise only to a corner (diagonally below) make a low corner, and sides without roofs stay at the height of the ridge. Ridge tiles only where the cap falls to both sides. | ✅ |
| 9.17 | Findings of the fifth manual test: a side without a roof slopes, too, if a roof leads up on the opposite side and no cap continues the ridge there, so roofs with tiles on one side keep their ridge (regular, steep and wide caps). A cap that nothing leads up to slopes to every side without a neighbouring cap (a lone steep cap was a cube). Ridge tiles start on the lifted crease at their place along the ridge instead of lifted straight up, which moved them forward on steep hips and left gaps between the tiles. | ✅ |
| 9.18 | Findings of the sixth manual test: caps next to a cap also make a side slope (the ridge continues across it), and the corner between two neighbouring caps is low. The corner of an L with roof tiles only on the inner sides now slopes to its outer sides and has ridges towards both wings (regular, steep and wide caps). Render check scene `l-caps`. | ✅ |
| 9.7 | Publishing to Modrinth and CurseForge is switched off (`publish.enabled = false`) until version 0.3.0; releases before only go to GitHub. Modrinth project `jj78gtrh`; the numeric ID of the CurseForge project `yacc` is still needed. | ✅ |

## Sprint 10: Door I – structure

**Goal:** hinge and extension blocks form a door structure with skins. The door does not move yet.

| Task | Description | Done |
|---|---|:---:|
| 10.1 | Blocks `door_hinge` and `door_extension` (3/16 thick panel) with one skin slot per block; stonecutter recipes (3 per alloy). The panel lies at the back like vanilla doors; hinges have knuckles at their hinge edge (property `hinge`: left, right, bottom, top seen from the front). | ✅ |
| 10.2 | Placement rules: the first block against another block must be a hinge; extensions only next to an existing door block, in its plane; a second hinge only on the opposite side; at most two hinges, each on the outermost row or column of its side. Refused placements tell the player why. | ✅ |
| 10.3 | `core`: door structure as a connected set of positions in one plane (any shape), hinge axis, validity rules, maximum size (`maxDoorSize`). Unit tests, including round doors. | ✅ |
| 10.4 | Door structure in the world: membership of each block, rebuild after placing and breaking blocks (one remaining hinge keeps the door working), saving the structure. Doors are not stored: a door is all connected door blocks with the same facing in one plane, found from the block states when needed, so joining, splitting and saving need no extra data. | ✅ |
| 10.5 | Dialog for door blocks: skin slot and `facing` of the whole door. The facing button (and the wrench) turns the whole door around its hinge, with the skins, if there is space. | ✅ |
| 10.6 | Feedback for doors without a hinge (message on use). | ✅ |
| 10.7 | GameTests: valid and invalid structures, breaking hinges, joining and splitting doors, turning a door. Render check scene `doors`. | ✅ |

## Sprint 11: Door II – movement

**Goal:** doors swing open and closed like one giant door.

| Task | Description | Done |
|---|---|:---:|
| 11.1 | `core`: geometry of the open door: hinge axis, the space the door swings through, the open position of every block, splitting the middle block of doors with two hinges and an odd width (heh: two wings of 1.5 blocks). Unit tests. The axis runs along the middle of the panel, so the open door is the closed door turned exactly; the sweep is a quarter ring per block. | ✅ |
| 11.2 | Opening and closing by right-click and redstone, sounds. The open door checks every half second whether the signal at its (empty) closed positions has ended. | ✅ |
| 11.3 | Check of the swing space; a blocked door does not open and tells the player why. Closing checks the same. | ✅ |
| 11.4 | Animation with a block entity renderer; the static model is hidden while the door moves. Door blocks have their own block entity type, so the renderer only runs for them. | ✅ |
| 11.5 | The open door: its blocks move to their open positions (collision there), the closed positions become free; entities in the swing space are pushed out. The copy half of a split block drops nothing. | ✅ |
| 11.6 | Doors with hinges at the top and bottom edge (garage door, drawbridge). | ✅ |
| 11.7 | GameTests: open and closed collision, redstone, blocked doors, split middle block, garage door. Render check: doors opened by redstone, while swinging, open and closed again. | ✅ |
| 11.8 | Request from the test of sprint 10: an extension placed against any block (wall, floor) joins a closed door block next to it in the plane of that door. | ✅ |
| 11.9 | Finding of the sprint 11 test: an irregular door in a wall that follows its shape did not open, because its upper blocks pass the corners of the wall on their way. Only the open positions (opening) and the closed positions (closing) must be free; the swept space is no longer computed. GameTest with the door of the finding. | ✅ |

## Sprint 12: Door III – special skins, release 0.2.0

**Goal:** doors can look like doors, trapdoors, panes and iron bars.

| Task | Description | Done |
|---|---|:---:|
| 12.1 | Door slot rules: full blocks, doors, trapdoors, panes, iron bars and similar blocks (tag `yacc:door_skins`, configuration). The tag holds `#minecraft:doors`, `#minecraft:trapdoors`, `#c:glass_panes` and iron bars; the setting `doorSkins` adds more. | ✅ |
| 12.2 | Texture mapping of door skins: lower half on the bottom row, upper half above; rotating cycles through the upper and lower texture and the rotations; trapdoors, panes and bars with their own textures; cutout render type for see-through skins. Door blocks know whether they are on the bottom row (property `bottom`); the alternate texture of a door skin is its upper half. Render check scene `door-skins`. | ✅ |
| 12.3 | Version 0.2.0 as in sprint 9, on GitHub only: version, changelog, README, Modrinth text and screenshots; Jörn pushes the tag `v0.2.0`. | ✅ |

## Sprint 13: Filter block, release 0.3.0

**Goal:** a camouflaged block that lets selected entities through or stops them.

| Task | Description | Done |
|---|---|:---:|
| 13.1 | `core`: filter model: mode, entity list (types and player names), categories in the groups kind and age, the AND rule of the concept, redstone inversion. Unit tests. | ✅ |
| 13.2 | Block `filter_block` with one skin and an owner; stonecutter recipe (1 per alloy). Own block entity type with the settings and the owner. | ✅ |
| 13.3 | Collision shape per entity via the `CollisionContext`: empty for entities that may pass, full otherwise; full for an empty context, so that pathfinding always sees a solid block. Also for projectiles, items and vehicles. The block has a dynamic shape, so Minecraft does not cache it. | ✅ |
| 13.4 | Sync of the filter settings to clients, so that the client predicts the movement of players correctly. The settings are part of the update data of the block entity. | ✅ |
| 13.5 | Dialog: skin slot, mode, entity list (selection from the registered entity types, player names), categories, redstone inversion; only owner and operators can save. The skin is in the normal dialog, the filter settings in a screen of their own (button "Filter…"); the entity list is a text field (types and names separated by commas). The server checks owner, operator and distance. | ✅ |
| 13.6 | Redstone: inversion while powered. | ✅ |
| 13.7 | No suffocation overlay inside the block; light like the skin block. | ✅ |
| 13.8 | GameTests with cows, baby cows, zombies, baby zombies, villagers, arrows and items. Also pathfinding, redstone, owner, saving and light. Render check scene `filter-blocks`. | ✅ |
| 13.10 | Findings of the test of sprints 12 and 13: door blocks moved by a door are hidden on the client until their data arrives, and the renderer draws them two ticks beyond the swing until the static model is rebuilt (no more flicker); no faces between filter blocks (the wireframes flickered); the filter settings are in the dialog of the block, with "Block"/"Pass" left of "Redstone inverts", two buttons per row, green buttons instead of check marks, and "All connected blocks". The render check can open dialogs (`sneak-use`, `close`); scene `filter-dialog`. | ✅ |
| 13.11 | Finding of the test: the texture of a door changed when it opened (a drawbridge of spruce logs showed the end grain instead of the bark). The corners of faces have texture points besides their positions; open door blocks take them from their closed position. Render check scene `drawbridge-open`. | ✅ |
| 13.12 | Findings of the test of sprint 13 (subtasks 13.12.1 to 13.12.6). | ✅ |
| 13.12.1 | See-through roofs: through a glass roof, the block below showed no top face, depending on which roof Minecraft had seen first, because it remembers hidden faces per pair of block states. New block state `clear` on all yacc blocks, set from the skins: a slot is empty, a skin is see-through or glows. Clear blocks hide no faces of their neighbours; faces of yacc blocks against full faces of opaque neighbours are never drawn. Blocks of older versions get the state on their first tick. Render check scene `glass-roofs`, GameTest `clearSkinsHideNothing`. | ✅ |
| 13.12.2 | Flickering faces of filter blocks against other blocks: by 13.12.1. Filter blocks with an opaque skin hide the faces behind them like a full block. | ✅ |
| 13.12.3 | Glowstone on the underside of a roof lit nothing below it: the full bottom of the roof kept the light inside. Glowing blocks are clear (13.12.1). Render check scene `glowing-roof`, GameTest `aGlowingUndersideLightsTheSpaceBelow`. | ✅ |
| 13.12.4 | A redstone signal at one filter block reaches all filter blocks connected to it; placing and breaking blocks updates the group. GameTest `redstoneReachesConnectedFilterBlocks`. | ✅ |
| 13.12.5 | Door extensions in one line with a hinge along its axis show the knuckles (block state `knuckles` of extensions). Render check scene `door-knuckles`, GameTest `extensionsInLineWithTheHingeShowItsKnuckles`. | ✅ |
| 13.12.6 | Textures: the copper nugget has the shape of a nugget, the alloys are thick mottled bars like Create's andesite alloy. | ✅ |
| 13.9 | Release 0.3.0: switch on `publish.enabled`, set the CurseForge project ID, publish on Modrinth and CurseForge. Version, changelog, README, Modrinth text and screenshot; Jörn pushes the tag `v0.3.0`. | ✅ |

## Sprint 14: Fabric

**Goal:** all blocks work on Fabric 1.21.1.

| Task | Description | Done |
|---|---|:---:|
| 14.1 | Node `1.21.1-fabric`; platform implementation (registration, networking, menus, configuration). | ✅ |
| 14.2 | Rendering with the Fabric Renderer API (`FabricBakedModel`, render data instead of `ModelData`), several render types per block. | ✅ |
| 14.3 | Replacements for NeoForge hooks: light, pick block, recipe conditions. | ✅ |
| 14.4 | Fabric test server on the VM, GameTests in CI for both loaders, release for both loaders. | ✅ |
| 14.4.1 | The render check of the Fabric client: the options exist only after the entry point, so the render check mutes the sounds on the first tick. | ✅ |
| 14.4.2 | Light from skins on Fabric clients: the light is set when the data of the block entity arrives, not only when the block entity is loaded (a glowing roof stayed dark). | ✅ |
| 14.4.3 | The Fabric client was dropped when it joined a server: it computed the shapes of all yacc block states on the render thread when the tags arrived. The shapes are now computed faster and in advance on a background thread; the render check quits when it is disconnected. | ✅ |
| 14.5 | Release 0.4.0 for both loaders: version, changelog, README, Modrinth text; Jörn pushes the tag `v0.4.0`. | ✅ |

## Sprint 15: Newer Minecraft versions

**Goal:** yacc for newer 1.21.x versions and 26.x, as c0de does.

| Task | Description | Done |
|---|---|:---:|
| 15.1 | Stonecutter nodes for the versions c0de supports; the vanilla copper nugget from 1.21.9 on. | ✅ |
| 15.1.1 | Node 1.21.11 for both loaders. Version differences behind `compat/Compat`, `Nbt`, `Persist` (block entities keep saving compounds) and `gametest/TestCompat`, taken from c0de; data whose format changed in `src/main/versioned` (recipes 1.21.1/1.21.2/1.21.9, item model definitions, tags, access widener). | ✅ |
| 15.1.2 | Block methods of 1.21.2–1.21.5: shape updates, neighbour changes and removal (skins drop in `preRemoveSideEffects`), registry IDs in the block and item properties. Since 1.21.2 light depends on the block state only: filter blocks let light through when they are `CLEAR`. | ✅ |
| 15.1.3 | GameTests since 1.21.5: NeoForge registers the tests itself (`GameTestRegistration`), Fabric needs instance methods; the test structure is 8 blocks high, because tests are enclosed in barriers. | ✅ |
| 15.2 | Adapt the rendering to the changed model and item model systems (1.21.4 and later). | ✅ |
| 15.2.1 | Rendering since 1.21.11: `Layer` instead of render types, quads as records, a `BlockStateModel` per loader (NeoForge: model parts per layer, Fabric: emitted quads), the item model type `yacc:copycat`, the door renderer with render states. | ✅ |
| 15.2.2 | Since 26.1 every quad names its layer and item render type; the layer of a skin comes from the transparency of its whole texture (Minecraft decides by the pixels a quad shows: the post of iron bars is solid). Block tints are tint sources since 26.1. | ✅ |
| 15.2.3 | Nodes 26.1.2, 26.2 and 26.3: unobfuscated names, Java 25, renamed Fabric API modules (the newer nodes compile against all of Fabric API, like c0de), the extracted screens and widgets of 26.1, the screen and HUD of 26.2, the material info of 26.3. | ✅ |
| 15.3 | Tests and release for all nodes. | ✅ |
| 15.3.1 | The Modrinth text describes the state of 0.4.0: filter settings, see-through and glowing skins, loaders and what they need. | ✅ |
| 15.3.2 | The light tests get 100 ticks: Fabric gives tests 20 ticks by default, and the light engine works asynchronously. | ✅ |
| 15.3.3 | NeoForge 26.2 deprecated `logoFile` in `neoforge.mods.toml`; the square icon is an `iconFile` there. The warning screen stopped the render check. | ✅ |
| 15.4 | Release 0.5.0 for all nodes: version, changelog, README, Modrinth text; Jörn pushes the tag `v0.5.0`. | ✅ |

## Sprint 16: Concept and plan for 0.6.0

**Goal:** the features of 0.6.0 (prompt of 2026-12-03) are reviewed, the questions answered and the sprints planned; the follow-ups of 0.5.0 are done.

| Task | Description | Done |
|---|---|:---:|
| 16.1 | Review of the features: [concept_review_0.6.md](concept_review_0.6.md), questions with proposals; the answers in the [Decisions](#decisions) and the concept. | ✅ |
| 16.2 | Plan of the sprints 16–23. | ✅ |
| 16.3 | The light tests failed now and then on NeoForge 26.1.2: the GameTest server runs its ticks as fast as it can (100 ticks in 1.5 seconds in CI), and the light engine on its own thread hadn't finished. The light tests wait up to 10 seconds of real time (`TestCompat.succeedWithinSeconds`, like c0de's `awaitSeconds`). | ✅ |
| 16.4 | The release workflow cancelled all nodes when one failed (Maven Central answered "too many requests"): `fail-fast: false` like the build workflow. | ✅ |

## Sprint 17: Skins per face

**Goal:** every block has separate skins for its faces and parts; a link button makes the first skin cover the whole block.

| Task | Description | Done |
|---|---|:---:|
| 17.1 | Slots per face and part (decision S1): roofs slope, bottom, back, left, right, ridge, anchor; window roof plus glass; doors front, back, edge, hinge; filter block the six faces. The faces of the shapes in `core` name their new slots. | ✅ |
| 17.2 | Link (decisions S2–S4): block entity state `linked`, on for new blocks; linked blocks use the first skin everywhere; right-click a face applies to the first slot (linked) or the slot of the face. | ✅ |
| 17.3 | Dialog: link button with two chain links above the slots; the other slots are greyed out while linked; items of the other slots go back to the player when the link is switched on. | ✅ |
| 17.4 | Worlds from 0.5.0 (decision S5): roofs load with the link off, the side skin covers back, left and right. | ✅ |
| 17.5 | GameTests and render check for slots, link and old worlds. | ✅ |
| 17.6 | Doors move their blocks with all stored skins, the link and the followed slots (`SkinState`), so that a door never turns the shown skins into stored ones. The window roof's glass is not linked. The test cube names its slots after the compass. | ✅ |

## Sprint 18: Skins from the off hand

**Goal:** a yacc block placed with a block in the off hand gets that block as skin.

| Task | Description | Done |
|---|---|:---:|
| 18.1 | Placement with a block in the off hand (decisions O1–O4): one item is used, first from the main inventory (last slot first), then from the off hand; nothing in creative mode; not allowed blocks are ignored. | ✅ |
| 18.2 | Door blocks take the first skin of the door they join unless the off hand holds a block (decision O5), if the player has one item of it, so that no skin is made from nothing; nothing is used in creative mode. | ✅ |
| 18.3 | GameTests. | ✅ |

## Sprint 19: Hinges

**Goal:** hinges have their own skin and three styles.

| Task | Description | Done |
|---|---|:---:|
| 19.1 | Skin slot "hinge" of door blocks (decision H1); without a skin the hinges show a texture of yacc (dark iron). | ✅ |
| 19.2 | Styles none, small (the current knuckles) and large (two bands, 3/4 of the block wide; vertical for doors that swing up or down), shapes in `core` (decisions H2, H4). | ✅ |
| 19.3 | The style is set per door in the dialog of any hinge block (decision H3), default small. | ✅ |
| 19.4 | GameTests and render check. | ✅ |
| 19.5 | The hinge slot keeps its own skin while the door is linked, like glass (slot kind `HINGE`), so that hinges always look like hinges; doors of 0.5.0 keep showing their door skin on the hinges. The item models since 1.21.11 are baked before the block atlas has the hinge texture, so the hinges of the door hinge item show the wireframe there. | ✅ |

## Sprint 20: Lightning rod

**Goal:** a copycat lightning rod with the model and the behaviour of Minecraft's.

| Task | Description | Done |
|---|---|:---:|
| 20.1 | Block: rod 2 × 2 pixels, 12 long, knob 4 × 4 × 4 (decision L1); `facing` in six directions, waterloggable (L2); slots rod and knob (L4). | ✅ |
| 20.2 | Lightning: point of interest of the type lightning rod on all nodes, so that strikes within 128 blocks hit it; redstone signal 15 for 8 ticks when struck (L3). | ✅ |
| 20.3 | Recipe in the stonecutter (L5), names, creative tab, Modrinth text. | ✅ |
| 20.4 | GameTests (strike, signal) and render check. | ✅ |
| 20.5 | The rod states are added to Minecraft's map of points of interest (`PoiTypes.TYPE_BY_STATE`: by name on NeoForge, which runs with Mojang's names, through the access widener on Fabric); a bolt of lightning that joins the level powers the yacc rod it stands on (events `EntityJoinLevelEvent` and `ENTITY_LOAD`, no mixin). | ✅ |

## Sprint 21: Roofs with anchor

**Goal:** every roof block can have an anchor box for a lightning rod on top or a lamp below.

| Task | Description | Done |
|---|---|:---:|
| 21.1 | Block state `anchor` for all roof blocks except the window roof (its glass is in the middle), set with a button in the dialog (decision A1; the wrench keeps its two actions, turning textures and blocks). | ✅ |
| 21.2 | Shapes in `core`: a box of 4 × 4 pixels from the surface to the top of the block (upside down: to the bottom), with collision (A2, A5); top roofs end in the square of the box (A3). | ✅ |
| 21.3 | Skin slot anchor (A4). | ✅ |
| 21.4 | GameTests (shape, collision, a rod on top) and render check. | ✅ |
| 21.5 | The anchors doubled the roof states to about 90,000: the shapes are cached per state without `clear`, `waterlogged` and `powered`, which don't change them, and computed in advance on all cores but one (4 seconds instead of 28 on Fabric). | ✅ |

## Sprint 22: Weather vanes

**Goal:** weather vanes with figures.

| Task | Description | Done |
|---|---|:---:|
| 22.1 | The weather vane: the rod without the knob, upright on a block (decision W7), 16 directions (W2), slots rod and figure (W6), no lightning (W5). | ✅ |
| 22.2 | Figures cross, crescent on a ball and eight-pointed star, 1 pixel thick (W3). | ✅ |
| 22.3 | Animal silhouettes drawn for yacc, about 8 pixels high: rooster, cow, pig, sheep, horse, wolf, cat, fox, rabbit, fish (W4); the figure shapes come from pixel maps in `core`. | ✅ |
| 22.4 | One item per figure, cut in the stonecutter; the dialog changes the figure (W1). | ✅ |
| 22.5 | GameTests and render check. | ✅ |
| 22.6 | The figures turn by any angle with their texture unturned (texture points of the faces); only the rod has collision. The rod reaches into the lowest pixel of the figure above it, so that the animals don't float between their legs. A vane needs a block below that carries its middle (full blocks, anchors, lightning rods) and breaks without it. | ✅ |

## Sprint 23: Release 0.6.0

**Goal:** version 0.6.0 for all ten nodes.

| Task | Description | Done |
|---|---|:---:|
| 23.1 | Version, changelog, README, Modrinth text, screenshots of the new blocks. | ✅ |
| 23.2 | Tests on all nodes, release; Jörn pushes the tag `v0.6.0`. | ✅ |
| 23.3 | Findings of Jörn's test of 0.6.0. | ✅ |
| 23.3.1 | Empty rods, knobs and figures are solid dark iron like hinges (texture `dark_iron`, also in item models since 1.21.11). | ✅ |
| 23.3.2 | Weather vanes face the four directions (block state `facing`); figures fill the width of the block, the rod goes through them. | ✅ |
| 23.3.3 | Cross: the rod crossed by a horizontal beam. Crescent: opening at 45°, one pixel wider in its middle. | ✅ |
| 23.3.4 | Animals: the side views of Minecraft's models, projected and scaled to 16 pixels by a development tool (render check line `silhouettes`). | ✅ |
| 23.3.5 | Weather vane pole: the bare rod over the full block height, for vanes several blocks high. | ✅ |
| 23.3.6 | Dialog: the buttons below the line with the block name. | ✅ |
| 23.3.7 | Steep roofs: the first ridge tile of a block and the hips of the top roof start at the bare crease, so that they cover the end of the ridge below without a gap. | ✅ |

## Sprint 24: Paintbrush

**Goal:** the paintbrush with yacc blocks ([concept review 0.7](concept_review_0.7.md)).

| Task | Description | Done |
|---|---|:---:|
| 24.1 | Concept: the questions in `concept_review_0.7.md`, the paintbrush in `concept.md`. | ✅ |
| 24.2 | `core`: the brush content (skins per slot with rotation and alternate texture, link) and the rules to apply it to other slots (B2), unit tests. | ✅ |
| 24.3 | The item: data component (1.21.1+) with the brush content, item model with tinted bristles (average color of the first skin), tooltip, recipe (I1). | ✅ |
| 24.4 | Right-click: pick up from a yacc block, eyedropper on other blocks (B5); shift-right-click resets (I2). | ✅ |
| 24.5 | Left-click: paint a yacc block without breaking it, items from the inventory, replaced skins back (P1–P4); the neutral brush removes the skins. | ✅ |
| 24.6 | Brush in the off hand when placing (P5); sneak + left-click paints the connected blocks of the same kind (P6, setting `brushFloodLimit`); sound and particles (P7). | ✅ |
| 24.7 | GameTests, render check, docs; tests on all nodes. | ✅ |

## Sprint 25: Create copycats

**Goal:** the paintbrush picks up from and paints the copycats of Create and Copycats+ (C1–C3).

| Task | Description | Done |
|---|---|:---:|
| 25.1 | Create as an optional dependency on the nodes where it exists; the compatibility code loads only with Create. | ✅ |
| 25.2 | Pick up the material of a Create copycat; paint it with the first skin of the brush, the item from the inventory. | ✅ |
| 25.3 | Tests with Create in the dev environment; docs. | ✅ |

## Sprint 26: Release 0.7.0

**Goal:** version 0.7.0 for all ten nodes.

| Task | Description | Done |
|---|---|:---:|
| 26.1 | Version, changelog, README, Modrinth text, screenshots. | ✅ |
| 26.2 | Tests on all nodes; the local tag `v0.7.0` was removed again: the paintbrush is released with 0.6.0 (Jörn, 2026-12-04). | ✅ |

## Sprint 27: Anchor slab

**Goal:** version 0.6.0 again, and the anchor slab ([concept review](concept_review_elevator.md)).

| Task | Description | Done |
|---|---|:---:|
| 27.1 | Concept: elevator and anchor slab in `concept_review_elevator.md` and `concept.md`; the tags of 0.6.0 and 0.7.0 removed, version back to 0.6.0, changelog and README merged. | ✅ |
| 27.2 | `core`: the shape of the anchor slab (bottom and top, slots top, bottom, side, anchor), unit tests. | ✅ |
| 27.3 | The block: placement like slabs, waterlogging, item, recipe, translations, brush kind. | ✅ |
| 27.4 | GameTests, render check; tests on all nodes. | ✅ |

## Sprint 28: Elevator

**Goal:** elevator blocks that take players and their mounts up and down.

| Task | Description | Done |
|---|---|:---:|
| 28.1 | `core`: the search for the target elevator (up and down, unlimited, skipping targets without room), unit tests. | ✅ |
| 28.2 | The block: six face slots, the bare look with arrows (only on sides without skin), item, recipe, translations. | ✅ |
| 28.3 | Client: noticing jumping and crouching on an elevator (also on a mount) and asking the server; server: checks, teleport with mount, cooldown, sound. | ✅ |
| 28.4 | GameTests, render check; tests on all nodes. | ✅ |

## Sprint 29: Release 0.6.0

**Goal:** version 0.6.0 with all its features for all ten nodes.

| Task | Description | Done |
|---|---|:---:|
| 29.1 | Changelog, README, Modrinth text, screenshots. | ✅ |
| 29.2 | Tests on all nodes, release; Jörn pushes the tag `v0.6.0` (created after sprint 32, with the findings of sprints 30–32). | ✅ |

## Sprint 30: Findings of the manual test, more weather vanes

**Goal:** Jörn's findings of 2026-12-04 and four new weather vanes, before the release of 0.6.0.

| Task | Description | Done |
|---|---|:---:|
| 30.1 | The rod of a weather vane ends at the top of the first part of the figure it reaches: inside the crescent, not above the animals. | ✅ |
| 30.2 | Weather vanes with a filled circle, a pentagram and a star of David (outlines), and a creeper head with holes for eyes and mouth. | ✅ |
| 30.3 | Elevators at the build limit are a target: the world counts the place above it as never loaded, so the elevator itself is checked. GameTest. | ✅ |
| 30.4 | Render check, tests on all nodes. | ✅ |

## Sprint 31: Weather vane details

**Goal:** Jörn's wishes of 2026-12-04 for the new weather vanes.

| Task | Description | Done |
|---|---|:---:|
| 31.1 | Pentagram and star of David with lines of two pixels, on a map of 16 pixels (the middle of the pentagram stays open). | ✅ |
| 31.2 | A line of one pixel along the bottom of the creeper, joining the face to the rod. | ✅ |
| 31.3 | The whole figure can be clicked (outline shape of the rod and the rows of the figure), e.g. to give it a skin; the collision stays the rod. Unit test, GameTest. | ✅ |
| 31.4 | Render check, tests on all nodes. | ✅ |

## Sprint 32: Outlines of one pixel

**Goal:** Jörn's test of 2026-12-04: the outlines of two pixels made the pentagram and the star of David unrecognizable.

| Task | Description | Done |
|---|---|:---:|
| 32.1 | Pentagram and star of David with lines of one pixel on a map of 15 pixels again (as in task 30.2); render check, tests on all nodes. | ✅ |

## Sprint 33: Concept and plan for 0.7.0

**Goal:** the four parts of the prompt of 2026-12-13 are reviewed, with proposals and measured numbers ([concept review](concept_review_performance.md)), and planned.

| Task | Description | Done |
|---|---|:---:|
| 33.1 | Review: ridges of even roofs, skinned blocks, connected textures, performance; proposals and open questions in `concept_review_performance.md`. | ✅ |
| 33.2 | Baseline: the render check line `benchmark` also counts the block states per block and measures the shapes and Minecraft's state caches (87,696 states, 5.5 s and 4.8 s on one thread). | ✅ |
| 33.3 | Plan of the sprints 34–38. | ✅ |

## Sprint 34: Ridges of even roofs

**Goal:** a shingled roof of even width has a ridge at the top (decisions E1–E4).

| Task | Description | Done |
|---|---|:---:|
| 34.1 | `core`: half ridge tiles along the high side of a roof block (and along the second high side of an inner corner), on the top row of its shingles, two tiles per block like top roofs; the halves of two blocks match. Unit tests. | ✅ |
| 34.2 | The context of a block: what its look takes from its neighbours without a block state, asked when it is drawn (all four models) and clicked; part of the key of the quad cache. A shingled roof whose high side meets the high side of the same roof carries the ridge. GameTests. | ✅ |
| 34.3 | Render check scene `even-ridge` (hipped roof of 6 × 4, L-shaped ridge, wide and steep pairs); concept; tests on all nodes. | ✅ |

## Sprint 35: Skinned blocks keep their skin

**Goal:** a block that shows a skin is not reskinned by accident (decisions K1–K6).

| Task | Description | Done |
|---|---|:---:|
| 35.1 | Right-click with a block on a face that shows a skin changes nothing and is used normally (the block is placed). | ✅ |
| 35.2 | The fill of the brush paints only blocks without any skin and passes the others; the clean brush still cleans all; the same for Create's copycats. | ✅ |
| 35.3 | GameTests, concept (the README gets its text with the release, 38.1); tests on all nodes. | ✅ |

## Sprint 36: Performance

**Goal:** fewer block states, simpler shapes and a faster start (findings P1–P7).

| Task | Description | Done |
|---|---|:---:|
| 36.1 | Hit boxes of half blocks (P1): a cell is solid if the roof fills a fifth of it. The occlusion stays at 1/8 and counts a cell as soon as the roof reaches into it (P2). Unit tests for all roof types. | ✅ |
| 36.2 | Boxes and faces separately (P5): the boxes of a state when Minecraft asks for its shape, the faces when the block is first drawn or clicked. | ✅ |
| 36.3 | Top roofs with one property `form` instead of eight booleans (P3); top roofs of older worlds are recomputed from their neighbours when they are loaded. GameTests. | ✅ |
| 36.4 | `partner` with only the profiles a roof can meet; the window roof without `shape`, `partner` and `anchor` (P4). | ✅ |
| 36.5 | One quad cache for all models (P6); no mob spawns on roofs (P7). | ✅ |
| 36.6 | Measurement (37,040 states; shapes 0.5 s instead of 5.5 s, state caches 1.0 s instead of 4.8 s), render check, concept; tests on all nodes. | ✅ |

## Sprint 37: Connected textures

**Goal:** skins with connected textures connect between roof blocks at the same height (decisions C1–C4).

| Task | Description | Done |
|---|---|:---:|
| 37.1 | Roofs tell the skin they show on a side as their appearance (`getAppearance`, NeoForge 1.21.1); the slot a block shows to a side is the one with the largest area seen from there. | ✅ |
| 37.1.1 | Roofs appear as their skin only to other roofs, so that an ordinary block next to a roof does not connect to it while the roof does not connect to the block. | ✅ |
| 37.2 | The model asks the model of the skin block for its quads at the position of the block, in a view of the world that shows only the roofs at the same height; the faces take the part of the atlas that the quad shows. The textures are part of the key of the quad cache. | ✅ |
| 37.3 | Tests with Create (render check `create.txt`: casing and framed glass on roofs), GameTest, concept; tests on all nodes. Minecraft 1.21.11 and newer and Fabric have no mod to test with and stay as they are (questions Q2, Q5). | ✅ |

## Sprint 38: Release 0.7.0

**Goal:** version 0.7.0 for all ten nodes.

| Task | Description | Done |
|---|---|:---:|
| 38.1 | Version, changelog, README, Modrinth text, screenshot of the connected textures. | ✅ |
| 38.2 | Tests on all nodes; Jörn pushes the tag `v0.7.0`. The changelog and the texts are completed after the sprints 39 and 40, which belong to 0.7.0 (answers of 2026-12-13): done with sprint 40, whose tip passed the tests on all ten nodes (2026-12-13). Open: the tag. | |

## Sprint 39: Block states of the doors

**Goal:** fewer block states of the doors, now, while the mod is in alpha (answer to Q3), without breaking the doors of saved worlds.

What a door block shows only because of its neighbours leaves the block state and is asked when the block is drawn, like the ridge of even roofs (the context of sprint 34):

  - `bottom` (door skins show their lower half on the bottom row): from the block below.
  - `hinge_style` of extensions: from the hinge in their line. The hinge blocks keep the property; it is the style of the door.

`open`, `wing`, `part`, `hinge`, `knuckles` and `powered` stay as they are: the open doors of saved worlds need the first three, and the knuckles are passed on along a line of blocks by Minecraft's neighbour updates. Properties that a block no longer has are skipped when a world is loaded, so no migration is needed and no door changes its look.

| Task | Description | Done |
|---|---|:---:|
| 39.1 | The context of a block may replace its faces, not only add some. Door blocks without `bottom`; extensions without `hinge_style`; the dialog and new hinges take the style from the hinges of the door; a change of the style redraws the whole door. | ✅ |
| 39.2 | GameTests, measurement (22,832 states in all), render check, concept; tests on all nodes. | ✅ |

## Sprint 40: Connected textures with Fusion

**Goal:** skins of mods that connect their textures with Fusion (Rechiseled, Rechiseled: Create, Connected Glass by Supermartijn642) connect on roofs like those of Create (answers to Q2 and Q5), on NeoForge and Fabric, for the versions of Minecraft Fusion exists for.

| Task | Description | Done |
|---|---|:---:|
| 40.1 | Research: how Fusion's models choose their textures (the API a block needs to appear as its skin, and how to ask a model for its quads in the world) on NeoForge and Fabric, and for which versions of Minecraft Fusion and the three mods exist. Result in the concept. Fusion asks `getAppearance` on both loaders and draws sides in up to four quarters; Fusion, Rechiseled and Connected Glass exist for all ten nodes, Rechiseled: Create for NeoForge 1.21.1 only. | ✅ |
| 40.2 | Fusion as optional development dependency of the nodes it exists for; roofs appear as their skin to Fusion; the models ask the model of the skin in the world (NeoForge since 1.21.11: parts; Fabric: the renderer API). | ✅ |
| 40.2.1 | Textures in pieces: a side of a skin may be drawn in several quads (Fusion's quarters); the faces are cut along them (`UvClip` in `core`). | ✅ |
| 40.2.2 | `-Pfusion` loads Fusion, Rechiseled and Connected Glass in the development runs of all nodes (Modrinth Maven); their Fabric jars need Loom 1.19. | ✅ |
| 40.2.3 | NeoForge 1.21.11: the layer of a skin is asked like for a block in the world; Connected Glass was drawn solid. | ✅ |
| 40.3 | Render check with Rechiseled and Connected Glass (`contrib/rendercheck/fusion.txt`), GameTests, concept; tests on all nodes. | ✅ |

## Risks

| Risk | Effect | Mitigation |
|---|---|---|
| Copycat rendering is the hardest part and differs between loaders and Minecraft versions. | Delays in sprints 2, 14 and 15. | Geometry and UV mapping in `core`, so that only the conversion to quads is loader-specific. Sprint 2 proves the approach on a simple cube before any roof is built. |
| Skin blocks from other mods with unusual models (connected textures, several layers, emissive parts). | Wrong or missing textures. | Use only the first quad per face; blacklist tag and configuration; fall back to the particle texture. |
| Many skins of many blocks make chunk rebuilds slow. | Lag in large builds. | Cache baked quads per (shape, skins, rotations); measure in 9.2. |
| Mixed corners have many combinations. | Sprint 8 grows. | Catalogue first (8.1); rare combinations may move to a later release. |
| The swinging door moves many blocks and needs free space checks and temporary collision. | Sprint 11 grows. | Geometry in `core` with unit tests; the open door uses real blocks at the open positions. |
| Per-entity collision is predicted by the client. | Players rubber-band at filter blocks. | Sync the settings (13.4) and test on a dedicated server. |

## Decisions

Answers to the questions of the [concept review](concept_review.md) (2026-11-29). They are written into the [concept](concept.md).

| Question | Decision |
|---|---|
| 1–4 Naming and typos | Name yacc ("Yet Another CopyCat"), typos fixed. "heh" is the example hinge – extension – hinge: a door three blocks wide that opens into two wings of 1.5 blocks. |
| R1 Roof skins | Slope, bottom, side; the side skin also covers the back face. |
| R2 Upside down | All roof blocks have `half` like stairs. |
| R3 Top roof shape | Neighbours at the same height first. If the top roof is surrounded by air, the roof blocks around the block below (upside down: above) determine its shape. |
| R4 Top roof shapes | `ridge`, `hip_end`, `pyramid`, `ridge_corner`, `ridge_t`, `ridge_cross`. |
| R5 Corners | Block state `shape` like stairs. |
| R6 Mixed corners | Part of the first release (sprint 8): a gap in current roof mods. |
| R7 Corner skins | One slope skin for both slopes. |
| R8 Window | Skylight in the slope; glass, stained and tinted glass, panes; translucent. |
| R9 Collision | Steps of 1/8 block; 45° and wide roofs can be walked up, steep roofs not. |
| R10 Waterlogging | Yes. |
| S1 Texture rotation | Shift-left-click with an empty hand, without breaking. Also any wrench (`c:tools/wrench`) and a yacc wrench that can be turned off. |
| S2 Skins by right-click | Yes, and in the dialog. |
| S3 Allowed skins | Full cubes without block entity; tags and configuration options for whitelist and blacklist. |
| S4 Skin behaviour | Only the look; light of the brightest skin (configurable). |
| S5 Texture choice | 90° rotation and side or top texture of the skin block. |
| S6 Recipes | Stonecutter like Create's copycats: andesite alloy (if Create is installed), granite alloy (2 copper nuggets + 2 granite), stone alloy (2 smooth stone + 2 iron nuggets); 2 roofs, 3 door blocks or 1 filter block per alloy; own alloys can be turned off. On 1.21.1, yacc adds a copper nugget (vanilla only from 1.21.9 on). |
| S7 Drops, pick block | Drops block and skins; Ctrl + pick block keeps the skins. |
| D1 Opening | Right-click with an empty hand and redstone; no lock. |
| D2 Movement | The whole door swings around its hinge (solution a); it only opens if the space is free. |
| D3 Thickness | 3/16. |
| D4 Shape | Any connected shape in one plane ("round doors", Hobbit doors); maximum size configurable. |
| D5 Broken hinge | One remaining hinge keeps the door; without hinges it cannot open. |
| D6 Top and bottom hinges | Garage door and drawbridge. |
| D7 Door skins | Lower half on the bottom row, upper half above; rotating cycles through upper/lower texture and rotations. |
| D8 Sides | One skin for both sides. |
| D9 Facing | Property of the whole door. |
| F1 Shapes | Full block first. |
| F2 Matching | AND (e.g. only baby cows or only baby zombies); within a category group, any value is enough. |
| F3 Categories | player, hostile, neutral, friendly, projectile, item, vehicle; child, adult; players by name. |
| F4 Permissions | Owner and operators. |
| F5 Pathfinding | Mobs always see a solid block: a trap or obstacle. |
| F6 Light and view | Light like the skin; no suffocation overlay. |
| T1 Build | Stonecutter like c0de, only `1.21.1-neoforge` active until sprint 14; geometry in `core`. |
| T2 License | BSD 3-Clause. |
| T3 Publishing | Modrinth and CurseForge, environment "client and server". |
| T4 Languages | `en_us`, `de_de`. |
| T5 Workflow | All c0de rules: sprint branches, prompt log, ✅ tracking, the shared VM. |

### Decisions for 0.6.0

Answers to the questions of the [concept review for 0.6.0](concept_review_0.6.md) (2026-12-03). Jörn chose A1, L1, W1 and S3; the proposals of all other questions apply.

| Question | Decision |
|---|---|
| L1 "Foot" of the rod | The knob of 4 × 4 × 4 pixels at the tip of Minecraft's lightning rod. The anchor box is 4 × 4 pixels; a weather vane is the rod without the knob. |
| L2–L5 Lightning rod | Placed on any face like Minecraft's rod, waterloggable; attracts lightning within 128 blocks and gives a redstone signal when struck; no oxidation; slots rod and knob; one rod per alloy in the stonecutter. |
| A1 Anchor | A setting (block state `anchor`) of all roof blocks except the window roof, in the dialog, not separate items. |
| A2–A5 Anchor box | 4 × 4 pixels in the middle, from the roof surface to the top of the block (upside down: to the bottom), with collision; top roofs end in its square; own slot anchor. |
| W1 Weather vane items | One item per figure, cut in the stonecutter; the dialog can change the figure. |
| W2–W7 Weather vanes | 16 directions, no turning by wind; figures 1 pixel thick at the top of the rod (cross, star 8 pixels wide; crescent with horns up on a ball; animals about 8 pixels high: rooster, cow, pig, sheep, horse, wolf, cat, fox, rabbit, fish); no lightning; slots rod and figure; only upright on a block. |
| H1–H4 Hinges | Own slot hinge (dark iron while empty), not covered by the link; styles none, small (current) and large (two bands of 12 pixels, vertical for garage doors and drawbridges), set per door in the dialog of a hinge, default small; extensions in line with a hinge show them too. |
| S1 Slots | Roofs slope, bottom, back, left, right, ridge, anchor; window roof plus glass; doors front, back, edge, hinge; filter block the six faces; lightning rod rod and knob; weather vane rod and figure. |
| S2–S4, S6 Link | One link button per block, on for new blocks: the first slot covers all faces, the others are greyed out. Right-click applies to the first slot while linked, else to the slot of the face. Rotation and alternate texture stay per slot. |
| S3 Link off | The other slots start empty; only the first slot keeps its item. Switching the link on gives the items of the other slots back. |
| S5 Old worlds | Blocks of 0.5.0 load with the link off; the side skin of roofs covers back, left and right. |
| O1–O5 Off hand | The off hand block becomes the skin of the first slot (link on); the item is taken from the main inventory first (last slot first), then from the off hand; nothing in creative mode; blocks that are not allowed are ignored. Door blocks take the first skin of the door they join unless the off hand holds a block, using one item of it from the player (nothing in creative mode; without an item they stay empty, so no skin is made from nothing). |
| P1–P2 Order | Sprints 16–23 as planned, for all ten nodes. |

### Decisions for 0.7.0

Proposals of the [concept review of 2026-12-13](concept_review_performance.md); its questions Q1–Q4 are open, and the proposals apply until they are answered.

| Question | Decision |
|---|---|
| E1–E4 Ridge of even roofs | Two blocks of the same shingled roof whose high sides meet carry a ridge, each one half with its own ridge skin; inner corners on both high sides. Not the lower half of the steep roof (flat at the top). No block state: the block looks at its neighbour when it is drawn and clicked. |
| K1–K2 Right-click with a block | Only a face without a skin takes the block as skin; on a face that shows a skin the click is used normally. Skins are replaced in the dialog or with the brush. |
| K3–K6 Fill of the brush | Paints only blocks without any skin and passes the others, also the clicked one and Create's copycats. A left-click still repaints; the fill of the clean brush still cleans all blocks. |
| C1–C4 Connected textures | The faces take the texture that the model of the skin block gives at the position of the block; yacc blocks tell their skin as their appearance. Only roofs at the same height connect. NeoForge 1.21.1 first, where Create is there to test with. |
| P1–P2 Hit boxes | Cells of half a block, solid if the roof fills a fifth of them, for collision and outline; the occlusion (light, hidden faces) stays at 1/8 block. |
| P3–P4 Block states | Top roofs: one property `form` (47 forms), recomputed for older worlds. Roofs: `partner` only with the profiles a block can meet; the window roof without `shape`, `partner`, `anchor`. |
| P5–P7 | Boxes at the start, faces when first needed; one quad cache; no mob spawns on roofs. |
| P8 Doors | Answer to Q3: now. `bottom` and the hinge style of extensions leave the block state and follow from the neighbours (sprint 39): 6,528 states, no migration. |
| Q2, Q5 Connected textures of other mods | Create and the mods of Supermartijn642 with Fusion (Rechiseled, Rechiseled: Create, Connected Glass) are supported, on NeoForge and Fabric (sprint 40). |
| Q4 Clean brush | Its fill cleans all connected blocks, skinned or not. |
