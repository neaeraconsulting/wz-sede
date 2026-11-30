package wyo.dot.conadmin.field_device;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import wyo.dot.conadmin.geo.GeoJSONPoint;

/**
 * JPA Buddy Generated DTO for {@link FieldDeviceDbo}
 */
public record FieldDeviceUpdateDto(
    @NotBlank(message = "serialNumber cannot be blank") String serialNumber,
    @NotBlank(message = "make cannot be blank") String make,
    @NotBlank(message = "model cannot be blank") String model,
    @NotBlank(message = "firmwareVersion cannot be blank") String firmwareVersion,
    @NotNull(message = "geoJSON cannot be null") GeoJSONPoint geoJSON,
    @Size(message = "name must be between 1 and 255 characters", min = 1, max = 255) String name,
    @NotNull FieldDeviceDbo.FieldDeviceStatus status,
    @NotNull FieldDeviceDbo.FieldDeviceType type)
    implements Serializable {}
