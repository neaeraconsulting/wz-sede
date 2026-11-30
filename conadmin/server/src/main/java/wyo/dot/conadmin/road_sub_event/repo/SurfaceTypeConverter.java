package wyo.dot.conadmin.road_sub_event.repo;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Converter
public class SurfaceTypeConverter implements AttributeConverter<List<SurfaceType>, String> {
  @Override
  public String convertToDatabaseColumn(List<SurfaceType> surfaceType) {
    if (surfaceType == null) {
      return null;
    }
    if (surfaceType.isEmpty()) {
      return "";
    }
    var stringBuilder = new StringBuilder();
    for (SurfaceType type : surfaceType) {
      stringBuilder.append(type.getValue());
    }
    return stringBuilder.toString();
  }

  @Override
  public List<SurfaceType> convertToEntityAttribute(String dbData) {
    if (dbData == null) {
      return new ArrayList<>();
    }
    if (dbData.isEmpty()) {
      return new ArrayList<>();
    }
    var split = dbData.toCharArray();
    var types = new ArrayList<SurfaceType>();

    for (char c : split) {
      try {
        var type = SurfaceType.fromValue(String.valueOf(c));
        types.add(type);
      } catch (IllegalArgumentException e) {
        log.warn("Invalid surface type: {}", c);
      }
    }
    return types;
  }
}
