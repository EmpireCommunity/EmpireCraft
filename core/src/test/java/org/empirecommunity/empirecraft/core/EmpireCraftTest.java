package org.empirecommunity.empirecraft.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EmpireCraftTest {
  /** NeoForge takes the id from the code, and the other descriptors from the build. */
  @Test
  void idIsTheOneTheDescriptorsUse() {
    assertEquals(System.getProperty("modId"), EmpireCraft.ID);
  }
}
