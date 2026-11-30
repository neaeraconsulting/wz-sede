package wyo.dot.conadmin.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.datafaker.Faker;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import wyo.dot.conadmin.geo.GeoJSONLineString;
import wyo.dot.conadmin.geo.GeoJSONLineString.TypeEnum;
import wyo.dot.conadmin.geo.GeoJSONPoint;

public class GeoFixtures {
  private static final Faker faker = new Faker();

  public static GeoJSONPoint buildFakePoint() {
    GeoJSONPoint point = new GeoJSONPoint();

    BigDecimal longitude = buildFakeLon();
    BigDecimal latitude = buildFakeLat();

    point.setCoordinates(Arrays.asList(longitude, latitude));

    return point;
  }

  public static Point buildFakeJTSPoint() {
    BigDecimal longitude = buildFakeLon();
    BigDecimal latitude = buildFakeLat();

    GeometryFactory factory = new GeometryFactory();
    Coordinate coord = new Coordinate(longitude.doubleValue(), latitude.doubleValue());

    return factory.createPoint(coord);
  }

  public static Geometry buildFakeGeometry() {
    GeometryFactory factory = new GeometryFactory();
    int geometryType = faker.number().numberBetween(0, 3);

    switch (geometryType) {
      case 0 -> {
        return buildFakeJTSPoint();
      }
      case 1 -> {
        return buildFakeLineString(factory);
      }
      default -> {
        return buildFakePolygon(factory);
      }
    }
  }

  public static Polygon buildFakePolygon(GeometryFactory factory) {
    // Polygon
    List<Coordinate> coordinates = new ArrayList<>();
    BigDecimal baseLat = buildFakeLat();
    BigDecimal baseLon = buildFakeLon();
    coordinates.add(new Coordinate(baseLon.doubleValue(), baseLat.doubleValue()));
    coordinates.add(
        new Coordinate(baseLon.add(BigDecimal.valueOf(0.1)).doubleValue(), baseLat.doubleValue()));
    coordinates.add(
        new Coordinate(
            baseLon.add(BigDecimal.valueOf(0.1)).doubleValue(),
            baseLat.add(BigDecimal.valueOf(0.1)).doubleValue()));
    coordinates.add(
        new Coordinate(baseLon.doubleValue(), baseLat.add(BigDecimal.valueOf(0.1)).doubleValue()));
    coordinates.add(new Coordinate(baseLon.doubleValue(), baseLat.doubleValue())); // Close the ring
    return factory.createPolygon(coordinates.toArray(new Coordinate[0]));
  }

  public static LineString buildFakeLineString(GeometryFactory factory) {
    // LineString
    List<Coordinate> coordinates = new ArrayList<>();
    BigDecimal baseLat = buildFakeLat();
    BigDecimal baseLon = buildFakeLon();
    coordinates.add(new Coordinate(baseLon.doubleValue(), baseLat.doubleValue()));

    BigDecimal curLat = baseLat;
    BigDecimal curLon = baseLon;
    for (int i = 0; i < faker.number().numberBetween(2, 10); i++) {
      BigDecimal nextLat = curLat.add(BigDecimal.valueOf(faker.number().numberBetween(0.01, 0.1)));
      BigDecimal nextLon = curLon.add(BigDecimal.valueOf(faker.number().numberBetween(0.01, 0.1)));
      coordinates.add(new Coordinate(nextLon.doubleValue(), nextLat.doubleValue()));
      curLat = nextLat;
      curLon = nextLon;
    }
    return factory.createLineString(coordinates.toArray(new Coordinate[0]));
  }

  public static GeoJSONLineString buildFakeLineString() {
    GeoJSONLineString lineString = new GeoJSONLineString();
    List<List<BigDecimal>> coordinates = new ArrayList<>();

    BigDecimal baseLat = buildFakeLat();
    BigDecimal baseLon = buildFakeLon();
    coordinates.add(List.of(baseLon, baseLat));

    BigDecimal curLat = baseLat;
    BigDecimal curLon = baseLon;
    for (int i = 0; i < faker.number().numberBetween(1, 31); i++) {
      BigDecimal nextLat = curLat.add(BigDecimal.valueOf(faker.number().numberBetween(0.01, 0.1)));
      BigDecimal nextLon = curLon.add(BigDecimal.valueOf(faker.number().numberBetween(0.01, 0.1)));

      coordinates.add(List.of(nextLon, nextLat));

      curLat = nextLat;
      curLon = nextLon;
    }

    lineString.setType(TypeEnum.LINESTRING);
    lineString.setCoordinates(coordinates);
    // set bbox using first lat/long and last lat/long in coordinates
    lineString.setBbox(Arrays.asList(baseLon, baseLat, curLon, curLat));

    return lineString;
  }

  public static BigDecimal buildFakeLat() {
    // Latitude: -90 to 90
    return BigDecimal.valueOf(faker.number().randomDouble(6, -90, 90));
  }

  public static BigDecimal buildFakeLon() {
    // Longitude: -180 to 180
    return BigDecimal.valueOf(faker.number().randomDouble(6, -180, 180));
  }
}
