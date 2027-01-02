import java.io.DataInputStream
import java.util.zip.ZipFile

// One published file per Java version: the core compiled for it, and the adapters and descriptors of its row (ADR-0001).
class Bundle(val java: Int, val adapters: List<String>, val descriptors: List<String>)

val bundles = listOf(
  Bundle(17, listOf("fabric-1.20.1"), listOf("fabric.mod.json")),
  Bundle(21, listOf("neoforge-1.21.1"), listOf("META-INF/neoforge.mods.toml")),
  Bundle(25, listOf("paper-26.1", "velocity-4"), listOf("plugin.yml", "velocity-plugin.json")),
)

// The packages that each file must hold, and no other, with their licence. A library enters here only after it is
// relocated, with its own prefix (such as libs/<name>/, never under core/): never a prefix that covers another.
val own = "org/empirecommunity/empirecraft"
val packages = mapOf(
  17 to listOf("adapter/fabric/v1_20_1"),
  21 to listOf("adapter/neoforge/v1_21_1"),
  25 to listOf("adapter/paper/v26_1", "adapter/velocity/v4"),
).mapValues { (_, adapters) -> (adapters + "core").associate { "$own/$it/" to "GPL-3.0-only" } }

val bundleJars = bundles.map { bundle ->
  fun input(name: String, module: String, variant: String): Configuration {
    val files = configurations.create("$name${bundle.java}") {
      isCanBeConsumed = false
      isTransitive = false
    }
    dependencies { add(files.name, project(path = module, configuration = variant)) }
    return files
  }
  val core = input("core", ":core", "classes${bundle.java}")
  val adapters = bundle.adapters.map { input(it, ":adapters:$it", "runtimeElements") }

  tasks.register<Jar>("jar${bundle.java}") {
    archiveBaseName = providers.gradleProperty("modId")
    archiveClassifier = "java${bundle.java}"
    // Two inputs with the same path would silently lose one.
    duplicatesStrategy = DuplicatesStrategy.FAIL
    from(core)
    adapters.forEach { adapter ->
      from(adapter.elements.map { files -> files.map { zipTree(it) } }) { exclude("META-INF/MANIFEST.MF") }
    }
    from(rootProject.file("LICENSE")) { into("META-INF") }
    // Paper 1.20.5 to 1.21.11 would otherwise rewrite the plugin (docs/platforms.md).
    if (bundle.java == 21) manifest.attributes("paperweight-mappings-namespace" to "mojang")
  }
}

val checkBundles = tasks.register("checkBundles") {
  val jars = bundles.zip(bundleJars) { bundle, jar -> Triple(bundle.java, bundle.descriptors, jar.flatMap { it.archiveFile }) }
  val allowedByRelease = packages
  val ownPrefix = own
  val (id, title, licence, release_) = listOf("modId", "modName", "modLicense", "version")
    .map { providers.gradleProperty(it).get() }
  // How each descriptor format writes the values it has a field for.
  val values = mapOf(
    "fabric.mod.json" to listOf("\"id\": \"$id\"", "\"name\": \"$title\"", "\"version\": \"$release_\"",
      "\"license\": \"$licence\""),
    "META-INF/neoforge.mods.toml" to listOf("modId = \"$id\"", "displayName = \"$title\"", "version = \"$release_\"",
      "license = \"$licence\""),
    "plugin.yml" to listOf("name: $title\n", "version: '$release_'"),
    "velocity-plugin.json" to listOf("\"id\": \"$id\"", "\"name\": \"$title\"", "\"version\": \"$release_\""),
  )
  inputs.property("values", values)
  inputs.property("packages", allowedByRelease)
  val report = layout.buildDirectory.file("reports/bundle-contents.txt")
  inputs.files(jars.map { it.third })
  outputs.file(report)
  doLast {
    val problems = mutableListOf<String>()
    val lines = mutableListOf<String>()
    jars.forEach { (release, descriptors, file) ->
      val allowed = allowedByRelease.getValue(release)
      val name = file.get().asFile.name
      ZipFile(file.get().asFile).use { zip ->
        val entries = zip.entries().asSequence().filterNot { it.isDirectory }.toList()
        val expected = descriptors + "META-INF/MANIFEST.MF" + "META-INF/LICENSE"
        expected.filter { zip.getEntry(it) == null }.forEach { problems += "$name: missing $it" }
        entries.filterNot { it.name in expected }.forEach { entry ->
          val known = allowed.keys.any { entry.name.startsWith(it) }
          if (!known || !entry.name.endsWith(".class")) {
            problems += "$name: unexpected ${entry.name}"
          } else {
            // A class file starts with its magic number, minor and major version; major 61 is Java 17.
            val major = DataInputStream(zip.getInputStream(entry)).use { it.skipBytes(6); it.readUnsignedShort() }
            if (major > release + 44) problems += "$name: ${entry.name} needs Java ${major - 44}"
            // The core is compiled for the Java of each file; an adapter may be for an older one of the same row.
            if (entry.name.startsWith("$ownPrefix/core/") && major < release + 44) {
              problems += "$name: ${entry.name} was compiled for Java ${major - 44}, not $release"
            }
            // A class of ours that another one names must be in the same file.
            val bytes = zip.getInputStream(entry).use { it.readBytes() }.toString(Charsets.ISO_8859_1)
            Regex("$ownPrefix/(?:[a-z0-9_]+/)+[A-Z]\\w*(?:\\$\\w+)*").findAll(bytes).map { "${it.value}.class" }
              .filter { zip.getEntry(it) == null }.forEach { problems += "$name: ${entry.name} needs missing $it" }
          }
        }
        descriptors.mapNotNull { zip.getEntry(it) }.forEach { descriptor ->
          val text = zip.getInputStream(descriptor).use { it.readBytes().decodeToString() }
          if ("\${" in text) problems += "$name: ${descriptor.name} has a value left to fill in"
          values.getValue(descriptor.name).filterNot { it in text }
            .forEach { problems += "$name: ${descriptor.name} does not say $it" }
          val named = Regex("org\\.empirecommunity[\\w.]+").findAll(text).map { it.value.replace('.', '/') + ".class" }.toList()
          // NeoForge finds its entry by annotation; the others must name one.
          if (named.isEmpty() && !descriptor.name.endsWith("neoforge.mods.toml")) {
            problems += "$name: ${descriptor.name} names no entry class"
          }
          named.filter { zip.getEntry(it) == null }
            .forEach { problems += "$name: ${descriptor.name} points to missing $it" }
        }
        allowed.keys.filter { prefix -> entries.none { it.name.startsWith(prefix) } }
          .forEach { problems += "$name: nothing from $it" }
        entries.filter { it.name.endsWith(".class") }.groupBy { it.name.substringBeforeLast('/') }.toSortedMap()
          .forEach { (folder, classes) ->
            val found = allowed.entries.firstOrNull { "$folder/".startsWith(it.key) }?.value ?: "UNKNOWN"
            lines += "$name  $folder  ${classes.size} classes  $found"
          }
      }
    }
    report.get().asFile.writeText(lines.joinToString("\n", postfix = "\n"))
    check(problems.isEmpty()) { problems.joinToString("\n", prefix = "bad bundle:\n") }
  }
}

// The Java plugin comes from the root; this module has no code of its own, so no jar of its own either.
tasks.jar { enabled = false }
tasks.assemble { dependsOn(bundleJars) }
tasks.check { dependsOn(checkBundles) }

// The package in GitHub Packages. Publishing reads GITHUB_ACTOR and GITHUB_TOKEN; building needs neither.
apply(plugin = "maven-publish")

configure<PublishingExtension> {
  publications.create<MavenPublication>("maven") {
    artifactId = providers.gradleProperty("modId").get()
    bundleJars.forEach { artifact(it) }
    pom {
      name = providers.gradleProperty("modName")
      url = "https://github.com/EmpireCommunity/EmpireCraft"
      licenses { license { name = providers.gradleProperty("modLicense") } }
    }
  }
  repositories.maven {
    name = "GitHubPackages"
    // The owner in lower case: the registry takes no capitals there.
    url = uri("https://maven.pkg.github.com/empirecommunity/EmpireCraft")
    credentials {
      username = providers.environmentVariable("GITHUB_ACTOR").orNull
      password = providers.environmentVariable("GITHUB_TOKEN").orNull
    }
  }
}
