package wyo.dot.conadmin.road_sub_event.repo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo;

@Getter
@Setter
@Entity
@Audited
@Table(name = "lanes", schema = "conadmin")
public class LaneDbo {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  @NotAudited
  private Long id;

  @Column(name = "lane_status", columnDefinition = "lane_status not null")
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private LaneStatus laneStatus;

  @Column(name = "lane_type", columnDefinition = "lane_type not null")
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private LaneType laneType;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "base_layer_id", nullable = false)
  @NotAudited
  private BaseLayerDbo baseLayer;
}
