package wyo.dot.conadmin.road_sub_event.repo;

public enum CardinalDirection {
  NORTH("N"),
  EAST("E"),
  SOUTH("S"),
  WEST("W"),
  BOTH("B"),
  INNER_LOOP("I"),
  OUTER_LOOP("O"),
  UNKNOWN("U");

  private final String value;

  CardinalDirection(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return this.value;
  }

  public static CardinalDirection fromValue(String value) {
    for (CardinalDirection b : CardinalDirection.values()) {
      if (b.value.equals(value)) {
        return b;
      }
    }
    throw new IllegalArgumentException("Unexpected value '" + value + "'");
  }
}
