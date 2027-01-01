plugins { id("net.neoforged.moddev") }

// ModDevGradle adds its repositories itself. Each one is limited to its own groups; Maven Central serves the rest.
repositories {
  mavenCentral()
  exclusiveContent {
    forRepositories(getByName("NeoForged Releases"), getByName("Mojang Meta"))
    filter {
      includeGroupAndSubgroups("net.neoforged")
      includeGroupAndSubgroups("cpw.mods")
      // Tool libraries that only the NeoForged repository has in the versions asked for.
      includeGroup("io.codechicken")
      includeGroup("net.minecraftforge")
      includeGroup("net.covers1624")
    }
  }
  exclusiveContent {
    forRepositories(getByName("Mojang Minecraft Libraries"))
    filter {
      includeGroup("com.mojang")
      includeGroup("ca.weblite")
      // Central does not have every native of these for macOS.
      includeGroup("org.lwjgl")
    }
  }
  // The plugin lets this repository answer for many more groups. Excluding wins over its list.
  named<MavenArtifactRepository>("Mojang Minecraft Libraries") {
    content { excludeGroupByRegex("(?!(com\\.mojang|ca\\.weblite|org\\.lwjgl)$).*") }
  }
}

neoForge {
  enable {
    version = "21.1.269"
    // The adapter only compiles against the game, so Minecraft is not decompiled and built again.
    isDisableRecompilation = true
  }
}

// NeoForge 21.1.269 patches the game with a tool that the plugin does not list. Without this, the tool is downloaded and
// run with no checksum. Check it again when NeoForge changes: CI fails if a tool is downloaded that way.
val patchTool = configurations.create("patchTool") { isTransitive = false }

// NeoForge's tools ask for the Java of the game (21). Without recompilation they run on the build's JDK 25 too.
tasks.withType<net.neoforged.nfrtgradle.CreateMinecraftArtifacts>().configureEach {
  val buildJava = javaToolchains.launcherFor(java.toolchain).map { it.executablePath.asFile.absolutePath }
  javaExecutable = buildJava
  toolsJavaExecutable = buildJava
  addArtifactsToManifest(patchTool)
}

dependencies {
  patchTool("net.neoforged.installertools:binarypatcher:2.1.2:fatjar")
  implementation(project(":core"))
}

tasks.compileJava { options.release = 21 }

tasks.processResources {
  val version = project.version.toString()
  inputs.property("version", version)
  filesMatching("META-INF/neoforge.mods.toml") { expand("version" to version) }
}
