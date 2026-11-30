package wyo.dot.conadmin.tim;

import java.util.List;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;

/** Provider-neutral extension point for Traveler Information Message publishing. */
public interface TimPublisher {
  void publish(TimPublication publication);

  /** Remove messages associated with the given application sub-event IDs. */
  void delete(List<Long> subEventIds, WorkZoneType workZoneType);
}
