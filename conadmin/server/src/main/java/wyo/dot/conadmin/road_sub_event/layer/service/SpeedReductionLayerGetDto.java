package wyo.dot.conadmin.road_sub_event.layer.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import lombok.Data;

/**
 * DTO for {@link wyo.dot.conadmin.road_sub_event.layer.repo.SpeedReductionLayerDbo}
 */
@Schema(description = "Speed reduction layer configuration defining temporary speed limits")
@Data
public class SpeedReductionLayerGetDto implements Serializable {
  @Schema(
      description = "Unique identifier for the speed reduction layer",
      example = "351",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Long id;

  @Schema(description = "Reduced speed limit in miles per hour", example = "45", minimum = "0")
  Integer reducedSpeedLimitMph;

  @Schema(
      description = "When this speed reduction layer was created",
      example = "2024-01-15T10:30:00Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant createdAt;

  @Schema(
      description = "When this speed reduction layer was last updated",
      example = "2024-01-20T14:15:00Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant lastUpdatedAt;
}
