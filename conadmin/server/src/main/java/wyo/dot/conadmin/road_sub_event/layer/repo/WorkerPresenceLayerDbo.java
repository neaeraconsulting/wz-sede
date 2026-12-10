package wyo.dot.conadmin.road_sub_event.layer.repo;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceConfidence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceMethod;

/**
 * Worker presence layer containing worker presence status and metadata for road sub-events.
 */
@Getter
@Setter
@Entity
@Audited
@Table(name = "worker_presence_layer", schema = "conadmin")
public class WorkerPresenceLayerDbo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  @NotAudited
  private Long id;

  @OneToOne(optional = false)
  @JoinColumn(name = "road_sub_event_id", referencedColumnName = "key")
  @NotAudited
  private RoadSubEventDbo roadSubEvent;

  public void setRoadSubEvent(RoadSubEventDbo roadSubEvent) {
    this.roadSubEvent = roadSubEvent;
    // Ensure the reverse relationship is maintained
    if (roadSubEvent != null && roadSubEvent.getWorkerPresenceLayer() != this) {
      roadSubEvent.setWorkerPresenceLayer(this);
    }
  }

  /**
   * Boolean indicating if workers are currently present.
   */
  @Column(name = "are_workers_present", nullable = false)
  private boolean areWorkersPresent = false;

  @Column(name = "worker_presence_definition")
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private WorkerPresence workerPresenceDefinition;

  @Column(name = "worker_presence_method")
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private WorkerPresenceMethod workerPresenceMethod;

  @Column(name = "worker_presence_confidence")
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private WorkerPresenceConfidence workerPresenceConfidence;

  /**
   * Timestamp when worker presence was last confirmed (auto-updated).
   */
  @Column(name = "last_confirmed_date", nullable = false)
  @CreationTimestamp
  @NotAudited
  private Instant lastConfirmedDate;

  @Column(name = "created_at", nullable = false)
  @CreationTimestamp
  @NotAudited
  private Instant createdAt;

  @Column(name = "last_updated_at", nullable = false)
  @UpdateTimestamp
  @NotAudited
  private Instant lastUpdatedAt;
}
