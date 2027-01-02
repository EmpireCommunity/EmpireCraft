package org.empirecommunity.empirecraft.core;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Finds where the file is running, picks the adapter and starts once. It knows no platform class. */
public final class Startup {
  /** A system property, because the mod and the plugin copies of a hybrid may not share classes. */
  static final String STARTED = "empirecraft.started";

  /** Written by the build in each file: its Java, its version and its adapters. */
  private static final String FILE = "/META-INF/empirecraft.properties";

  private static final Pattern RELEASE = Pattern.compile("(\\d{1,4})\\.(\\d{1,4})(?:\\.(\\d{1,4}))?");
  private static final Runnable NOTHING = () -> {};

  /**
   * What an entry knows about its platform.
   *
   * @param family the kind of platform, as in the adapter table: fabric, neoforge, paper, folia, spigot or velocity
   * @param minecraft the Minecraft version, or null on a proxy, which serves many
   */
  public record Environment(String family, String name, String version, String minecraft) {}

  private Startup() {}

  /**
   * Starts the adapter of this platform. It never throws: a platform that is not supported keeps running.
   *
   * @return what to run when the platform switches the plugin off, so that it can start again
   */
  public static Runnable start(Supplier<Environment> environment, ClassLoader loader, Consumer<String> info,
      Consumer<String> warn) {
    try (InputStream in = Startup.class.getResourceAsStream(FILE)) {
      if (in == null) {
        warn.accept("EmpireCraft did not start: this file has no " + FILE);
        return NOTHING;
      }
      Properties file = new Properties();
      file.load(in);
      return start(environment.get(), file, loader, name -> exists(name, loader), info, warn);
    } catch (IOException | RuntimeException | LinkageError e) {
      warn.accept("EmpireCraft did not start, and the server goes on without it: " + e);
      return NOTHING;
    }
  }

  static Runnable start(Environment environment, Properties file, ClassLoader loader, Predicate<String> hasClass,
      Consumer<String> info, Consumer<String> warn) {
    String minecraft = environment.minecraft();
    String hybrid = minecraft == null ? null : hybrid(hasClass);
    String where = environment.name() + " " + environment.version()
        + (hybrid == null ? "" : " (hybrid: " + hybrid + ")")
        + (minecraft == null ? "" : ", Minecraft " + minecraft)
        + ", Java " + Runtime.version().feature();
    String mod = "EmpireCraft " + file.getProperty("version");

    // Before looking for an adapter: a copy without one must not say that the server goes on without EmpireCraft.
    Object first = System.getProperty(STARTED);
    if (first != null) {
      info.accept(mod + " is already started here, on " + first + ": this copy does nothing.");
      return NOTHING;
    }

    // A proxy's adapter follows its own major version.
    String wanted = minecraft != null ? minecraft : environment.version().split("\\D", 2)[0];
    String adapter = file.getProperty("adapter." + environment.family() + "." + wanted);
    if (adapter == null) {
      int other = minecraft == null ? javaOfProxyFile(environment.family(), wanted) : javaOfFileFor(minecraft);
      String hint = other == 0 || String.valueOf(other).equals(file.getProperty("java"))
          ? ""
          : " Use the java" + other + " file of EmpireCraft instead.";
      warn.accept(mod + " does not support " + where + ". The server goes on without it." + hint);
      return NOTHING;
    }

    first = System.getProperties().putIfAbsent(STARTED, where);
    if (first != null) {
      info.accept(mod + " is already started here, on " + first + ": this copy does nothing.");
      return NOTHING;
    }
    Runnable release = () -> System.getProperties().remove(STARTED, where);
    try {
      Adapter chosen = (Adapter) Class.forName(adapter, true, loader).getDeclaredConstructor().newInstance();
      info.accept(mod + " on " + where + ": adapter " + chosen.name());
      return release;
    } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
      release.run();
      Throwable cause = e instanceof InvocationTargetException ? e.getCause() : e;
      warn.accept(mod + " could not start on " + where + ", and the server goes on without it: " + cause);
      return NOTHING;
    }
  }

  /** The Minecraft version at the start of a server's version text, such as 1.21.1-R0.1-SNAPSHOT or 26.1.2.build.74. */
  public static String minecraftOf(String serverVersion) {
    Matcher release = RELEASE.matcher(serverVersion);
    return release.lookingAt() ? release.group() : serverVersion;
  }

  /** The Java of the published file made for this Minecraft version (ADR-0001), or 0 if none is. */
  static int javaOfFileFor(String minecraft) {
    Matcher release = RELEASE.matcher(minecraft);
    if (!release.matches()) {
      return 0;
    }
    int major = Integer.parseInt(release.group(1));
    int minor = Integer.parseInt(release.group(2));
    int patch = release.group(3) == null ? 0 : Integer.parseInt(release.group(3));
    if (major >= 26) {
      return 25;
    }
    if (major != 1 || minor < 20 || minor > 21 || (minor == 20 && patch == 0)) {
      return 0;
    }
    return minor == 20 && patch <= 4 ? 17 : 21;
  }

  /** The Java of the file made for this major version of a proxy (ADR-0001), or 0 if none is. */
  private static int javaOfProxyFile(String family, String major) {
    if (!family.equals("velocity")) {
      return 0;
    }
    return major.equals("3") ? 21 : major.equals("4") ? 25 : 0;
  }

  /** The family of a Bukkit server: folia, paper (and its forks) or spigot, each with its own abilities. */
  public static String bukkitFamily(ClassLoader loader) {
    return bukkitFamily(name -> exists(name, loader));
  }

  static String bukkitFamily(Predicate<String> hasClass) {
    if (hasClass.test("io.papermc.paper.threadedregions.RegionizedServer")) {
      return "folia";
    }
    return hasClass.test("io.papermc.paper.configuration.Configuration") ? "paper" : "spigot";
  }

  /** The hybrid server, known by one of its classes and not by its name (docs/platforms.md), or null. */
  static String hybrid(Predicate<String> hasClass) {
    if (hasClass.test("io.izzel.arclight.common.mod.server.ArclightServer")) {
      return "Arclight";
    }
    if (hasClass.test("com.mohistmc.youer.Youer")) {
      return "Youer";
    }
    return hasClass.test("com.mohistmc.MohistMC") ? "Mohist" : null;
  }

  static boolean exists(String name, ClassLoader loader) {
    try {
      Class.forName(name, false, loader);
      return true;
    } catch (ClassNotFoundException | LinkageError e) {
      return false;
    }
  }
}
