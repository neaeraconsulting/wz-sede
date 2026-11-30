package wyo.dot.conadmin.road_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import lombok.Data;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrenceGetDto;
import wyo.dot.conadmin.field_device.FieldDeviceDto;
import wyo.dot.conadmin.geo.GeoJSONPolygon;
import wyo.dot.conadmin.geo.Geometry;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventStatus;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;
import wyo.dot.conadmin.road_event.service.update_source.RoadEventUpdateSourceGetDto;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventGetDto;
import wyo.dot.conadmin.town.service.TownGetDto;

/**
 * DTO for {@link RoadEventDbo}
 */
@Schema(description = "Data transfer object for retrieving road event information")
@Data
public class RoadEventGetDto implements Serializable {
  @Schema(
      description = "Unique identifier for the road event",
      example = "1001",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Long id;

  @Schema(
      description = "External system identifier from upstream data sources",
      example = "2001",
      requiredMode = Schema.RequiredMode.REQUIRED)
  Long externalId;

  @Schema(description = "The ID of the associated project", example = "3001")
  Long projectId;

  @Schema(
      description = "Human-readable name describing this road event",
      example = "I-80 Construction Zone",
      requiredMode = Schema.RequiredMode.REQUIRED)
  String name;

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

  @Schema(description = "Current operational status", requiredMode = Schema.RequiredMode.REQUIRED)
  RoadEventStatus status;

  @Schema(
      description = "Classification of work zone behavior",
      requiredMode = Schema.RequiredMode.REQUIRED)
  WorkZoneType workZoneType;

  @Schema(description = "GeoJSON geometry representing the road event area")
  Geometry geojson;

  @Schema(description = "Bounding box polygon for efficient spatial queries and mapping operations")
  GeoJSONPolygon bbox;

  @Schema(description = "Recurring schedule information for this road event")
  EventRecurrenceGetDto roadEventRecurrence;

  @Schema(description = "List of work types associated with this road event")
  List<WorkTypeDto> workTypes;

  @Schema(description = "List of road sub-events that comprise this road event")
  List<RoadSubEventGetDto> roadSubEvents;

  @Schema(
      description = "List of update sources that track the origin of changes to this road event")
  List<RoadEventUpdateSourceGetDto> updateSources;

  @Schema(description = "List of towns related to the road event")
  List<TownGetDto> towns;

  @Schema(description = "Field devices assigned to this road event")
  List<FieldDeviceDto> devices;

  @Schema(
      description = "When this road event record was created in the database",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant createdAt;

  @Schema(
      description = "When this road event record was last modified",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant lastUpdatedAt;
}
