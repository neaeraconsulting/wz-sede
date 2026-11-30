package wyo.dot.conadmin.mappers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public abstract class BBoxMapper {
  List<BigDecimal> protoToGeo(wyo.dot.protobuf.BoundingBox boundingBox) {
    List<BigDecimal> bbox = new ArrayList<>();
    var lowerLeft = boundingBox.getLowerLeft();
    var upperRight = boundingBox.getUpperRight();

    bbox.add(BigDecimal.valueOf(lowerLeft.getLongitude()));
    bbox.add(BigDecimal.valueOf(lowerLeft.getLatitude()));
    bbox.add(BigDecimal.valueOf(upperRight.getLongitude()));
    bbox.add(BigDecimal.valueOf(upperRight.getLatitude()));

    return bbox;
  }
}
