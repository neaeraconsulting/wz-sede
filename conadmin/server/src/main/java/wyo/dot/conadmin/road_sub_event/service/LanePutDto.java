package wyo.dot.conadmin.road_sub_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import lombok.Data;
import wyo.dot.conadmin.road_sub_event.repo.LaneDbo;
import wyo.dot.conadmin.road_sub_event.repo.LaneStatus;
import wyo.dot.conadmin.road_sub_event.repo.LaneType;

/**
 * DTO for {@link LaneDbo}
 */
@Schema(
    description =
        "Lane configuration defining lane type and status for creating or updating records")
@Data
public class LanePutDto implements Serializable {
  @Schema(description = "Unique identifier for the lane", example = "501")
  Long id;

  @Schema(
      description = "Type of lane (general, shoulder, bike lane, etc.)",
      example = "LANE_TYPE_EXIT_RAMP")
  @NotNull LaneType laneType;

  @Schema(
      description = "Current status of the lane (open, closed, shift, merge, etc.)",
      example = "LANE_STATUS_MERGE_LEFT")
  @NotNull LaneStatus laneStatus;
}
