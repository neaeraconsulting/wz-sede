package wyo.dot.conadmin.road_event.repo;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.proxy.HibernateProxy;

/**
 * Lookup entity defining work type classifications for road events.
 *
 * <p>Provides standardized categories for classifying the nature of work being performed
 * in road events, such as maintenance, surface work, barrier work, or painting. Work types
 * enable filtering, reporting, and categorization of road construction and maintenance activities.
 */
@Getter
@Setter
@Entity
@Audited
@Table(name = "road_event_work_types", schema = "conadmin")
public class RoadEventWorkTypeDbo {

  @EmbeddedId private RoadEventWorkTypeId roadEventWorkTypeId;

  @NotNull @Column(name = "is_architectural_change", nullable = false)
  private boolean isArchitecturalChange;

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
    RoadEventWorkTypeDbo that = (RoadEventWorkTypeDbo) o;
    return getRoadEventWorkTypeId() != null
        && Objects.equals(getRoadEventWorkTypeId(), that.getRoadEventWorkTypeId());
  }

  @Override
  public final int hashCode() {
    return Objects.hash(roadEventWorkTypeId);
  }
}
