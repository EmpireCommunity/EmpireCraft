package org.empirecommunity.empirecraft.family.bukkit;

import org.bukkit.plugin.java.JavaPlugin;
import org.empirecommunity.empirecraft.core.Startup;

/** The one plugin entry of every file, for Spigot, Paper and its forks. */
public final class BukkitEntry extends JavaPlugin {
  private Runnable release = () -> {};

  @Override
  public void onEnable() {
    release = Startup.start(
        () -> new Startup.Environment(Startup.bukkitFamily(getClassLoader()), getServer().getName(), getServer().getVersion(),
            Startup.minecraftOf(getServer().getBukkitVersion())),
        getClassLoader(), getLogger()::info, getLogger()::warning);
  }

  @Override
  public void onDisable() {
    release.run();
  }
}
