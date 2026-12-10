package wyo.dot.conadmin.field_device;

import jakarta.persistence.*;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.*;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;

/**
 * Manages the many-to-one relationship between field devices and road events.
 * Multiple devices can be assigned to a single road event.
 */
@Getter
@Setter
@Entity
@Table(name = "field_device_road_event_assignments", schema = "conadmin")
public class FieldDeviceRoadEventAssignmentDbo {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private Long id;

  @NotNull @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @OnDelete(action = OnDeleteAction.CASCADE)
  @JoinColumn(name = "road_event_id", nullable = false)
  private RoadEventDbo roadEvent;

  @NotNull @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @OnDelete(action = OnDeleteAction.CASCADE)
  @JoinColumn(name = "field_device_id", nullable = false)
  private FieldDeviceDbo fieldDevice;

  @Column(name = "assignment_date", nullable = false)
  @CreationTimestamp
  private Instant assignmentDate;

  @Column(name = "last_updated", nullable = false)
  @UpdateTimestamp
  private Instant lastUpdated;
}
