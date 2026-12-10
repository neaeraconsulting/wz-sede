package wyo.dot.conadmin.road_event.pending.repo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

/**
 * Entity class representing a pending road event in the system. It is used to hold the incoming recommendations from
 * the Datahub before providing them to the TMC Operators for approval/denial.
 */
@Getter
@Setter
@Entity
@Audited
@Table(name = "pending_road_events", schema = "conadmin")
public class PendingRoadEvent {
  /**
   * Unique identifier for the pending road event entity.
   * This field is automatically generated and is the primary key for the entity.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private Long id;

  /**
   * Represents the external identifier associated with the pending road event. This ID links the record
   * to the datahub, ensuring a proper correlation between systems.
   * It is a required field and must not be null.
   */
  @NotNull @Column(name = "external_id", nullable = false)
  private Long externalId;

  /**
   * The unique identifier for a request associated with a pending road event.
   * This field is mandatory and used to link the pending road event with its source request.
   */
  @NotNull @Column(name = "request_id", nullable = false)
  private Long requestId;

  /**
   * Stores serialized Protocol Buffers data related to a pending road event.
   * This field holds the binary representation of the data associated with the event,
   * which is processed and transported using Protocol Buffers format.
   * It is a mandatory field and cannot be null.
   */
  @NotNull @Column(name = "protobuf_data", nullable = false)
  private byte[] protobufData;

  /**
   * The timestamp indicating when the pending road event record was created.
   * It is automatically populated with the current timestamp when the record is first persisted.
   */
  @Column(name = "created_at")
  @CreationTimestamp
  @NotAudited
  private Instant createdAt;

  /**
   * Represents the timestamp of the last update made to the pending road event record.
   * This field is automatically managed by the persistence layer, updated whenever the
   * record is modified.
   */
  @UpdateTimestamp
  @Column(name = "last_updated_at")
  @NotAudited
  private Instant lastUpdatedAt;
}
