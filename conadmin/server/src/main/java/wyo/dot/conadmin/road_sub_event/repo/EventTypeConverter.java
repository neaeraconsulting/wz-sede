package wyo.dot.conadmin.road_sub_event.repo;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class EventTypeConverter implements AttributeConverter<EventType, String> {
  @Override
  public String convertToDatabaseColumn(EventType eventType) {
    if (eventType == null) {
      return null;
    }
    return eventType.getValue();
  }

  @Override
  public EventType convertToEntityAttribute(String dbData) {
    if (dbData == null) {
      return null;
    }
    return EventType.fromValue(dbData);
  }
}
