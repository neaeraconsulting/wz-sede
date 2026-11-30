package wyo.dot.conadmin.road_sub_event.layer.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import lombok.Data;
import wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType;
import wyo.dot.conadmin.road_sub_event.repo.VehicleImpact;
import wyo.dot.conadmin.road_sub_event.service.LaneGetDto;

/**
 * DTO for {@link wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo}
 */
@Schema(description = "Base layer configuration defining fundamental road event properties")
@Data
public class BaseLayerGetDto implements Serializable {
  @Schema(
      description = "Unique identifier for the base layer",
      example = "301",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Long id;

  @Schema(
      description = "Impact level on vehicle traffic",
      requiredMode = Schema.RequiredMode.REQUIRED)
  VehicleImpact vehicleImpact;

  @Schema(
      description = "Type of road surface affected",
      requiredMode = Schema.RequiredMode.REQUIRED)
  RoadSurfaceType roadSurfaceType;

  @Schema(
      description = "Lanes associated with this road sub-event",
      requiredMode = Schema.RequiredMode.REQUIRED)
  List<LaneGetDto> lanes;

  @Schema(
      description = "When this base layer was created",
      example = "2024-01-15T10:30:00Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant createdAt;

  @Schema(
      description = "When this base layer was last updated",
      example = "2024-01-20T14:15:00Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant lastUpdatedAt;
}
