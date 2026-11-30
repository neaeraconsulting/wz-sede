package wyo.dot.conadmin.road_event.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.test.util.ReflectionTestUtils;
import wyo.dot.conadmin.geo.GeoJSONLineString;
import wyo.dot.conadmin.geo.Geometry;
import wyo.dot.conadmin.geo.GeometryJacksonMixin;
import wyo.dot.conadmin.mappers.GeometryMapperImpl;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventStatus;
import wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType;
import wyo.dot.conadmin.road_sub_event.layer.repo.SpeedReductionLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.WorkerPresenceLayerDbo;
import wyo.dot.conadmin.road_sub_event.repo.DelayChoicesV2;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventV2CommonRouteName;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventV2CommonRouteNameId;

class ConstructionFeedMapperTest {

  private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();

  @Test
  void toFeedDto_combinesLayersOnSameRouteIntoOneItem() {
    var roadEvent = roadEvent();
    var base = subEvent(roadEvent, 10, 12);
    base.setBaseLayer(baseLayer());
    var speed = subEvent(roadEvent, 11, 13);
    speed.setSpeedReductionLayer(new SpeedReductionLayerDbo());
    var mapper = mapper();

    var feed = mapper.toFeedDto(List.of(speed, base), List.of(), Map.of());

    assertThat(feed.getConstruction()).hasSize(1);
    assertThat(feed.getConstructionCount()).isEqualTo(1);
    assertThat(feed.getConstruction().get(0).getId()).isEqualTo(base.getId().toString());
  }

  @Test
  void toFeedDto_keepsDistantRangesSeparate() {
    var roadEvent = roadEvent();
    var near = subEvent(roadEvent, 10, 12);
    near.setBaseLayer(baseLayer());
    var far = subEvent(roadEvent, 20, 22);
    far.setWorkerPresenceLayer(new WorkerPresenceLayerDbo());
    var mapper = mapper();

    var feed = mapper.toFeedDto(List.of(near, far), List.of(), Map.of());

    assertThat(feed.getConstruction()).hasSize(2);
  }

  @Test
  void toItemFromGroup_combinesDelaysAndHighways() {
    var roadEvent = roadEvent();
    var base = subEvent(roadEvent, 10, 12);
    base.setBaseLayer(baseLayer());
    base.setDelayCode(delayCode(2));
    addRoute(base, "I80");
    var speed = subEvent(roadEvent, 11, 13);
    speed.setSpeedReductionLayer(new SpeedReductionLayerDbo());
    speed.setDelayCode(delayCode(11));
    addRoute(speed, "I80");
    addRoute(speed, "US30");
    var workers = subEvent(roadEvent, 12, 13);
    workers.setWorkerPresenceLayer(new WorkerPresenceLayerDbo());
    workers.setDelayCode(delayCode(2));

    var item = mapper().toItemFromGroup(List.of(base, speed, workers));

    assertThat(item.getDelays()).containsExactly(2, 11);
    assertThat(item.getHighways()).containsExactly("I80", "US30");
  }

  @Test
  void toFeedDto_preservesRepresentativeFields() {
    var roadEvent = roadEvent();
    roadEvent.setName("Bridge repair");
    roadEvent.setDescription("Repair bridge deck");
    roadEvent.setStatus(RoadEventStatus.ACTIVE);
    var base = subEvent(roadEvent, 12, 10);
    base.setBaseLayer(baseLayer());
    var speed = subEvent(roadEvent, 9, 13);
    speed.setSpeedReductionLayer(new SpeedReductionLayerDbo());

    var feed = mapper().toFeedDto(List.of(speed, base), List.of(), Map.of());

    assertThat(feed.getConstruction()).hasSize(1);
    var item = feed.getConstruction().getFirst();
    assertThat(item.getId()).isEqualTo(base.getId().toString());
    assertThat(item.getFromMilepost()).isEqualTo(12f);
    assertThat(item.getToMilepost()).isEqualTo(10f);
    assertThat(item.getGeometry()).isInstanceOf(GeoJSONLineString.class);
    assertThat(((GeoJSONLineString) item.getGeometry()).getCoordinates())
        .extracting(point -> point.stream().map(BigDecimal::doubleValue).toList())
        .containsExactly(List.of(12.0, 0.0), List.of(10.0, 0.0));
    assertThat(item.getLatitude()).isEqualTo(base.getLatitude().doubleValue());
    assertThat(item.getLongitude()).isEqualTo(base.getLongitude().doubleValue());
    assertThat(item.getMidPoint()).isEqualTo(mapper().toPointGeometry(base));
    assertThat(item.getName()).isEqualTo("Bridge repair");
    assertThat(item.getDescription()).isEqualTo("Repair bridge deck");
    assertThat(item.getStatus()).isEqualTo("ACTIVE");
    assertThat(item.getSurface()).containsExactly("P");
  }

  @Test
  void toFeedDto_returnsFullGeometry() {
    var base = subEvent(roadEvent(), 12, 10);
    base.setGeojson(
        GEOMETRY_FACTORY.createLineString(
            new Coordinate[] {
              new Coordinate(12, 0), new Coordinate(11, 1), new Coordinate(10, 0)
            }));

    var item = mapper().toFeedDto(List.of(base), List.of(), Map.of()).getConstruction().getFirst();

    assertThat(((GeoJSONLineString) item.getGeometry()).getCoordinates())
        .extracting(point -> point.stream().map(BigDecimal::doubleValue).toList())
        .containsExactly(List.of(12.0, 0.0), List.of(11.0, 1.0), List.of(10.0, 0.0));
  }

  private static ConstructionFeedMapperImpl mapper() {
    var mapper = new ConstructionFeedMapperImpl();
    var geometryMapper = new GeometryMapperImpl();
    ReflectionTestUtils.setField(
        geometryMapper,
        "mapper",
        Jackson2ObjectMapperBuilder.json()
            .mixIn(Geometry.class, GeometryJacksonMixin.class)
            .build());
    mapper.geometryMapper = geometryMapper;
    return mapper;
  }

  private static BaseLayerDbo baseLayer() {
    var layer = new BaseLayerDbo();
    layer.setRoadSurfaceType(RoadSurfaceType.PAVED);
    return layer;
  }

  private static RoadEventDbo roadEvent() {
    var roadEvent = new RoadEventDbo();
    roadEvent.setId(1L);
    return roadEvent;
  }

  private static long nextId = 100;

  // Geometry x values match mileposts so endpoints are easy to check.
  private static RoadSubEventDbo subEvent(RoadEventDbo roadEvent, int fromRm, int toRm) {
    var subEvent = new RoadSubEventDbo();
    subEvent.setId(nextId++);
    subEvent.setRoadEvent(roadEvent);
    subEvent.setRoute("ML80B");
    subEvent.setFromRm(BigDecimal.valueOf(fromRm));
    subEvent.setToRm(BigDecimal.valueOf(toRm));
    subEvent.setGeojson(
        GEOMETRY_FACTORY.createLineString(
            new Coordinate[] {new Coordinate(fromRm, 0), new Coordinate(toRm, 0)}));
    return subEvent;
  }

  private static DelayChoicesV2 delayCode(int id) {
    var delayCode = new DelayChoicesV2();
    delayCode.setId(BigDecimal.valueOf(id));
    return delayCode;
  }

  private static void addRoute(RoadSubEventDbo subEvent, String name) {
    var id = new RoadSubEventV2CommonRouteNameId();
    id.setCommonName(name);
    var route = new RoadSubEventV2CommonRouteName();
    route.setId(id);
    subEvent.getCommonRouteNames().add(route);
  }
}
