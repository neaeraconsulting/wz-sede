package wyo.dot.conadmin.road_sub_event.layer.repo;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;

/**
 * Speed reduction layer containing reduced speed limit information for road sub-events.
 */
@Getter
@Setter
@Entity
@Audited
@Table(name = "speed_reduction_layer", schema = "conadmin")
public class SpeedReductionLayerDbo {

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
    if (roadSubEvent != null && roadSubEvent.getSpeedReductionLayer() != this) {
      roadSubEvent.setSpeedReductionLayer(this);
    }
  }

  /**
   * Reduced speed limit converted from kph to mph.
   */
  @Column(name = "reduced_speed_limit_mph")
  private Integer reducedSpeedLimitMph;

  @Column(name = "created_at", nullable = false)
  @CreationTimestamp
  @NotAudited
  private Instant createdAt;

  @Column(name = "last_updated_at", nullable = false)
  @UpdateTimestamp
  @NotAudited
  private Instant lastUpdatedAt;
}
