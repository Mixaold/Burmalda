plugins {
    id("dev.kikugie.loom-back-compat")
}

stonecutter {
    constants["fabric"] = true
    constants["forge"] = false
    constants["neoforge"] = false
}

val modId = property("mod.id") as String
val modName = property("mod.name") as String
val modVersion = property("mod.version") as String

val fabricLoader = property("deps.fabric_loader") as String
val fabricApi: String = sc.properties["deps.fabric_api"]

val mcCompat: String = sc.properties["mod.mc_compat"]
val jarSuffix: String = sc.properties["mod.jar_suffix"]
val javaRelease = (sc.properties["mod.java_version"] as String).toInt()
val mcVer = sc.current.version
val unobfuscated = mcVer.substringBefore(".").toInt() >= 26
val is116 = mcVer == "1.16.5"
val isLegacyAdv = !unobfuscated && sc.eval(mcVer, "<=1.20.4")
val hasDisplay = unobfuscated || sc.eval(mcVer, ">=1.20.1")
val hasLivingFood = unobfuscated || sc.eval(mcVer, ">=1.21.2")
val hasInputAccessor = unobfuscated || sc.eval(mcVer, ">=1.21.5")
val hasChatMixin = !unobfuscated && sc.eval(mcVer, "<=1.18.2")
val spriteAdvBg = unobfuscated || sc.eval(mcVer, ">=1.21.5")

version = "$modVersion+$jarSuffix"
group = property("mod.group") as String
base.archivesName.set(modId)

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVer")
    if (!unobfuscated) {
        mappings(loom.officialMojangMappings())
    }
    modImplementation("net.fabricmc:fabric-loader:$fabricLoader")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApi")
    compileOnly("org.jspecify:jspecify:1.0.0")
}

loom {
    mods {
        register(modId) {
            sourceSet(sourceSets["main"])
        }
    }
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaRelease)
    targetCompatibility = JavaVersion.toVersion(javaRelease)
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaRelease))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    if (javaRelease >= 9) {
        options.release.set(javaRelease)
    }
    options.forkOptions.memoryMaximumSize = "256m"
}

tasks.withType<ProcessResources>().configureEach {
    val compatLevel = when {
        javaRelease >= 25 -> "JAVA_25"
        javaRelease >= 21 -> "JAVA_21"
        javaRelease >= 17 -> "JAVA_17"
        else -> "JAVA_8"
    }
    val fabricApiId = if (is116) "fabric" else "fabric-api"
    val fabricApiMin = if (is116) "*" else ">=${fabricApi.substringBefore("+")}"
    val commonMixins = buildList {
        add("\"PlayerEntityMixin\"")
        if (hasLivingFood) add("\"LivingEntityFoodMixin\"")
        add("\"ArmorStandMarkerInvoker\"")
        if (hasDisplay) {
            add("\"DisplayTransformInvoker\"")
            add("\"BlockDisplayStateInvoker\"")
        }
        if (hasChatMixin) add("\"ServerChatMixin\"")
    }.joinToString(",\n    ")
    val clientMixins = buildList {
        add("\"KeyboardInputMixin\"")
        if (hasInputAccessor) add("\"InputAccessorMixin\"")
        add("\"InGameHudMixin\"")
        add("\"MouseMixin\"")
        add("\"LinearPaletteMixin\"")
    }.joinToString(",\n    ")
    val advBg = if (spriteAdvBg)
        "minecraft:gui/advancements/backgrounds/adventure"
    else
        "minecraft:textures/gui/advancements/backgrounds/adventure.png"

    val props = mapOf(
        "id" to modId,
        "name" to modName,
        "version" to modVersion,
        "minecraft" to mcCompat,
        "java" to ">=$javaRelease",
        "loader" to fabricLoader,
        "fabric_api_id" to fabricApiId,
        "fabric_api_min" to fabricApiMin,
        "compat_level" to compatLevel,
        "refmap_entry" to "",
        "common_mixins" to commonMixins,
        "client_mixins" to clientMixins,
        "advancement_bg" to advBg,
        "is116" to is116.toString()
    )
    inputs.properties(props)
    exclude("META-INF/mods.toml", "META-INF/neoforge.mods.toml", "$modId.forge116.mixins.json", "pack.mcmeta")
    filesMatching("fabric.mod.json") { expand(props) }
    filesMatching("*.mixins.json") { expand(props) }
    filesMatching("data/burmalda/advancement/root.json") { expand(props) }

    if (isLegacyAdv) {
        val is116 = !unobfuscated && sc.eval(mcVer, "<=1.16.5")
        filesMatching("data/burmalda/advancement/*.json") {
            filter { line ->
                var out = line.replace("\"id\":", "\"item\":")
                if (is116) {
                    out = out.replace("minecraft:bundle", "minecraft:chest")
                             .replace("minecraft:lightning_rod", "minecraft:blaze_rod")
                }
                out
            }
        }
        eachFile {
            if (path.startsWith("data/burmalda/advancement/")) {
                path = path.replace("data/burmalda/advancement/", "data/burmalda/advancements/")
            }
        }
    }
}

tasks.named<Jar>("jar") {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_$modId" }
    }
}

val finalJar = tasks.named(if (unobfuscated) "jar" else "remapJar")
tasks.register<Copy>("dist") {
    dependsOn(finalJar)
    from(finalJar)
    into(rootProject.file("dist"))
}
