repositories {
  exclusiveContent {
    forRepository { maven("https://libraries.minecraft.net/") { name = "Mojang" } }
    filter { includeGroup("com.mojang") }
  }
  mavenCentral()
}

dependencies {
  "compileOnly"("net.md-5:bungeecord-api:1.21-R0.4")
  "implementation"(project(":core"))
}

tasks.named<JavaCompile>("compileJava") { options.release = 17 }
