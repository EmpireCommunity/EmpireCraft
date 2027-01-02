package org.empirecommunity.empirecraft.family.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.proxy.ProxyServer;
import org.empirecommunity.empirecraft.core.Startup;
import org.slf4j.Logger;

public final class VelocityEntry {
  private final ProxyServer proxy;
  private final Logger logger;

  @Inject
  public VelocityEntry(ProxyServer proxy, Logger logger) {
    this.proxy = proxy;
    this.logger = logger;
  }

  @Subscribe
  public void onInitialize(ProxyInitializeEvent event) {
    Startup.start(
        () -> new Startup.Environment("velocity", proxy.getVersion().getName(), proxy.getVersion().getVersion(), null),
        VelocityEntry.class.getClassLoader(), logger::info, logger::warn);
  }
}
