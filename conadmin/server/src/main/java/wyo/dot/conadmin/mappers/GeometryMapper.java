package wyo.dot.conadmin.mappers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.type.LatLng;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.locationtech.jts.io.geojson.GeoJsonWriter;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import wyo.dot.conadmin.geo.GeoJSONLineString;
import wyo.dot.conadmin.geo.GeoJSONMultiLineString;
import wyo.dot.conadmin.geo.GeoJSONMultiPoint;
import wyo.dot.conadmin.geo.GeoJSONMultiPolygon;
import wyo.dot.conadmin.geo.GeoJSONPoint;
import wyo.dot.conadmin.geo.GeoJSONPolygon;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.protobuf.*;

@Mapper
public abstract class GeometryMapper {
  private static final GeoJsonWriter WRITER = new GeoJsonWriter();
  private static final GeoJsonReader READER = new GeoJsonReader();
  private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();

  @Autowired protected ObjectMapper mapper;

  Point toPointFromProto(PointGeometry pointGeometry) {
    var coords = pointGeometry.getCoordinates();
    var coordinate = new Coordinate(coords.getLongitude(), coords.getLatitude());
    return GEOMETRY_FACTORY.createPoint(coordinate);
  }

  GeoJSONPoint toGeoJSONPoint(Point point) {
    return new GeoJSONPoint(
        GeoJSONPoint.TypeEnum.POINT,
        List.of(BigDecimal.valueOf(point.getX()), BigDecimal.valueOf(point.getY())));
  }

  Point toPointFromGeoJSON(GeoJSONPoint geoJSONPoint) {
    var coords = geoJSONPoint.getCoordinates();
    var coordinate = new Coordinate(coords.get(0).doubleValue(), coords.get(1).doubleValue());
    return GEOMETRY_FACTORY.createPoint(coordinate);
  }

  public wyo.dot.conadmin.geo.Geometry protoToGeoJson(RoadEvent roadEvent) {
    if (roadEvent == null) return null;
    Geometry geom = roadEventGeometryToJTSGeometry(roadEvent);
    return geometryToGeoJsonPojo(geom);
  }

  @Named("geometryToGeoJsonPojo")
  public wyo.dot.conadmin.geo.Geometry geometryToGeoJsonPojo(Geometry geom) {
    if (geom == null) return null;
    try {
      String json = WRITER.write(geom);
      return mapper.readValue(json, wyo.dot.conadmin.geo.Geometry.class);
    } catch (IOException e) {
      throw new RuntimeException("Failed JTS to GeoJSON conversion", e);
    }
  }

  @Named("geometryToGeoJSONPolygon")
  public wyo.dot.conadmin.geo.GeoJSONPolygon geometryToGeoJSONPolygon(Polygon polygon) {
    if (polygon == null) return null;
    try {
      String json = WRITER.write(polygon);
      return mapper.readValue(json, wyo.dot.conadmin.geo.GeoJSONPolygon.class);
    } catch (IOException e) {
      throw new RuntimeException("Failed JTS to GeoJSON conversion", e);
    }
  }

  @Named("geoJsonPojoToGeometry")
  public Geometry geoJsonPojoToGeometry(wyo.dot.conadmin.geo.Geometry pojo) throws ParseException {
    if (pojo == null) return null;
    try {
      String json = mapper.writeValueAsString(pojo);
      return READER.read(json);
    } catch (IOException e) {
      throw new RuntimeException("Failed GeoJSON to JTS conversion", e);
    }
  }

  @Named("getGeoJsonStartLon")
  public BigDecimal getGeoJsonStartLon(wyo.dot.conadmin.geo.Geometry pojo) {
    return switch (pojo) {
      case null -> null;
      case GeoJSONPoint point -> point.getCoordinates().getFirst();
      case GeoJSONLineString lineString -> lineString.getCoordinates().getFirst().getFirst();
      case GeoJSONPolygon polygon -> polygon.getCoordinates().getFirst().getFirst().getFirst();
      case GeoJSONMultiPoint multiPoint -> multiPoint.getCoordinates().getFirst().getFirst();
      case GeoJSONMultiLineString multiLineString ->
          multiLineString.getCoordinates().getFirst().getFirst().getFirst();
      case GeoJSONMultiPolygon multiPolygon ->
          multiPolygon.getCoordinates().getFirst().getFirst().getFirst().getFirst();
      default ->
          throw new IllegalArgumentException(
              "Unsupported geometry type: " + pojo.getClass().getSimpleName());
    };
  }

  @Named("getGeoJsonStartLat")
  public BigDecimal getGeoJsonStartLat(wyo.dot.conadmin.geo.Geometry pojo) {
    return switch (pojo) {
      case null -> null;
      case GeoJSONPoint point -> point.getCoordinates().getLast();
      case GeoJSONLineString lineString -> lineString.getCoordinates().getFirst().getLast();
      case GeoJSONPolygon polygon -> polygon.getCoordinates().getFirst().getFirst().getLast();
      case GeoJSONMultiPoint multiPoint -> multiPoint.getCoordinates().getFirst().getLast();
      case GeoJSONMultiLineString multiLineString ->
          multiLineString.getCoordinates().getFirst().getFirst().getLast();
      case GeoJSONMultiPolygon multiPolygon ->
          multiPolygon.getCoordinates().getFirst().getFirst().getFirst().getLast();
      default ->
          throw new IllegalArgumentException(
              "Unsupported geometry type: " + pojo.getClass().getSimpleName());
    };
  }

  @Named("getGeoJsonEndLon")
  public BigDecimal getGeoJsonEndLon(wyo.dot.conadmin.geo.Geometry pojo) {
    return switch (pojo) {
      case null -> null;
      case GeoJSONPoint point -> point.getCoordinates().getFirst(); // Points have same start/end
      case GeoJSONLineString lineString -> lineString.getCoordinates().getLast().getFirst();
      case GeoJSONPolygon polygon -> polygon.getCoordinates().getFirst().getLast().getFirst();
      case GeoJSONMultiPoint multiPoint -> multiPoint.getCoordinates().getLast().getFirst();
      case GeoJSONMultiLineString multiLineString ->
          multiLineString.getCoordinates().getFirst().getLast().getFirst();
      case GeoJSONMultiPolygon multiPolygon ->
          multiPolygon.getCoordinates().getFirst().getFirst().getLast().getFirst();
      default ->
          throw new IllegalArgumentException(
              "Unsupported geometry type: " + pojo.getClass().getSimpleName());
    };
  }

  @Named("getGeoJsonEndLat")
  public BigDecimal getGeoJsonEndLat(wyo.dot.conadmin.geo.Geometry pojo) {
    return switch (pojo) {
      case null -> null;
      case GeoJSONPoint point -> point.getCoordinates().getLast(); // Points have same start/end
      case GeoJSONLineString lineString -> lineString.getCoordinates().getLast().getLast();
      case GeoJSONPolygon polygon -> polygon.getCoordinates().getFirst().getLast().getLast();
      case GeoJSONMultiPoint multiPoint -> multiPoint.getCoordinates().getLast().getLast();
      case GeoJSONMultiLineString multiLineString ->
          multiLineString.getCoordinates().getFirst().getLast().getLast();
      case GeoJSONMultiPolygon multiPolygon ->
          multiPolygon.getCoordinates().getFirst().getFirst().getLast().getLast();
      default ->
          throw new IllegalArgumentException(
              "Unsupported geometry type: " + pojo.getClass().getSimpleName());
    };
  }

  @Named("roadSubEventToStartLong")
  public BigDecimal roadSubEventToStartLong(RoadSubEvent roadSubEvent) {
    if (roadSubEvent == null) return null;
    return switch (roadSubEvent.getGeometryCase()) {
      case POINT -> BigDecimal.valueOf(roadSubEvent.getPoint().getCoordinates().getLongitude());
      case LINE_STRING -> {
        var coords = roadSubEvent.getLineString().getCoordinates().getCoordinatesList();
        yield coords.isEmpty() ? null : BigDecimal.valueOf(coords.getFirst().getLongitude());
      }
      case POLYGON -> {
        var coords = roadSubEvent.getPolygon().getCoordinates().getCoordinatesList();
        yield coords.isEmpty() ? null : BigDecimal.valueOf(coords.getFirst().getLongitude());
      }
      case GEOMETRY_NOT_SET -> null;
      default ->
          throw new IllegalArgumentException(
              "Unsupported geometry type: " + roadSubEvent.getGeometryCase());
    };
  }

  @Named("roadSubEventToStartLat")
  public BigDecimal roadSubEventToStartLat(RoadSubEvent roadSubEvent) {
    if (roadSubEvent == null) return null;
    return switch (roadSubEvent.getGeometryCase()) {
      case POINT -> BigDecimal.valueOf(roadSubEvent.getPoint().getCoordinates().getLatitude());
      case LINE_STRING -> {
        var coords = roadSubEvent.getLineString().getCoordinates().getCoordinatesList();
        yield coords.isEmpty() ? null : BigDecimal.valueOf(coords.getFirst().getLatitude());
      }
      case POLYGON -> {
        var coords = roadSubEvent.getPolygon().getCoordinates().getCoordinatesList();
        yield coords.isEmpty() ? null : BigDecimal.valueOf(coords.getFirst().getLatitude());
      }
      case GEOMETRY_NOT_SET -> null;
      default ->
          throw new IllegalArgumentException(
              "Unsupported geometry type: " + roadSubEvent.getGeometryCase());
    };
  }

  @Named("roadSubEventToEndLong")
  public BigDecimal roadSubEventToEndLong(RoadSubEvent roadSubEvent) {
    if (roadSubEvent == null) return null;
    return switch (roadSubEvent.getGeometryCase()) {
      case POINT ->
          BigDecimal.valueOf(
              roadSubEvent
                  .getPoint()
                  .getCoordinates()
                  .getLongitude()); // Points have same start/end
      case LINE_STRING -> {
        var coords = roadSubEvent.getLineString().getCoordinates().getCoordinatesList();
        yield coords.isEmpty() ? null : BigDecimal.valueOf(coords.getLast().getLongitude());
      }
      case POLYGON -> {
        var coords = roadSubEvent.getPolygon().getCoordinates().getCoordinatesList();
        yield coords.isEmpty() ? null : BigDecimal.valueOf(coords.getLast().getLongitude());
      }
      case GEOMETRY_NOT_SET -> null;
      default ->
          throw new IllegalArgumentException(
              "Unsupported geometry type: " + roadSubEvent.getGeometryCase());
    };
  }

  @Named("roadSubEventToEndLat")
  public BigDecimal roadSubEventToEndLat(RoadSubEvent roadSubEvent) {
    if (roadSubEvent == null) return null;
    return switch (roadSubEvent.getGeometryCase()) {
      case POINT ->
          BigDecimal.valueOf(
              roadSubEvent.getPoint().getCoordinates().getLatitude()); // Points have same start/end
      case LINE_STRING -> {
        var coords = roadSubEvent.getLineString().getCoordinates().getCoordinatesList();
        yield coords.isEmpty() ? null : BigDecimal.valueOf(coords.getLast().getLatitude());
      }
      case POLYGON -> {
        var coords = roadSubEvent.getPolygon().getCoordinates().getCoordinatesList();
        yield coords.isEmpty() ? null : BigDecimal.valueOf(coords.getLast().getLatitude());
      }
      case GEOMETRY_NOT_SET -> null;
      default ->
          throw new IllegalArgumentException(
              "Unsupported geometry type: " + roadSubEvent.getGeometryCase());
    };
  }

  public Geometry roadEventGeometryToJTSGeometry(RoadEvent roadEvent) {
    switch (roadEvent.getGeometryCase()) {
      case POINT -> {
        return protoToJts(roadEvent.getPoint());
      }
      case LINE_STRING -> {
        return protoToJts(roadEvent.getLineString());
      }
      case POLYGON -> {
        return protoToJts(roadEvent.getPolygon());
      }
      case GEOMETRY_NOT_SET -> {
        throw new IllegalArgumentException(
            "Unsupported geometry type: " + roadEvent.getGeometryCase().name());
      }
      default ->
          throw new IllegalStateException("Unexpected value: " + roadEvent.getGeometryCase());
    }
  }

  public Geometry roadEventGeometryToJTSGeometry(RoadSubEvent roadSubEvent) {
    switch (roadSubEvent.getGeometryCase()) {
      case POINT -> {
        return protoToJts(roadSubEvent.getPoint());
      }
      case LINE_STRING -> {
        return protoToJts(roadSubEvent.getLineString());
      }
      case POLYGON -> {
        return protoToJts(roadSubEvent.getPolygon());
      }
      case GEOMETRY_NOT_SET -> {
        throw new IllegalArgumentException(
            "Unsupported geometry type: "
                + roadSubEvent.getGeometryCase().getClass().getSimpleName());
      }
      default ->
          throw new IllegalStateException("Unexpected value: " + roadSubEvent.getGeometryCase());
    }
  }

  @Named("protoBboxToJts")
  public Polygon protoBboxToJts(wyo.dot.protobuf.BoundingBox boundingBox) {
    if (boundingBox == null) {
      return null;
    }

    var lowerLeft = boundingBox.getLowerLeft();
    var upperRight = boundingBox.getUpperRight();

    // Create the four corners of the bounding box rectangle
    var coordinates =
        new Coordinate[] {
          // Lower left (start point)
          new Coordinate(lowerLeft.getLongitude(), lowerLeft.getLatitude()),
          // Lower right
          new Coordinate(upperRight.getLongitude(), lowerLeft.getLatitude()),
          // Upper right
          new Coordinate(upperRight.getLongitude(), upperRight.getLatitude()),
          // Upper left
          new Coordinate(lowerLeft.getLongitude(), upperRight.getLatitude()),
          // Close the ring by repeating the first point
          new Coordinate(lowerLeft.getLongitude(), lowerLeft.getLatitude())
        };

    return GEOMETRY_FACTORY.createPolygon(coordinates);
  }

  public BoundingBox polygonToBoundingBox(Polygon polygon) {
    if (polygon == null) {
      return null;
    }

    var bbox = polygon.getEnvelopeInternal();
    BoundingBox.Builder boundingBox = BoundingBox.newBuilder();

    var lowerLeft =
        LatLng.newBuilder().setLongitude(bbox.getMinX()).setLatitude(bbox.getMinY()).build();
    var upperRight =
        LatLng.newBuilder().setLongitude(bbox.getMaxX()).setLatitude(bbox.getMaxY()).build();

    boundingBox.setLowerLeft(lowerLeft);
    boundingBox.setUpperRight(upperRight);

    return boundingBox.build();
  }

  public Geometry protoToJts(PolygonGeometry polygon) {
    PointArray coordinates = polygon.getCoordinates();
    var coords = new ArrayList<Coordinate>();
    for (LatLng latLng : coordinates.getCoordinatesList()) {
      var coord = new Coordinate();
      coord.setX(latLng.getLongitude());
      coord.setY(latLng.getLatitude());
      coords.add(coord);
    }
    return GEOMETRY_FACTORY.createPolygon(coords.toArray(new Coordinate[0]));
  }

  public Geometry protoToJts(LineStringGeometry lineString) {
    PointArray coordinates = lineString.getCoordinates();
    var coords = new ArrayList<Coordinate>();
    for (LatLng latLng : coordinates.getCoordinatesList()) {
      var coord = new Coordinate();
      coord.setX(latLng.getLongitude());
      coord.setY(latLng.getLatitude());
      coords.add(coord);
    }
    return GEOMETRY_FACTORY.createLineString(coords.toArray(new Coordinate[0]));
  }

  public Geometry protoToJts(PointGeometry pointGeometry) {
    var pointCoord = new Coordinate();
    pointCoord.setX(pointGeometry.getCoordinates().getLongitude());
    pointCoord.setY(pointGeometry.getCoordinates().getLatitude());

    return GEOMETRY_FACTORY.createPoint(pointCoord);
  }

  public PointGeometry jtsToProto(Point point) {
    if (point == null) {
      return null;
    }
    var latLng = LatLng.newBuilder().setLatitude(point.getY()).setLongitude(point.getX()).build();
    return PointGeometry.newBuilder().setCoordinates(latLng).build();
  }

  public LineStringGeometry jtsToProto(LineString lineString) {
    if (lineString == null) {
      return null;
    }
    var pointArrayBuilder = PointArray.newBuilder();
    for (var coord : lineString.getCoordinates()) {
      pointArrayBuilder.addCoordinates(
          LatLng.newBuilder().setLatitude(coord.getY()).setLongitude(coord.getX()).build());
    }
    return LineStringGeometry.newBuilder().setCoordinates(pointArrayBuilder).build();
  }

  public PolygonGeometry jtsToProto(Polygon polygon) {
    if (polygon == null) {
      return null;
    }
    var pointArrayBuilder = PointArray.newBuilder();
    for (var coord : polygon.getExteriorRing().getCoordinates()) {
      pointArrayBuilder.addCoordinates(
          LatLng.newBuilder().setLatitude(coord.getY()).setLongitude(coord.getX()).build());
    }
    return PolygonGeometry.newBuilder().setCoordinates(pointArrayBuilder).build();
  }

  @AfterMapping
  public void setGeometryOnDboToProto(
      RoadEventDbo dbo, @MappingTarget RoadEvent.Builder roadEventBuilder) {
    Geometry geom = dbo.getGeojson();
    switch (geom) {
      case Point point -> roadEventBuilder.setPoint(jtsToProto(point));
      case LineString lineString -> roadEventBuilder.setLineString(jtsToProto(lineString));
      case Polygon polygon -> roadEventBuilder.setPolygon(jtsToProto(polygon));
      default -> {
        return;
      }
    }
  }
}
