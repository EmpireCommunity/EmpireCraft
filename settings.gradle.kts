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
  "families:fabric", "families:neoforge", "families:bukkit", "families:velocity",
  "families:forge", "families:bungeecord")
include("adapters:fabric-1.21.1",
  "adapters:fabric-26.4.1",
  "adapters:neoforge-26.3",
  "adapters:forge-1.20.1",
  "adapters:forge-26.3",
  "adapters:paper-1.20.1",
  "adapters:paper-1.21.11",
  "adapters:paper-26.4.1",
  "adapters:spigot-1.20.1",
  "adapters:spigot-1.21.11",
  "adapters:folia-1.21.11",
  "adapters:bungeecord-26")
