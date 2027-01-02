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
    exclusiveContent {
      forRepository { maven("https://maven.neoforged.net/releases") { name = "NeoForged" } }
      filter { includeGroupAndSubgroups("net.neoforged") }
    }
    gradlePluginPortal()
  }
}

rootProject.name = "empirecraft"

include("bundle", "core", "adapters:fabric-1.20.1", "adapters:neoforge-1.21.1", "adapters:paper-26.1", "adapters:velocity-4",
  "families:fabric", "families:neoforge", "families:bukkit", "families:velocity")
