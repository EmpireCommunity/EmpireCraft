repositories {
  exclusiveContent {
    forRepository { maven("https://maven.minecraftforge.net/") { name = "Forge" } }
    filter { includeGroup("net.minecraftforge") }
  }
  mavenCentral()
}

// Only the two jars the entry names: no Forge build plugin, since it touches no class of the game.
dependencies {
  listOf("fmlloader", "javafmllanguage").forEach { name ->
    "compileOnly"("net.minecraftforge:$name:1.20.1-47.4.32") { isTransitive = false }
  }
  "compileOnly"("org.slf4j:slf4j-api:2.0.17")
  "implementation"(project(":core"))
}

tasks.named<JavaCompile>("compileJava") { options.release = 17 }
