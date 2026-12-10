package wyo.dot.conadmin.road_sub_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "Lane configuration defining lane type and status")
@Data
public class LaneGetHumanFriendlyDTO {
  @Schema(
      description = "Type of lane (general, shoulder, bike lane, etc.)",
      example = "Exit Ramp",
      requiredMode = Schema.RequiredMode.REQUIRED)
  String laneType;

  @Schema(
      description = "Current status of the lane (open, closed, shift, merge, etc.)",
      example = "Merge Left",
      requiredMode = Schema.RequiredMode.REQUIRED)
  String laneStatus;
}
