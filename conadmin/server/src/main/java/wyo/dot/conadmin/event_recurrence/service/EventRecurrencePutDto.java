package wyo.dot.conadmin.event_recurrence.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Data;

/**
 * DTO for creating/updating event recurrence patterns
 */
@Schema(description = "Event recurrence definition for creating or updating schedules")
@Data
public class EventRecurrencePutDto implements Serializable {
  @Schema(
      description = "Unique identifier for the recurrence pattern. Null when creating a new record",
      example = "201")
  Long id;

  @Schema(description = "Daily start time for the recurring event", example = "08:00:00")
  LocalTime startTime;

  @Schema(description = "Daily end time for the recurring event", example = "17:00:00")
  LocalTime endTime;

  @Schema(description = "First date when recurrence begins", example = "2024-03-01")
  LocalDate startDate;

  @Schema(description = "Last date when recurrence ends", example = "2024-11-30")
  LocalDate endDate;

  @Schema(
      description = "Whether the event occurs on Mondays",
      example = "true",
      defaultValue = "false")
  @NotNull Boolean monday = Boolean.FALSE;

  @Schema(
      description = "Whether the event occurs on Tuesdays",
      example = "true",
      defaultValue = "false")
  @NotNull Boolean tuesday = Boolean.FALSE;

  @Schema(
      description = "Whether the event occurs on Wednesdays",
      example = "true",
      defaultValue = "false")
  @NotNull Boolean wednesday = Boolean.FALSE;

  @Schema(
      description = "Whether the event occurs on Thursdays",
      example = "true",
      defaultValue = "false")
  @NotNull Boolean thursday = Boolean.FALSE;

  @Schema(
      description = "Whether the event occurs on Fridays",
      example = "true",
      defaultValue = "false")
  @NotNull Boolean friday = Boolean.FALSE;

  @Schema(
      description = "Whether the event occurs on Saturdays",
      example = "false",
      defaultValue = "false")
  @NotNull Boolean saturday = Boolean.FALSE;

  @Schema(
      description = "Whether the event occurs on Sundays",
      example = "false",
      defaultValue = "false")
  @NotNull Boolean sunday = Boolean.FALSE;
}
