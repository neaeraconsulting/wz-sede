package wyo.dot.conadmin.road_sub_event.layer.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import java.io.Serializable;
import lombok.Data;

/**
 * DTO for creating/updating speed reduction layer configurations
 */
@Schema(description = "Speed reduction layer definition for creating or updating records")
@Data
public class SpeedReductionLayerPutDto implements Serializable {
  @Schema(
      description =
          "Unique identifier for the speed reduction layer. Null when creating a new record",
      example = "351")
  Long id;

  @Schema(description = "Reduced speed limit in miles per hour", example = "45")
  @Min(0) Integer reducedSpeedLimitMph;
}
