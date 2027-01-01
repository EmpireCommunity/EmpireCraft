repositories {
  exclusiveContent {
    forRepository { maven("https://repo.papermc.io/repository/maven-public/") { name = "PaperMC" } }
    filter {
      includeGroupAndSubgroups("com.velocitypowered")
      includeGroupAndSubgroups("io.papermc")
    }
  }
  exclusiveContent {
    forRepository { maven("https://libraries.minecraft.net/") { name = "Mojang" } }
    filter { includeGroup("com.mojang") }
  }
  mavenCentral()
}

dependencies {
  "compileOnly"("com.velocitypowered:velocity-api:4.4.2") {
    // Published only as a SNAPSHOT, which this project does not use. Nothing here registers commands yet.
    exclude(group = "com.velocitypowered", module = "velocity-brigadier")
  }
  "implementation"(project(":core"))
}

tasks.named<JavaCompile>("compileJava") { options.release = 25 }

tasks.named<ProcessResources>("processResources") {
  val version = project.version.toString()
  inputs.property("version", version)
  filesMatching("velocity-plugin.json") { expand("version" to version) }
}
