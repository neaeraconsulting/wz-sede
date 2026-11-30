package wyo.dot.conadmin.road_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import lombok.Data;
import wyo.dot.conadmin.geo.Geometry;

/**
 * DTO representing the Construction Feed
 */
@Schema(description = "JSON feed for road event construction aggregation")
@Data
public class ConstructionFeedDTO implements Serializable {

  @Schema(
      description = "Length of the construction array",
      example = "10",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private Integer constructionCount;

  @Schema(
      description = "Truck parking information (likely unused)",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private List<Object> truckParking;

  @Schema(
      description = "Rest areas information (likely unused)",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private List<Object> restareas;

  @Schema(
      description = "Static reference data - all options from delay_choices_v2",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private Map<String, DelayCodeDTO> delayCodes;

  @Schema(
      description = "Static reference data - all options in road_surface_types",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private Map<String, String> surfaceCodeDescriptions;

  @Schema(
      description = "The main payload array of construction events",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private List<ConstructionItemDTO> construction;

  @Data
  public static class ConstructionItemDTO implements Serializable {
    @Schema(
        description = "Mandatory, unique identifier",
        example = "12345",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Schema(
        description = "Midpoint latitude used for map placement",
        example = "41.1402",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private double latitude;

    @Schema(
        description = "Midpoint longitude used for map placement",
        example = "-104.8202",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private double longitude;

    @Schema(
        description = "Starting milepost used to build messages",
        example = "150.0",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private float fromMilepost;

    @Schema(
        description = "Ending milepost used to build messages",
        example = "165.0",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private float toMilepost;

    @Schema(
        description = "Common route names",
        example = "[\"I-80\", \"US-30\"]",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> highways;

    @Schema(
        description = "Delay codes associated with this event",
        example = "[2, 11]",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Integer> delays;

    @Schema(
        description = "GeoJSON geometry of the event",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private Geometry geometry;

    @Schema(description = "Road event description", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Schema(
        description = "Start date in format 2026-06-30T00:00:00-06:00",
        example = "2026-06-30T00:00:00-06:00")
    private String startDate;

    @Schema(
        description = "Completion date in format 2026-06-30T00:00:00-06:00",
        example = "2026-07-15T00:00:00-06:00")
    private String completionDate;

    @Schema(description = "Road event name", example = "I-80 Bridge Repair")
    private String name;

    @Schema(description = "Road event status", example = "ACTIVE")
    private String status;

    @Schema(description = "Single string representation of road surface type", example = "[\"P\"]")
    private List<String> surface;

    @Schema(
        description = "Whether to include this event (derived from !sectionDisabled)",
        example = "true")
    private Boolean include;

    @Schema(description = "Whether the section is disabled", example = "true")
    private Boolean sectionDisabled = true;

    @Schema(description = "GeoJSON representing the midPoint of the road sub event")
    private Geometry midPoint;

    @Schema(
        description =
            "Hands-free, eyes-free flag. It's unknown if this is needed, so we are including it to be safe. It will always be true.",
        example = "true")
    private boolean hfef = true;

    @Schema(
        description =
            "Map flag. It's unknown if this is needed, so we are including it to be safe. It will always be true.",
        example = "true")
    private boolean map = true;
  }

  @Data
  public static class DelayCodeDTO implements Serializable {
    private String shortDesc;
    private String description;
  }
}
