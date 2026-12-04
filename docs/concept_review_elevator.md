# Concept review: elevator and anchor slab (2026-12-04)

This file lists the questions about the elevator and the anchor slab (prompt of 2026-12-04 in [zz_prompts.md](zz_prompts.md)). Each question came with a proposal. **Jörn answered on 2026-12-04:** the elevator searches without a limit (E1) and shows its arrows only without camouflage (E4); players and their mounts use it (E5); the anchor slab comes as bottom and top slab (A1). The proposals of the other questions apply.

They are part of **version 0.6.0**: the tags of the prepared releases 0.6.0 and 0.7.0 were removed, and 0.6.0 is released once these features are tested, with everything of sprints 16–28 (decision of 2026-12-04).

## 1. Elevator

| # | Question | Proposal / decision |
|---|---|---|
| E1 | How far does the elevator search, and which elevators are a target? | **Decided: without a limit**, straight up or down in the column of the block, to the build limit. Any elevator counts, whatever its skin, if the player (with the mount) fits above it; otherwise the search goes on. |
| E2 | How does the server know that the player jumps or crouches? | The client sees it: when the player starts to jump (or starts to crouch) while standing on an elevator, it sends a small packet to the server. The server checks that the player really stands on an elevator, searches the target and teleports. Jumping normally goes on when there is no target; going up, the jump is replaced by the teleport. |
| E3 | Where does the player land? | On top of the target elevator, at the same position within the block, with the same view direction and without fall speed. A short cooldown (10 ticks) prevents chains while the key is held. A soft teleport sound plays at both ends. |
| E4 | Look? | A full block with six face slots like the filter block (linked by default). **Decided:** without camouflage it looks like the bare filter block with an up/down arrow in the middle of each side; with camouflage it looks like its skin only, the arrows are hidden. A side without skin shows its arrow. |
| E5 | Who uses it? | **Decided: players and their mounts.** A player riding a horse, pig, strider or similar on an elevator takes the mount along: jumping (the mount's jump) goes up, crouching goes down. Crouching also makes the player dismount in Minecraft; the mount is teleported first, so the player gets off at the lower floor. Mobs without a rider walk over elevators normally. |
| E6 | Redstone, collision? | A normal full block: solid, mobs can stand on it, no redstone behaviour. |
| E7 | Recipe? | Stonecutter: one elevator per alloy, like the filter block. |

## 2. Anchor slab

| # | Question | Proposal / decision |
|---|---|---|
| A1 | Variants? | **Decided: bottom and top slab**, placed like Minecraft's slabs (by the clicked half). No double slab. |
| A2 | Shape? | The slab (8 pixels high) with the anchor of the roofs in its middle: a box of 4 × 4 pixels from the top of the bottom slab up to the top of the block (for a lightning rod or weather vane on it), or from the bottom of the top slab down to the bottom of the block (for a lantern hanging from it). |
| A3 | Slots? | **top, bottom, side** of the slab and **anchor**, linked by default. |
| A4 | Waterlogging, recipe? | Waterloggable like slabs; stonecutter: two anchor slabs per alloy. |

## 3. Plan

| # | Question | Proposal |
|---|---|---|
| R1 | Sprints? | 27: concept, version back to 0.6.0, the anchor slab; 28: the elevator; 29: release 0.6.0. |
