# yacc – yet another copycat

yacc (**Y**et **A**nother **C**opy**C**at) is a Minecraft mod with skinnable blocks: roofs in three pitches with corners and ridges, scalable doors of any shape and filter blocks that let selected entities pass. Every face takes the texture of any block you put into it.

The mod is available for NeoForge and Fabric on Minecraft 1.21.1, 1.21.11, 26.1.2, 26.2 and 26.3. On NeoForge it needs no other mod, on Fabric it needs Fabric API.

Version 0.5.0 contains all three, for NeoForge and Fabric and five Minecraft versions: the roofs – the 45° roof, the roof with window, steep (1:2) and wide (2:1) roofs, top roofs for all three pitches, inner and outer corners, and mixed corners where different pitches meet –, scalable doors of any shape that swing open around their hinges, also as two wings, garage doors and drawbridges, and filter blocks that let only the entities you choose pass. See the [changelog](CHANGELOG.md) and the [description on Modrinth](docs/modrinth.md).

![A steep gable roof](docs/images/steep-roof.png)
![Wide roofs](docs/images/wide-roofs.png)
![Door skins: a door, a trapdoor, a glass pane and iron bars](docs/images/door-skins.png)
![Open doors: one wing and two wings](docs/images/doors-open.png)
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
