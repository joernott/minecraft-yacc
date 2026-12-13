plugins {
    id("net.neoforged.moddev") version "2.0.148"
    id("neoforge-mutex")
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

version = "${property("mod.version")}+${sc.current.version}"
base.archivesName = "${property("mod.id") as String}-neoforge"

val requiredJava = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

val modId = property("mod.id") as String

// The development runs of 1.21.1 use run/neoforge, other versions run/neoforge-<version>
val runSuffix = if (sc.current.version == "1.21.1") "" else "-${sc.current.version}"

repositories {
    mavenCentral()
    // Create for the tests of the paintbrush with its copycats (sprint 25)
    maven("https://api.modrinth.com/maven") {
        content { includeGroup("maven.modrinth") }
    }
}

// Mods only for the development runs, not published as dependencies
val localRuntime: Configuration by configurations.creating
configurations.runtimeClasspath { extendsFrom(localRuntime) }

// With -Pcreate, the development runs (client, render check, GameTests) load Create, where it exists (sprint 25)
dependencies {
    val create = sc.properties.getOrNull("deps.create")
    if (create != null && providers.gradleProperty("create").isPresent) {
        localRuntime("maven.modrinth:create:$create")
    }
    // With -Pfusion they load Fusion and mods with its connected textures (sprint 40)
    val fusion = sc.properties.getOrNull("deps.fusion")
    if (fusion != null && providers.gradleProperty("fusion").isPresent) {
        fusion.split(",").forEach { localRuntime("maven.modrinth:$it") }
    }
}

// The geometry is compiled into every node
sourceSets.main {
    java.srcDir(rootProject.file("core/src/main/java"))
    // Data whose format changed between the Minecraft versions (buildSrc/VersionedResources.kt)
    versionedResourceDirs(rootProject.file("src/main/versioned")) { sc.current.parsed >= it }
        .forEach { resources.srcDir(it) }
}

neoForge {
    version = property("deps.neo_loader") as String

    sc.properties.getOrNull("deps.parchment")?.let {
        parchment {
            minecraftVersion = sc.current.version
            mappingsVersion = it
        }
    }

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        configureEach {
            jvmArguments.addAll("-Xms2G", "-Xmx4G")
        }

        register("client") {
            gameDirectory = rootProject.file("run/neoforge$runSuffix")
            client()
            // Fixed user name for multiplayer tests, so that operator rights on the test server stay
            programArguments.addAll("--username", "Tester1")
        }

        // A client that builds the blocks of a script in a new world and takes screenshots
        // (client/RenderCheck.java): ./gradlew :1.21.1-neoforge:runRenderCheck [-PrenderCheck=<script>]
        register("renderCheck") {
            gameDirectory = rootProject.file("run/neoforge-rendercheck$runSuffix")
            client()
            programArguments.addAll("--username", "Tester1")
            val script = providers.gradleProperty("renderCheck").orElse("contrib/rendercheck/blocks.txt")
            systemProperty("yacc.renderCheck", rootProject.file(script.get()).absolutePath)
            // -PrenderServer=<host:port> joins a server instead of creating a world
            providers.gradleProperty("renderServer").orNull?.let {
                programArguments.addAll("--quickPlayMultiplayer", it)
                systemProperty("yacc.renderCheck.multiplayer", "true")
            }
        }

        register("server") {
            gameDirectory = rootProject.file("run/neoforge-server$runSuffix")
            server()
        }

        register("gameTestServer") {
            type = "gameTestServer"
            gameDirectory = file("build/gametest")
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
    }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    processResources {
        fun MutableMap<String, String>.register(key: String, value: String) {
            inputs.property(key, value)
            set(key, value)
        }

        val props = buildMap {
            register("id", sc.properties["mod.id"])
            register("name", sc.properties["mod.name"])
            register("version", sc.properties["mod.version"])
            register("description", sc.properties["mod.description"])
            register("authors", sc.properties["mod.authors"])
            register("license", sc.properties["mod.license"])
            register("sources", sc.properties["mod.sources_url"])
            register("issues", sc.properties["mod.issues_url"])
            register("minecraft", sc.properties["mod.mc_compat"])
            // NeoForge 26.2 deprecated logoFile: the square icon is an iconFile there
            register("logo_key", if (sc.current.parsed >= "26.2") "iconFile" else "logoFile")
        }

        filesMatching("META-INF/neoforge.mods.toml") { expand(props) }
    }

    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
    }

    // Includes the license file in the built mod
    withType<Jar> {
        val id = project.property("mod.id") as String
        inputs.property("mod_id", id)
        from(rootProject.file("LICENSE")) { rename { "${it}_$id" } }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", project.property("mod.version"))
        from(jar.flatMap { it.archiveFile }, named<Jar>("sourcesJar").flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
    }
}

// Publishing to Modrinth and CurseForge (task 9.4): `publishMods` is a dry run unless publish.enabled is true and
// MODRINTH_TOKEN, CURSEFORGE_TOKEN and both project IDs are set
publishMods {
    val modVersion = property("mod.version") as String
    val projectId = sc.properties.get("publish.modrinth_id")
    val token = providers.environmentVariable("MODRINTH_TOKEN")
    val curseforgeId = sc.properties.get("publish.curseforge_id")
    val curseforgeToken = providers.environmentVariable("CURSEFORGE_TOKEN")
    val enabled = sc.properties.get("publish.enabled") == "true"
    file = tasks.jar.flatMap { it.archiveFile }
    version = "${modVersion}+${sc.current.version}-neoforge"
    displayName = "yacc $modVersion for NeoForge ${sc.current.version}"
    changelog = providers.fileContents(rootProject.layout.projectDirectory.file("CHANGELOG.md")).asText
        .map { changelogSection(it, modVersion) }
    type = if (modVersion.startsWith("0.")) BETA else STABLE
    modLoaders.add("neoforge")
    dryRun = token.zip(curseforgeToken) { modrinth, curseforge -> modrinth.isBlank() || curseforge.isBlank() }
        .map { it || !enabled || projectId.isBlank() || curseforgeId.isBlank() }.orElse(true)
    modrinth {
        this.projectId = projectId
        accessToken = token
        // yacc must be installed on clients and servers
        environment = CLIENT_AND_SERVER
        minecraftVersions.addAll(sc.properties.get("mod.mc_releases").split(",").map { it.trim() })
    }
    curseforge {
        this.projectId = curseforgeId
        accessToken = curseforgeToken
        clientRequired = true
        serverRequired = true
        minecraftVersions.addAll(sc.properties.get("mod.mc_releases").split(",").map { it.trim() })
    }
}

// All compile errors at once, which helps when porting to a new Minecraft version
tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "2000"))
}
