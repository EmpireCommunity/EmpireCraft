pluginManagement {
  repositories {
    exclusiveContent {
      forRepository { maven("https://maven.fabricmc.net/") { name = "Fabric" } }
      filter {
        includeGroup("net.fabricmc")
        includeGroup("net.fabricmc.unpick")
        includeGroup("net.fabricmc.fabric-loom-remap")
      }
    }
    gradlePluginPortal()
  }
}

rootProject.name = "empirecraft"

include("core", "adapters:fabric-1.20.1", "adapters:paper-26.1", "adapters:velocity-4")
