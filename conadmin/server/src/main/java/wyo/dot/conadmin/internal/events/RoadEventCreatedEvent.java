package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.protobuf.conadmin.RoadEventCreated;

@Getter
public class RoadEventCreatedEvent extends ApplicationEvent {
  private final RoadEventCreated created;

  public RoadEventCreatedEvent(Object source, RoadEventCreated created) {
    super(source);
    this.created = created;
  }
}
