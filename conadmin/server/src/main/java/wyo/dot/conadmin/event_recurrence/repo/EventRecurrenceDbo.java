package wyo.dot.conadmin.event_recurrence.repo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.envers.Audited;

/**
 * Defines recurring time patterns for road events, similar to the delays recurrence implementation.
 * Supports daily time ranges, weekly patterns, and exclusion rules.
 */
@Getter
@Setter
@Entity
@Audited
@Table(name = "event_recurrences", schema = "conadmin")
public class EventRecurrenceDbo {
  /**
   * Represents the unique identifier for a RoadEventRecurrence entity.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private Long id;

  /**
   * The time when the road event starts within a day.
   */
  @Column(name = "start_time")
  private LocalTime startTime;

  /**
   * The time when the road event ends within a day.
   */
  @Column(name = "end_time")
  private LocalTime endTime;

  /**
   * Represents the first day the recurrence rule applies.
   */
  @Column(name = "start_date")
  private LocalDate startDate;

  /**
   * Represents the end date of the recurring road event pattern.
   */
  @Column(name = "end_date")
  private LocalDate endDate;

  /**
   * Indicates whether the road event recurrence applies to Mondays.
   */
  @NotNull @Column(name = "monday", nullable = false)
  private Boolean monday;

  /**
   * Indicates whether the recurrence pattern for the road event applies on Tuesdays.
   */
  @NotNull @Column(name = "tuesday", nullable = false)
  private Boolean tuesday;

  /**
   * Indicates whether the recurring road event occurs on Wednesday.
   */
  @NotNull @Column(name = "wednesday", nullable = false)
  private Boolean wednesday;

  /**
   * Indicates whether a road event recurrence is scheduled for Thursdays.
   */
  @NotNull @Column(name = "thursday", nullable = false)
  private Boolean thursday;

  /**
   * Indicates whether the road event recurrence is active on Friday.
   */
  @NotNull @Column(name = "friday", nullable = false)
  private Boolean friday;

  /**
   * Indicates whether the road event recurrence includes Saturdays.
   */
  @NotNull @Column(name = "saturday", nullable = false)
  private Boolean saturday;

  /**
   * Indicates whether the road event recurrence applies to Sundays.
   */
  @NotNull @Column(name = "sunday", nullable = false)
  private Boolean sunday;

  /**
   * The timestamp indicating when the entity was created.
   */
  @Column(name = "created_at", nullable = false)
  @CreationTimestamp
  @ColumnDefault("CURRENT_TIMESTAMP")
  private Instant createdAt;

  /**
   * Records the timestamp of the last update to the entity.
   * This field is automatically updated whenever the entity is modified in the database.
   */
  @Column(name = "last_updated_at", nullable = false)
  @UpdateTimestamp
  @ColumnDefault("CURRENT_TIMESTAMP")
  private Instant lastUpdatedAt;
}
