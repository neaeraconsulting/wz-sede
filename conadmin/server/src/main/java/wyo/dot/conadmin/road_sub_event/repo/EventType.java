package wyo.dot.conadmin.road_sub_event.repo;

/**
 * Enum representing the type of road event or road section.
 * It maps various types of road classifications such as highways,
 * county roads, LRS, and city streets to a specific value.
 */
public enum EventType {
  HIGHWAY("H"),
  COUNTY_ROAD("R"),
  LRS("L"),
  CITY_STREET("S");

  private String value;

  EventType(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

  @Override
  public String toString() {
    return String.valueOf(value);
  }

  public static EventType fromValue(String value) {
    for (EventType b : EventType.values()) {
      if (b.value.equals(value) || b.name().equals(value)) {
        return b;
      }
    }
    throw new IllegalArgumentException("Unexpected value '" + value + "'");
  }
}
