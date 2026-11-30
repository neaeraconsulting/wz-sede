package wyo.dot.conadmin.road_sub_event.repo;

public enum SurfaceType {
  /**
   * Surface type:
   * P = paved
   * G = gravel
   * D = dirt
   * M = milled
   */
  PAVED("P"),
  GRAVEL("G"),
  DIRT("D"),
  MILLED("M");

  private final String value;

  SurfaceType(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return this.value;
  }

  public String getValue() {
    return value;
  }

  public static SurfaceType fromValue(String value) {
    for (SurfaceType b : SurfaceType.values()) {
      if (b.value.equals(value) || b.name().equals(value)) {
        return b;
      }
    }
    throw new IllegalArgumentException("Unexpected value '" + value + "'");
  }
}
