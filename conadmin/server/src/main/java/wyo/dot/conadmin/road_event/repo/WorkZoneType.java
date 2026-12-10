package wyo.dot.conadmin.road_event.repo;

/**
 * Work zone type enumeration defining the nature of the work zone.
 */
public enum WorkZoneType {
  STATIC, // Fixed location work zone
  MOVING, // Mobile work zone that moves along the road
  PLANNED_MOVING_AREA, // Pre-planned moving work zone area
  UNKNOWN // Status unknown
}
