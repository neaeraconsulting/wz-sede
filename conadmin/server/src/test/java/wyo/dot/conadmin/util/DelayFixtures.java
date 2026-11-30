package wyo.dot.conadmin.util;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;
import wyo.dot.conadmin.road_sub_event.repo.DelayChoicesV2;

public class DelayFixtures {

  private static final AtomicLong DELAY_CODE_SEQ = new AtomicLong(900);

  public static DelayChoicesV2 buildTestDelay(String shortDesc) {
    var delay = new DelayChoicesV2();
    delay.setId(BigDecimal.valueOf(DELAY_CODE_SEQ.getAndIncrement()));
    delay.setEnabled(true);
    delay.setSortOrder(BigDecimal.ONE);
    delay.setShortDesc(shortDesc);
    delay.setDescription("Test delay: " + shortDesc);
    return delay;
  }
}
