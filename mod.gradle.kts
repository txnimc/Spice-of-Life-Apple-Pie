// This mod's own build logic, applied to every target after its build.<toolchain>.gradle.kts. The other build files
// (build.*.gradle.kts, buildSrc/, settings.gradle.kts, stonecutter.gradle.kts) belong to the template and are replaced
// by a template sync (dev/template.json), so anything only this mod needs goes here or in the gradle.properties files.
//
// Most dependencies on other mods need no code: list maven coordinates in versions/<target>/gradle.properties as
// deps.compile_mods (compile against), deps.dev_mods (present in runClient / runServer and the playtests) and
// deps.dev_mods_client (runClient only: client-only mods such as Sodium).
//
// Loader plugins have no typed accessors in this file, so name configurations as strings; `t` knows the right ones.

val t = extra["target"] as ModTarget

repositories {
    // TxniLib and the other ol1v3 mods (group dev.ol1v3)
    maven("https://maven.ol1v3.dev/releases") {
        name = "ol1v3"
        content { includeGroup("dev.ol1v3") }
    }
}

// Fabric API: the event for commands, and AppleSkin's API uses it. TxniLib needs it at runtime anyway.
if (t.loader == "fabric") {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
    }
    dependencies {
        t.modConfiguration("compileOnly")("net.fabricmc.fabric-api:fabric-api:${t.prop("deps.fabric_api")}")
    }
}

// Forge 1.20.1 is the one loader that doesn't have MixinExtras itself: it goes inside our jar.
if (t.loader == "forge") {
    dependencies {
        val mixinExtras = t.prop("deps.mixinextras")
        "compileOnly"("io.github.llamalad7:mixinextras-common:$mixinExtras")
        "annotationProcessor"("io.github.llamalad7:mixinextras-common:$mixinExtras")
        "implementation"("io.github.llamalad7:mixinextras-forge:$mixinExtras")
        t.includeConfiguration("io.github.llamalad7:mixinextras-forge:$mixinExtras")
    }
}

// LWJGL unpacks its libraries into a folder that all games of this computer share. Test games get their own, or they
// hold files open that a game started from the launcher at the same time wants to replace.
tasks.withType<JavaExec>().configureEach {
    if (name.startsWith("run")) systemProperty("org.lwjgl.system.SharedLibraryExtractPath", layout.buildDirectory.dir("lwjgl").get().asFile.path)
}
