package wyo.dot.conadmin.event_recurrence.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Data;

/**
 * DTO for {@link wyo.dot.conadmin.event_recurrence.repo.EventRecurrenceDbo}
 */
@Schema(description = "Event recurrence pattern defining when a road event repeats")
@Data
public class EventRecurrenceGetDto implements Serializable {
  @Schema(
      description = "Unique identifier for the recurrence pattern",
      example = "201",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Long id;

  @Schema(description = "Daily start time for the recurring event", example = "08:00:00")
  LocalTime startTime;

  @Schema(description = "Daily end time for the recurring event", example = "17:00:00")
  LocalTime endTime;

  @Schema(description = "Date that the recurring event starts", example = "2024-03-01")
  LocalDate startDate;

  @Schema(description = "Date that the recurring event ends", example = "2024-11-30")
  LocalDate endDate;

  @Schema(
      description = "Whether the event occurs on Mondays",
      example = "true",
      requiredMode = Schema.RequiredMode.REQUIRED)
  Boolean monday;

  @Schema(
      description = "Whether the event occurs on Tuesdays",
      example = "true",
      requiredMode = Schema.RequiredMode.REQUIRED)
  Boolean tuesday;

  @Schema(
      description = "Whether the event occurs on Wednesdays",
      example = "true",
      requiredMode = Schema.RequiredMode.REQUIRED)
  Boolean wednesday;

  @Schema(
      description = "Whether the event occurs on Thursdays",
      example = "true",
      requiredMode = Schema.RequiredMode.REQUIRED)
  Boolean thursday;

  @Schema(
      description = "Whether the event occurs on Fridays",
      example = "true",
      requiredMode = Schema.RequiredMode.REQUIRED)
  Boolean friday;

  @Schema(
      description = "Whether the event occurs on Saturdays",
      example = "false",
      requiredMode = Schema.RequiredMode.REQUIRED)
  Boolean saturday;

  @Schema(
      description = "Whether the event occurs on Sundays",
      example = "false",
      requiredMode = Schema.RequiredMode.REQUIRED)
  Boolean sunday;

  @Schema(
      description = "When this recurrence pattern was created",
      example = "2024-01-15T10:30:00Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant createdAt;

  @Schema(
      description = "When this recurrence pattern was last updated",
      example = "2024-01-20T14:15:00Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant lastUpdatedAt;
}
