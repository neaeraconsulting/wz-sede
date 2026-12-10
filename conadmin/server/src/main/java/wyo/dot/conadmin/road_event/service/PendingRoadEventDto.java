package wyo.dot.conadmin.road_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import wyo.dot.conadmin.road_event.service.update_source.RoadEventUpdateSourceGetDto;

/**
 * DTO for approving or rejecting a road event update from Datahub
 */
@Schema(
    description =
        "Data transfer object for approving or rejecting a road event update from Datahub",
    nullable = true)
@Data
public class PendingRoadEventDto implements Serializable {

  @Schema(
      description = "The source information for the road event update",
      example = "Datahub Update")
  RoadEventUpdateSourceGetDto source;

  @Schema(
      description = "The original road event record before the update",
      example = "Original Road Event",
      requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  RoadEventGetDto current;

  @Schema(
      description = "The updated road event record from Datahub",
      example = "Updated Road Event",
      requiredMode = Schema.RequiredMode.REQUIRED)
  RoadEventGetDto pending;
}
