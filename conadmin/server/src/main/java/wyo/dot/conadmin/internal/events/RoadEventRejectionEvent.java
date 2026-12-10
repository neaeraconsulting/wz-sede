package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.protobuf.conadmin.RoadEventUpdateRejected;

@Getter
public class RoadEventRejectionEvent extends ApplicationEvent {
  private final RoadEventUpdateRejected rejected;

  public RoadEventRejectionEvent(Object source, RoadEventUpdateRejected rejected) {
    super(source);
    this.rejected = rejected;
  }
}
