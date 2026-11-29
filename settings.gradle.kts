pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    // https://stonecutter.kikugie.dev/
    id("dev.kikugie.stonecutter") version "0.10"

    // Downloads the JDKs required by the toolchains (Java 21 for 1.21.x)
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "yacc"

// The geometry of the blocks: plain Java, no dependency on Minecraft or a mod loader
include("core")

stonecutter {
    create(rootProject) {
        // Creates the nodes `versions/{version}-{loader}`, built with `build.{loader}.gradle.kts`.
        // Fabric (build.fabric.gradle.kts) is added in sprint 14.
        fun match(project: String, vararg loaders: String, version: String = project) {
            for (loader in loaders) version("$project-$loader", version).buildscript("build.$loader.gradle.kts")
        }

        match("1.21.1", "neoforge")

        // The committed sources are in the state of this node
        vcsVersion = "1.21.1-neoforge"
    }
}
