package wyo.dot.conadmin.internal.events;

import java.util.List;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;

/** Identifies removed application sub-events for optional TIM cleanup after commit. */
@Getter
public class TimDeleteEvent extends ApplicationEvent {

  private final List<Long> subEventIds;
  private final WorkZoneType workZoneType;

  public TimDeleteEvent(Object source, List<Long> subEventIds, WorkZoneType workZoneType) {
    super(source);
    this.subEventIds = List.copyOf(subEventIds);
    this.workZoneType = workZoneType;
  }
}
