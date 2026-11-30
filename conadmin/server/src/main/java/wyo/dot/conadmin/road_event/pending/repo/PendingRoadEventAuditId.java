package wyo.dot.conadmin.road_event.pending.repo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
@Embeddable
public class PendingRoadEventAuditId implements Serializable {

  @Column(name = "rev", nullable = false)
  private Integer revisionNumber;

  @Column(name = "id", nullable = false)
  private Long pendingRoadEventId;
}
