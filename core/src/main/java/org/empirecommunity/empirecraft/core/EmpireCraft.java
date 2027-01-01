package org.empirecommunity.empirecraft.core;

/** What every adapter shares about the mod itself. */
public final class EmpireCraft {
  public static final String ID = "empirecraft";

  private EmpireCraft() {}

  /** The line an adapter logs when the core starts on its platform. */
  public static String startMessage(String platform) {
    return "EmpireCraft started on " + platform;
  }
}
