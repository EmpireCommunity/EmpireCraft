package org.empirecommunity.empirecraft.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import org.empirecommunity.empirecraft.core.Startup.Environment;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StartupTest {
  private static final Environment FABRIC = new Environment("fabric", "Fabric", "0.20.1", "1.20.1");

  private final List<String> info = new ArrayList<>();
  private final List<String> warnings = new ArrayList<>();
  private final List<String> loaded = new ArrayList<>();

  /** Records every class the start asks for. */
  private final ClassLoader loader = new ClassLoader(StartupTest.class.getClassLoader()) {
    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
      loaded.add(name);
      return super.loadClass(name, resolve);
    }
  };

  public static final class Chosen implements Adapter {
    @Override
    public String name() {
      return "chosen";
    }
  }

  public static final class Broken implements Adapter {
    public Broken() {
      throw new NoClassDefFoundError("a class of another version");
    }

    @Override
    public String name() {
      return "broken";
    }
  }

  @AfterEach
  void forgetTheStart() {
    System.clearProperty(Startup.STARTED);
  }

  private static Properties file(String... adapters) {
    Properties file = new Properties();
    file.setProperty("java", "17");
    file.setProperty("version", "9.9.9");
    for (int i = 0; i < adapters.length; i += 2) {
      file.setProperty("adapter." + adapters[i], adapters[i + 1]);
    }
    return file;
  }

  private Runnable start(Environment environment, Properties file) {
    return Startup.start(environment, file, loader, name -> false, info::add, warnings::add);
  }

  @Test
  @Tag("smoke")
  void logsOneLineWithPlatformVersionsAndAdapter() {
    start(FABRIC, file("fabric.1.20.1", Chosen.class.getName()));

    assertEquals(List.of("EmpireCraft 9.9.9 on Fabric 0.20.1, Minecraft 1.20.1, Java "
        + Runtime.version().feature() + ": adapter chosen"), info);
    assertTrue(warnings.isEmpty());
  }

  @Test
  void loadsOnlyTheChosenAdapter() {
    start(FABRIC, file("fabric.1.20.1", Chosen.class.getName(), "fabric.1.21.1", "other.Version",
        "neoforge.1.20.1", "other.Platform"));

    assertTrue(loaded.contains(Chosen.class.getName()), loaded.toString());
    assertTrue(loaded.stream().noneMatch(name -> name.startsWith("other.")), loaded.toString());
  }

  @Test
  void aProxyFollowsItsOwnVersionAndLogsNoMinecraft() {
    start(new Environment("velocity", "Velocity", "4.4.2", null), file("velocity.4", Chosen.class.getName()));

    assertEquals(1, info.size());
    assertTrue(info.get(0).contains("on Velocity 4.4.2, Java"), info.get(0));
    assertTrue(!info.get(0).contains("Minecraft"), info.get(0));
  }

  @ParameterizedTest
  @CsvSource({"1.21.1, ' Use the java21 file of EmpireCraft instead.'", "26.3, ' Use the java25 file of EmpireCraft instead.'",
      "1.20.4, ''", "24w14a, ''"})
  void saysAnUnknownVersionIsNotSupportedAndWhichFileIs(String minecraft, String hint) {
    start(new Environment("fabric", "Fabric", "0.20.1", minecraft), file("fabric.1.20.1", Chosen.class.getName()));

    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).endsWith("The server goes on without it." + hint), warnings.get(0));
    assertTrue(loaded.stream().noneMatch(Chosen.class.getName()::equals));
    assertNull(System.getProperty(Startup.STARTED));
  }

  @Test
  void theSecondCopyOnlyLogsOneLine() {
    Properties file = file("fabric.1.20.1", Chosen.class.getName(), "paper.1.20.1", Chosen.class.getName());
    start(FABRIC, file);
    info.clear();

    start(new Environment("paper", "Arclight", "1.0", "1.20.1"), file).run();

    assertEquals(1, info.size());
    assertTrue(info.get(0).contains("already started here, on Fabric 0.20.1"), info.get(0));
    // Releasing the copy that did nothing must not free the first one.
    assertTrue(System.getProperty(Startup.STARTED) != null);
  }

  @Test
  void aSecondCopyWithoutAnAdapterDoesNotSayTheServerGoesWithoutEmpireCraft() {
    start(FABRIC, file("fabric.1.20.1", Chosen.class.getName()));

    start(new Environment("paper", "Youer", "1.0", "1.20.1"), file("fabric.1.20.1", Chosen.class.getName()));

    assertTrue(warnings.isEmpty(), warnings.toString());
    assertTrue(info.get(1).contains("already started here"), info.get(1));
  }

  @Test
  void saysItIsOnAHybrid() {
    Startup.start(FABRIC, file("fabric.1.20.1", Chosen.class.getName()), loader, "com.mohistmc.MohistMC"::equals,
        info::add, warnings::add);

    assertTrue(info.get(0).contains("Fabric 0.20.1 (hybrid: Mohist), Minecraft"), info.get(0));
  }

  @ParameterizedTest
  @CsvSource({"3.5.0, ' Use the java21 file of EmpireCraft instead.'", "5.0.0, ''"})
  void namesTheFileOfAProxy(String version, String hint) {
    start(new Environment("velocity", "Velocity", version, null), file());

    assertTrue(warnings.get(0).endsWith("without it." + hint), warnings.get(0));
  }

  @ParameterizedTest
  @CsvSource({"io.papermc.paper.threadedregions.RegionizedServer, folia", "io.papermc.paper.configuration.Configuration, paper",
      "org.bukkit.Bukkit, spigot"})
  void tellsTheBukkitServersApart(String present, String family) {
    assertEquals(family, Startup.bukkitFamily(present::equals));
  }

  @Test
  void startsAgainAfterItWasSwitchedOff() {
    Properties file = file("fabric.1.20.1", Chosen.class.getName());
    start(FABRIC, file).run();
    start(FABRIC, file);

    assertEquals(2, info.stream().filter(line -> line.endsWith("adapter chosen")).count());
  }

  @Test
  void anAdapterThatFailsLeavesTheServerRunning() {
    start(FABRIC, file("fabric.1.20.1", Broken.class.getName()));

    assertEquals(1, warnings.size());
    assertNull(System.getProperty(Startup.STARTED));
  }

  @Test
  void aPlatformThatCannotBeReadLeavesTheServerRunning() {
    Startup.start(() -> {
      throw new NoSuchMethodError("another version of the loader");
    }, loader, info::add, warnings::add);

    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).contains("another version of the loader"), warnings.get(0));
  }

  @ParameterizedTest
  @CsvSource({"1.20, 0", "1.20.1, 17", "1.20.4, 17", "1.20.5, 21", "1.21, 21", "1.21.11, 21", "26.1, 25", "26.4.1, 25",
      "1.16.5, 0", "1.22, 0", "1.21-rc1, 0", "99999999999.1, 0"})
  void knowsTheFileOfEachMinecraft(String minecraft, int java) {
    assertEquals(java, Startup.javaOfFileFor(minecraft));
  }

  @ParameterizedTest
  @CsvSource({"1.21.1-R0.1-SNAPSHOT, 1.21.1", "26.1.2.build.74-stable, 26.1.2", "26.3, 26.3", "unknown, unknown"})
  void readsTheMinecraftVersionOfAServer(String server, String minecraft) {
    assertEquals(minecraft, Startup.minecraftOf(server));
  }

  @ParameterizedTest
  @CsvSource({"io.izzel.arclight.common.mod.server.ArclightServer, Arclight", "com.mohistmc.youer.Youer, Youer",
      "com.mohistmc.MohistMC, Mohist"})
  void knowsAHybridByOneOfItsClasses(String present, String hybrid) {
    assertEquals(hybrid, Startup.hybrid(present::equals));
    assertNull(Startup.hybrid(name -> false));
  }
}
