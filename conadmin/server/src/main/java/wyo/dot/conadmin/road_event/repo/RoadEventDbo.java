package wyo.dot.conadmin.road_event.repo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.hibernate.proxy.HibernateProxy;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryCollection;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import wyo.dot.conadmin.event_recurrence.repo.EventRecurrenceDbo;
import wyo.dot.conadmin.field_device.FieldDeviceRoadEventAssignmentDbo;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.town.repo.TownDbo;

/**
 * JPA entity representing road events that affect traffic flow.
 *
 * <p>Road events serve as parent containers for road sub-events and can be associated
 * with projects, field devices, and work types. They describe the construction, maintenance,
 * or other road activities related to a specific set of related road work.
 */
@Getter
@Setter
@Entity
@Audited
@Table(name = "road_events", schema = "conadmin")
public class RoadEventDbo {

  public static final String EXT_ID_SEQ = "conadmin.road_event_external_id_seq";

  /**
   * Primary key identifier for this road event.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  @NotAudited
  private Long id;

  /**
   * External system identifier from upstream data sources like the Data Hub.
   * Note: when a RoadEvent is created through the project service (i.e., by the TMC Operator in the UI), this
   * value is generated before persisting.
   */
  @NotNull @Column(name = "external_id", nullable = false)
  private Long externalId;

  /**
   * Human-readable name describing this road event.
   */
  @NotNull @Column(name = "name", nullable = false)
  private String name;

  /**
   * Optional detailed description of the road event activities.
   */
  @Column(name = "description")
  private String description;

  /**
   * When this road event is scheduled to begin.
   */
  @Column(name = "start_date")
  private Instant startDate;

  /**
   * When this road event is scheduled to end.
   */
  @Column(name = "end_date")
  private Instant endDate;

  /**
   * Current operational status (active, inactive, or unknown).
   */
  @Column(name = "status", nullable = false)
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private RoadEventStatus status;

  /**
   * Classification of work zone behavior (static, moving, planned moving, or unknown).
   */
  @Column(name = "work_zone_type", nullable = false)
  @Enumerated(EnumType.STRING)
  @JdbcType(PostgreSQLEnumJdbcType.class)
  private WorkZoneType workZoneType;

  /**
   * Spatial representation of the overall road event area.
   */
  @Column(name = "geojson", columnDefinition = "geometry(Geometry, 4326)")
  private Geometry geojson;

  public void setGeojson(Geometry geojson) {
    if (geojson != null) {
      this.geojson = geojson;
      // Ensure the center point is set based on geojson before persisting
      this.setCenterPoint(this.getGeojson().getCentroid());
    }
  }

  /**
   * Pre-computed center point of the road event geometry for efficient spatial queries.
   */
  @Column(name = "center_point", columnDefinition = "geometry(Point, 4326)")
  private Point centerPoint;

  /**
   * Recalculates the overall geometry of this road event by combining all geometries
   * from the associated road sub-events using a union operation.
   * Updates the geojson field with the resulting combined geometry.
   * </p>
   * NOTE: This should only be used during the TMC-Operator-initiated flows because
   * the Datahub already calculates this geometry before sending updates.
   */
  public void recalculateGeojson() {
    if (roadSubEvents == null || roadSubEvents.isEmpty()) {
      this.geojson = null;
      this.bbox = null;
      return;
    }

    // Filter out null geometries from sub-events
    Geometry[] geometries =
        roadSubEvents.stream()
            .map(RoadSubEventDbo::getGeojson)
            .filter(Objects::nonNull)
            .toArray(Geometry[]::new);

    if (geometries.length == 0) {
      this.geojson = null;
      this.bbox = null;
      return;
    }

    // Create a GeometryCollection from all sub-event geometries
    GeometryFactory geometryFactory = new GeometryFactory();
    GeometryCollection collection = geometryFactory.createGeometryCollection(geometries);

    // Union all geometries into a single geometry
    this.setGeojson(collection.union());

    if (!(this.geojson instanceof Point)) {
      // Recalculate the bounding box from the new geometry when possible (point's can't have
      // bounding boxes)
      var geoFactory = this.geojson.getFactory();
      this.bbox = geoFactory.createPolygon(this.geojson.getEnvelope().getCoordinates());
    }
  }

  /**
   * Bounding box polygon for efficient spatial queries and mapping operations.
   */
  @Column(name = "bbox", columnDefinition = "geometry(Polygon, 4326)")
  private Polygon bbox;

  /**
   * When this road event record was created in the database.
   */
  @Column(name = "created_at")
  @NotAudited
  @CreationTimestamp
  private Instant createdAt;

  /**
   * When this road event record was last modified.
   */
  @Column(name = "last_updated_at")
  @NotAudited
  @UpdateTimestamp
  private Instant lastUpdatedAt;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "project_key")
  @NotAudited
  private ProjectDbo project;

  /**
   * Optional recurring schedule pattern for this road event.
   * Defines daily time ranges, weekly patterns, and date ranges for recurring events.
   */
  @JoinColumn(name = "recurrence_id")
  @OneToOne(
      fetch = FetchType.EAGER,
      cascade = {CascadeType.PERSIST, CascadeType.REMOVE, CascadeType.REFRESH, CascadeType.DETACH},
      optional = true,
      orphanRemoval = true)
  @NotAudited
  private EventRecurrenceDbo roadEventRecurrence;

  /**
   * Work type classifications for this road event.
   * Categories include maintenance, surface work, barrier work, painting, etc.
   */
  @OneToMany(
      fetch = FetchType.EAGER,
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      mappedBy = "roadEventWorkTypeId.roadEvent")
  @Fetch(FetchMode.SUBSELECT)
  @NotAudited
  private Set<RoadEventWorkTypeDbo> workTypes = new HashSet<>();

  public void setWorkTypes(Set<RoadEventWorkTypeDbo> workTypes) {
    this.workTypes.clear();
    if (workTypes != null) {
      workTypes.forEach(this::addWorkType);
    }
  }

  public void addWorkType(RoadEventWorkTypeDbo workType) {
    this.workTypes.add(workType);
    if (workType.getRoadEventWorkTypeId() != null) {
      workType.getRoadEventWorkTypeId().setRoadEvent(this);
    }
  }

  /**
   * Road sub-events associated with this road event.
   * Since we always access and update road sub-events through the road event,
   * we use cascade operations for lifecycle management.
   */
  @OneToMany(
      fetch = FetchType.EAGER,
      mappedBy = "roadEvent",
      cascade = {CascadeType.ALL},
      orphanRemoval = true)
  @NotAudited
  private Set<RoadSubEventDbo> roadSubEvents = new LinkedHashSet<>();

  public void setRoadSubEvents(Set<RoadSubEventDbo> roadSubEvents) {
    this.roadSubEvents = roadSubEvents;
    for (var roadSubEvent : roadSubEvents) {
      roadSubEvent.setRoadEvent(this);
    }
  }

  @OneToMany(
      fetch = FetchType.EAGER,
      mappedBy = "roadEvent",
      cascade = {CascadeType.ALL})
  @NotAudited
  private Set<RoadEventUpdateSourceDbo> updateSources = new LinkedHashSet<>();

  @OneToMany(mappedBy = "roadEvent", fetch = FetchType.LAZY)
  @NotAudited
  private Set<FieldDeviceRoadEventAssignmentDbo> fieldDevices = new LinkedHashSet<>();

  @ManyToMany
  @JoinTable(
      name = "road_events_have_towns",
      joinColumns = {@JoinColumn(name = "road_event_id")},
      inverseJoinColumns = {@JoinColumn(name = "town_key", updatable = false, insertable = false)})
  @NotAudited
  private Set<TownDbo> towns = new LinkedHashSet<>();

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
    RoadEventDbo that = (RoadEventDbo) o;
    return getId() != null && Objects.equals(getId(), that.getId());
  }

  @Override
  public final int hashCode() {
    return this instanceof HibernateProxy
        ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
        : getClass().hashCode();
  }

  @PrePersist
  public void prePersist() {
    // In some unidentified scenarios the workTypes can have a reference to a different
    // RoadEventDbo.
    // We run through each and ensure they have the correct
    // association before persistence because it's easier and faster
    // than trying to find the source of this mismatch.
    for (RoadEventWorkTypeDbo workType : this.getWorkTypes()) {
      workType.getRoadEventWorkTypeId().setRoadEvent(this);
    }
  }
}
