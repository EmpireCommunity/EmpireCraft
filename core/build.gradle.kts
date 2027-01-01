plugins { `java-library` }

repositories { mavenCentral() }

dependencies {
  testImplementation(platform("org.junit:junit-bom:6.1.3"))
  testImplementation("org.junit.jupiter:junit-jupiter")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.compileJava { options.release = 17 }
tasks.compileTestJava { options.release = 17 }
tasks.test {
  useJUnitPlatform()
  systemProperty("modId", providers.gradleProperty("modId").get())
}

// The core must also compile for the Java of each published file.
val compileForNewerJava = listOf(21, 25).map { java ->
  tasks.register<JavaCompile>("compileJava$java") {
    source = sourceSets.main.get().java
    classpath = sourceSets.main.get().compileClasspath
    destinationDirectory = layout.buildDirectory.dir("classes/java$java")
    options.release = java
  }
}

// The core sees no Minecraft, loader or server class: it gets no library that is not listed here.
val allowedLibraries = emptySet<String>()
val checkCoreBoundary = tasks.register("checkCoreBoundary") {
  val used = listOf("compileClasspath", "runtimeClasspath").map { name ->
    configurations.named(name).flatMap { it.incoming.artifacts.resolvedArtifacts }
      .map { artifacts -> artifacts.map { it.id.componentIdentifier.displayName } }
  }
  val allowed = allowedLibraries
  doLast {
    val unexpected = used.flatMap { it.get() }.filter { it.substringBeforeLast(':') !in allowed }.toSortedSet()
    check(unexpected.isEmpty()) { "core may not depend on: $unexpected" }
  }
}

tasks.check { dependsOn(compileForNewerJava, checkCoreBoundary) }

// The classes for each Java, for the bundle.
listOf(17 to tasks.compileJava, 21 to compileForNewerJava[0], 25 to compileForNewerJava[1]).forEach { (java, compile) ->
  configurations.create("classes$java") {
    isCanBeResolved = false
    outgoing.artifact(compile.flatMap { it.destinationDirectory }) { builtBy(compile) }
  }
}
