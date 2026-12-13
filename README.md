# yacc – yet another copycat

yacc (**Y**et **A**nother **C**opy**C**at) is a Minecraft mod with skinnable blocks: roofs in three pitches with corners, ridges and anchors, scalable doors of any shape, filter blocks that let selected entities pass, lightning rods, weather vanes, anchor slabs and elevators. Every face takes the texture of any block you put into it, and a paintbrush copies the look of one block to others.

The mod is available for NeoForge and Fabric on Minecraft 1.21.1, 1.21.11, 26.1.2, 26.2 and 26.3. On NeoForge it needs no other mod, on Fabric it needs Fabric API.

Version 0.7.0 adds ridges on shingled roofs of even width and connected textures of skins (e.g. the casings of Create, the blocks of Rechiseled and Connected Glass); blocks that have a skin are no longer reskinned by a right-click or by the fill of the paintbrush; roofs have the hit boxes of stairs and slabs, and the mod registers 74 % fewer block states.

Version 0.6.0 added the paintbrush, which picks up the camouflage of a block and paints it onto others (also onto the copycats of Create on NeoForge 1.21.1), elevators, anchor slabs, a skin for every face (with a link button), skins from the off hand, hinge styles, lightning rods, anchors on roofs and weather vanes to the roofs – the 45° roof, the roof with window, steep (1:2) and wide (2:1) roofs, top roofs for all three pitches, inner and outer corners, and mixed corners where different pitches meet –, scalable doors of any shape that swing open around their hinges, also as two wings, garage doors and drawbridges, and filter blocks that let only the entities you choose pass. See the [changelog](CHANGELOG.md) and the [description on Modrinth](docs/modrinth.md).

![A steep gable roof](docs/images/steep-roof.png)
![Wide roofs](docs/images/wide-roofs.png)
![Door skins: a door, a trapdoor, a glass pane and iron bars](docs/images/door-skins.png)
![Open doors: one wing and two wings](docs/images/doors-open.png)
![Lightning rods](docs/images/lightning-rods.png)
![Roofs with anchors and a lightning rod](docs/images/anchors.png)
![Weather vanes](docs/images/weather-vanes.png)
![Weather vanes: crescent, horse, circle, pentagram, star of David and creeper](docs/images/weather-vanes-new.png)
![Roofs painted with the paintbrush](docs/images/paintbrush.png)
![Connected textures: Create's casing and framed glass on roofs](docs/images/connected-textures.png)
![Elevators: bare with arrows, camouflaged, and with one skin](docs/images/elevators.png)
![Anchor slabs with a lightning rod, a weather vane and a lantern](docs/images/anchor-slabs.png)
![Hinge styles: large with a gold skin, large, small and none](docs/images/hinge-styles.png)
![Filter blocks: empty, with a stone and with a glass skin](docs/images/filter-blocks.png)
![The dialog of a filter block](docs/images/filter-dialog.png)

  - [Concept](docs/concept.md)
  - [Implementation plan](docs/implementation_plan.md)
  - [Development environment](docs/development_environment.md)

## License

BSD 3-Clause, see [LICENSE](LICENSE).

## Building

Requirements: JDK 21 (Gradle downloads the JDKs it needs otherwise) and Git.

```sh
./gradlew :core:test                          # unit tests of the geometry, without Minecraft
./gradlew build                               # mod jars in versions/<version>-{fabric,neoforge}/build/libs/
./gradlew :1.21.1-neoforge:runGameTestServer  # GameTests (also :1.21.1-fabric:runGameTestServer)
./gradlew :1.21.1-neoforge:runClient          # Minecraft with the mod (also :1.21.1-fabric:runClient)
```

The project uses [Stonecutter](https://stonecutter.kikugie.dev/) for several loaders and Minecraft versions. The nodes are `<version>-fabric` and `<version>-neoforge` for 1.21.1, 1.21.11, 26.1.2, 26.2 and 26.3; the committed sources are in the state of `1.21.1-neoforge`. Java sources outside of `core` are formatted by hand; `scripts/check-whitespace.sh` checks tabs, trailing whitespace and final newlines, and `./gradlew :core:spotlessApply` formats `core`.
