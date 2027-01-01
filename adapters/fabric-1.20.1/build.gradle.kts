plugins { id("net.fabricmc.fabric-loom-remap") }

repositories {
  exclusiveContent {
    forRepository { maven("https://maven.fabricmc.net/") { name = "Fabric" } }
    filter { includeGroupAndSubgroups("net.fabricmc") }
  }
  mavenCentral()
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
