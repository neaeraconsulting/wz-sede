package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.protobuf.conadmin.RoadEventUpdateApproved;

@Getter
public class RoadEventApprovalEvent extends ApplicationEvent {
  private final RoadEventUpdateApproved approval;

  public RoadEventApprovalEvent(Object source, RoadEventUpdateApproved approval) {
    super(source);
    this.approval = approval;
  }
}
