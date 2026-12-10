package wyo.dot.conadmin.road_sub_event.layer.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import lombok.Data;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceConfidence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceMethod;

/**
 * DTO for {@link wyo.dot.conadmin.road_sub_event.layer.repo.WorkerPresenceLayerDbo}
 */
@Schema(description = "Worker presence layer configuration tracking work zone personnel status")
@Data
public class WorkerPresenceLayerGetDto implements Serializable {
  @Schema(
      description = "Unique identifier for the worker presence layer",
      example = "401",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Long id;

  @Schema(
      description = "Whether workers are currently present in the work zone",
      example = "true",
      requiredMode = Schema.RequiredMode.REQUIRED)
  boolean areWorkersPresent;

  @Schema(description = "Definition of worker presence criteria")
  WorkerPresence workerPresenceDefinition;

  @Schema(description = "Method used to determine worker presence")
  WorkerPresenceMethod workerPresenceMethod;

  @Schema(description = "Confidence level in the worker presence determination")
  WorkerPresenceConfidence workerPresenceConfidence;

  @Schema(
      description = "When worker presence was last confirmed",
      example = "2024-01-20T09:15:00Z",
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant lastConfirmedDate;

  @Schema(
      description = "When this worker presence layer was created",
      example = "2024-01-15T10:30:00Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant createdAt;

  @Schema(
      description = "When this worker presence layer was last updated",
      example = "2024-01-20T14:15:00Z",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Instant lastUpdatedAt;
}
