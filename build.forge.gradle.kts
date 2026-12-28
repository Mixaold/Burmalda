import net.minecraftforge.renamer.gradle.RenamerExtension

plugins {
    id("java")
    id("net.minecraftforge.gradle")
}

val modId = property("mod.id") as String
val modName = property("mod.name") as String
val modVersion = property("mod.version") as String

val mcCompat: String = sc.properties["mod.mc_compat"]
val jarSuffix: String = sc.properties["mod.jar_suffix"]
val javaRelease = (sc.properties["mod.java_version"] as String).toInt()
val forgeDep: String = sc.properties["deps.forge"]
val forgeRange: String = sc.properties["deps.forge_range"]
val loaderRange: String = sc.properties["deps.loader_range"]
val mcVer = sc.current.version
val unobfuscated = mcVer.substringBefore(".").toInt() >= 26
val isSrg = !unobfuscated && sc.eval(mcVer, "<=1.20.4")
val is116 = mcVer == "1.16.5"
val isLegacyAdv = !unobfuscated && sc.eval(mcVer, "<=1.20.4")
val hasDisplay = unobfuscated || sc.eval(mcVer, ">=1.20.1")
val hasLivingFood = unobfuscated || sc.eval(mcVer, ">=1.21.2")
val hasInputAccessor = unobfuscated || sc.eval(mcVer, ">=1.21.5")
val spriteAdvBg = unobfuscated || sc.eval(mcVer, ">=1.21.5")

stonecutter {
    constants["fabric"] = false
    constants["forge"] = true
    constants["neoforge"] = false
}

if (isSrg) {
    apply(plugin = "net.minecraftforge.renamer")
}

version = "$modVersion+$jarSuffix"
group = property("mod.group") as String
base.archivesName.set(modId)

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaRelease)
    targetCompatibility = JavaVersion.toVersion(javaRelease)
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaRelease))
    }
}

minecraft {
    if (!unobfuscated) {
        mappings("official", mcVer)
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}

val mcDep = minecraft.dependency("net.minecraftforge:forge:$forgeDep")

dependencies {
    implementation(mcDep)
    compileOnly("org.jspecify:jspecify:1.0.0")
    if (isSrg) {
        annotationProcessor("org.spongepowered:mixin:0.8.7:processor")
    }
}

val activeMixinCfg = if (is116) "$modId.forge116.mixins.json" else "$modId.mixins.json"

val distJarTask = if (isSrg) {
    val renamer = extensions.getByType<RenamerExtension>()
    if (!is116) {
        renamer.enableMixinRefmaps {
            config(activeMixinCfg)
            refMap.set("$modId.refmap.json")
        }
    }
    renamer.mappings(mcDep.toSrg)
    tasks.named<Jar>("jar") {
        archiveClassifier.set("dev")
    }
    renamer.classes(tasks.named<Jar>("jar")) {
        archiveClassifier.set("")
        if (!is116) {
            mappings(renamer.mixin.generatedMappings)
        }
    }
} else {
    tasks.named("jar")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    if (javaRelease >= 9) {
        options.release.set(javaRelease)
    }
    options.forkOptions.memoryMaximumSize = "256m"
    if (is116) {
        setSource(files(rootProject.file("src-forge-116/java")))
    }
}

tasks.withType<ProcessResources>().configureEach {
    // SpongePowered Mixin 0.8.7 (shipped by Forge through 26.4.x) maxes out at JAVA_21.
    val compatLevel = when {
        javaRelease >= 21 -> "JAVA_21"
        javaRelease >= 17 -> "JAVA_17"
        else -> "JAVA_8"
    }
    val refmapEntry = if (isSrg) ",\n  \"refmap\": \"$modId.refmap.json\"" else ""
    val commonMixins = buildList {
        add("\"PlayerEntityMixin\"")
        if (hasLivingFood) add("\"LivingEntityFoodMixin\"")
        add("\"ArmorStandMarkerInvoker\"")
        if (hasDisplay) {
            add("\"DisplayTransformInvoker\"")
            add("\"BlockDisplayStateInvoker\"")
        }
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

    val packFormatField = if (unobfuscated || sc.eval(mcVer, ">=1.21.9"))
        "\"min_format\": 1, \"max_format\": 999"
    else
        "\"pack_format\": 15"

    val props = mapOf(
        "id" to modId,
        "name" to modName,
        "version" to modVersion,
        "minecraft" to mcCompat,
        "loader_id" to "forge",
        "loader_dep_range" to forgeRange,
        "loader_range" to loaderRange,
        "compat_level" to compatLevel,
        "refmap_entry" to refmapEntry,
        "common_mixins" to commonMixins,
        "client_mixins" to clientMixins,
        "advancement_bg" to advBg,
        "pack_format_field" to packFormatField,
        "is116" to is116.toString()
    )
    inputs.properties(props)
    exclude("fabric.mod.json", "META-INF/neoforge.mods.toml")
    if (is116) {
        exclude("$modId.mixins.json", "$modId.forge116.mixins.json")
    } else {
        exclude("$modId.forge116.mixins.json")
    }
    filesMatching("META-INF/mods.toml") { expand(props) }
    filesMatching("*.mixins.json") { expand(props) }
    filesMatching("pack.mcmeta") { expand(props) }
    filesMatching("data/burmalda/advancement/root.json") { expand(props) }

    if (isLegacyAdv) {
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
    if (!is116) {
        manifest {
            attributes["MixinConfigs"] = activeMixinCfg
        }
    }
}

tasks.register<Copy>("dist") {
    dependsOn(distJarTask)
    from(distJarTask)
    into(rootProject.file("dist"))
}
