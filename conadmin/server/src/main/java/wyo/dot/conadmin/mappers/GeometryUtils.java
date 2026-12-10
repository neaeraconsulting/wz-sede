package wyo.dot.conadmin.mappers;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Lineal;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.linearref.LengthIndexedLine;

/**
 * Small JTS geometry helpers shared across the domain model and mapping layers.
 */
public final class GeometryUtils {

  private GeometryUtils() {}

  /**
   * Returns a point at the midpoint (by path length) of the given geometry's line work.
   *
   * <p>Unlike {@link Geometry#getCentroid()}, which returns the geometric center of mass of the
   * geometry's coordinates, this guarantees a point that actually lies on the line string. This
   * matters for bent or curved road segments (e.g. an L-shaped or looping closure), where the
   * centroid can fall well off the road entirely.
   *
   * <p>Falls back to the centroid for geometries with no linear component (e.g. a bare Point or a
   * Polygon), and returns the point itself when the geometry already is one.
   */
  public static Point representativePoint(Geometry geometry) {
    if (geometry == null || geometry.isEmpty()) {
      return null;
    }
    if (geometry instanceof Point point) {
      return point;
    }
    // If it's not a line string or strings, use centroid
    if (!(geometry instanceof Lineal)) {
      return geometry.getCentroid();
    }

    var lengthIndexedLine = new LengthIndexedLine(geometry);
    double midIndex = (lengthIndexedLine.getStartIndex() + lengthIndexedLine.getEndIndex()) / 2.0;
    var coordinate = lengthIndexedLine.extractPoint(midIndex);
    return geometry.getFactory().createPoint(coordinate);
  }
}
