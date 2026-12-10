package wyo.dot.conadmin.road_sub_event.layer.repo;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import wyo.dot.conadmin.road_sub_event.repo.LaneDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.VehicleImpact;

/**
 * Base layer containing vehicle impact and road surface information for road sub-events.
 */
@Getter
@Setter
@Entity
@Audited
@Table(name = "base_layer", schema = "conadmin")
public class BaseLayerDbo {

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
    if (roadSubEvent != null && roadSubEvent.getBaseLayer() != this) {
      roadSubEvent.setBaseLayer(this);
    }
  }

  @OneToMany(
      fetch = FetchType.EAGER,
      mappedBy = "baseLayer",
      cascade = CascadeType.ALL,
      orphanRemoval = true)
  @NotAudited
  private Set<LaneDbo> lanes = new LinkedHashSet<>();

  public void setLanes(Set<LaneDbo> lanes) {
    this.lanes.clear();
    if (lanes != null) {
      lanes.forEach(this::addLane);
    }
  }

  public void addLane(LaneDbo lane) {
    this.lanes.add(lane);
    lane.setBaseLayer(this);
  }

  @Column(name = "vehicle_impact", nullable = false)
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private VehicleImpact vehicleImpact;

  @Column(name = "road_surface_type", nullable = false)
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private RoadSurfaceType roadSurfaceType;

  @Column(name = "created_at", nullable = false)
  @CreationTimestamp
  @NotAudited
  private Instant createdAt;

  @Column(name = "last_updated_at", nullable = false)
  @UpdateTimestamp
  @NotAudited
  private Instant lastUpdatedAt;
}
