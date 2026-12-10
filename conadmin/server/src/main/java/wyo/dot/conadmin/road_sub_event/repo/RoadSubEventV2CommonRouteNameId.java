package wyo.dot.conadmin.road_sub_event.repo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Hibernate;

@Getter
@Setter
@Embeddable
public class RoadSubEventV2CommonRouteNameId implements Serializable {
  private static final long serialVersionUID = 8033950228913614511L;

  @NotNull @Column(name = "road_sub_event_id", nullable = false)
  private Long roadSubEventId;

  @Size(max = 255) @NotNull @Column(name = "common_name", nullable = false)
  private String commonName;

  public void setCommonName(String commonName) {
    // Normalize whitespace so equivalent route names (e.g., "I 80" and "I80") are stored and
    // compared consistently.
    this.commonName = StringUtils.deleteWhitespace(commonName);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
    RoadSubEventV2CommonRouteNameId entity = (RoadSubEventV2CommonRouteNameId) o;
    return Objects.equals(this.commonName, entity.commonName)
        && Objects.equals(this.roadSubEventId, entity.roadSubEventId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(commonName, roadSubEventId);
  }
}
