package wyo.dot.conadmin.road_event.service.update_source;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import lombok.Data;

@Schema(description = "Summary information for a field device associated with an update source")
@Data
public class FieldDeviceSummaryGetDto implements Serializable {
  @Schema(
      description = "Unique identifier for the field device summary",
      example = "1001",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  private Long id;

  @Schema(
      description = "External device identifier",
      example = "5001",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private Long externalDeviceId;

  @Schema(description = "Field device identifier string", example = "FD-2024-001")
  private String fieldDeviceId;

  @Schema(description = "When this device was last updated", example = "2024-03-15T10:30:00Z")
  private Instant updateDate;
}
