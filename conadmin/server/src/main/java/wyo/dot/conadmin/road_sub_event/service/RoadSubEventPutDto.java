package wyo.dot.conadmin.road_sub_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.Data;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrencePutDto;
import wyo.dot.conadmin.geo.Geometry;
import wyo.dot.conadmin.road_sub_event.layer.repo.LayerType;
import wyo.dot.conadmin.road_sub_event.layer.service.BaseLayerPutDto;
import wyo.dot.conadmin.road_sub_event.layer.service.SpeedReductionLayerPutDto;
import wyo.dot.conadmin.road_sub_event.layer.service.WorkerPresenceLayerPutDto;
import wyo.dot.conadmin.road_sub_event.repo.EventType;
import wyo.dot.conadmin.road_sub_event.repo.MarkedLocationType;
import wyo.dot.conadmin.road_sub_event.repo.SurfaceType;

/**
 * DTO for creating/updating road sub-events
 */
@Schema(description = "Road sub-event definition for creating or updating records")
@Data
public class RoadSubEventPutDto implements Serializable {
  @Schema(
      description = "Unique identifier for the road sub-event. Null when creating a new record",
      example = "1001")
  Long id;

  @Schema(description = "External system identifier", example = "5424245121")
  Long externalId;

  @Schema(description = "Type of road event")
  EventType eventType;

  @Schema(description = "Route designation", example = "MLI80I")
  @NotNull @Size(max = 8) String route;

  @Schema(
      description =
          "Common name representations of the route, e.g. [\"Main Street\", \"I 80\"], used for easier searching and display purposes. It is not recommended to use these names for identifying the specific route a road sub event affects, as they may not be unique. Instead, the `route` should be used for that purpose.")
  @NotNull @Size(min = 1, message = "A RoadSubEvent must have at least one common route name") List<String> commonRouteNames;

  @Schema(description = "Starting mile post", example = "90.12")
  @NotNull BigDecimal milePostStart;

  @Schema(description = "Ending mile post", example = "300.0")
  @NotNull BigDecimal milePostEnd;

  @Schema(description = "Types of road surfaces affected")
  List<SurfaceType> surfaceTypes;

  @Schema(description = "Whether this road sub-event is currently disabled", example = "false")
  boolean disabled;

  @Schema(description = "GeoJSON geometry representing the road sub-event area")
  @NotNull Geometry geojson;

  @Schema(description = "Primary direction of travel affected")
  CardinalDirectionDto cardinalDirection;

  @Schema(
      description = "When this record was disabled (if applicable)",
      example = "2024-02-01T16:45:00Z")
  Instant disabledAt;

  @Schema(description = "Recurring schedule information for this road sub-event")
  EventRecurrencePutDto eventRecurrence;

  @Schema(description = "Location type for the starting point of the road sub-event geometry")
  @NotNull MarkedLocationType startLocationType;

  @Schema(description = "Location type for the ending point of the road sub-event geometry")
  @NotNull MarkedLocationType endLocationType;

  @Schema(description = "Type of layer configuration applied")
  @NotNull LayerType layerType;

  @Schema(description = "Base layer configuration if applicable")
  @Valid BaseLayerPutDto baseLayer;

  @Schema(description = "Speed reduction layer configuration if applicable")
  SpeedReductionLayerPutDto speedReductionLayer;

  @Schema(description = "Worker presence layer configuration if applicable")
  WorkerPresenceLayerPutDto workerPresenceLayer;

  @Schema(description = "Delay code identifier associated with this road sub-event")
  BigDecimal delayCode;
}
