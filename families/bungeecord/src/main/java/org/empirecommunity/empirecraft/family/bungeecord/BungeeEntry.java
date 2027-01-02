package org.empirecommunity.empirecraft.family.bungeecord;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.md_5.bungee.api.plugin.Plugin;
import org.empirecommunity.empirecraft.core.Startup;

/** The one BungeeCord entry of every file. */
public final class BungeeEntry extends Plugin {
  /** The API release inside a version text such as git:BungeeCord-Bootstrap:1.21-R0.5-SNAPSHOT:abc:2000. */
  private static final Pattern API = Pattern.compile("\\d+\\.\\d+");

  private Runnable release = () -> {};

  @Override
  public void onEnable() {
    release = Startup.start(() -> {
      Matcher api = API.matcher(getProxy().getVersion());
      return new Startup.Environment("bungeecord", "BungeeCord", api.find() ? api.group() : "unknown", null);
    }, BungeeEntry.class.getClassLoader(), getLogger()::info, getLogger()::warning);
  }

  @Override
  public void onDisable() {
    release.run();
  }
}
