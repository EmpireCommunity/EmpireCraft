package org.empirecommunity.empirecraft.family.neoforge;

import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import org.empirecommunity.empirecraft.core.EmpireCraft;
import org.empirecommunity.empirecraft.core.Startup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The one NeoForge entry of every file. */
@Mod(EmpireCraft.ID)
public final class NeoForgeEntry {
  public NeoForgeEntry() {
    Logger logger = LoggerFactory.getLogger(EmpireCraft.ID);
    try {
      Startup.start(() -> new Startup.Environment("neoforge", "NeoForge", version("neoforge"), version("minecraft")),
          NeoForgeEntry.class.getClassLoader(), logger::info, logger::warn);
    } catch (LinkageError e) {
      // The core is compiled for the Java of its file: on an older Java it cannot even be loaded, nor say so itself.
      logger.warn("EmpireCraft did not start, and the server goes on without it. Use the file made for your "
          + "Minecraft version: {}", e.toString());
    }
  }

  private static String version(String mod) {
    return ModList.get().getModContainerById(mod)
        .map(found -> found.getModInfo().getVersion().toString()).orElse("unknown");
  }
}
