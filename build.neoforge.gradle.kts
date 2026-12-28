import groovy.json.JsonSlurper
import net.neoforged.nfrtgradle.NeoFormRuntimeTask
import java.util.zip.ZipFile

plugins {
    id("java")
    id("net.neoforged.moddev")
}

val modId = property("mod.id") as String
val modName = property("mod.name") as String
val modVersion = property("mod.version") as String

val mcCompat: String = sc.properties["mod.mc_compat"]
val jarSuffix: String = sc.properties["mod.jar_suffix"]
val javaRelease = (sc.properties["mod.java_version"] as String).toInt()
val neoForgeVer: String = sc.properties["deps.neoforge"]
val neoForgeRange: String = sc.properties["deps.neoforge_range"]
val loaderRange: String = sc.properties["deps.loader_range"]
val mcVer = sc.current.version
val unobfuscated = mcVer.substringBefore(".").toInt() >= 26
val usesLegacyModsToml = !unobfuscated && sc.eval(mcVer, "<=1.20.4")
val isLegacyAdv = !unobfuscated && sc.eval(mcVer, "<=1.20.4")
val hasLivingFood = unobfuscated || sc.eval(mcVer, ">=1.21.2")
val hasInputAccessor = unobfuscated || sc.eval(mcVer, ">=1.21.5")
val spriteAdvBg = unobfuscated || sc.eval(mcVer, ">=1.21.5")

stonecutter {
    constants["fabric"] = false
    constants["forge"] = false
    constants["neoforge"] = true
}

version = "$modVersion+$jarSuffix"
group = property("mod.group") as String
base.archivesName.set(modId)

val localMojangMetaDir = file("E:/Prochee/Coding/MINECRAFT - TestRig/cache/mojang-meta")
repositories.withType<MavenArtifactRepository>().configureEach {
    val u = url.toString()
    if (u.contains("maven.neoforged.net/mojang-meta") && localMojangMetaDir.isDirectory) {
        setUrl(localMojangMetaDir.toURI())
    } else if (u.contains("maven.neoforged.net")) {
        setUrl(uri("https://maven.creeperhost.net/"))
    }
}
repositories {
    maven("https://maven.creeperhost.net/") { name = "NeoForge CreeperHost Mirror" }
    maven("https://libraries.minecraft.net/") { name = "Mojang Libraries" }
    maven("https://bmclapi2.bangbang93.com/maven") { name = "BMCLAPI Fallback" }
    mavenCentral()
}

neoForge {
    version = neoForgeVer
    mods {
        register(modId) {
            sourceSet(sourceSets["main"])
        }
    }
}

dependencies {
    compileOnly("org.jspecify:jspecify:1.0.0")
}

tasks.withType<NeoFormRuntimeTask>().configureEach {
    val userdevCfg = configurations.detachedConfiguration(
        dependencies.create("net.neoforged:neoforge:$neoForgeVer:userdev")
    ).apply { isTransitive = false }
    val exactCoords = linkedSetOf<String>()
    try {
        val userdevJar = userdevCfg.resolve().singleOrNull()
        if (userdevJar != null && userdevJar.isFile) {
            ZipFile(userdevJar).use { zf ->
                val entry = zf.getEntry("config.json")
                if (entry != null) {
                    @Suppress("UNCHECKED_CAST")
                    val cfg = JsonSlurper().parse(zf.getInputStream(entry)) as Map<String, Any?>
                    (cfg["libraries"] as? List<*>)?.forEach { if (it is String) exactCoords.add(it) }
                    (cfg["modules"] as? List<*>)?.forEach { if (it is String) exactCoords.add(it) }
                }
            }
        }
    } catch (_: Exception) {
    }
    if (exactCoords.isNotEmpty()) {
        val exactCfg = configurations.detachedConfiguration(
            *exactCoords.map { dependencies.create(it) }.toTypedArray()
        ).apply { isTransitive = false }
        addArtifactsToManifest(exactCfg)
    }
    val toolExtras = configurations.detachedConfiguration(
        dependencies.create("org.ow2.asm:asm:9.6"),
        dependencies.create("org.slf4j:slf4j-api:2.0.7"),
        dependencies.create("org.jspecify:jspecify:1.0.0")
    ).apply { isTransitive = false }
    addArtifactsToManifest(toolExtras)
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
        else -> "JAVA_17"
    }
    val commonMixins = buildList {
        add("\"PlayerEntityMixin\"")
        if (hasLivingFood) add("\"LivingEntityFoodMixin\"")
        add("\"ArmorStandMarkerInvoker\"")
        add("\"DisplayTransformInvoker\"")
        add("\"BlockDisplayStateInvoker\"")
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
        "loader_id" to "neoforge",
        "loader_dep_range" to neoForgeRange,
        "loader_range" to loaderRange,
        "compat_level" to compatLevel,
        "refmap_entry" to "",
        "common_mixins" to commonMixins,
        "client_mixins" to clientMixins,
        "advancement_bg" to advBg
    )
    inputs.properties(props)
    exclude("fabric.mod.json", "$modId.forge116.mixins.json", "pack.mcmeta")
    if (usesLegacyModsToml) {
        exclude("META-INF/neoforge.mods.toml")
        filesMatching("META-INF/mods.toml") { expand(props) }
    } else {
        exclude("META-INF/mods.toml")
        filesMatching("META-INF/neoforge.mods.toml") { expand(props) }
    }
    filesMatching("*.mixins.json") { expand(props) }
    filesMatching("data/burmalda/advancement/root.json") { expand(props) }

    if (isLegacyAdv) {
        filesMatching("data/burmalda/advancement/*.json") {
            filter { line -> line.replace("\"id\":", "\"item\":") }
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
    if (usesLegacyModsToml) {
        manifest {
            attributes["MixinConfigs"] = "$modId.mixins.json"
        }
    }
}

tasks.register<Copy>("dist") {
    dependsOn(tasks.named("jar"))
    from(tasks.named("jar"))
    into(rootProject.file("dist"))
}
