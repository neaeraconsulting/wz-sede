package wyo.dot.conadmin.road_event.repo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
@Table(name = "update_source_field_device_summaries", schema = "conadmin")
public class FieldDeviceSummaryDbo {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "update_source_id", nullable = false)
  private RoadEventUpdateSourceDbo updateSource;

  @Column(name = "external_device_id", nullable = false)
  private Long externalDeviceId;

  @Column(name = "field_device_id")
  private String fieldDeviceId;

  @Column(name = "update_date")
  private Instant updateDate;
}
