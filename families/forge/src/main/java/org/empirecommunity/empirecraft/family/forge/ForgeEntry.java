package org.empirecommunity.empirecraft.family.forge;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLLoader;
import org.empirecommunity.empirecraft.core.EmpireCraft;
import org.empirecommunity.empirecraft.core.Startup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The one Forge entry of every file. */
@Mod(EmpireCraft.ID)
public final class ForgeEntry {
  public ForgeEntry() {
    Logger logger = LoggerFactory.getLogger(EmpireCraft.ID);
    try {
      Startup.start(
          () -> new Startup.Environment("forge", "Forge", FMLLoader.versionInfo().forgeVersion(),
              FMLLoader.versionInfo().mcVersion()),
          ForgeEntry.class.getClassLoader(), logger::info, logger::warn);
    } catch (LinkageError e) {
      // The core is compiled for the Java of its file: on an older Java it cannot even be loaded, nor say so itself.
      logger.warn("EmpireCraft did not start, and the server goes on without it. Use the file made for your "
          + "Minecraft version: {}", e.toString());
    }
  }
}
