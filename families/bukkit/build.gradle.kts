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

// The oldest API the entry must run on. It exists only as a SNAPSHOT, so one exact build of it is used, for compiling
// only (docs/project-structure.md).
// A lock file would record it as "-SNAPSHOT" and then refuse the exact build, which the declaration already fixes.
dependencyLocking { ignoredDependencies.add("io.papermc.paper:paper-api") }

dependencies {
  "compileOnly"("io.papermc.paper:paper-api:1.20.1-R0.1-20230921.165944-178") {
    // Published only as a SNAPSHOT, which this project does not use. Nothing here registers commands yet.
    exclude(group = "com.velocitypowered", module = "velocity-brigadier")
  }
  "implementation"(project(":core"))
}

tasks.named<JavaCompile>("compileJava") { options.release = 17 }
