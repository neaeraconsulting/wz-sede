package wyo.dot.conadmin.road_event.service.update_source;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import lombok.Data;

@Schema(
    name = "RecordingSummaryGetDto",
    description = "Summary information for a recording associated with an update source")
@Data
public class RecordingSummaryGetDto implements Serializable {
  @Schema(
      description = "Unique identifier for the recording summary",
      example = "1001",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  private Long id;

  @Schema(
      description = "Name of the recording",
      example = "I-80 Road Inspection",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String name;

  @Schema(
      description = "Description of the recording",
      example = "Video recording of road conditions on I-80")
  private String description;

  @Schema(description = "When the recording was created", example = "2024-03-15T10:30:00Z")
  private Instant timestamp;

  @Schema(description = "Length of the recording in meters", example = "1500.5")
  private Double lengthMeters;

  @Schema(description = "Position accuracy in meters", example = "2.5")
  private Double positionAccuracyMeters;

  @Schema(description = "Contact information for the person who created the recording")
  private ContactInfoGetDto contactInfo;
}
