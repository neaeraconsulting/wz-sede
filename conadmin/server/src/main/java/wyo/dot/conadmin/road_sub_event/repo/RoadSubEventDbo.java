package wyo.dot.conadmin.road_sub_event.repo;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

import jakarta.annotation.Nonnull;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.hibernate.proxy.HibernateProxy;
import org.locationtech.jts.geom.Geometry;
import wyo.dot.conadmin.event_recurrence.repo.EventRecurrenceDbo;
import wyo.dot.conadmin.mappers.GeometryUtils;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.LayerType;
import wyo.dot.conadmin.road_sub_event.layer.repo.SpeedReductionLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.WorkerPresenceLayerDbo;

/**
 * Represents a sub-event on a road (called a "section" in the TMC app) that locates a construction
 * road event and which conditions are associated with the road event.
 * A RoadSubEvent occurs on a {@link RoadEventDbo} (highway, county road, LRS, or city street) between
 * from and to reference markers (mileposts).
 */
@Getter
@Setter
@Entity
@Audited
@Table(name = "road_sub_events_v2", schema = "conadmin")
public class RoadSubEventDbo {
  public static final String EXT_ID_SEQ = "conadmin.road_sub_event_external_id_seq";

  /**
   * Unique identifier in the database
   */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "key")
  @NotAudited
  private Long id;

  /**
   * Represents a unique identifier for the external entity or system
   * associated with this road sub-event. It is used to track or integrate data with external systems, like Datahub,
   * ensuring consistency in identification across platforms.
   * Note: when a RoadEventSubEvent is created through the project service (i.e., by the TMC Operator in the UI), this
   * value is generated before persisting.
   */
  @NotNull @Column(name = "external_id", nullable = false)
  private Long externalId;

  /**
   * The type of road event or road section.
   */
  @Column(name = "event_type")
  @Convert(converter = EventTypeConverter.class)
  private EventType eventType;

  /**
   * Route identifier (e.g., ML12345B)
   * Historical data may have a null value in this field, but all future data should have this field populated
   */
  @Size(max = 8) @Column(name = "route", length = 8)
  private String route;

  /**
   * Common route names (e.g., I-25, US-26, WY-789) associated with the route value above.
   * This is used for display purposes and is not guaranteed to be unique.
   * Historical data may have a null value in this field, but all future data should have this field populated.
   */
  @OneToMany(
      fetch = FetchType.EAGER,
      mappedBy = "roadSubEvent",
      cascade = CascadeType.ALL,
      orphanRemoval = true)
  @NotAudited
  private Set<RoadSubEventV2CommonRouteName> commonRouteNames = new LinkedHashSet<>();

  /**
   * Starting reference marker (milepost).
   */
  @Column(name = "from_rm", precision = 5, scale = 2)
  private BigDecimal fromRm;

  /**
   * Ending reference marker (milepost).
   */
  @Column(name = "to_rm", precision = 5, scale = 2)
  private BigDecimal toRm;

  /**
   * Indicates the event does not show on the map.
   */
  @Column(name = "disabled", length = Integer.MAX_VALUE)
  private boolean disabled;

  /**
   * GeoJSON formatted geometry for this whole road section
   */
  @Column(name = "geojson", nullable = false, columnDefinition = "geometry(Geometry, 4326)")
  private Geometry geojson;

  public void setGeojson(Geometry geojson) {
    this.geojson = geojson;

    // Use a point on lineal road geometry and a centroid for other geometry types.
    if (this.geojson != null) {
      var representativePoint = GeometryUtils.representativePoint(this.geojson);
      if (representativePoint != null) {
        this.latitude = BigDecimal.valueOf(representativePoint.getY());
        this.longitude = BigDecimal.valueOf(representativePoint.getX());
      }
    }
  }

  /**
   * N (northbound), S, E, W, or B (both)
   */
  @Column(name = "cardinal_direction", nullable = true)
  @Convert(converter = CardinalDirectionConverter.class)
  private CardinalDirection cardinalDirection;

  /**
   * added 2020 May for TIM events
   */
  @Column(name = "start_longitude", precision = 10, scale = 6)
  private BigDecimal startLongitude;

  /**
   * added 2020 May for TIM events
   */
  @Column(name = "start_latitude", precision = 10, scale = 6)
  private BigDecimal startLatitude;

  /**
   * added 2020 May for TIM events
   */
  @Column(name = "end_longitude", precision = 10, scale = 6)
  private BigDecimal endLongitude;

  /**
   * added 2020 May for TIM events
   */
  @Column(name = "end_latitude", precision = 10, scale = 6)
  private BigDecimal endLatitude;

  /**
   * Timestamp when this event was created.
   */
  @Column(name = "created_at", updatable = false)
  @CreationTimestamp
  @NotAudited
  private Instant createdAt;

  /**
   * Timestamp when this event was disabled/destroyed.
   */
  @Column(name = "disabled_at")
  @NotAudited
  private Instant disabledAt;

  @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "recurrence_id")
  private EventRecurrenceDbo eventRecurrence;

  /**
   * Parent road event that contains this sub-event.
   * This is a required relationship - every road sub-event must belong to a road event.
   */
  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "road_event_id", nullable = false)
  @NotAudited
  @Nonnull
  private RoadEventDbo roadEvent;

  @Enumerated(EnumType.STRING)
  @Column(name = "start_location_type")
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private MarkedLocationType startLocationType;

  @Enumerated(EnumType.STRING)
  @Column(name = "end_location_type")
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private MarkedLocationType endLocationType;

  /**
   * Represents the central longitude of the sub-event. Used to support the 511 and TMC Live Map.
   */
  @Column(name = "longitude", precision = 9, scale = 6)
  private BigDecimal longitude;

  /**
   * Represents the central latitude of the sub-event. Used to support the 511 and TMC Live Map.
   */
  @Column(name = "latitude", precision = 9, scale = 6)
  private BigDecimal latitude;

  /**
   * Represents the delay choice associated with the sub-event. The delay choice provides standardized
   * descriptions for delays caused by construction and construction-related activities.
   */
  @ManyToOne
  @JoinColumn(name = "delay_code")
  @Audited(targetAuditMode = NOT_AUDITED)
  private DelayChoicesV2 delayCode;

  //  TODO: Migrate to use not null constraint
  @Column(name = "layer_type", nullable = false)
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  // this should be set internally when the layer itself is set to ensure consistency, so we disable
  // the setter
  @Setter(AccessLevel.NONE)
  private LayerType layerType;

  /**
   * Represents the layer information for the sub-event.
   */
  @OneToOne(mappedBy = "roadSubEvent", cascade = CascadeType.ALL, orphanRemoval = true)
  @NotAudited
  private BaseLayerDbo baseLayer;

  public void setBaseLayer(BaseLayerDbo baseLayer) {
    if (baseLayer == null) {
      return;
    }

    clearAllLayers();
    this.baseLayer = baseLayer;
    this.baseLayer.setRoadSubEvent(this);
    this.layerType = LayerType.BASE;
  }

  /**
   * Represents speed limit reduction information for the sub-event.
   */
  @OneToOne(mappedBy = "roadSubEvent", cascade = CascadeType.ALL, orphanRemoval = true)
  @NotAudited
  private SpeedReductionLayerDbo speedReductionLayer;

  public void setSpeedReductionLayer(SpeedReductionLayerDbo speedReductionLayer) {
    if (speedReductionLayer == null) {
      return;
    }

    clearAllLayers();
    this.speedReductionLayer = speedReductionLayer;
    this.speedReductionLayer.setRoadSubEvent(this);
    this.layerType = LayerType.SPEED_REDUCTION;
  }

  /**
   * Represents worker presence information for the sub-event.
   */
  @OneToOne(mappedBy = "roadSubEvent", cascade = CascadeType.ALL, orphanRemoval = true)
  @NotAudited
  private WorkerPresenceLayerDbo workerPresenceLayer;

  public void setWorkerPresenceLayer(WorkerPresenceLayerDbo workerPresenceLayer) {
    if (workerPresenceLayer == null) {
      return;
    }

    clearAllLayers();
    this.workerPresenceLayer = workerPresenceLayer;
    this.workerPresenceLayer.setRoadSubEvent(this);
    this.layerType = LayerType.WORKER_PRESENCE;
  }

  private void clearAllLayers() {
    this.layerType = null;
    this.baseLayer = null;
    this.speedReductionLayer = null;
    this.workerPresenceLayer = null;
  }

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
    RoadSubEventDbo that = (RoadSubEventDbo) o;

    // Use externalId as the business key. If it's null, fall back to the database ID.
    // This avoids violating the equals() contract.
    if (this.externalId != null && that.externalId != null) {
      return Objects.equals(this.externalId, that.externalId);
    }

    if (this.id != null) {
      return Objects.equals(this.id, that.id);
    }

    return false;
  }

  @Override
  public final int hashCode() {
    // Must be consistent with equals(). Use the business key if available.
    if (externalId != null) {
      return Objects.hash(externalId);
    }
    // Fallback to id for persisted entities without an externalId.
    // For transient entities, this will hash on null, which is consistent.
    return Objects.hash(id);
  }
}
