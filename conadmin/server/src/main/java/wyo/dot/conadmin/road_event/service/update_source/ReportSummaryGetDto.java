package wyo.dot.conadmin.road_event.service.update_source;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import lombok.Data;

@Schema(description = "Summary information for a report associated with an update source")
@Data
public class ReportSummaryGetDto implements Serializable {
  @Schema(
      description = "Unique identifier for the report summary",
      example = "1001",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  private Long id;

  @Schema(
      description = "Name of the report",
      example = "Road Damage Report",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String name;

  @Schema(
      description = "Description of the report",
      example = "Report of pothole on I-80 at mile marker 150")
  private String description;

  @Schema(description = "When the report was created", example = "2024-03-15T10:30:00Z")
  private Instant timestamp;

  @Schema(description = "Contact information for the person who created the report")
  private ContactInfoGetDto contactInfo;
}
