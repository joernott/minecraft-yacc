plugins {
    id("net.neoforged.moddev") version "2.0.148"
    id("neoforge-mutex")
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
}

// The geometry is compiled into every node
sourceSets.main {
    java.srcDir(rootProject.file("core/src/main/java"))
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
}

// All compile errors at once, which helps when porting to a new Minecraft version
tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "2000"))
}
