package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.protobuf.conadmin.RoadEventUpdated;

@Getter
public class RoadEventUpdatedEvent extends ApplicationEvent {
  private final RoadEventUpdated updated;

  public RoadEventUpdatedEvent(Object source, RoadEventUpdated updated) {
    super(source);
    this.updated = updated;
  }
}
