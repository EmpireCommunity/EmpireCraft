import java.io.DataInputStream
import java.net.URLClassLoader
import java.util.function.Consumer
import java.util.function.Supplier
import java.util.Properties
import java.util.zip.ZipFile

// One published file per Java version: the core compiled for it, the entry and descriptor of each loader, and the
// adapters of its row (ADR-0001). The keys of an adapter are the platform and versions it is chosen for.
class Adapter(val module: String, val type: String, val keys: List<String>)
class Bundle(val java: Int, val families: List<String>, val adapters: List<Adapter>)

val prefix = "org.empirecommunity.empirecraft.adapter"

// The adapter of one platform and version. Its class is named after the platform.
fun adapter(platform: String, version: String, vararg also: String): Adapter {
  val name = mapOf("neoforge" to "NeoForge", "bungeecord" to "BungeeCord")[platform]
    ?: platform.replaceFirstChar { it.uppercase() }
  return Adapter("$platform-$version", "$prefix.$platform.v${version.replace('.', '_')}.${name}Adapter",
    (listOf(version) + also).map { "$platform.$it" })
}
val bungeecord = adapter("bungeecord", "26")

// An entry also goes in the files after its Java, where it says that the platform needs an adapter it does not have.
val bundles = listOf(
  Bundle(17, listOf("fabric", "forge", "bukkit", "bungeecord"), listOf(adapter("fabric", "1.20.1"),
    adapter("forge", "1.20.1"), adapter("paper", "1.20.1"), adapter("spigot", "1.20.1"), bungeecord)),
  Bundle(21, listOf("fabric", "forge", "neoforge", "bukkit", "bungeecord"), listOf(adapter("fabric", "1.21.1"),
    adapter("neoforge", "1.21.1"), adapter("paper", "1.21.11"), adapter("spigot", "1.21.11"),
    adapter("folia", "1.21.11"), bungeecord)),
  Bundle(25, listOf("fabric", "forge", "neoforge", "bukkit", "bungeecord", "velocity"), listOf(
    adapter("fabric", "26.4.1"), adapter("forge", "26.3"), adapter("neoforge", "26.3"),
    adapter("paper", "26.1", "26.1.1", "26.1.2"), adapter("paper", "26.4.1"), adapter("velocity", "4"), bungeecord)),
)
val descriptorOf = mapOf(
  "fabric" to "fabric.mod.json",
  "forge" to "META-INF/mods.toml",
  "neoforge" to "META-INF/neoforge.mods.toml",
  "bukkit" to "plugin.yml",
  "bungeecord" to "bungee.yml",
  "velocity" to "velocity-plugin.json",
)
val table = "META-INF/empirecraft.properties"

// The packages that each file must hold, and no other, with their licence. A library enters here only after it is
// relocated, with its own prefix (such as libs/<name>/, never under core/): never a prefix that covers another.
val own = "org/empirecommunity/empirecraft"
val packages = bundles.associate { bundle ->
  bundle.java to (listOf("core") + bundle.families.map { "family/$it" }
    + bundle.adapters.map { it.type.removePrefix("$prefix.").substringBeforeLast('.').replace('.', '/').let { p -> "adapter/$p" } })
    .associate { "$own/$it/" to "GPL-3.0-only" }
}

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
  val modules = bundle.families.map { input(it, ":families:$it", "runtimeElements") } +
    bundle.adapters.map { input(it.module, ":adapters:${it.module}", "runtimeElements") }

  val properties = tasks.register<WriteProperties>("table${bundle.java}") {
    destinationFile = layout.buildDirectory.file("table/${bundle.java}.properties")
    property("java", bundle.java.toString())
    property("version", providers.gradleProperty("version").get())
    bundle.adapters.forEach { adapter -> adapter.keys.forEach { property("adapter.$it", adapter.type) } }
  }

  tasks.register<Jar>("jar${bundle.java}") {
    archiveBaseName = providers.gradleProperty("modId")
    archiveClassifier = "java${bundle.java}"
    // Two inputs with the same path would silently lose one.
    duplicatesStrategy = DuplicatesStrategy.FAIL
    from(core)
    modules.forEach { module ->
      from(module.elements.map { files -> files.map { zipTree(it) } }) { exclude("META-INF/MANIFEST.MF") }
    }
    from(properties) {
      into("META-INF")
      rename { "empirecraft.properties" }
    }
    from(rootProject.file("LICENSE")) { into("META-INF") }
    // Paper 1.20.5 to 1.21.11 would otherwise rewrite the plugin (docs/platforms.md).
    if (bundle.java == 21) manifest.attributes("paperweight-mappings-namespace" to "mojang")
  }
}

fun tryStart(jar: File, key: String, type: String): List<String> {
  val asked = mutableListOf<String>()
  val loader = object : URLClassLoader(arrayOf(jar.toURI().toURL()), ClassLoader.getPlatformClassLoader()) {
    override fun findClass(name: String): Class<*> = super.findClass(name).also { asked += name }
  }
  loader.use {
    val startup = it.loadClass("org.empirecommunity.empirecraft.core.Startup")
    val environment = it.loadClass("org.empirecommunity.empirecraft.core.Startup\$Environment").constructors.single()
    val (family, version) = key.removePrefix("adapter.").split('.', limit = 2)
    val proxy = family == "velocity" || family == "bungeecord"
    val said = mutableListOf<String>()
    val platform = Supplier { environment.newInstance(family, family, version, if (proxy) null else version) }
    val log = Consumer<String> { line -> said += line }
    val release = startup.getMethod("start", Supplier::class.java, ClassLoader::class.java, Consumer::class.java,
      Consumer::class.java).invoke(null, platform, it, log, log) as Runnable
    release.run()
    val chosen = asked.filter { name -> ".adapter." in name || ".family." in name }
    return if (chosen == listOf(type) && said.singleOrNull()?.contains(": adapter ") == true) emptyList()
    else listOf("${jar.name}: $key loaded $chosen and said $said")
  }
}

val checkBundles = tasks.register("checkBundles") {
  val jars = bundles.zip(bundleJars) { bundle, jar ->
    Triple(bundle.java, bundle.families.map { descriptorOf.getValue(it) }, jar.flatMap { it.archiveFile })
  }
  val adaptersOf = bundles.associate { bundle ->
    bundle.java to bundle.adapters.flatMap { adapter -> adapter.keys.map { "adapter.$it" to adapter.type } }.toMap()
  }
  val tableName = table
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
    "META-INF/mods.toml" to listOf("modId = \"$id\"", "displayName = \"$title\"", "version = \"$release_\"",
      "license = \"$licence\""),
    "plugin.yml" to listOf("name: $title\n", "version: '$release_'"),
    "bungee.yml" to listOf("name: $title\n", "version: '$release_'"),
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
        val expected = descriptors + "META-INF/MANIFEST.MF" + "META-INF/LICENSE" + tableName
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
            // A family serves every version of its row, so it may name no class of the game.
            if (entry.name.startsWith("$ownPrefix/family/") && listOf("net/minecraft/", "com/mojang/").any { it in bytes }) {
              problems += "$name: ${entry.name} names a class of the game"
            }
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
          // Forge and NeoForge find their entry by annotation; the others must name one.
          if (named.isEmpty() && !descriptor.name.endsWith("mods.toml")) {
            problems += "$name: ${descriptor.name} names no entry class"
          }
          named.filter { zip.getEntry(it) == null }
            .forEach { problems += "$name: ${descriptor.name} points to missing $it" }
        }
        zip.getEntry(tableName)?.let { entry ->
          val table = Properties().apply { zip.getInputStream(entry).use { load(it) } }
          val wanted = adaptersOf.getValue(release) + mapOf("java" to release.toString(), "version" to release_)
          if (table.toMap() != wanted) problems += "$name: $tableName is not $wanted"
          wanted.filterKeys { it.startsWith("adapter.") }.values.map { it.replace('.', '/') + ".class" }.distinct()
            .filter { zip.getEntry(it) == null }.forEach { problems += "$name: $tableName names missing $it" }
          // Start the file as a server would, once for each adapter, and see which of its classes are loaded.
          adaptersOf.getValue(release).forEach { (key, type) -> problems += tryStart(file.get().asFile, key, type) }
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
