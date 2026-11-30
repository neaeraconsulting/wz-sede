package wyo.dot.conadmin.road_sub_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "Specific road event/segment information within a construction project")
public class RoadSubEventFeedGetDto {
  @Schema(
      description = "Detailed description of the road work or event",
      example = "Expect delays",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String description;

  @Schema(
      description = "Event type code",
      example = "14",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private Integer code;

  @Schema(
      description = "Short summary or title of the traffic delay / impact",
      example = "Expect delays",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String shortDesc;

  @Schema(
      description = "Starting reference post (mile marker) for the event",
      example = "1",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private BigDecimal fromRm;

  @Schema(
      description = "Ending reference post (mile marker) for the event",
      example = "22",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private BigDecimal toRm;

  @Schema(
      description = "Type of road surface",
      example = "Gravel",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String surface;

  @Schema(
      description = "First day of the event occurrence (YYYYMMDD)",
      example = "20251206",
      requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  private String firstDay;

  @Schema(
      description = "Last day of the event occurrence (YYYYMMDD)",
      example = "20260227",
      requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  private String lastDay;

  @Schema(
      description =
          "Days of the week when the work occurs. Each character represents a day (SMTWTFS), '-' indicates no work on that day.",
      example = "SMTWT--",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String daysOfWeek;

  @Schema(
      description = "Daily start time for the work (HHmm)",
      example = "0700",
      requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  private String dailyStartTime;

  @Schema(
      description = "Daily end time for the work (HHmm)",
      example = "1700",
      requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  private String dailyEndTime;

  @Schema(
      description = "Timestamp of the last update to this event",
      example = "2026-02-02T15:06:35.526954Z",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String lastUpdated;
}
