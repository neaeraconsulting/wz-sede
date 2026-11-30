package wyo.dot.conadmin.road_sub_event.layer.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType;
import wyo.dot.conadmin.road_sub_event.repo.VehicleImpact;
import wyo.dot.conadmin.road_sub_event.service.LanePutDto;

/**
 * DTO for creating/updating base layer configurations
 */
@Schema(description = "Base layer definition for creating or updating records")
@Data
public class BaseLayerPutDto implements Serializable {
  @Schema(
      description = "Unique identifier for the base layer. Null when creating a new record",
      example = "301")
  Long id;

  @Schema(description = "Lanes associated with this road sub-event")
  @NotNull @Valid @Size(min = 1, message = "A BaseLayer must have at least one Lane") List<LanePutDto> lanes;

  @Schema(description = "Impact level on vehicle traffic")
  @NotNull VehicleImpact vehicleImpact;

  @Schema(description = "Type of road surface affected")
  @NotNull RoadSurfaceType roadSurfaceType;
}
