package org.empirecommunity.empirecraft.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class EmpireCraftTest {
  @Test
  @Tag("smoke")
  void startMessageNamesThePlatform() {
    assertEquals("EmpireCraft started on Fabric", EmpireCraft.startMessage("Fabric"));
  }
}
