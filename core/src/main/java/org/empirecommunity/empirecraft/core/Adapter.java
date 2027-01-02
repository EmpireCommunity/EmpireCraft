package org.empirecommunity.empirecraft.core;

/** The code of one platform and version. {@link Startup} loads only the one it chose. */
public interface Adapter {
  /** Says "I am here": the platform and versions it was made for. */
  String name();
}
