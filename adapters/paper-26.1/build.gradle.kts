repositories {
  exclusiveContent {
    forRepository { maven("https://repo.papermc.io/repository/maven-public/") { name = "PaperMC" } }
    filter {
      includeGroupAndSubgroups("io.papermc")
      includeGroup("net.md-5")
    }
  }
  exclusiveContent {
    forRepository { maven("https://libraries.minecraft.net/") { name = "Mojang" } }
    filter { includeGroup("com.mojang") }
  }
  mavenCentral()
}

dependencies {
  "compileOnly"("io.papermc.paper:paper-api:26.1.2.build.74-stable") {
    // Published only as a SNAPSHOT, which this project does not use. Nothing here registers commands yet.
    exclude(group = "com.velocitypowered", module = "velocity-brigadier")
  }
  "implementation"(project(":core"))
}

tasks.named<JavaCompile>("compileJava") { options.release = 25 }

tasks.named<ProcessResources>("processResources") {
  val version = project.version.toString()
  inputs.property("version", version)
  filesMatching("plugin.yml") { expand("version" to version) }
}
