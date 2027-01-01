plugins {
  // Declared here so every module shares one copy of the build plugin.
  id("net.fabricmc.fabric-loom-remap") version "1.20.2" apply false
}

// Only real modules: ":adapters" is just a folder.
configure(subprojects.filter { it.buildFile.exists() }) {
  apply(plugin = "java")

  dependencyLocking { lockAllConfigurations() }

  tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all,-processing,-classfile", "-Werror"))
  }

  tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
  }
}
