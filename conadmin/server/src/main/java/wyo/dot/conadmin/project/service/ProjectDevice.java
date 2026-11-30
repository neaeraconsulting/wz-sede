package wyo.dot.conadmin.project.service;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Data
public class ProjectDevice {

  /**
   * The current status of the device
   */
  public enum StatusEnum {
    OK("OK"),

    WARNING("WARNING"),

    ERROR("ERROR"),

    UNKNOWN("UNKNOWN");

    private String value;

    StatusEnum(String value) {
      this.value = value;
    }

    @JsonValue
    public String getValue() {
      return value;
    }

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    @JsonCreator
    public static StatusEnum fromValue(String value) {
      for (StatusEnum b : StatusEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }
  }

  @NotNull @Schema(
      name = "status",
      example = "OK",
      description = "The current status of the device",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("status")
  private StatusEnum status;

  /**
   * Gets or Sets deviceType
   */
  public enum DeviceTypeEnum {
    ARROW_BOARD("ARROW_BOARD"),

    CAMERA("CAMERA"),

    DYNAMIC_MESSAGE_SIGN("DYNAMIC_MESSAGE_SIGN"),

    FLASHING_BEACON("FLASHING_BEACON"),

    HYBRID_SIGN("HYBRID_SIGN"),

    LOCATION_MARKER("LOCATION_MARKER"),

    TRAFFIC_SENSOR("TRAFFIC_SENSOR"),

    TRAFFIC_SIGNAL("TRAFFIC_SIGNAL");

    private String value;

    DeviceTypeEnum(String value) {
      this.value = value;
    }

    @JsonValue
    public String getValue() {
      return value;
    }

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    @JsonCreator
    public static DeviceTypeEnum fromValue(String value) {
      for (DeviceTypeEnum b : DeviceTypeEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }
  }

  @NotNull @Schema(name = "deviceType", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("deviceType")
  private DeviceTypeEnum deviceType;

  @Valid @Schema(
      name = "lastConnectedAt",
      accessMode = Schema.AccessMode.READ_ONLY,
      example = "2021-12-31T23:59:59Z",
      description = "The last time the device was connected.",
      requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("lastConnectedAt")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime lastConnectedAt;

  @Schema(
      name = "id",
      accessMode = Schema.AccessMode.READ_ONLY,
      example = "1001",
      description = "Unique identifier for the resource.",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id")
  private Integer id;

  @Valid @Schema(
      name = "createdAt",
      accessMode = Schema.AccessMode.READ_ONLY,
      example = "2021-12-31T23:59:59Z",
      description = "A standardized datetime representation created and managed server-side.",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("createdAt")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime createdAt;

  @Valid @Schema(
      name = "updatedAt",
      accessMode = Schema.AccessMode.READ_ONLY,
      example = "2021-12-31T23:59:59Z",
      description = "A standardized datetime representation created and managed server-side.",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("updatedAt")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime updatedAt;
}
