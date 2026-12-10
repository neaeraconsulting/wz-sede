package wyo.dot.conadmin.road_sub_event.layer.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import lombok.Data;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceConfidence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceMethod;

/**
 * DTO for creating/updating worker presence layer configurations
 */
@Schema(description = "Worker presence layer definition for creating or updating records")
@Data
public class WorkerPresenceLayerPutDto implements Serializable {
  @Schema(
      description =
          "Unique identifier for the worker presence layer. Null when creating a new record",
      example = "401")
  Long id;

  @Schema(description = "Whether workers are currently present in the work zone", example = "true")
  @NotNull boolean areWorkersPresent;

  @Schema(description = "Definition of worker presence criteria")
  WorkerPresence workerPresenceDefinition;

  @Schema(description = "Method used to determine worker presence")
  WorkerPresenceMethod workerPresenceMethod;

  @Schema(description = "Confidence level in the worker presence determination")
  WorkerPresenceConfidence workerPresenceConfidence;

  @Schema(description = "When worker presence was last confirmed", example = "2024-01-20T09:15:00Z")
  @NotNull Instant lastConfirmedDate;
}
