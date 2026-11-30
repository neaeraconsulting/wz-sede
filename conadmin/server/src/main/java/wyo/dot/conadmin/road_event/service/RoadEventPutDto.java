package wyo.dot.conadmin.road_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import lombok.Data;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrencePutDto;
import wyo.dot.conadmin.geo.Geometry;
import wyo.dot.conadmin.road_event.repo.RoadEventStatus;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventPutDto;

/**
 * DTO for creating/updating road events
 */
@Schema(description = "Road event definition for creating or updating records")
@Data
public class RoadEventPutDto implements Serializable {
  @Schema(
      description = "Unique identifier for the road event. Null when creating a new record",
      example = "1001")
  Long id;

  @Schema(description = "External system identifier", example = "5424245121")
  Long externalId;

  @Schema(
      description = "Human-readable name describing this road event",
      example = "I-80 Construction Zone")
  @NotNull String name;

  @Schema(
      description = "Detailed description of the road event activities",
      example = "Road maintenance and resurfacing on I-80 between mile markers 150-165")
  String description;

  @Schema(
      description = "When this road event is scheduled to begin",
      example = "2029-03-15T08:00:00Z")
  Instant startDate;

  @Schema(
      description = "When this road event is scheduled to end",
      example = "2029-09-30T17:00:00Z")
  Instant endDate;

  @Schema(description = "Current operational status")
  @NotNull RoadEventStatus status;

  @Schema(description = "Classification of work zone behavior")
  @NotNull WorkZoneType workZoneType;

  @Schema(description = "GeoJSON geometry representing the road event area")
  Geometry geojson;

  @Schema(description = "Recurring schedule information for this road event")
  EventRecurrencePutDto roadEventRecurrence;

  @Schema(description = "List of work types associated with this road event")
  @NotNull @Size(min = 1, message = "A RoadEvent must have at least one WorkType") List<WorkTypeDto> workTypes;

  @Schema(description = "List of road sub-events that comprise this road event")
  @NotNull @Valid @Size(
      min = 1,
      message = "A RoadEvent must have at least one RoadSubEvent to describe the work zone")
  List<RoadSubEventPutDto> roadSubEvents;

  @Schema(description = "List of town IDs to associate with this road event")
  List<Long> townIds;
}
