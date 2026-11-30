package wyo.dot.conadmin.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.PrecisionModel;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.locationtech.jts.precision.GeometryPrecisionReducer;

public final class GeoTestAssertions {
  private static final ObjectMapper MAPPER = new ObjectMapper();
  private static final GeoJsonReader GEOJSON_READER = new GeoJsonReader();

  private GeoTestAssertions() {}

  /** Default: 6 decimal places and 2e-6 tolerance. */
  public static void assertGeometryEquals(
      wyo.dot.conadmin.geo.Geometry expected, wyo.dot.conadmin.geo.Geometry actual) {
    assertGeometryEquals(expected, actual, 6, 2e-6);
  }

  public static void assertGeometryEquals(
      wyo.dot.conadmin.geo.Geometry expected,
      wyo.dot.conadmin.geo.Geometry actual,
      int decimalScale,
      double tolerance) {
    Geometry expectedGeo = toJts(expected);
    Geometry actualGeo = toJts(actual);

    // reduce precision
    var grid = new PrecisionModel(Math.pow(10, decimalScale));
    expectedGeo = GeometryPrecisionReducer.reduce(expectedGeo, grid);
    actualGeo = GeometryPrecisionReducer.reduce(actualGeo, grid);

    boolean equal = actualGeo.equalsExact(expectedGeo, tolerance);
    if (!equal) {
      String msg =
          String.format(
              "Geometries differ.%nExpected(%s): %s%nActual(%s):   %s",
              expectedGeo.getGeometryType(),
              expectedGeo.toText(),
              actualGeo.getGeometryType(),
              actualGeo.toText());
      throw new AssertionError(msg);
    }
  }

  // Convert a wyo.dot.conadmin.geo.Geometry to a JTS Geometry
  private static Geometry toJts(wyo.dot.conadmin.geo.Geometry g) {
    try {
      String json = MAPPER.writeValueAsString(g);
      return GEOJSON_READER.read(json);
    } catch (JsonProcessingException | ParseException ex) {
      throw new AssertionError("Failed to convert Geometry to JTS: " + ex.getMessage(), ex);
    }
  }
}
