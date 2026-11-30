package wyo.dot.conadmin.project.service;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * The current status of the project
 */
public enum ProjectStatusDto {
  ACTIVE("ACTIVE", "A"),

  SUSPENDED("SUSPENDED", "S");

  private final String value;
  private final String shortName;

  ProjectStatusDto(String value, String shortName) {
    this.value = value;
    this.shortName = shortName;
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
  public static ProjectStatusDto fromValue(String value) {
    for (ProjectStatusDto b : ProjectStatusDto.values()) {
      if (b.value.equals(value) || b.shortName.equals(value)) {
        return b;
      }
    }
    throw new IllegalArgumentException("Unexpected value '" + value + "'");
  }

  @JsonIgnore
  public String getShortName() {
    return shortName;
  }
}
