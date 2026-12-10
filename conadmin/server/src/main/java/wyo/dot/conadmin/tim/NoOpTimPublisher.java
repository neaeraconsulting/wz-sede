package wyo.dot.conadmin.tim;

import java.util.List;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;

/** Default provider for installations without TIM delivery. */
public class NoOpTimPublisher implements TimPublisher {
  @Override
  public void publish(TimPublication publication) {
    // Delivery is disabled; no outbound requests or successful delivery records are created.
  }

  @Override
  public void delete(List<Long> subEventIds, WorkZoneType workZoneType) {
    // No external messages are managed by this provider.
  }
}
