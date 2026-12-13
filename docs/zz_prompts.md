# Prompts

This file collects all prompts used to work on this repository.

## 2026-11-29 – Concept review and implementation plan

The minecraft-yacc project is another Minecraft related project I want to start. Please review the docs/concept.md and create an implementation plan based on this.

## 2026-11-29 – Answers to the concept review

Yes, yacc follows all c0de rules and please fix the implementation plan of minecraft-c0de. Here my answers:
1.1 The name is yacc (For Yet Another CopyCat
1.2: Yes, please fix them
1.3: heh is the example, it stands for Hinge-Extension-Hinge, which should build a 3 block wide door that opens into two 1.5 wide wings
1.4 fix that, please

R1: yes, that is what I meant
R2: Yes
R3: That should be the base behaviour but only covers a part of the scenarios. When building a regular roof that finishes with a single top roof block on y, it is surrounded by air. the next roof blocks surround the block y-1 and determine its shape. This scenario also needs covering.
R4: Yes, follow your suggestion
R5: Yes, follow your suggestion
R6: They should be part of the first release, as this is a huge gap in current roof mods
R7: Yes
R8: Yes, follow your suggestion
R9: Yes, follow your suggestion
R10: Yes, follow your suggestion

S1: Yes, follow your suggestion, also support any wrench from other mods and add a wrench item to the mod which can be turned off in its config
S2: Yes, follow your suggestion
S3: Yes, follow your suggestion, also add a config option in this mods config, so we don't depend on other mod authors supporting yacc
S4: Yes, follow your suggestion
S5: Yes, follow your suggestion
S6: Recipes should follow the create copycat behaviour, using a stonecutter with andesite alloy if Create is installed. Introduce Granite alloy and stone alloy as our own alternatives. A granite alloy item is crafted shapelessly from two copper nuggets and two granite blocks, a stone alloy is crafted shapelessly from two smooth stone and two iron nuggets. Cutting one alloy will always yield 2 roof blocks of the chosen type, it will yield 3 of each door block type and one filter block. The alloys can be turned off in the config
S7: Yes, follow your suggestion

D1: Yes, follow your suggestion.
D2: Go with solution a
D3: Yes, follow your suggestion.
D4: "Round doors" are allowed. Who doesn't want a giant Hobbit door in their base
D5: Yes, follow your suggestion.
D6: Yes
D7: Yes, follow your suggestion but you can cycle through a doors upper/lower texture by "rotating" it.
D8: Yes, follow your suggestion.
D9: Yes, follow your suggestion.

F1: Yes, follow your suggestion.
F2: It should be AND, allowing to filter only baby cows or only baby zombies etc.
F3: Yes, follow your suggestion.
F4: Yes, follow your suggestion.
F5: The block is always treated as a solid block by entities, serving as a trap or obstacle
F6: Yes, follow your suggestion.

T1: Yes, follow your suggestion.
T2: Yes
T3: Yes, also published on curseforge
T4: Yes
T5: Yes

I have initialized the github repository. When you processed my answers, create the initial commit with the resulting documents on the main branch as it is still completely empty. Then start with the sprints. Only pause if you need something from me.

## 2026-11-29 – Publishing after 0.3.0, window roof and shingled roofs

The modrinth project ID is jj78gtrh. The curseforge slug is yacc. Before pushing anything to the sites, I would like to reach v0.3.0 first and not spam the sites with dev releases. I have added the tokens but please disable the pushing to the sites until we are finished with v0.3.0 in the current implementation plan

From the screenshots, I have the following findings:
- The window block should have a border around the glass and should just be a diagonal pane. The sides (apart from the width of the border and the back should be invisible and the border should be about as wide as a door.
- For every block variant, I would like to have a shingled version. One thing I like about Macaws Rofs is that you have two rows per block that look like overlapping tiles. That version should also have raised edges on outer corners. A good illustration can be found here: https://media.forgecdn.net/attachments/492/455/2022-09-02_17.jpg

## 2026-11-29 – CurseForge ID and manual tests

The numeric curseforge ID is 1840104. Before pushing: Is there a way, I can test in game manually?

## 2026-11-29 – Findings of the first manual test

Findings so far:
- No icons in the inventory and the creative tab.
- When right clicking a window frame with another block, the initial border block is not returned.
- While the blocks are not skinned, I would prefer a metallic scaffolding look, pretty much like the create copycat block has

## 2026-11-29 – Findings of the second manual test

More findings after the test with the updates:
-Yes, transparent wireframes like in create are preferred.
- The ridges between the upper and lower shingle for the shingled blocks need more contrast. They should always use the side texture of the block we place on the slope.
- The corners on shingled roofs should be more pronounced on the regular roof.
- The ridges of corners on the regular roof don't connect properly. There is a 1 pixel big gap between them. Ideally, thes should appear as if they would overlap as well.
- There is a bug in the corner of the upper steep roof. When placing outer corners, there is an additional square diagonally opposite of the blocks floor
- The ridge on the steep roof should be a bit wider and higher. They also need to use the side textures on the sides to show that they are overlapping the corners
-The ridges on the wide roof have the right width, but should be a bit higher, too and also use the side textures
- The ridges on the wide roof end in a triangle in both directions, they should also look like they overlap.
- All ridges should consist of w parts like the shingles. The idea is that a ridge covers the edges, where two shingles meet in a corner to prevent water from getting through there. That is also the reason why the upper shingles overlap the lower ones, and the same applies to the ridge shingles. They overlap the edge and the ridge below it.

## 2026-11-29 – Server checks and silent clients

The VM is back at 192.168.178.103, please run the server checks and please turn off the music when running local clients

## 2026-11-29 – Findings of the third manual test

There are still some issues:
- The top roofs don't have ridges but they should
- The upper half of the corners of a lower steep roof don't align properly with the neighboring tiles but instead with their own ridge.
- The corners of the lower shingle of every shingled roof have a small triangle connecting the shingle to the upper corner of the ridge. That should not be possible, as the ridge is lying on top of that shingle.
- The ridges of the corners end at the block boundaries. This way they don't look like they overlap. The visual model of the ridge should overlap the corner.

When creating the surface of overlapping shingles, the shingles are just flat panes and the ridges are half cylinders lying on top of their corners, covering them. If there is a corner and some roof below, those ridges should overlap those slightly

## 2026-11-29 – Findings of the fourth manual test

Findings:
-The lower ridge of the upper wide roof has some weird dark hue to it, unlike all the other edges
- Something very similar happens to every second ridge of the regular roof
- When looking at the bottom of a ridge, the texture is flickering as if two shapes at the same position
- When there is no roof diagonally below a top roof, it defaults to a pyramid. It shows a ridge going in that direction. That is wrong if there are no roof tiles in the row bellow it. I built an asymmetric roof that has only tiles on one side and a roof tile at the top. This looks weird because every top roof tile assumes there is a roof orthogonally to it
-I have built an inner corner with top roofs above. The one facing south above the corner displays the ridge correctly as a straight piece from east to west, the one facing east  displays the north-south ridge and one facing east, That happens with the regular roof, the wide roof and the steep roof
The texture of the shingled steep top roof has some weird red overlaying texture on the ridge, even before right clicking it with a block

## 2026-11-30 – Findings of the fifth manual test

I just tested it and there are a couple of new bugs:
- On the regular roof with an L shape, the ridge disappears completely, when there are no rof tiles below one of the sides. The ridge should still be there see screenshots/2026-11-30_18.21.08.png
- The ridges are gone on the steep roof top there as well for tiles that were already there (same issue). Newly placed steep roof top tiles just look like cubes
- Flat roof top tiles behave like the regular ones, the ridge is missing even though there are roofs on one side below it
- On the outer corners, there is a 1 pixel gap again between the ridges of the tiles and a tinier gap between the upper and lower ridge of the same tile. This is especially pronounced on the steep roofs (Screenshots 2026-11-30_18.31.07 and 2026-11-30_18.32.32

## 2026-11-30 – Findings of the sixth manual test

I tested again:
- There is still a bug with the regular  top roof coner in an L shape. It does not show any ridge even though there are top roofs east and south of it (Screenshot 2026-11-30_19.40.20.png)
- The steep roof corner's outer sides are not sloped, the inner slope does not match the surrounding tiles and there is no ridge (2026-11-30_19.43.33.png)
- On the wide roof, there is only a ridge facing south and none facing east

## 2026-11-30 – Release tag

That looks OK for now but there is no v0.1.0 tag for me to push

## 2026-11-30 – Start of sprint 10

Tag pushed, start sprint 10

## 2026-11-30 – Start of sprint 11

Test look good, please start sprint 11. Also, it would be nice to be able to place an extension block into an empty space next to a hinge by placing it against the surrounding walls if there is a door block in any of the adjacent fields. At the moment, they must be placed against other hinges or extension blocks.

## 2026-11-30 – Findings of the sprint 11 test

Tests look mostly good. I created an irregular door like this (W means wall, D is a door extension and H is the hinge:

```
WWD
WWD
WDD
WD
WH
```

This door refused to open, because the wall blocks in the upper two layers were in the way. Apparently, the door clips the corner of those blocks. Removing them solves the issue but prevents me from creating walls around round doors.  I think we need to limit the collision check to the initial and final position.

Otherwise, please go ahead with as many sprints as you can until you need something from me

## 2026-12-01 – Findings of the sprint 12 and 13 test

Findings in my current test:
- Doors flicker before they reach their final open/closed position
- The cross texture of the filter block flickers on the sides where it touches other blocks
- Instead of a "Filter..." button on the settings dialog of the filter, show the content of the second dialog directly
- The buttons for entity types in the dialog are too narrow, the text inside scrolls back and forth. This will be worse in languages with longer translations. Only show 2 next to each other.
- The text for the invert button is very long. Just "Block" and "Pass" are sufficient. Place that button left of the redstone button and change that buttons text to "Redstone inverts" , 
- The checkmarks change the length of the text in the buttons. Instad of using them, just chage the button background color
- There should be an additional button in the dialog that allows for configuring all connected filter blocks together

## 2026-12-01 – Texture of moving doors

I have tested the filter block in various versions. Everything looks fine. I just noticed one thing:
The texture of the camouflage block changes when a door moves, e.g. with a drawbridge made of spruce logs: When it is closed, I see the side texture, when it is open, I see the top section. I would expect the texture to stay the same.

## 2026-12-01 – Findings: see-through roofs, filter flicker, redstone, hinges, nuggets, alloys, light

I have been running more tests and found a few issues:
- When looking through the root, the roof top, the shingled roof, the shingled roof top, the steep roof lower half, the steep top roof, the shingled steep roof lower half, the shingled steep top roof, the wide roof upper half, the shingled wide roof lower half, the shingled wide roof upper half and the shingled wide roof top, I see through the block below the roof block and see a off white square there, not the top of the dirt block that is 2 blocks below the roof. My expectation is to see the top of the block below, like with glass. The roof window, top roof, upper steep roof, upper shingled steep roof, lower wide roof and wide roof top are not affected.
- There is still some texture flickering on the side and bottom of the filter block
- When one filter block gets a redstone signal, connected blocks should get it, too
- At the moment, only the hinge gets some visible hinge blocks. All extensions in a line with a hinge should get it.
- The copper nugget should have the shape of the gold nugget instead of a copper coin
- The alloy blocks should look more like the create andesite alloy
- Putting glowstone on the underside of a roof does not emit any light

## 2026-12-01 – Start sprint 14

Tag pushed, start sprint 14

## 2026-12-02 – Release 0.4.0

git push --tags

## 2026-12-02 – Start sprint 15

start sprint 15 and please update the modrinth.md with the current project state

## 2026-12-02 – Warning of the 26.2 client

The 26.2 client that you left open, shows a warning: Mod yacc uses the deprecated `logoFile´ property; change to ´bannerFile´ and/or (for square icons)´iconFile´. Did you see and address that?

## 2026-12-02 – Release 0.5.0

Tag pushed

## 2026-12-03 – Features for 0.6.0 (sprint 16 ff)

I have a few features I want to add for version 0.6.0 (sprint 16 ff):
- A copycat lightning rod: Using the same model as the original minecraft lightning rod and implementing the same logic that it draws lightning strikes and thus protects the surrounding area. Of course, as a copycat, we can camouflage it.
- Another set of roof blocks named e.g. roof with anchor, almost idential to the ones we have, but every block has a square box in its center with the size of a lightning rod foot. This can be used to put a lightning rod on top or serves as an anchor for a lamp, when the roof block is placed upside down. it should have its own comaoflage setting. The steep top roof variant for this is pointy at the top, here it would be sufficient to just end in a square instead of a point.
- Based on the lightning rod, I want a set of weather vanes. They should look like the rod without the foot and have a special feature at the top that is a bit thinner than the rod itself:
  - a cross beam, creating a christian cross
  - a half moon similar to (https://preview.redd.it/hi-does-anybody-know-why-there-is-a-moon-crescent-on-the-v0-nj4guezgl5la1.jpg?width=1080&crop=smart&auto=webp&s=8f5a0c453249b314a7534047f7a25180960d5256)
  - a 8 pointed star
  - the 2d silhouettes of various minecraft animals, seen from the side and scaled down to be around 2/3 the height of the rod
- Hinges should get their own textures
- In the settings dialog for hinge blocks, the user can choose between hinge styles:
  - none => No hinges
  - small => Current hinges
  - large => large bands that are 3/4 the width of the block
- Every block should support different camouflage blocks for its sides and specials like the box on special roofs, the ridges on roof corners
- In the GUI for the blocks, there should be a "link" button above the camouflage slots, that has 2 chain links as symbol. When it is highlighted, these sides take the texture from the first inventor only and applies it to all of them. This should be the default setting when applying the first texture.
- When holding one or more blocks in your off hand and place a copycat block, one of these blocks should be used as camouflage. If the player has more of that block in his inventory, those are consumed, before the blocks in the off hand are.

## 2026-12-03 – Sprint 17

VM is up again, start as many steps as you can

## 2026-12-03 – Findings of the test of 0.6.0

Findings:
- The rods should have asolid texture, the transparent parts make it look like parts of it are hovering in the air.
- The vane shapes should not be rotated at 45 degrees
- Make the shapes use the full block width, scaling them down too much doesn't feel right. Add another pole without anything on it, so a any of the weather vanes can be multiple blocks high

- For the cross: it does not need to be flat and turned at an angle. just have the straight pole crossed by a horizontal one in the middle.
- The crescent opening should not point up but in a 45 degree angle and the center of the crescent should be a pixel wider.
- For the animal weather vane, I'd like you to take the original animals side view and just scale it so it fits into the block. The shapes should be as thick as they are now and the pole should go throgh them.

## 2026-12-03 – Findings, continued

Also: In the shape dialog, the block name overlaps with the "Facing" button. Move those below the line with the block name

## 2026-12-03 – Findings, continued

Another thing I noticed on the steep roof: There is still a 1 pixel gap between the ridges and the ridges of the blocks diagonally below them

## 2026-12-03 – Paintbrush

I also want to add a new item: A thick square paintbrush. It's default brush color in its neutral state is white. If you right click on a copycat block (ideally also on a copycat block from other mods), it picks up the camouflage settings. When left clicking on a copycat or having the paintbrush in the off hand, it applies exactly those settings to the placed block, using items from the players inventory as needed. In neutral state, it removes all camouflage blocks and resets the link state to default. When crouching while left clicking, the block and all connected copycats are filled as if they were left clicked with the brush. Shift-right clicking the brush resets it to the neutral state.

## 2026-12-04 – Elevator and anchor slab

Please remove the tags for now. I have one more features I want to add and when everything is tested, it should result in a version 0.6.0.

The new feature I want to add are:
- an elevator blocks. When a player jumps, while standing on an elevator block, the game looks for the next elevator block above it. If there is one, the player is teleported to that block. If there is none, he just jumps normally. If a player stands on an elevator block and starts crouching, the game looks for an elevator block below it and teleports the playert there. When not camouflaged, the elevator blocks look like the filter block but with an up/down arrow in the middle of each side.
- A half slab with an anchor in the middle that serves the same purpose as the anchors on roofs.

## 2026-12-04 – Findings of the manual test, new weather vanes

I did some manual testing, here are my findings:
- For the crescent weather vane, the vertical rod should stop inside the crescent,
- For the animal weatcher vanes, it should not extend beyond the animal shape
- I just built a test elevator and placed the topmost block at buildheight. Even though, there is nothing above, I could not ump there. Placing it at build height -1 works

There are a few more weather vanes I'd like you to create: One with a big filled circle, a pentagram and a davids star with only the outlines and a creeper head shape with holes where mouth and eyes are

## 2026-12-04 – Weather vanes: thicker outlines, creeper, clicking the figures

Yes, please try drawing them with two pixels. Also draw a 1 pixel line at the bottom of the creeper. at the moment, the rod is not connected to the majority of the vane. I've also noticed, that you can't click on the shapes itself to skin them, you must click on the rod. Can you change that, so I can click on any part of the shape?

## 2026-12-04 – Outlines of one pixel again

The two pixel shapes for the pentagram and davids star make the shapes nor recognizable. Please revert them to the one pixel lines the were before. Otherwise, the test went fine.

## 2026-12-13 – Ridges of even roofs, skinned blocks, connected textures, performance

There are afew things I need to change with microsoft-yacc:
- Currently, the shingled top roofs have a ridge at the top. There is no ridge when a roof is made out of an even number of tiles form a roof. This is especially irritating on hipped roofs, where we have diagonal ridges that go all the way to the top and then no ridge at the top. When two of th same shingled roof blocks face each other, there should be a ridge at the top.
- When a block is already skinned, it should not be reskinned when right clicked with a block or with the shift-left-click spread of the brush. left-clicking with the brush should still work.
- Connecting textures should be implemented, at first only considering adjacent roof blocks in cardinal directions

Another thing is to check the mods performance. I've gathered, that the mod is registring a lot of block states at startup and you did some improvement there to speed up the loading process. Please have a look ath the mod, if there are measures to increase performance and/or reduce memory usage. For slopes, we currently have a very fine set of hit boxes forming the slopes, each one pixel shorter thatn the other. Comparable mods, e.g. Macaws roofs stick with the stair shape for the hitboxes of regular roofs and a slab/full block approach for the wide roofs and, most likely verticl slab/full roof for the steep roofs, regardless of the optical shape of a slope. Maybe, that is a worthy simplification to reduce the footprint.

## 2026-12-13 – Answers to the review of ridges, skins, connected textures and performance

The VM just crashed.

To answer the questions in concept_review_performance.md:
Q1: Yes
Q2: There are mods like Create or Rechiseled with its supporting mods like Rechiseled Create and Connected Glass, which uses Fusion by the same author (Supermartijn642) for connected textures. Those mods should be supported
Q5: The mods from Supermartijn642
Q3: Should be done now as we're still in alpha
Q4: Clean brush cleans, so it must work on textured brushes

## 2026-12-13 – Push the sprints of 0.7.0

Yes, push the branches and squash to main
