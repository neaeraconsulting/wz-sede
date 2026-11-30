package wyo.dot.conadmin.geo;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.EXISTING_PROPERTY,
    property = "type",
    visible = true)
@JsonSubTypes({
  @JsonSubTypes.Type(value = GeoJSONPoint.class, name = "Point"),
  @JsonSubTypes.Type(value = GeoJSONLineString.class, name = "LineString"),
  @JsonSubTypes.Type(value = GeoJSONPolygon.class, name = "Polygon"),
  @JsonSubTypes.Type(value = GeoJSONMultiPoint.class, name = "MultiPoint"),
  @JsonSubTypes.Type(value = GeoJSONMultiLineString.class, name = "MultiLineString"),
  @JsonSubTypes.Type(value = GeoJSONMultiPolygon.class, name = "MultiPolygon")
})
public abstract class GeometryJacksonMixin {}
