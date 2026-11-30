package wyo.dot.conadmin.road_event.pending.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventAction;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(
    name = "PendingRoadEventDecisionDto",
    description =
        "A decision (SUBMITTED, ACCEPTED, or REJECTED) recorded against a pending road event")
public class PendingRoadEventDecisionDto {

  @Schema(
      description = "Unique identifier of the decision record",
      accessMode = Schema.AccessMode.READ_ONLY)
  private Long decisionId;

  @Schema(description = "ID of the pending road event this decision applies to")
  private Long pendingRoadEventId;

  @Schema(
      description =
          "The related road event ID for this decision — the road event created or updated"
              + " during approval. Present when the decision concerns an existing road event or"
              + " when an accepted proposal created a new road event; otherwise null.")
  private Long relatedRoadEventId;

  @Schema(description = "The action taken: SUBMITTED, ACCEPTED, or REJECTED")
  private PendingRoadEventAction action;

  @Schema(description = "When the action was recorded, in UTC")
  private Instant actionTimestamp;

  @Schema(description = "The DataHub external ID of the pending road event")
  private Long externalId;
}
