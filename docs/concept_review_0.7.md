# Concept review of the paintbrush (2026-12-03)

This file lists the questions about the paintbrush (prompt of 2026-12-03 in [zz_prompts.md](zz_prompts.md)) that had to be answered before sprint 24 could start. Each question came with a proposal. **Jörn answered on 2026-12-03:** connected copycats are those of the same kind (P6, changed); the eyedropper (B5), camouflage only (B1) and Create in a sprint of its own (C1) as proposed; the proposals of the other questions apply.

The feature: a thick square **paintbrush**. Right-clicking a copycat block picks up its camouflage; left-clicking a copycat (or placing a block with the brush in the off hand) applies it, with skins taken from the inventory. A brush in the neutral state (white bristles) removes the camouflage. Sneaking while left-clicking paints the block and all connected copycats. Shift-right-clicking resets the brush.

## 1. What the brush carries

| # | Question | Proposal |
|---|---|---|
| B1 | What does "the camouflage settings" contain? | The skin of every slot (the block, not the item stack), the texture rotation and the alternate texture of every slot, and the link state. Not the shape settings (facing, hinge style, anchor, figure): the brush paints, it doesn't reshape. |
| B2 | Source and target have different slots (a roof has slope, bottom, back, left, right, ridge, anchor; a door front, back, edge, hinge). | Slots with the same name are copied. A target slot the brush has no value for gets the brush's first skin if the brush is linked, and stays as it is if not. A linked brush makes the target linked. |
| B3 | How does the brush show what it carries? | The bristles take the average color of the first skin's texture (white in the neutral state). The tooltip lists the skins per slot and "linked". |
| B4 | Picking up from a block without skins? | The brush becomes neutral, as if reset. |
| B5 | Right-clicking a block that is not a copycat (e.g. a stone block): pick it up as a single linked skin, like an eyedropper? | Yes: the brush then carries that block as the skin of all slots (linked). That makes painting from a sample block possible. |

## 2. Painting

| # | Question | Proposal |
|---|---|---|
| P1 | Left-click normally breaks blocks. | Left-clicking a copycat block with the brush paints it and never breaks it (also in creative). On other blocks the brush does nothing; it isn't a tool. |
| P2 | Items for the skins? | Taken from the inventory (the off hand last, like when placing). Skins that the block has and that are replaced go back into the inventory (or are dropped if it is full). In creative mode nothing is taken or given back. |
| P3 | Not enough items in the inventory? | The slots that can be paid are painted, the others keep their skin; a message in the action bar names what was missing. |
| P4 | Neutral brush: "removes all camouflage blocks and resets the link state". | All skins go back to the inventory, the rotations and alternate textures are reset, the block is linked. |
| P5 | Brush in the off hand while placing a block: which wins over the 0.6.0 rule "a block in the off hand becomes the skin"? | The brush: the new block is painted like with a left-click. A neutral brush in the off hand does nothing. |
| P6 | Which copycats are "connected" for sneak + left-click? | **Decided: the same kind only.** The copycat blocks of the clicked block's kind that touch it face to face, and the ones touching those, and so on. Kinds: roofs (all roof blocks, with corners, caps and window roofs), doors, filter blocks, lightning rods, weather vanes (with poles). At most 256 blocks per click (a setting `brushFloodLimit`). |
| P7 | Sound and particles? | A soft brushing sound and particles in the color of the brush on every painted block. |

## 3. The item

| # | Question | Proposal |
|---|---|---|
| I1 | Recipe? | Shaped: white wool on top, a yacc alloy (any of the three) in the middle, a stick below. One brush, which doesn't stack and doesn't wear out. |
| I2 | Shift-right-click resets the brush: also when aimed at a block? | Yes, anywhere: shift-right-click with the brush always resets it (the dialog of yacc blocks opens only with an empty hand anyway). |
| I3 | Shape of the item? | A flat square brush (about 4 × 4 pixels of bristles, 2 pixels thick) on a wooden handle, as an item model; the bristles are tinted. |

## 4. Copycats of other mods

| # | Question | Proposal |
|---|---|---|
| C1 | Which other mods? | **Create** (its copycat step and panel) and the mods built on its copycats, such as **Copycats+**. Both exist for 1.21.1 on NeoForge and Fabric. Other mods (Framed Blocks, …) on request later. |
| C2 | How much is supported? | Create copycats have one material (a block state) and no rotation: picking one up gives a linked brush with that block; painting one sets the material to the brush's first skin, with the item taken from the inventory like Create does. |
| C3 | Dependency? | Optional: the compatibility code runs only when Create is loaded, so yacc doesn't require it. It is built and tested on the nodes where Create exists (1.21.1). |

## 5. Plan

| # | Question | Proposal |
|---|---|---|
| R1 | Sprints? | 24: the brush with yacc blocks (B, P, I), 25: Create copycats (C), 26: release 0.7.0. On 2026-12-04 Jörn decided to release the paintbrush with version 0.6.0 instead. |
