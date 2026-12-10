package wyo.dot.conadmin.mappers;

import static org.junit.jupiter.api.Assertions.*;
import static wyo.dot.conadmin.geo.GeoJSONPoint.TypeEnum.POINT;

import org.junit.jupiter.api.Test;
import wyo.dot.conadmin.util.CommonProtoFixtures;
import wyo.dot.conadmin.util.GeoFixtures;

class GeometryMapperTest {

  private final GeometryMapper geometryMapper = new GeometryMapperImpl();

  @Test
  void toPointFromProto() {
    var protoPoint = CommonProtoFixtures.buildFakePointGeometry();
    var mapped = geometryMapper.toPointFromProto(protoPoint);
    assertEquals(
        protoPoint.getCoordinates().getLatitude(), mapped.getY(), "Latitude should match.");
    assertEquals(
        protoPoint.getCoordinates().getLongitude(), mapped.getX(), "Longitude should match.");
    assertEquals("Point", mapped.getGeometryType(), "Geometry type should match.");
  }

  @Test
  void toGeoJSONPoint() {
    var point = GeoFixtures.buildFakeJTSPoint();
    var mapped = geometryMapper.toGeoJSONPoint(point);
    assertEquals(
        point.getY(), mapped.getCoordinates().getLast().doubleValue(), "Latitude should match.");
    assertEquals(
        point.getX(), mapped.getCoordinates().getFirst().doubleValue(), "Longitude should match.");
    assertEquals(POINT, mapped.getType(), "Geometry type should match.");
  }

  @Test
  void toPointFromGeoJSON() {
    var geoJSONPoint = GeoFixtures.buildFakePoint();
    var mapped = geometryMapper.toPointFromGeoJSON(geoJSONPoint);
    assertEquals(
        geoJSONPoint.getCoordinates().getLast().doubleValue(),
        mapped.getY(),
        "Latitude should match.");
    assertEquals(
        geoJSONPoint.getCoordinates().getFirst().doubleValue(),
        mapped.getX(),
        "Longitude should match.");
    assertEquals("Point", mapped.getGeometryType(), "Geometry type should match.");
  }
}
