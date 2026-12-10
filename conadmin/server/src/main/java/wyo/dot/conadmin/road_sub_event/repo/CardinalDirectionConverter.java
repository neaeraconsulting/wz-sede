package wyo.dot.conadmin.road_sub_event.repo;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class CardinalDirectionConverter implements AttributeConverter<CardinalDirection, String> {
  @Override
  public String convertToDatabaseColumn(CardinalDirection attribute) {
    if (attribute == null) {
      return null;
    }
    return attribute.toString();
  }

  @Override
  public CardinalDirection convertToEntityAttribute(String dbData) {
    if (dbData == null) {
      return null;
    }
    return CardinalDirection.fromValue(dbData);
  }
}
