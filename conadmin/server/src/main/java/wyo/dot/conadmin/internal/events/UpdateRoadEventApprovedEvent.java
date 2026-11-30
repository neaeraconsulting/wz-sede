package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import wyo.dot.protobuf.conadmin.RoadEventUpdateApproved;
import wyo.dot.protobuf.conadmin.RoadEventUpdated;

@Getter
public class UpdateRoadEventApprovedEvent extends RoadEventApprovalEvent {

  private final RoadEventUpdated approvedUpdatedState;

  public UpdateRoadEventApprovedEvent(
      Object source, RoadEventUpdateApproved approval, RoadEventUpdated approvedUpdatedState) {
    super(source, approval);
    this.approvedUpdatedState = approvedUpdatedState;
  }
}
