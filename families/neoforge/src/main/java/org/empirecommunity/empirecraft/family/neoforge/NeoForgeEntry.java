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
    Startup.start(() -> new Startup.Environment("neoforge", "NeoForge", version("neoforge"), version("minecraft")),
        NeoForgeEntry.class.getClassLoader(), logger::info, logger::warn);
  }

  private static String version(String mod) {
    return ModList.get().getModContainerById(mod)
        .map(found -> found.getModInfo().getVersion().toString()).orElse("unknown");
  }
}
