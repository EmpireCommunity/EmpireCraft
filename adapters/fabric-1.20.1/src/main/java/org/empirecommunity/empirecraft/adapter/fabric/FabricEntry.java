package org.empirecommunity.empirecraft.adapter.fabric;

import net.fabricmc.api.ModInitializer;
import org.empirecommunity.empirecraft.core.EmpireCraft;
import org.slf4j.LoggerFactory;

public final class FabricEntry implements ModInitializer {
  @Override
  public void onInitialize() {
    LoggerFactory.getLogger(EmpireCraft.ID).info(EmpireCraft.startMessage("Fabric"));
  }
}
