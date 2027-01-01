package org.empirecommunity.empirecraft.adapter.velocity.v4;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import org.empirecommunity.empirecraft.core.EmpireCraft;
import org.slf4j.Logger;

public final class VelocityEntry {
  private final Logger logger;

  @Inject
  public VelocityEntry(Logger logger) {
    this.logger = logger;
  }

  @Subscribe
  public void onInitialize(ProxyInitializeEvent event) {
    logger.info(EmpireCraft.startMessage("Velocity"));
  }
}
