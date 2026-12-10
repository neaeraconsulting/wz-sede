package wyo.dot.conadmin.mappers;

import com.google.type.LatLng;
import java.math.BigDecimal;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface LatLngMapper {
  default LatLng geoCoordinatesToLatLng(List<BigDecimal> geoCoordinates) {
    return LatLng.newBuilder()
        .setLatitude(geoCoordinates.get(0).doubleValue())
        .setLongitude(geoCoordinates.get(1).doubleValue())
        .build();
  }

  default List<BigDecimal> latLngToGeoCoordinates(LatLng latLng) {
    return List.of(
        BigDecimal.valueOf(latLng.getLatitude()), BigDecimal.valueOf(latLng.getLongitude()));
  }
}
