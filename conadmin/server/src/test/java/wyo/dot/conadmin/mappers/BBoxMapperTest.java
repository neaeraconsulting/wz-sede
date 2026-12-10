package wyo.dot.conadmin.mappers;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import wyo.dot.conadmin.util.CommonProtoFixtures;

@SpringBootTest(classes = {BBoxMapperImpl.class})
class BBoxMapperTest {

  @Qualifier("BBoxMapperImpl") @Autowired
  private BBoxMapper mapper;

  @Test
  void testProtoToGeo() {
    var boundingBox = CommonProtoFixtures.buildFakeBoundingBox();
    var geoBBox = mapper.protoToGeo(boundingBox);

    assertEquals(4, geoBBox.size(), "The bbox list should contain exactly 4 values.");
    assertEquals(
        boundingBox.getLowerLeft().getLongitude(),
        geoBBox.get(0).doubleValue(),
        "Lower-left longitude should match.");
    assertEquals(
        boundingBox.getLowerLeft().getLatitude(),
        geoBBox.get(1).doubleValue(),
        "Lower-left latitude should match.");
    assertEquals(
        boundingBox.getUpperRight().getLongitude(),
        geoBBox.get(2).doubleValue(),
        "Upper-right longitude should match.");
    assertEquals(
        boundingBox.getUpperRight().getLatitude(),
        geoBBox.get(3).doubleValue(),
        "Upper-right latitude should match.");
  }
}
