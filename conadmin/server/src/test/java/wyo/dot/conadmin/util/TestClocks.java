package wyo.dot.conadmin.util;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

/** Test clocks with explicit, readable instants. */
public final class TestClocks {
  private TestClocks() {}

  public static Clock fixedUtc(Instant isoInstant) {
    return Clock.fixed(isoInstant, ZoneOffset.UTC);
  }
}
