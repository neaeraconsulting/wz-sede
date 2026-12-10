package wyo.dot.conadmin.road_sub_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import wyo.dot.conadmin.road_sub_event.repo.LaneDbo;
import wyo.dot.conadmin.road_sub_event.repo.LaneStatus;
import wyo.dot.conadmin.road_sub_event.repo.LaneType;

/**
 * DTO for {@link LaneDbo}
 */
@Schema(description = "Lane configuration defining lane type and status")
@Data
public class LaneGetDto implements Serializable {
  @Schema(
      description = "Unique identifier for the lane",
      example = "501",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Long id;

  @Schema(
      description = "Type of lane (general, shoulder, bike lane, etc.)",
      example = "LANE_TYPE_EXIT_RAMP",
      requiredMode = Schema.RequiredMode.REQUIRED)
  LaneType laneType;

  @Schema(
      description = "Current status of the lane (open, closed, shift, merge, etc.)",
      example = "LANE_STATUS_MERGE_LEFT",
      requiredMode = Schema.RequiredMode.REQUIRED)
  LaneStatus laneStatus;
}
