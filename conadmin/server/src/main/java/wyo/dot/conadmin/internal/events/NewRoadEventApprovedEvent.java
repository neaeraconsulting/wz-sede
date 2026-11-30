package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import wyo.dot.protobuf.conadmin.RoadEventCreated;
import wyo.dot.protobuf.conadmin.RoadEventUpdateApproved;

@Getter
public class NewRoadEventApprovedEvent extends RoadEventApprovalEvent {
  private final RoadEventCreated approvedCreatedState;

  public NewRoadEventApprovedEvent(
      Object source, RoadEventUpdateApproved approval, RoadEventCreated approvedCreatedState) {
    super(source, approval);
    this.approvedCreatedState = approvedCreatedState;
  }
}
