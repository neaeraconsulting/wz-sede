package wyo.dot.conadmin.road_sub_event.service;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Direction of travel for the road sub event
 */
public enum CardinalDirectionDto {
  NORTHBOUND("Northbound", "N"),
  SOUTHBOUND("Southbound", "S"),
  EASTBOUND("Eastbound", "E"),
  WESTBOUND("Westbound", "W"),
  BOTH("Both", "B"),
  INNER_LOOP("Inner Loop", "I"),
  OUTER_LOOP("Outer Loop", "O"),
  UNKNOWN("Unknown", "U");

  private final String value;
  private final String shortName;

  CardinalDirectionDto(String value, String shortName) {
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
  public static CardinalDirectionDto fromValue(String value) {
    for (CardinalDirectionDto b : CardinalDirectionDto.values()) {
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
