package wyo.dot.conadmin.road_event.pending.repo;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * Read-only mapping over the Envers-managed {@code pending_road_events_aud} audit table, used to
 * resolve a pending road event's last known external ID after it has been deleted
 * (approved/rejected). Not managed via
 * {@link wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventRepository}'s
 * {@code RevisionRepository} — Envers owns writes to this table exclusively.
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Immutable
@Table(name = "pending_road_events_aud", schema = "conadmin")
public class PendingRoadEventAudit {

  @EqualsAndHashCode.Include @EmbeddedId private PendingRoadEventAuditId id;

  // Envers stores revision types as ordinals: 0=ADD, 1=MOD, 2=DEL. Keep this hand-mapped column
  // numeric because mapping it as RevisionType fails during this query's enum-literal conversion.
  @Column(name = "revtype")
  private Short revisionType;

  @Column(name = "external_id")
  private Long externalId;
}
