package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.protobuf.conadmin.RoadEventRemoved;

@Getter
public class RoadEventDeletedEvent extends ApplicationEvent {
  private final RoadEventRemoved.Builder removed;

  public RoadEventDeletedEvent(Object source, RoadEventRemoved.Builder removed) {
    super(source);
    this.removed = removed;
  }
}
