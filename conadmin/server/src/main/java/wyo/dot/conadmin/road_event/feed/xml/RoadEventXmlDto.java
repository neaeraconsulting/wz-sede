package wyo.dot.conadmin.road_event.feed.xml;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlValue;
import lombok.Data;

@Data
@XmlRootElement(name = "event")
@XmlAccessorType(XmlAccessType.FIELD)
@Schema(description = "Represents a single road event with construction and location details")
public class RoadEventXmlDto {

  @XmlAttribute
  @Schema(
      description = "The last updated timestamp of the event in ISO_OFFSET_DATE_TIME format",
      example = "2025-10-31T16:32:19-06:00")
  private String timestamp;

  @XmlElement(name = "construction")
  @Schema(description = "Construction-specific details of the event")
  private Construction construction;

  @XmlElement(name = "location")
  @Schema(description = "Location details of the event")
  private Location location;

  @Data
  @XmlAccessorType(XmlAccessType.FIELD)
  @Schema(description = "Construction details including surface type, delay, and completion")
  public static class Construction {
    @XmlAttribute(name = "surface_code")
    @Schema(
        description = "The road surface type code (1=Paved, 2=Gravel, 3=Dirt, 4=Milled)",
        example = "1")
    private Integer surfaceCode;

    @XmlAttribute(name = "delay_code")
    @Schema(description = "The delay code for the construction event", example = "29")
    private Integer delayCode;

    @XmlAttribute
    @Schema(description = "The length of the event in miles", example = "8.0")
    private Float length;

    @XmlAttribute
    @Schema(
        description = "The completion date of the project/event in ISO_OFFSET_DATE_TIME format",
        example = "2026-10-31T00:00:00-06:00")
    private String completion;

    @XmlValue
    @Schema(hidden = true)
    private String value = "";
  }

  @Data
  @XmlAccessorType(XmlAccessType.FIELD)
  @Schema(description = "Location wrapper for linear reference system line")
  public static class Location {
    @XmlElement(name = "lrs_line")
    @Schema(description = "Linear Reference System (LRS) line information")
    private LrsLine lrsLine;
  }

  @Data
  @XmlAccessorType(XmlAccessType.FIELD)
  @Schema(description = "Route and milepost information")
  public static class LrsLine {
    @XmlAttribute
    @Schema(description = "The route identifier", example = "ML80B")
    private String route;

    @XmlAttribute(name = "from_milepost")
    @Schema(description = "The starting milepost of the event", example = "141.0")
    private Float fromMilepost;

    @XmlAttribute(name = "to_milepost")
    @Schema(description = "The ending milepost of the event", example = "149.0")
    private Float toMilepost;
  }
}
