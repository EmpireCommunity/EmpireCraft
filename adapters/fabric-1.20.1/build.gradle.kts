plugins { id("net.fabricmc.fabric-loom-remap") }

// Loom adds its repositories itself. Each one is limited to its own groups; Maven Central serves the rest.
repositories {
  exclusiveContent {
    forRepositories(getByName("LoomGlobalMinecraft"), getByName("LoomLocalMinecraft"))
    filter {
      includeGroup("net.minecraft")
      includeGroup("loom")
    }
  }
  exclusiveContent {
    forRepositories(getByName("Fabric"))
    filter { includeGroupAndSubgroups("net.fabricmc") }
  }
  exclusiveContent {
    forRepositories(getByName("Mojang"))
    filter {
      includeGroup("com.mojang")
      includeGroup("ca.weblite")
    }
  }
}

dependencies {
  minecraft("com.mojang:minecraft:1.20.1")
  mappings(loom.officialMojangMappings())
  modImplementation("net.fabricmc:fabric-loader:0.20.1")
  implementation(project(":core"))
}

tasks.compileJava { options.release = 17 }

tasks.processResources {
  val version = project.version.toString()
  inputs.property("version", version)
  filesMatching("fabric.mod.json") { expand("version" to version) }
}
