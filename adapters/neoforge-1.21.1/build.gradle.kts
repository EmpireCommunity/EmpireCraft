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
    }
  }
}

neoForge {
  enable {
    version = "21.1.269"
    // The adapter only compiles against the game, so Minecraft is not decompiled and built again.
    isDisableRecompilation = true
  }
}

// NeoForge's tools ask for the Java of the game (21). Without recompilation they run on the build's JDK 25 too.
tasks.withType<net.neoforged.nfrtgradle.CreateMinecraftArtifacts>().configureEach {
  val buildJava = javaToolchains.launcherFor(java.toolchain).map { it.executablePath.asFile.absolutePath }
  javaExecutable = buildJava
  toolsJavaExecutable = buildJava
}

dependencies { implementation(project(":core")) }

tasks.compileJava { options.release = 21 }

tasks.processResources {
  val version = project.version.toString()
  inputs.property("version", version)
  filesMatching("META-INF/neoforge.mods.toml") { expand("version" to version) }
}
