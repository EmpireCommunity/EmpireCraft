package org.empirecommunity.empirecraft.family.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.empirecommunity.empirecraft.core.EmpireCraft;
import org.empirecommunity.empirecraft.core.Startup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The one Fabric entry of every file, also used by Quilt. */
public final class FabricEntry implements ModInitializer {
  @Override
  public void onInitialize() {
    Logger logger = LoggerFactory.getLogger(EmpireCraft.ID);
    ClassLoader loader = FabricEntry.class.getClassLoader();
    Startup.start(() -> environment(loader), loader, logger::info, logger::warn);
  }

  private static Startup.Environment environment(ClassLoader loader) {
    boolean quilt = loader.getResource("org/quiltmc/loader/api/QuiltLoader.class") != null;
    return new Startup.Environment("fabric", quilt ? "Quilt" : "Fabric", version(quilt ? "quilt_loader" : "fabricloader"),
        version("minecraft"));
  }

  private static String version(String mod) {
    return FabricLoader.getInstance().getModContainer(mod)
        .map(found -> found.getMetadata().getVersion().getFriendlyString()).orElse("unknown");
  }
}
