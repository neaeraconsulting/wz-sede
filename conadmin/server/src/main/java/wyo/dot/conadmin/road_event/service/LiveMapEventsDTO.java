package wyo.dot.conadmin.road_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.Data;
import wyo.dot.conadmin.contractor.ContractorFeedGetDto;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrenceFeedGetDto;
import wyo.dot.conadmin.geo.Geometry;
import wyo.dot.conadmin.project_contacts.service.ProjectContactFeedGetDto;
import wyo.dot.conadmin.road_sub_event.service.LaneGetHumanFriendlyDTO;

/**
 * DTO representing the TMC Live Map Construction GeoJSON FeatureCollection
 * This follows the TMC Live Map Construction Schema v1 for construction data
 */
@Schema(description = "TMC Live Map Construction GeoJSON FeatureCollection for construction events")
@Data
public class LiveMapEventsDTO implements Serializable {

  @Schema(
      description = "GeoJSON type identifier",
      example = "FeatureCollection",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String type = "FeatureCollection";

  @Schema(
      description = "Array of GeoJSON features representing construction events",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private List<LiveMapFeatureDTO> features;

  /**
   * Individual GeoJSON Feature representing a construction event
   */
  @Schema(description = "GeoJSON Feature representing a single construction event")
  @Data
  public static class LiveMapFeatureDTO implements Serializable {

    @Schema(
        description = "GeoJSON feature type identifier",
        example = "Feature",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private String type = "Feature";

    @Schema(
        description = "GeoJSON geometry (Point with coordinates)",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private Geometry geometry;

    @Schema(
        description = "Properties containing construction event details",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private LiveMapPropertiesDTO properties;
  }

  /**
   * Properties object containing construction event details
   */
  @Schema(description = "Properties containing detailed construction event information")
  @Data
  public static class LiveMapPropertiesDTO implements Serializable {

    @Schema(description = "Road sub-event unique identifier", example = "1001")
    private Long roadSubEventKey;

    @Schema(description = "Project or road event name", example = "I-80 Construction Zone")
    private String projectName;

    @Schema(
        description = "Project number (if applicable)",
        example = "STP-N561041CARSTA5",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String projectNumber;

    @Schema(
        description = "Hyperlink to project information (if applicable)",
        example = "https://example.com/project1")
    private String hyperlink;

    @Schema(
        description =
            "Project start date or road event start date. Can be null if no startDate is known.",
        example = "2024-09-30")
    private String startDate;

    @Schema(
        description =
            "Project completion date or road event end date. Can be null if no completionDate is known.",
        example = "2024-09-30")
    private String completionDate;

    @Schema(
        description = "Work description from project or road event",
        example = "Road maintenance and resurfacing on I-80 between mile markers 150-165")
    private String workDescription;

    @Schema(
        description = "Contact information (Resident Engineer for projects, null for road events)",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private ProjectContactFeedGetDto contact;

    @Schema(
        description = "Contractor information (for projects, null for road events)",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private ContractorFeedGetDto contractor;

    @Schema(description = "Starting reference mile marker", example = "150.0")
    private BigDecimal fromRm;

    @Schema(description = "Ending reference mile marker", example = "165.0")
    private BigDecimal toRm;

    @Schema(
        description = "Reduced speed limit in miles per hour (if applicable)",
        example = "45",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Integer reducedSpeedLimitMph;

    @Schema(description = "Road surface type (if applicable)", example = "ASPHALT")
    private String roadSurfaceType;

    @Schema(
        description = "Vehicle impact description (if applicable)",
        example = "SOME_LANES_CLOSED",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String vehicleImpact;

    @Schema(
        description = "Lane information and status",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<LaneGetHumanFriendlyDTO> lanes;

    @Schema(description = "Road event recurrence pattern")
    private EventRecurrenceFeedGetDto roadEventRecurrence;

    @Schema(description = "Whether workers are present at the site", example = "false")
    private Boolean areWorkersPresent = false;

    @Schema(
        description = "A list of towns associated with the road event",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> towns;

    @Schema(
        description = "A list of common route names for the road sub-event",
        example = "[\"I80\"]",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<String> roads;

    @Schema(
        description =
            "Detailed description of the standardized representation of a traffic delay / impact.",
        example = "Construction zone speed limit 10 MPH",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private String delayCodeDescription;

    @Schema(
        description = "Timestamp of last update to any associated data (UTC)",
        example = "2024-01-20T14:15:00Z")
    private Instant lastUpdated;
  }
}
