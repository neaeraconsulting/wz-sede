package wyo.dot.conadmin.field_device;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.locationtech.jts.geom.Point;

@Getter
@Setter
@Entity
@Table(name = "field_devices", schema = "conadmin")
public class FieldDeviceDbo {
  @Id
  @Column(name = "id", nullable = false)
  private String id;

  @Column(name = "serial_number", nullable = false)
  private String serialNumber;

  @Column(name = "make", nullable = false)
  private String make;

  @Column(name = "model", nullable = false)
  private String model;

  @Column(name = "firmware_version", nullable = true)
  private String firmwareVersion;

  // Note: a point can have a bbox according to the wzdx spec we're basing our data off of. We
  // haven't found a use case
  // for a bbox for a Point, so we intentionally only store and work with the Point
  // ref:
  // https://github.com/usdot-jpo-ode/wzdx/blob/be5a8001b03c057bd84cb326fd0a452a7047aec2/spec-content/objects/FieldDeviceFeature.md?plain=1#L13
  @Column(name = "geoJSON", nullable = false, columnDefinition = "geometry(Point, 4326)")
  private Point geoJSON;

  @Column(name = "name", nullable = false)
  @Size(min = 1, max = 255) private String name;

  @Column(name = "status", nullable = false)
  @Enumerated(EnumType.STRING)
  @JdbcType(value = PostgreSQLEnumJdbcType.class)
  private FieldDeviceStatus status;

  @Column(name = "type", nullable = false)
  @Enumerated(EnumType.STRING)
  @JdbcType(value = PostgreSQLEnumJdbcType.class)
  private FieldDeviceType type;

  @Column(name = "created_at", updatable = false)
  @CreationTimestamp
  private Instant createdAt;

  @Column(name = "last_updated_at")
  @UpdateTimestamp
  private Instant lastUpdatedAt;

  public enum FieldDeviceStatus {
    UNKNOWN,
    OK,
    WARNING,
    ERROR,
    OFFLINE,
    INACTIVE
  }

  public enum FieldDeviceType {
    UNKNOWN,
    ARROW_BOARD,
    CAMERA,
    DYNAMIC_MESSAGE_SIGN,
    FLASHING_BEACON,
    HYBRID_SIGN,
    LOCATION_MARKER,
    TRAFFIC_SENSOR,
    TRAFFIC_SIGNAL,
    MOBILE_VEHICLE,
    FIELD_WORKER
  }
}
