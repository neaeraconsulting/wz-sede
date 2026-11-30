package wyo.dot.conadmin.road_sub_event.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import net.datafaker.Faker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Geometry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import wyo.dot.conadmin.delay.DelayMapperImpl;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrenceMapperImpl;
import wyo.dot.conadmin.mappers.DateTimeMapper;
import wyo.dot.conadmin.mappers.DateTimeMapperImpl;
import wyo.dot.conadmin.mappers.GeometryMapper;
import wyo.dot.conadmin.mappers.GeometryMapperImpl;
import wyo.dot.conadmin.mappers.TimestampMapperImpl;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_sub_event.layer.service.LayerMapperImpl;
import wyo.dot.conadmin.road_sub_event.repo.CardinalDirection;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.util.DelayFixtures;
import wyo.dot.conadmin.util.RoadEventFixtures;
import wyo.dot.conadmin.util.RoadSubEventFixtures;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.RoadwayDirection;

@ExtendWith(SpringExtension.class)
@Import({
  RoadSubEventMapperImpl.class,
  LayerMapperImpl.class,
  EventRecurrenceMapperImpl.class,
  GeometryMapperImpl.class,
  TimestampMapperImpl.class,
  DateTimeMapperImpl.class,
  DelayMapperImpl.class,
  ObjectMapper.class
})
class RoadSubEventMapperTest {

  @Autowired private DateTimeMapper dateTimeMapper;

  @Autowired private GeometryMapper geometryMapper;

  @Autowired private RoadSubEventMapper mapper;

  private final Faker faker = new Faker();

  @Nested
  @DisplayName("toEntity from RoadSubEvent tests")
  class ToEntityFromRoadSubEventTests {

    @Test
    @DisplayName("should map all fields correctly from RoadSubEvent to RoadSubEventDbo")
    void shouldMapAllFieldsCorrectly() {
      // Given
      var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
      var linked = RoadSubEventFixtures.buildFakeRoadSubEvent(roadEventId, false);
      var roadSubEvent =
          RoadSubEventFixtures.buildFakeRoadSubEvent(
              faker.number().numberBetween(0, Long.MAX_VALUE), false);

      // When
      RoadEventDbo roadEventDbo =
          RoadEventFixtures.buildFakeRoadEventDbo(faker.number().numberBetween(0, Long.MAX_VALUE));
      RoadSubEventDbo result = mapper.protoToEntity(roadSubEvent, roadEventDbo);

      // Then
      assertNotNull(result);
      assertEquals(roadSubEvent.getRouteId(), result.getRoute());
      assertEquals(BigDecimal.valueOf(roadSubEvent.getBeginningMilepost()), result.getFromRm());
      assertEquals(BigDecimal.valueOf(roadSubEvent.getEndingMilepost()), result.getToRm());
      assertEquals(
          roadSubEvent.getDirection().name().replace("ROADWAY_DIRECTION_", "").substring(0, 1),
          result.getCardinalDirection().name().substring(0, 1));
      assertNotNull(result.getGeojson());
      assertInstanceOf(Geometry.class, result.getGeojson());

      // Verify road event mapping
      assertNotNull(result.getRoadEvent());

      // Verify ignored fields are null/default
      assertNull(result.getId());
      assertNull(result.getEventType());
      assertLatLongsMatch(roadSubEvent, result);
      assertNull(result.getDisabledAt());
      assertNull(result.getCreatedAt());
      assertFalse(result.isDisabled());
    }
  }

  @Test
  @DisplayName("should map RoadwayDirection to CardinalDirection correctly")
  void shouldMapRoadwayDirectionToCardinalDirection() {
    // Test all mappings from RoadwayDirection to CardinalDirection
    assertEquals(
        CardinalDirection.NORTH,
        mapper.mapDirection(RoadwayDirection.ROADWAY_DIRECTION_NORTHBOUND));
    assertEquals(
        CardinalDirection.SOUTH,
        mapper.mapDirection(RoadwayDirection.ROADWAY_DIRECTION_SOUTHBOUND));
    assertEquals(
        CardinalDirection.EAST, mapper.mapDirection(RoadwayDirection.ROADWAY_DIRECTION_EASTBOUND));
    assertEquals(
        CardinalDirection.WEST, mapper.mapDirection(RoadwayDirection.ROADWAY_DIRECTION_WESTBOUND));
    assertEquals(
        CardinalDirection.INNER_LOOP,
        mapper.mapDirection(RoadwayDirection.ROADWAY_DIRECTION_INNER_LOOP));
    assertEquals(
        CardinalDirection.OUTER_LOOP,
        mapper.mapDirection(RoadwayDirection.ROADWAY_DIRECTION_OUTER_LOOP));
    assertEquals(
        CardinalDirection.UNKNOWN,
        mapper.mapDirection(RoadwayDirection.ROADWAY_DIRECTION_UNDEFINED));
  }

  @Test
  @DisplayName("should map CardinalDirection to RoadwayDirection correctly")
  void shouldMapCardinalDirectionToRoadwayDirection() {
    // Test all mappings from CardinalDirection to RoadwayDirection
    assertEquals(
        RoadwayDirection.ROADWAY_DIRECTION_NORTHBOUND,
        mapper.mapDirection(CardinalDirection.NORTH));
    assertEquals(
        RoadwayDirection.ROADWAY_DIRECTION_SOUTHBOUND,
        mapper.mapDirection(CardinalDirection.SOUTH));
    assertEquals(
        RoadwayDirection.ROADWAY_DIRECTION_EASTBOUND, mapper.mapDirection(CardinalDirection.EAST));
    assertEquals(
        RoadwayDirection.ROADWAY_DIRECTION_WESTBOUND, mapper.mapDirection(CardinalDirection.WEST));
    assertEquals(
        RoadwayDirection.ROADWAY_DIRECTION_INNER_LOOP,
        mapper.mapDirection(CardinalDirection.INNER_LOOP));
    assertEquals(
        RoadwayDirection.ROADWAY_DIRECTION_OUTER_LOOP,
        mapper.mapDirection(CardinalDirection.OUTER_LOOP));
    assertEquals(
        RoadwayDirection.ROADWAY_DIRECTION_UNDEFINED,
        mapper.mapDirection(CardinalDirection.UNKNOWN));

    // Test the special mapping for BOTH
    assertEquals(
        RoadwayDirection.ROADWAY_DIRECTION_UNDEFINED, mapper.mapDirection(CardinalDirection.BOTH));
  }

  @Test
  @DisplayName("should handle null directions gracefully")
  void shouldHandleNullDirections() {
    // When & Then - MapStruct typically handles nulls by returning null
    assertEquals(
        RoadwayDirection.ROADWAY_DIRECTION_UNDEFINED,
        mapper.mapDirection((CardinalDirection) null));
  }

  @Test
  @DisplayName("should map delayCode from DBO to GetDto via dboToDto")
  void shouldMapDelayCodeDboToGetDto() {
    // Given
    var roadEventDbo = RoadEventFixtures.buildFakeRoadEventDbo(1L);
    var dbo = new RoadSubEventDbo();
    dbo.setExternalId(100L);
    dbo.setRoute("I80");
    dbo.setRoadEvent(roadEventDbo);

    var delay = DelayFixtures.buildTestDelay("35 min");
    dbo.setDelayCode(delay);

    // When
    var result = mapper.dboToDto(dbo);

    // Then
    assertNotNull(result.getDelayCode());
    assertEquals(delay.getId(), result.getDelayCode().getCode());
    assertEquals(delay.getShortDesc(), result.getDelayCode().getShortDesc());
  }

  @Test
  @DisplayName("should map delayCode from PutDto to DBO via putDtoToUpdateEntity")
  void shouldMapDelayCodePutDtoToDbo() {
    // Given
    var putDto = RoadSubEventFixtures.createRoadSubEventPutDto();
    putDto.setDelayCode(BigDecimal.valueOf(10));

    // When
    var result = mapper.putDtoToUpdateEntity(putDto);

    // Then
    assertNotNull(result.getDelayCode());
    assertEquals(putDto.getDelayCode(), result.getDelayCode().getId());
  }

  @Test
  @DisplayName("should leave delayCode null on DBO when PutDto delayCode is null")
  void shouldLeaveDelayCodeNullWhenPutDtoDelayCodeIsNull() {
    // Given
    var putDto = RoadSubEventFixtures.createRoadSubEventPutDto();
    putDto.setDelayCode(null);

    // When
    var result = mapper.putDtoToUpdateEntity(putDto);

    // Then
    assertNull(result.getDelayCode());
  }

  private void assertLatLongsMatch(RoadSubEvent roadSubEvent, RoadSubEventDbo roadSubEventDbo) {
    BigDecimal expectedStartLon = null;
    BigDecimal expectedStartLat = null;
    BigDecimal expectedEndLon = null;
    BigDecimal expectedEndLat = null;

    switch (roadSubEvent.getGeometryCase()) {
      case POINT -> {
        expectedStartLon =
            BigDecimal.valueOf(roadSubEvent.getPoint().getCoordinates().getLongitude());
        expectedStartLat =
            BigDecimal.valueOf(roadSubEvent.getPoint().getCoordinates().getLatitude());
        expectedEndLon = expectedStartLon; // Points have same start/end
        expectedEndLat = expectedStartLat;
      }
      case LINE_STRING -> {
        var coords = roadSubEvent.getLineString().getCoordinates().getCoordinatesList();
        if (!coords.isEmpty()) {
          expectedStartLon = BigDecimal.valueOf(coords.getFirst().getLongitude());
          expectedStartLat = BigDecimal.valueOf(coords.getFirst().getLatitude());
          expectedEndLon = BigDecimal.valueOf(coords.getLast().getLongitude());
          expectedEndLat = BigDecimal.valueOf(coords.getLast().getLatitude());
        }
      }
      case POLYGON -> {
        var coords = roadSubEvent.getPolygon().getCoordinates().getCoordinatesList();
        if (!coords.isEmpty()) {
          expectedStartLon = BigDecimal.valueOf(coords.getFirst().getLongitude());
          expectedStartLat = BigDecimal.valueOf(coords.getFirst().getLatitude());
          expectedEndLon = BigDecimal.valueOf(coords.getLast().getLongitude());
          expectedEndLat = BigDecimal.valueOf(coords.getLast().getLatitude());
        }
      }
    }

    // Assert that the extracted coordinates match the mapped values
    assertEquals(
        expectedStartLon, roadSubEventDbo.getStartLongitude(), "Start longitude should match");
    assertEquals(
        expectedStartLat, roadSubEventDbo.getStartLatitude(), "Start latitude should match");
    assertEquals(expectedEndLon, roadSubEventDbo.getEndLongitude(), "End longitude should match");
    assertEquals(expectedEndLat, roadSubEventDbo.getEndLatitude(), "End latitude should match");
  }
}
