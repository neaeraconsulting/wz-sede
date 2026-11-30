package wyo.dot.conadmin.road_event.service.update_source;

// import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import lombok.Data;
import wyo.dot.conadmin.road_event.repo.UpdateSourceType;

/**
 * DTO for road event update source information
 */
@Schema(
    description =
        "This is the information about the source of the most recent road event updates from Datahub")
@Data
public class RoadEventUpdateSourceGetDto implements Serializable {

  @Schema(
      description = "Unique identifier for the update source",
      example = "1001",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  private Long id;

  @Schema(description = "Request identifier from the external system", example = "544325865")
  private String requestId;

  @Schema(description = "Type of update source", requiredMode = Schema.RequiredMode.REQUIRED)
  private UpdateSourceType sourceType;

  @Schema(
      description = "When this update source was created",
      example = "2024-03-15T10:30:00Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  private Instant createdAt;

  @Schema(description = "Summary of the report associated with this update source.")
  private ReportSummaryGetDto reportSummary;

  @Schema(description = "Summary of the recording associated with this update source.")
  private RecordingSummaryGetDto recordingSummary;

  @Schema(description = "List of field device summaries associated with this update source.")
  private List<FieldDeviceSummaryGetDto> fieldDeviceSummaries;
}
