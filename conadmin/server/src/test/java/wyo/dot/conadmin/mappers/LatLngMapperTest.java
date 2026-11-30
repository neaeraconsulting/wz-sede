package wyo.dot.conadmin.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import wyo.dot.conadmin.geo.GeoJSONPoint;
import wyo.dot.conadmin.util.CommonProtoFixtures;
import wyo.dot.conadmin.util.GeoFixtures;

@SpringBootTest(classes = {LatLngMapperImpl.class})
class LatLngMapperTest {

  @Qualifier("latLngMapperImpl") @Autowired
  private LatLngMapper mapper;

  @Test
  void testGeoCoordinatesToLatLng() {
    GeoJSONPoint point = GeoFixtures.buildFakePoint();
    var latLng = mapper.geoCoordinatesToLatLng(point.getCoordinates());
    assertEquals(point.getCoordinates().getFirst().doubleValue(), latLng.getLatitude());
    assertEquals(point.getCoordinates().getLast().doubleValue(), latLng.getLongitude());
  }

  @Test
  void latLngToGeoCoordinates() {
    var latLng = CommonProtoFixtures.buildFakePointGeometry().getCoordinates();
    var geoCoordinates = mapper.latLngToGeoCoordinates(latLng);
    assertEquals(geoCoordinates.getFirst().doubleValue(), latLng.getLatitude());
    assertEquals(geoCoordinates.getLast().doubleValue(), latLng.getLongitude());
  }
}
