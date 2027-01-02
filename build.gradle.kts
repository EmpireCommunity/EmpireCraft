// The versions of the build plugins are locked too.
buildscript { configurations.classpath { resolutionStrategy.activateDependencyLocking() } }

plugins {
  // Declared here so every module shares one copy of the build plugin.
  id("net.fabricmc.fabric-loom-remap") version "1.20.2" apply false
  id("net.neoforged.moddev") version "2.0.152" apply false
}

// Only real modules: ":adapters" is just a folder.
configure(subprojects.filter { it.buildFile.exists() }) {
  apply(plugin = "java")

  dependencyLocking {
    lockAllConfigurations()
    lockMode = LockMode.STRICT
    // Minecraft asks for these on one operating system only, so one lock file cannot hold them for all. They are
    // still checksummed.
    ignoredDependencies.addAll(listOf("ca.weblite:java-objc-bridge", "io.netty:netty-transport-native-epoll"))
  }

  // One JDK compiles everything; each module picks its Java with "release".
  extensions.configure<JavaPluginExtension> { toolchain.languageVersion = JavaLanguageVersion.of(25) }

  // No version may change under our feet.
  configurations.configureEach {
    dependencies.withType<ExternalModuleDependency>().configureEach {
      val wanted = version.orEmpty()
      check(listOf("+", "-SNAPSHOT").none(wanted::endsWith) && listOf("latest.", "[", "(").none(wanted::startsWith)) {
        "dynamic or SNAPSHOT version: $group:$name:$wanted"
      }
    }
  }

  tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all,-processing,-classfile", "-Werror"))
  }

  // The descriptor of each platform takes these from one place.
  val descriptor = listOf("modId", "modName", "modLicense", "version").associateWith { providers.gradleProperty(it).get() }
  tasks.withType<ProcessResources>().configureEach {
    inputs.properties(descriptor)
    filesMatching(listOf("fabric.mod.json", "META-INF/mods.toml", "META-INF/neoforge.mods.toml", "plugin.yml", "bungee.yml",
      "velocity-plugin.json")) {
      expand(descriptor)
    }
  }

  tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
  }
}
