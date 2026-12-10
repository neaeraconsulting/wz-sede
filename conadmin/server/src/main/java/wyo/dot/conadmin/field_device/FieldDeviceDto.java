package wyo.dot.conadmin.field_device;

import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.Instant;
import wyo.dot.conadmin.geo.GeoJSONPoint;

/**
 * JPA Buddy Generated DTO for {@link FieldDeviceDbo}
 */
public record FieldDeviceDto(
    String id,
    String serialNumber,
    String make,
    String model,
    String firmwareVersion,
    GeoJSONPoint geoJSON,
    @Size(min = 1, max = 255) String name,
    FieldDeviceDbo.FieldDeviceStatus status,
    FieldDeviceDbo.FieldDeviceType type,
    Instant createdAt,
    Instant lastUpdatedAt)
    implements Serializable {}
