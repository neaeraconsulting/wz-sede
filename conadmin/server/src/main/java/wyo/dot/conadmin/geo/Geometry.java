package wyo.dot.conadmin.geo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
    description = "GeoJSON Geometry Object",
    oneOf = {
      GeoJSONPoint.class,
      GeoJSONLineString.class,
      GeoJSONPolygon.class,
      GeoJSONMultiPoint.class,
      GeoJSONMultiLineString.class,
      GeoJSONMultiPolygon.class
    })
public interface Geometry {}
