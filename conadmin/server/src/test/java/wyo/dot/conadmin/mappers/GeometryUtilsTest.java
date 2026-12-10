package wyo.dot.conadmin.mappers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;

class GeometryUtilsTest {

  private final GeometryFactory geometryFactory = new GeometryFactory();

  @Test
  @DisplayName("a straight two-point line returns its midpoint")
  void representativePoint_straightLine_returnsMidpoint() {
    LineString line =
        geometryFactory.createLineString(
            new Coordinate[] {new Coordinate(0, 0), new Coordinate(10, 0)});

    var point = GeometryUtils.representativePoint(line);

    assertThat(point).isNotNull();
    assertThat(point.getX()).isCloseTo(5.0, within(0.0001));
    assertThat(point.getY()).isCloseTo(0.0, within(0.0001));
  }

  @Test
  @DisplayName("a bent line returns a point that actually lies on the line, unlike the centroid")
  void representativePoint_bentLine_liesOnTheLine() {
    // An L-shaped line: (0,0) -> (10,0) -> (10,10). Its centroid falls well off the path
    // (roughly (6.7, 3.3)), inside the "corner" of the L rather than on either segment.
    LineString line =
        geometryFactory.createLineString(
            new Coordinate[] {new Coordinate(0, 0), new Coordinate(10, 0), new Coordinate(10, 10)});

    var point = GeometryUtils.representativePoint(line);
    var centroid = line.getCentroid();

    assertThat(point).isNotNull();
    assertThat(line.distance(point))
        .as("the returned point should lie on the line")
        .isCloseTo(0.0, within(0.0001));
    assertThat(line.distance(centroid))
        .as("sanity check: the raw centroid of this L-shape does NOT lie on the line")
        .isGreaterThan(0.5);
  }

  @Test
  @DisplayName("a bare Point geometry is returned as-is")
  void representativePoint_point_returnsSamePoint() {
    var original = geometryFactory.createPoint(new Coordinate(3, 4));

    var point = GeometryUtils.representativePoint(original);

    assertThat(point).isSameAs(original);
  }

  @Test
  @DisplayName("a geometry with no linear component (a Polygon) falls back to the centroid")
  void representativePoint_polygon_fallsBackToCentroid() {
    var polygon =
        geometryFactory.createPolygon(
            new Coordinate[] {
              new Coordinate(0, 0),
              new Coordinate(10, 0),
              new Coordinate(10, 10),
              new Coordinate(0, 10),
              new Coordinate(0, 0)
            });

    var point = GeometryUtils.representativePoint(polygon);

    assertThat(point).isNotNull();
    assertThat(point.getX()).isCloseTo(polygon.getCentroid().getX(), within(0.0001));
    assertThat(point.getY()).isCloseTo(polygon.getCentroid().getY(), within(0.0001));
  }

  @Test
  @DisplayName("a null or empty geometry returns null")
  void representativePoint_nullOrEmpty_returnsNull() {
    assertThat(GeometryUtils.representativePoint(null)).isNull();

    Geometry empty = geometryFactory.createLineString();
    assertThat(GeometryUtils.representativePoint(empty)).isNull();
  }
}
