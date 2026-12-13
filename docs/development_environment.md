# Development environment

This document describes how the development environment of yacc is set up. It follows the one of [c0de](https://github.com/joernott/minecraft-c0de/blob/main/docs/development_environment.md) and uses the same development VM. Development started on NeoForge and Minecraft 1.21.1; Fabric followed in sprint 14, the Minecraft versions 1.21.11, 26.1.2, 26.2 and 26.3 (those of c0de) in sprint 15.

## Overview

| Place | Purpose |
|---|---|
| Windows workstation | Writing code, building with Gradle, unit tests, running the Minecraft client for manual tests |
| Development VM (`doener@192.168.178.103`, Debian 13) | Linux builds, GameTests, the dedicated test server in Docker |
| GitHub Actions | Build and test of every push and pull request, releases |

## Toolchain decisions

### Multi-loader and multi-version build

The project uses **Stonecutter**, set up like c0de:

  - Every combination of Minecraft version and loader is a Stonecutter node: `<version>-fabric` and `<version>-neoforge` for 1.21.1, 1.21.11, 26.1.2, 26.2 and 26.3. The committed sources are in the state of `1.21.1-neoforge` (`vcsVersion`), so Fabric-only code is committed as comments (`//? if fabric {` `/*…*///?}`, comments inside written as `/^* … ^/`).
  - NeoForge is built with **ModDevGradle**, Fabric with **Fabric Loom** (through loom-back-compat). No Architectury API is used, so players don't need an extra library mod; Fabric needs Fabric API.
  - Version- and loader-specific code is switched with Stonecutter comments (`//? if neoforge {`). Loader-specific functionality (registration, networking, menus, rendering hooks) sits behind the platform interface in the package `de.joernott.yacc.platform`.
  - The quads of the blocks are built for both loaders by `client/CopycatQuads`; NeoForge's `CopycatModel` gets the skins from the model data, Fabric's `FabricCopycatModel` from the render data of the block entity and emits the quads with the Fabric Renderer API, with the blend mode of their render type.
  - Light from skins: NeoForge asks the block for the light at a position (`getLightEmission` with `AuxiliaryLightManager`); on Fabric, the mixin `BlockLightEngineMixin` asks `FabricPlatform`, where the block entities set the light when they are loaded.
  - Recipes carry their conditions for both loaders: `neoforge:conditions` and `fabric:load_conditions` (condition `yacc:config` on both).
  - The GameTests are registered by one class, `gametest/YaccGameTests`, for both loaders. Its test methods are instance methods (Fabric requires them since 1.21.5); since 1.21.11 NeoForge gets them from `gametest/neoforge/GameTestRegistration`.
  - Differences between the Minecraft versions (sprint 15), as in c0de: small ones behind one method each in `compat/Compat`, `compat/Nbt` and `gametest/TestCompat`; renamed classes and methods as replacements in `stonecutter.gradle.kts`; larger ones as Stonecutter conditions (`//? if >=1.21.11 {`). Block entities save compounds on all versions (`compat/Persist`). The rendering is version-neutral up to `client/Layer` and the quad factory in `CopycatQuads`; each loader has a block state model per model system (`CopycatModel`/`FabricCopycatModel` for 1.21.1, `CopycatStateModel`/`FabricCopycatStateModel` since 1.21.11), and items use the item model type `yacc:copycat` since 1.21.11.
  - Data whose format changed between the versions is in `src/main/versioned/<topic>/<first version>` (`buildSrc/VersionedResources.kt`): recipes (1.21.1, 1.21.2, 1.21.9 without yacc's copper nugget), item model definitions (1.21.4), the tags of copper nuggets and the access widener. `scripts/generate_content.py` writes the recipes of all formats.

The geometry of all blocks is a separate Gradle module **`core`** in plain Java without any Minecraft or loader dependency. Its sources are compiled into every node. It contains the face model, the shapes of all blocks, the UV mapping, the collision boxes, the door structure and the filter rules, and it is tested with plain JUnit.

### Mappings and Java

Mojang's official names with Parchment for parameter names. Java 21 for Minecraft 1.21.x, Java 25 for 26.x. The Gradle daemon runs on Java 25 (`gradle/gradle-daemon-jvm.properties`), like in c0de. Gradle downloads missing JDKs (foojay resolver).

### Library versions

The versions of Minecraft, NeoForge, Parchment and the Gradle plugins are pinned per node in `stonecutter.properties.toml`. Dependabot updates the GitHub Actions and the Gradle plugins. The versions of Minecraft, the loaders and Parchment are updated manually at the start of every sprint:

  - NeoForge: <https://projects.neoforged.net/neoforged/neoforge>
  - Fabric loader and Fabric API: <https://fabricmc.net/develop/>
  - Parchment: <https://parchmentmc.org/docs/getting-started>

## Windows workstation

Software as for c0de: JDK 21, Git, GitHub CLI, an IDE (IntelliJ IDEA with "Minecraft Development" or VS Code with the Java extensions), Python 3.

  - `./gradlew :core:test` runs the unit tests of the geometry.
  - `./gradlew build` builds and tests the active nodes.
  - `./gradlew :1.21.1-neoforge:runClient` (or `:1.21.1-fabric:runClient`, or another node) starts Minecraft with the mod. The client can connect to the test servers on the VM.
  - `./gradlew :1.21.1-neoforge:runGameTestServer` and `./gradlew :1.21.1-fabric:runGameTestServer` run the GameTests.
  - With `-Pcreate`, the development runs of NeoForge 1.21.1 load Create (from the Modrinth Maven, `deps.create`), so that the GameTests and the render script `contrib/rendercheck/create.txt` check the paintbrush with Create's copycats (sprint 25). Without it, the Create tests pass without doing anything. Create exists for NeoForge 1.21.1 only.
  - With `-Pfusion`, the development runs of every node load Fusion, Rechiseled and Connected Glass with their libraries (from the Modrinth Maven, `deps.fusion`), for the render script `contrib/rendercheck/fusion.txt` with their connected textures (sprint 40). Their Fabric jars need Loom 1.19 (`loomx.loom_version`).
  - `./gradlew :1.21.1-neoforge:runRenderCheck [-PrenderCheck=<script>]` (or `:1.21.1-fabric:runRenderCheck`) checks the rendering without a person at the computer: the client creates a new flat creative world, runs the script (default `contrib/rendercheck/blocks.txt`: commands, `wait <ticks>`, `screenshot <name>`) and quits. The screenshots are in `run/neoforge-rendercheck/screenshots/` (`run/fabric-rendercheck/screenshots/`); other versions than 1.21.1 have their own directories, e.g. `run/neoforge-rendercheck-26.3/`. GameTests can't see the rendering, so every block sprint adds its blocks to the script.
  - `py scripts/generate_textures.py` writes the placeholder textures (pixel art drawn in code).
  - `py scripts/generate_content.py` writes the block states, models, loot tables, tags, stonecutter recipes and block names of all yacc blocks from the table `BLOCKS`. After adding a block, add it there and commit the generated files; CI fails if they are not up to date.

## Development VM

The VM is the one of doenerstag and c0de. It already has Temurin 21 and 25, Docker and xvfb (`contrib/setup_dev_vm.sh` of c0de).

  - Builds and tests run in the native clone `~/src/minecraft-yacc` (Gradle doesn't work reliably on the VirtualBox shared folder). Branches are pushed to the clone from Windows over SSH (`receive.denyCurrentBranch=updateInstead`), so they can be tested before they are pushed to GitHub.
  - `contrib/docker/compose.yaml` defines the test servers `yacc-1.21.1-neoforge` (port **25580**) and `yacc-1.21.1-fabric` (port **25581**, with Fabric API from Modrinth), image `itzg/minecraft-server`; the c0de servers use 25565–25575.
  - No test server runs permanently. Start it for a test and stop it afterwards: the VM has 16 GB of memory, and the c0de servers need about 2 GB each.
  - `contrib/itest/smoke.sh` copies the built jar into `contrib/docker/mods/<node>/`, starts the server, checks via RCON and the log that the mod is loaded, and stops it again. `contrib/itest/deploy.sh` puts a new jar onto a running server and keeps its world (the test builds).
  - `ONLINE_MODE=false`, so development clients can connect without a Microsoft account check.

## GitHub Actions

| Workflow | Trigger | Content |
|---|---|---|
| `build.yml` | Push, pull request | Build, unit tests of `core`, GameTests with `runGameTestServer`, jars as artifacts. A Windows job runs the `core` tests. |
| `release.yml` | Tag `v*` (from sprint 9) | Builds all nodes, creates the GitHub release and publishes to Modrinth and CurseForge with the Mod Publish Plugin (environment "client and server"). Secrets `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN`. |

## Running the tests on the VM

```sh
cd ~/src/minecraft-yacc
./gradlew build
./gradlew :1.21.1-neoforge:runGameTestServer
contrib/itest/smoke.sh
```
