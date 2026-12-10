package wyo.dot.conadmin.road_event.pending.repo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;

/**
 * Entity class representing the history of actions performed on pending road events.
 * This table is used to track changes or updates made to pending road event records for historical and data analysis.
 */
@Getter
@Setter
@Entity
@Table(name = "pending_road_event_history", schema = "conadmin")
public class PendingRoadEventHistory {
  /**
   * Unique identifier for the PendingRoadEventHistory entity.
   * This field is automatically generated and serves as the primary key for the entity.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private Long id;

  /**
   * Identifier for the pending road event.
   * This field represents a reference to a specific record in the pending road events table.
   * It is used to establish a relationship between historical actions and the corresponding pending road event.
   * This field is mandatory and cannot be null.
   */
  @NotNull @Column(name = "pending_road_event_id", nullable = false)
  private Long pendingRoadEventId;

  /**
   * Represents the unique identifier of a related road event.
   * This field is used to establish a relationship or reference from the current entity
   * to an existing {@link wyo.dot.conadmin.road_event.repo.RoadEventDbo}, enabling traceability
   * and association between road event records. It is optional and can be null.
   * If this field is null, that indicates the {@link PendingRoadEvent} will create
   * a new {@link wyo.dot.conadmin.road_event.repo.RoadEventDbo} when approved.
   */
  @Column(name = "related_road_event_id")
  private Long relatedRoadEventId;

  /**
   * Represents the timestamp when an action was performed on a pending road event.
   * This field is automatically populated with the current timestamp at the time of record creation
   * and cannot be updated thereafter.
   */
  @CreationTimestamp
  @Column(name = "action_timestamp", updatable = false, nullable = false)
  private Instant actionTimestamp;

  /**
   * Represents the action performed on a pending road event in the system.
   * This field stores the type of action as a string mapped to the {@link PendingRoadEventAction} enumeration.
   * It is used to track the status or progression of road event records within the workflow.
   * The column is defined as a PostgreSQL enum type with the name "pending_road_event_action" and is marked as non-null.
   */
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  @Column(name = "action", columnDefinition = "pending_road_event_action not null")
  private PendingRoadEventAction action;
}
