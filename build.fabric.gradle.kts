plugins {
    // Applies the right Loom variant depending on the Minecraft version
    id("dev.kikugie.loom-back-compat")
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

// DO NOT set group = ...!
version = "${property("mod.version")}+${sc.current.version}"
base.archivesName = "${property("mod.id") as String}-fabric"

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

// The development runs of 1.21.1 use run/fabric, other versions run/fabric-<version>
val runSuffix = if (sc.current.version == "1.21.1") "" else "-${sc.current.version}"

repositories {
    maven("https://maven.parchmentmc.org") { name = "ParchmentMC" }
    // Fusion and the mods that use it, for the development runs with -Pfusion (sprint 40)
    maven("https://api.modrinth.com/maven") {
        content { includeGroup("maven.modrinth") }
    }
}

// The geometry is compiled into every node
sourceSets.main {
    java.srcDir(rootProject.file("core/src/main/java"))
    // Data whose format changed between the Minecraft versions (buildSrc/VersionedResources.kt)
    versionedResourceDirs(rootProject.file("src/main/versioned")) { sc.current.parsed >= it }
        .forEach { resources.srcDir(it) }
}

dependencies {
    /**
     * Fetches only the required Fabric API modules.
     * @see <a href="https://github.com/FabricMC/fabric">List of Fabric API modules</a>
     */
    fun fapi(vararg modules: String) {
        for (it in modules) modImplementation(fabricApi.module(it, sc.properties["deps.fabric_api"]))
    }

    minecraft("com.mojang:minecraft:${sc.current.version}")
    val parchment = sc.properties.getOrNull("deps.parchment")
    if (parchment != null) {
        mappings(loom.layered {
            officialMojangMappings()
            parchment("org.parchmentmc.data:parchment-${sc.current.version}:$parchment@zip")
        })
    } else {
        loomx.applyMojangMappings()
    }

    modImplementation("net.fabricmc:fabric-loader:${sc.properties.get("deps.fabric_loader")}")
    if (sc.current.parsed > "1.21.1") {
        // Fabric API renamed and merged modules after 1.21.1; newer nodes compile against all of it (like c0de)
        modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties.get("deps.fabric_api")}")
    } else fapi(
        "fabric-api-base",
        "fabric-block-api-v1",
        "fabric-lifecycle-events-v1",
        "fabric-resource-loader-v0",
        "fabric-resource-conditions-api-v1",
        "fabric-gametest-api-v1",
        "fabric-rendering-v1",
        "fabric-renderer-api-v1",
        "fabric-block-view-api-v2",
        "fabric-networking-api-v1",
        "fabric-object-builder-api-v1",
        "fabric-screen-handler-api-v1",
        "fabric-events-interaction-v0",
        "fabric-model-loading-api-v1",
    )

    // Players install the complete Fabric API, which fabric.mod.json requires. Development runs need it too.
    modLocalRuntime("net.fabricmc.fabric-api:fabric-api:${sc.properties.get("deps.fabric_api")}")

    // With -Pfusion, the development runs load Fusion and mods with its connected textures (sprint 40)
    val fusion = sc.properties.getOrNull("deps.fusion")
    if (fusion != null && providers.gradleProperty("fusion").isPresent) {
        fusion.split(",").forEach { modLocalRuntime("maven.modrinth:$it") }
    }
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")
    // The access widener of the newest format the node uses (src/main/versioned/accesswidener)
    accessWidenerPath = versionedResourceDirs(rootProject.file("src/main/versioned")) { sc.current.parsed >= it }
        .map { it.resolve("yacc.accesswidener") }
        .single { it.exists() }

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run/fabric$runSuffix")
        jvmArguments.addAll("-Xms2G", "-Xmx4G")
    }

    runs {
        // Fixed user name for multiplayer tests, so that operator rights on the test server stay
        named("client") {
            programArgs("--username", "Tester1")
        }
        // A client that builds the blocks of a script in a new world and takes screenshots
        // (client/RenderCheck.java): ./gradlew :1.21.1-fabric:runRenderCheck [-PrenderCheck=<script>]
        register("renderCheck") {
            client()
            programArgs("--username", "Tester1")
            runDirectory = rootProject.file("run/fabric-rendercheck$runSuffix")
            val script = providers.gradleProperty("renderCheck").orElse("contrib/rendercheck/blocks.txt")
            property("yacc.renderCheck", rootProject.file(script.get()).absolutePath)
            // -PrenderServer=<host:port> joins a server instead of creating a world
            providers.gradleProperty("renderServer").orNull?.let {
                programArgs("--quickPlayMultiplayer", it)
                property("yacc.renderCheck.multiplayer", "true")
            }
        }
        named("server") {
            runDirectory = rootProject.file("run/fabric-server$runSuffix")
        }
        register("gameTestServer") {
            server()
            property("fabric-api.gametest")
            property("fabric-api.gametest.report-file", "${project.layout.buildDirectory.get()}/reports/gametest/junit.xml")
            runDirectory = project.file("build/gametest")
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
            register("loader", Regex("\\d+\\.\\d+").find(sc.properties.get("deps.fabric_loader"))!!.value)
        }

        filesMatching("fabric.mod.json") { expand(props) }

        exclude("META-INF/neoforge.mods.toml")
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
        // loomx.mod(Sources)Jar returns the jar task for the applied loom variant
        from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
    }
}

// Publishing to Modrinth and CurseForge: `publishMods` is a dry run unless publish.enabled is true and
// MODRINTH_TOKEN, CURSEFORGE_TOKEN and both project IDs are set
publishMods {
    val modVersion = property("mod.version") as String
    val projectId = sc.properties.get("publish.modrinth_id")
    val token = providers.environmentVariable("MODRINTH_TOKEN")
    val curseforgeId = sc.properties.get("publish.curseforge_id")
    val curseforgeToken = providers.environmentVariable("CURSEFORGE_TOKEN")
    val enabled = sc.properties.get("publish.enabled") == "true"
    file = loomx.modJar.flatMap { it.archiveFile }
    version = "${modVersion}+${sc.current.version}-fabric"
    displayName = "yacc $modVersion for Fabric ${sc.current.version}"
    changelog = providers.fileContents(rootProject.layout.projectDirectory.file("CHANGELOG.md")).asText
        .map { changelogSection(it, modVersion) }
    type = if (modVersion.startsWith("0.")) BETA else STABLE
    modLoaders.add("fabric")
    dryRun = token.zip(curseforgeToken) { modrinth, curseforge -> modrinth.isBlank() || curseforge.isBlank() }
        .map { it || !enabled || projectId.isBlank() || curseforgeId.isBlank() }.orElse(true)
    modrinth {
        this.projectId = projectId
        accessToken = token
        // yacc must be installed on clients and servers
        environment = CLIENT_AND_SERVER
        minecraftVersions.addAll(sc.properties.get("mod.mc_releases").split(",").map { it.trim() })
        requires("fabric-api")
    }
    curseforge {
        this.projectId = curseforgeId
        accessToken = curseforgeToken
        clientRequired = true
        serverRequired = true
        minecraftVersions.addAll(sc.properties.get("mod.mc_releases").split(",").map { it.trim() })
        requires("fabric-api")
    }
}

// All compile errors at once, which helps when porting to a new Minecraft version
tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "2000"))
}
