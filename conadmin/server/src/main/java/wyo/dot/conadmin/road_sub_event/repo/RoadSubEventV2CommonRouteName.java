package wyo.dot.conadmin.road_sub_event.repo;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@Entity
@Table(name = "road_sub_event_v2_common_route_names", schema = "conadmin")
public class RoadSubEventV2CommonRouteName {
  @EmbeddedId private RoadSubEventV2CommonRouteNameId id;

  @MapsId("roadSubEventId")
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @OnDelete(action = OnDeleteAction.CASCADE)
  @JoinColumn(name = "road_sub_event_id", nullable = false)
  private RoadSubEventDbo roadSubEvent;
}
