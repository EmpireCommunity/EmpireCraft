package org.empirecommunity.empirecraft.adapter.neoforge.v1_21_1;

import net.neoforged.fml.common.Mod;
import org.empirecommunity.empirecraft.core.EmpireCraft;
import org.slf4j.LoggerFactory;

@Mod(EmpireCraft.ID)
public final class NeoForgeEntry {
  public NeoForgeEntry() {
    LoggerFactory.getLogger(EmpireCraft.ID).info(EmpireCraft.startMessage("NeoForge"));
  }
}
