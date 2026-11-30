package wyo.dot.conadmin.road_event.repo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.hibernate.proxy.HibernateProxy;

@Getter
@Setter
@Embeddable
public class RoadEventWorkTypeId {

  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "road_event_id", nullable = false)
  private RoadEventDbo roadEvent;

  /**
   * Unique code identifier for programmatic reference (e.g., "MAINTENANCE", "SURFACE_WORK").
   */
  @NotNull @Column(name = "code", nullable = false)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  @Enumerated(EnumType.STRING)
  private WorkType code;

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
    RoadEventWorkTypeId that = (RoadEventWorkTypeId) o;
    return getRoadEvent() != null
        && Objects.equals(getRoadEvent(), that.getRoadEvent())
        && getCode() != null
        && Objects.equals(getCode(), that.getCode());
  }

  @Override
  public final int hashCode() {
    return Objects.hash(roadEvent, code);
  }
}
