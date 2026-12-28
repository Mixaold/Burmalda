pluginManagement {
    repositories {
        val localPlugins = file("E:/Prochee/Coding/MINECRAFT - TestRig/cache/local-plugins")
        if (localPlugins.isDirectory) {
            maven(localPlugins.toURI()) { name = "Local Cached Plugins" }
        }
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.minecraftforge.net/") { name = "MinecraftForge" }
        maven("https://maven.creeperhost.net/") { name = "NeoForge Mirror" }
        maven("https://maven.kikugie.dev/releases") {
            name = "KikuGie Releases"
            content { includeGroupByRegex("dev\\.kikugie.*") }
        }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.8"
    id("dev.kikugie.loom-back-compat") version "0.4.2"
    id("net.minecraftforge.gradle") version "7.0.42" apply false
    id("net.minecraftforge.renamer") version "1.1.8" apply false
    id("net.neoforged.moddev") version "2.0.147" apply false
}

stonecutter {
    create(rootProject) {
        // Fabric (1.16.5-26.4.1; 1.18.2+ also runs on Quilt)
        versions(
            "1.16.5-fabric" to "1.16.5",
            "1.18.2-fabric" to "1.18.2",
            "1.19.2-fabric" to "1.19.2",
            "1.20.1-fabric" to "1.20.1",
            "1.20.4-fabric" to "1.20.4",
            "1.21.1-fabric" to "1.21.1",
            "1.21.3-fabric" to "1.21.3",
            "1.21.4-fabric" to "1.21.4",
            "1.21.5-fabric" to "1.21.5",
            "1.21.8-fabric" to "1.21.8",
            "1.21.10-fabric" to "1.21.10",
            "1.21.11-fabric" to "1.21.11",
            "26.1.2-fabric" to "26.1.2",
            "26.2-fabric" to "26.2",
            "26.3-fabric" to "26.3",
            "26.4-fabric" to "26.4"
        ).buildscript("build.fabric.gradle.kts")

        // Forge (1.16.5-1.20.4 SRG via Renamer; 1.21-26.4 Mojang-runtime; 1.20.1-forge also runs on NeoForge 1.20.1)
        versions(
            "1.16.5-forge" to "1.16.5",
            "1.18.2-forge" to "1.18.2",
            "1.19.2-forge" to "1.19.2",
            "1.20.1-forge" to "1.20.1",
            "1.20.4-forge" to "1.20.4",
            "1.21.1-forge" to "1.21.1",
            "1.21.3-forge" to "1.21.3",
            "1.21.4-forge" to "1.21.4",
            "1.21.5-forge" to "1.21.5",
            "1.21.8-forge" to "1.21.8",
            "1.21.10-forge" to "1.21.10",
            "1.21.11-forge" to "1.21.11",
            "26.1.2-forge" to "26.1.2",
            "26.3-forge" to "26.3",
            "26.4-forge" to "26.4"
        ).buildscript("build.forge.gradle.kts")

        // NeoForge (1.20.4 uses mods.toml; 1.21-26.4 uses neoforge.mods.toml)
        versions(
            "1.20.4-neoforge" to "1.20.4",
            "1.21.1-neoforge" to "1.21.1",
            "1.21.3-neoforge" to "1.21.3",
            "1.21.4-neoforge" to "1.21.4",
            "1.21.5-neoforge" to "1.21.5",
            "1.21.8-neoforge" to "1.21.8",
            "1.21.10-neoforge" to "1.21.10",
            "1.21.11-neoforge" to "1.21.11",
            "26.1.2-neoforge" to "26.1.2",
            "26.3-neoforge" to "26.3",
            "26.4-neoforge" to "26.4"
        ).buildscript("build.neoforge.gradle.kts")

        vcsVersion = "1.21.1-fabric"
    }
}

rootProject.name = "burmalda"
