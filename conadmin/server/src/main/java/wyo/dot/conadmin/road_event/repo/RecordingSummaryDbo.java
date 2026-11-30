package wyo.dot.conadmin.road_event.repo;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
@Table(name = "update_source_recording_summaries", schema = "conadmin")
public class RecordingSummaryDbo {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "update_source_id", nullable = false)
  private RoadEventUpdateSourceDbo updateSource;

  @Column(name = "external_recording_id", nullable = false)
  private Long externalRecordingId;

  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "description")
  private String description;

  @Column(name = "timestamp")
  private Instant timestamp;

  @Column(name = "length_meters")
  private Double lengthMeters;

  @Column(name = "position_accuracy_meters")
  private Double positionAccuracyMeters;

  @Embedded private ContactInfoDbo contactInfo;
}
