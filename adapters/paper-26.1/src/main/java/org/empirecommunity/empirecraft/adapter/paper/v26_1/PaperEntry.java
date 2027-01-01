package org.empirecommunity.empirecraft.adapter.paper.v26_1;

import org.bukkit.plugin.java.JavaPlugin;
import org.empirecommunity.empirecraft.core.EmpireCraft;

public final class PaperEntry extends JavaPlugin {
  @Override
  public void onEnable() {
    getLogger().info(EmpireCraft.startMessage("Paper"));
  }
}
