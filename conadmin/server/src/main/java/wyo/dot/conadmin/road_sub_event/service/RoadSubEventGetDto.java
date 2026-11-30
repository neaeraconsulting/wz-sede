package wyo.dot.conadmin.road_sub_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.Data;
import wyo.dot.conadmin.delay.DelayGetDto;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrenceGetDto;
import wyo.dot.conadmin.geo.Geometry;
import wyo.dot.conadmin.road_sub_event.layer.repo.LayerType;
import wyo.dot.conadmin.road_sub_event.layer.service.BaseLayerGetDto;
import wyo.dot.conadmin.road_sub_event.layer.service.SpeedReductionLayerGetDto;
import wyo.dot.conadmin.road_sub_event.layer.service.WorkerPresenceLayerGetDto;
import wyo.dot.conadmin.road_sub_event.repo.EventType;
import wyo.dot.conadmin.road_sub_event.repo.MarkedLocationType;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;

/**
 * DTO for {@link RoadSubEventDbo}
 */
@Schema(
    description =
        "Enhanced road sub-event data transfer object with comprehensive layer and recurrence support")
@Data
public class RoadSubEventGetDto implements Serializable {
  @Schema(
      description = "Unique identifier for the road sub-event",
      example = "1001",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Long id;

  @Schema(description = "External system identifier", example = "5424245121")
  Long externalId;

  @Schema(description = "Type of road event")
  EventType eventType;

  @Schema(description = "Event identifier from external system", example = "12345")
  Integer eventId;

  @Schema(description = "Route designation", example = "I-80", maxLength = 8)
  String route;

  @Schema(
      description =
          "Common name representations of the route, e.g. [\"Main Street\", \"I 80\"], used for easier searching and display purposes. It is not recommended to use these names for identifying the specific route a road sub event affects, as they may not be unique. Instead, the `route` should be used for that purpose.")
  @NotNull List<String> commonRouteNames;

  @Schema(
      description = "Starting mile post",
      example = "90.12",
      requiredMode = Schema.RequiredMode.REQUIRED)
  BigDecimal milePostStart;

  @Schema(
      description = "Ending mile post",
      example = "300.0",
      requiredMode = Schema.RequiredMode.REQUIRED)
  BigDecimal milePostEnd;

  @Schema(description = "Whether this road sub-event is currently disabled", example = "false")
  boolean disabled;

  @Schema(
      description = "When this record was disabled (if applicable)",
      example = "2024-02-01T16:45:00Z")
  Instant disabledAt;

  @Schema(
      description = "GeoJSON geometry representing the road sub-event area",
      requiredMode = Schema.RequiredMode.REQUIRED)
  Geometry geojson;

  @Schema(description = "Primary direction of travel affected")
  CardinalDirectionDto cardinalDirection;

  @Schema(description = "Starting longitude coordinate", example = "-104.8202")
  BigDecimal startLongitude;

  @Schema(description = "Starting latitude coordinate", example = "41.1400")
  BigDecimal startLatitude;

  @Schema(description = "Ending longitude coordinate", example = "-104.7891")
  BigDecimal endLongitude;

  @Schema(description = "Ending latitude coordinate", example = "41.1567")
  BigDecimal endLatitude;

  @Schema(description = "Recurring schedule information for this road sub-event")
  EventRecurrenceGetDto eventRecurrence;

  @Schema(
      description = "Location type for the starting point of the road sub-event geometry",
      requiredMode = Schema.RequiredMode.REQUIRED)
  MarkedLocationType startLocationType;

  @Schema(
      description = "Location type for the ending point of the road sub-event geometry",
      requiredMode = Schema.RequiredMode.REQUIRED)
  MarkedLocationType endLocationType;

  @Schema(
      description = "Type of layer configuration applied",
      requiredMode = Schema.RequiredMode.REQUIRED)
  LayerType layerType;

  @Schema(description = "Base layer configuration if applicable")
  BaseLayerGetDto baseLayer;

  @Schema(description = "Speed reduction layer configuration if applicable")
  SpeedReductionLayerGetDto speedReductionLayer;

  @Schema(description = "Worker presence layer configuration if applicable")
  WorkerPresenceLayerGetDto workerPresenceLayer;

  @Schema(description = "Delay code associated with this road sub-event")
  DelayGetDto delayCode;

  @Schema(
      description = "When this record was created",
      example = "2024-01-15T10:30:00Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant createdAt;
}
