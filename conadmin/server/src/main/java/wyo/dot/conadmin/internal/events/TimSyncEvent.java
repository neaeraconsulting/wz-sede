package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;

/**
 * Carries initialized road-event data and pre-resolved metadata for optional TIM publishing
 * after the originating transaction commits. No provider-specific payload is constructed here.
 */
@Getter
public class TimSyncEvent extends ApplicationEvent {
  private final RoadEventDbo roadEvent;
  private final Integer projectKey;
  private final WorkZoneType workZoneType;

  public TimSyncEvent(
      Object source, RoadEventDbo roadEvent, Integer projectKey, WorkZoneType workZoneType) {
    super(source);
    this.roadEvent = roadEvent;
    this.projectKey = projectKey;
    this.workZoneType = workZoneType;
  }
}
