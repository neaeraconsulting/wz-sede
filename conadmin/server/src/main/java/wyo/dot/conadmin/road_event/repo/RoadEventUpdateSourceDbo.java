package wyo.dot.conadmin.road_event.repo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.hibernate.envers.Audited;
import org.hibernate.proxy.HibernateProxy;

@Getter
@Setter
@Entity
@Audited
@Table(name = "road_event_update_sources", schema = "conadmin")
public class RoadEventUpdateSourceDbo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "road_event_id", nullable = false)
  private RoadEventDbo roadEvent;

  @Column(name = "request_id")
  private Long requestId;

  @Column(name = "source_type", nullable = false)
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private UpdateSourceType sourceType;

  @Column(name = "created_at", nullable = false)
  @CreationTimestamp
  private Instant createdAt;

  @OneToOne(mappedBy = "updateSource", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
  private ReportSummaryDbo reportSummary;

  @OneToOne(mappedBy = "updateSource", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
  private RecordingSummaryDbo recordingSummary;

  @OneToMany(mappedBy = "updateSource", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
  private List<FieldDeviceSummaryDbo> fieldDeviceSummaries = new ArrayList<>();

  @Override
  public final boolean equals(Object o) {
    if (this == o) return true;
    if (o == null) return false;
    Class<?> oEffectiveClass =
        o instanceof HibernateProxy
            ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass()
            : o.getClass();
    Class<?> thisEffectiveClass =
        this instanceof HibernateProxy
            ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass()
            : this.getClass();
    if (thisEffectiveClass != oEffectiveClass) return false;
    RoadEventUpdateSourceDbo that = (RoadEventUpdateSourceDbo) o;
    return getId() != null && Objects.equals(getId(), that.getId());
  }

  @Override
  public final int hashCode() {
    return this instanceof HibernateProxy
        ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
        : getClass().hashCode();
  }
}
