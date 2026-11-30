package wyo.dot.conadmin.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.Instant;

/**
 * Request body for the message regeneration endpoint. Specifies the date range of records to
 * reprocess. Both fields are required, {@code start} must be before {@code end}, and the range
 * cannot exceed 90 days.
 */
@Schema(description = "Date range specifying which records to reprocess")
public record MessageRegenRequest(
    @Schema(
            description = "Start of the date range (inclusive), as an ISO-8601 instant",
            example = "2024-01-01T00:00:00Z")
        @NotNull Instant start,
    @Schema(
            description = "End of the date range (inclusive), as an ISO-8601 instant",
            example = "2024-03-31T23:59:59Z")
        @NotNull Instant end) {

  @AssertTrue(message = "start must be before end") public boolean isStartBeforeEnd() {
    return start == null || end == null || start.isBefore(end);
  }

  @AssertTrue(message = "date range must not exceed 90 days") public boolean isRangeWithinLimit() {
    return start == null || end == null || Duration.between(start, end).toDays() <= 90;
  }
}
