package wyo.dot.conadmin.road_event.service;

import static org.junit.jupiter.api.Assertions.*;
import static wyo.dot.conadmin.road_sub_event.repo.LaneStatus.LANE_STATUS_MERGE_RIGHT;
import static wyo.dot.conadmin.road_sub_event.repo.LaneStatus.LANE_STATUS_OPEN;
import static wyo.dot.conadmin.road_sub_event.repo.LaneType.LANE_TYPE_EXIT_RAMP;
import static wyo.dot.conadmin.road_sub_event.repo.LaneType.LANE_TYPE_GENERAL;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.Timestamp;
import com.google.type.Date;
import com.google.type.TimeOfDay;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.datafaker.Faker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import wyo.dot.conadmin.delay.DelayGetDto;
import wyo.dot.conadmin.delay.DelayMapperImpl;
import wyo.dot.conadmin.event_recurrence.repo.EventRecurrenceDbo;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrenceMapperImpl;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.geo.GeometryJacksonMixin;
import wyo.dot.conadmin.mappers.BBoxMapperImpl;
import wyo.dot.conadmin.mappers.FieldDeviceDboMapperImpl;
import wyo.dot.conadmin.mappers.GeometryMapperImpl;
import wyo.dot.conadmin.mappers.LatLngMapperImpl;
import wyo.dot.conadmin.mappers.TimestampMapperImpl;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventUpdateSourceDbo;
import wyo.dot.conadmin.road_event.repo.UpdateSourceType;
import wyo.dot.conadmin.road_event.service.update_source.DataHubUpdateSourceMapperImpl;
import wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType;
import wyo.dot.conadmin.road_sub_event.layer.service.LayerMapperImpl;
import wyo.dot.conadmin.road_sub_event.repo.LaneDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.VehicleImpact;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventGetDto;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventMapperImpl;
import wyo.dot.conadmin.town.service.TownMapperImpl;
import wyo.dot.conadmin.util.CommonProtoFixtures;
import wyo.dot.conadmin.util.RoadEventFixtures;
import wyo.dot.conadmin.util.RoadSubEventFixtures;
import wyo.dot.protobuf.*;
import wyo.dot.protobuf.conadmin.RoadEventUpdateApproved;
import wyo.dot.protobuf.conadmin.RoadEventUpdated;

@ExtendWith(SpringExtension.class)
@Import(
    value = {
      RoadEventMapperImpl.class,
      RoadEventProtoMapperImpl.class,
      DataHubUpdateSourceMapperImpl.class,
      EventRecurrenceMapperImpl.class,
      LayerMapperImpl.class,
      GeometryMapperImpl.class,
      TimestampMapperImpl.class,
      RoadEventMapperTest.TestConfig.class,
      RoadSubEventMapperImpl.class,
      BBoxMapperImpl.class,
      DelayMapperImpl.class,
      TownMapperImpl.class,
      FieldDeviceDboMapperImpl.class,
      LatLngMapperImpl.class,
      WorkTypeMapperImpl.class,
    })
class RoadEventMapperTest {

  @Configuration
  static class TestConfig {
    @Bean
    public ObjectMapper objectMapper() {
      ObjectMapper mapper = new ObjectMapper();
      mapper.addMixIn(wyo.dot.conadmin.geo.Geometry.class, GeometryJacksonMixin.class);
      mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
      return mapper;
    }
  }

  @Autowired RoadEventMapper roadEventMapper;
  @Autowired RoadEventProtoMapper roadEventProtoMapper;

  private final Faker faker = new Faker();

  @Test
  void testCreateProtoToDbo_ValidInput() {

    var roadEvent =
        RoadEvent.newBuilder()
            .setId(faker.number().randomNumber())
            .setName(faker.lorem().sentence())
            .setDescription(faker.lorem().paragraph())
            .setStatus(RoadEvent.RoadEventActiveStatus.ROAD_EVENT_ACTIVE_STATUS_ACTIVE)
            .setStartDate(
                CommonProtoFixtures.buildFakeTimestamp(
                    faker.timeAndDate().future().getEpochSecond()))
            .setEndDate(
                CommonProtoFixtures.buildFakeTimestamp(
                    faker.timeAndDate().future().getEpochSecond()))
            .setAreaType(WorkZoneType.WORK_ZONE_TYPE_STATIC)
            .addAllTypesOfWork(
                List.of(
                    TypeOfWork.newBuilder()
                        .setTypeName(WorkTypeName.WORK_TYPE_NAME_MAINTENANCE)
                        .build(),
                    TypeOfWork.newBuilder()
                        .setTypeName(WorkTypeName.WORK_TYPE_NAME_PAINTING)
                        .build()))
            .setPolygon(CommonProtoFixtures.buildFakePolygonGeometry())
            .setDefaultSchedule(
                EventRecurrence.newBuilder()
                    .setSunday(true)
                    .setMonday(false)
                    .setStartDate(CommonProtoFixtures.buildRandomDate())
                    .setEndDate(CommonProtoFixtures.buildRandomDate())
                    .setStartTime(CommonProtoFixtures.buildRandomTimeOfDay())
                    .setEndTime(CommonProtoFixtures.buildRandomTimeOfDay())
                    .build())
            .build();

    // Act
    RoadEventDbo result = roadEventProtoMapper.createProtoToDbo(roadEvent);

    // Assert
    assertNotNull(result);
    assertEquals(roadEvent.getId(), result.getExternalId());
    assertEquals(roadEvent.getName(), result.getName());
    assertEquals(roadEvent.getDescription(), result.getDescription());
    assertEquals("ACTIVE", result.getStatus().name());
    assertEquals("STATIC", result.getWorkZoneType().name());
    assertTimestampEquals(roadEvent.getStartDate(), result.getStartDate());
    assertTimestampEquals(roadEvent.getEndDate(), result.getEndDate());
    assertNotNull(result.getRoadEventRecurrence());
    assertRecurrenceEquals(roadEvent.getDefaultSchedule(), result.getRoadEventRecurrence());
  }

  private void assertTimestampEquals(Timestamp startDate, Instant instant) {
    assertEquals(startDate.getSeconds(), instant.getEpochSecond());
    assertEquals(startDate.getNanos(), instant.getNano());
  }

  private void assertRecurrenceEquals(EventRecurrence proto, EventRecurrenceDbo dbo) {
    assertDateEquals(proto.getStartDate(), dbo.getStartDate());
    assertDateEquals(proto.getEndDate(), dbo.getEndDate());
    assertTimeEquals(proto.getStartTime(), dbo.getStartTime());
    assertTimeEquals(proto.getEndTime(), dbo.getEndTime());
    assertEquals(proto.getSunday(), dbo.getSunday());
    assertEquals(proto.getMonday(), dbo.getMonday());
    assertEquals(proto.getTuesday(), dbo.getTuesday());
    assertEquals(proto.getWednesday(), dbo.getWednesday());
    assertEquals(proto.getThursday(), dbo.getThursday());
    assertEquals(proto.getFriday(), dbo.getFriday());
    assertEquals(proto.getSaturday(), dbo.getSaturday());
  }

  private void assertTimeEquals(TimeOfDay startTime, LocalTime dboStartTime) {
    assertEquals(startTime.getHours(), dboStartTime.getHour());
    assertEquals(startTime.getMinutes(), dboStartTime.getMinute());
    assertEquals(startTime.getSeconds(), dboStartTime.getSecond());
  }

  private void assertDateEquals(Date protoDate, LocalDate localDate) {
    assertEquals(protoDate.getYear(), localDate.getYear());
    assertEquals(protoDate.getMonth(), localDate.getMonthValue());
    assertEquals(protoDate.getDay(), localDate.getDayOfMonth());
    assertEquals(protoDate.getYear(), localDate.getYear());
  }

  @Test
  void testCreateProtoToDbo_NullInput() {
    // Arrange
    RoadEvent roadEvent = null;

    // Act
    RoadEventDbo result = roadEventProtoMapper.createProtoToDbo(roadEvent);

    // Assert
    assertNull(result);
  }

  @Test
  void testToDto_ValidInput() {
    // Arrange
    var dbo = RoadEventFixtures.buildFakeRoadEventDbo(123L);

    // Act
    RoadEventGetDto result = roadEventMapper.toDto(dbo);

    // Assert
    assertNotNull(result);
    assertEquals(dbo.getId(), result.getId());
    assertEquals(dbo.getName(), result.getName());
    assertEquals(dbo.getDescription(), result.getDescription());
    assertEquals(dbo.getStatus(), result.getStatus());
    assertEquals(dbo.getWorkZoneType(), result.getWorkZoneType());
    assertEquals(dbo.getStartDate(), result.getStartDate());
    assertEquals(dbo.getEndDate(), result.getEndDate());
    assertEquals(dbo.getCreatedAt(), result.getCreatedAt());
    assertEquals(dbo.getLastUpdatedAt(), result.getLastUpdatedAt());
  }

  @Test
  void testToDto_NullInput() {
    RoadEventDbo dbo = null;

    RoadEventGetDto result = roadEventMapper.toDto(dbo);

    assertNull(result);
  }

  @Test
  void testToDto_PageMapping() {
    // Arrange
    var dbo1 = RoadEventFixtures.buildFakeRoadEventDbo(1L);
    var dbo2 = RoadEventFixtures.buildFakeRoadEventDbo(2L);
    var dbo3 = RoadEventFixtures.buildFakeRoadEventDbo(3L);

    List<RoadEventDbo> roadEventDbos = Arrays.asList(dbo1, dbo2, dbo3);
    PageRequest pageRequest = PageRequest.of(0, 10);
    Page<RoadEventDbo> dboPage = new PageImpl<>(roadEventDbos, pageRequest, roadEventDbos.size());

    // Act
    Page<RoadEventGetDto> result = roadEventMapper.toDto(dboPage);

    // Assert
    assertNotNull(result);
    assertEquals(3, result.getTotalElements());
    assertEquals(3, result.getContent().size());
    assertEquals(1, result.getTotalPages());
    assertEquals(0, result.getNumber());

    // Verify each mapped DTO
    List<RoadEventGetDto> dtos = result.getContent();
    assertEquals(dbo1.getId(), dtos.get(0).getId());
    assertEquals(dbo1.getName(), dtos.get(0).getName());
    assertEquals(dbo2.getId(), dtos.get(1).getId());
    assertEquals(dbo2.getName(), dtos.get(1).getName());
    assertEquals(dbo3.getId(), dtos.get(2).getId());
    assertEquals(dbo3.getName(), dtos.get(2).getName());
  }

  @Test
  void testToDto_EmptyPage() {
    // Arrange
    List<RoadEventDbo> emptyList = List.of();
    PageRequest pageRequest = PageRequest.of(0, 10);
    Page<RoadEventDbo> emptyPage = new PageImpl<>(emptyList, pageRequest, 0);

    // Act
    Page<RoadEventGetDto> result = roadEventMapper.toDto(emptyPage);

    // Assert
    assertNotNull(result);
    assertEquals(0, result.getTotalElements());
    assertTrue(result.getContent().isEmpty());
    assertEquals(0, result.getTotalPages());
  }

  @Test
  void testGetDtoToPutDto_mapsDelayCodeToCode() {
    // Arrange
    var dbo = RoadEventFixtures.buildFakeRoadEventDbo(123L);
    var getDto = roadEventMapper.toDto(dbo);

    var subEventGetDto = new RoadSubEventGetDto();
    var delay = new DelayGetDto();
    delay.setCode(BigDecimal.valueOf(5));
    delay.setShortDesc("35 minute delay");
    subEventGetDto.setDelayCode(delay);

    getDto.setRoadSubEvents(List.of(subEventGetDto));

    // Act
    RoadEventPutDto result = roadEventMapper.getDtoToPutDto(getDto);

    // Assert
    assertNotNull(result.getRoadSubEvents());
    assertEquals(1, result.getRoadSubEvents().size());
    assertEquals(delay.getCode(), result.getRoadSubEvents().getFirst().getDelayCode());
  }

  @Test
  void testRoadEventProtoToDbo_ValidInput() {
    // Arrange
    var roadEvent =
        RoadEvent.newBuilder()
            .setId(faker.number().randomNumber())
            .setName(faker.lorem().sentence())
            .setDescription(faker.lorem().paragraph())
            .setStatus(RoadEvent.RoadEventActiveStatus.ROAD_EVENT_ACTIVE_STATUS_ACTIVE)
            .setStartDate(
                CommonProtoFixtures.buildFakeTimestamp(
                    faker.timeAndDate().future().getEpochSecond()))
            .setEndDate(
                CommonProtoFixtures.buildFakeTimestamp(
                    faker.timeAndDate().future().getEpochSecond()))
            .setProjectId(faker.number().randomNumber())
            .setAreaType(WorkZoneType.WORK_ZONE_TYPE_MOVING)
            .addAllTypesOfWork(
                List.of(
                    TypeOfWork.newBuilder()
                        .setTypeName(WorkTypeName.WORK_TYPE_NAME_ROADSIDE_WORK)
                        .build(),
                    TypeOfWork.newBuilder()
                        .setTypeName(WorkTypeName.WORK_TYPE_NAME_SURFACE_WORK)
                        .build()))
            .setPolygon(CommonProtoFixtures.buildFakePolygonGeometry())
            .setBbox(CommonProtoFixtures.buildFakeBoundingBox())
            .setDefaultSchedule(
                EventRecurrence.newBuilder()
                    .setTuesday(true)
                    .setThursday(true)
                    .setStartDate(CommonProtoFixtures.buildRandomDate())
                    .setEndDate(CommonProtoFixtures.buildRandomDate())
                    .setStartTime(CommonProtoFixtures.buildRandomTimeOfDay())
                    .setEndTime(CommonProtoFixtures.buildRandomTimeOfDay())
                    .build())
            .build();

    List<RoadSubEvent> roadSubEvents = new ArrayList<>();
    for (int i = 0; i < faker.number().numberBetween(0, 5); i++) {
      roadSubEvents.add(RoadSubEventFixtures.buildFakeRoadSubEvent(roadEvent.getId(), true));
    }
    var source = RoadEventFixtures.buildFakeDataHubUpdateSource(roadEvent.getId());
    var requestId = faker.number().numberBetween(0, Long.MAX_VALUE);
    var pendingRoadEvent =
        RoadEventFixtures.buildFakePendingRoadEvent(roadEvent.getId(), requestId);

    // Act
    RoadEventDbo result =
        roadEventProtoMapper.roadEventProtoToDbo(
            roadEvent, roadSubEvents, source, requestId, pendingRoadEvent);

    // Assert
    assertNotNull(result);
    assertEquals(roadEvent.getId(), result.getExternalId());
    assertEquals(roadEvent.getName(), result.getName());
    assertEquals(roadEvent.getDescription(), result.getDescription());
    assertEquals("ACTIVE", result.getStatus().name());
    assertEquals("MOVING", result.getWorkZoneType().name());
    assertTimestampEquals(roadEvent.getStartDate(), result.getStartDate());
    assertTimestampEquals(roadEvent.getEndDate(), result.getEndDate());
    assertEquals(requestId, result.getUpdateSources().iterator().next().getRequestId());

    // Verify project mapping
    assertNotNull(result.getProject());
    assertEquals(roadEvent.getProjectId(), result.getProject().getKey());

    // Verify recurrence mapping
    assertNotNull(result.getRoadEventRecurrence());
    assertRecurrenceEquals(roadEvent.getDefaultSchedule(), result.getRoadEventRecurrence());

    // Verify pending road event timestamp mapping
    assertEquals(pendingRoadEvent.getCreatedAt(), result.getCreatedAt());
    assertEquals(pendingRoadEvent.getLastUpdatedAt(), result.getLastUpdatedAt());

    // Verify id is still null
    assertNull(result.getId());
  }

  @Test
  void testRoadEventProtoToDbo_NullProjectId() {
    // Arrange
    var roadEvent =
        RoadEvent.newBuilder()
            .setId(faker.number().randomNumber())
            .setName(faker.lorem().sentence())
            .setStatus(RoadEvent.RoadEventActiveStatus.ROAD_EVENT_ACTIVE_STATUS_INACTIVE)
            .setAreaType(WorkZoneType.WORK_ZONE_TYPE_PLANNED_MOVING_AREA)
            .setPolygon(CommonProtoFixtures.buildFakePolygonGeometry())
            .build();

    var roadSubEvents = List.<RoadSubEvent>of();
    var source = RoadEventFixtures.buildFakeDataHubUpdateSource(roadEvent.getId());
    var requestId = faker.number().numberBetween(0, Long.MAX_VALUE);
    // Act
    RoadEventDbo result =
        roadEventProtoMapper.roadEventProtoToDbo(roadEvent, roadSubEvents, source, requestId, null);

    // Assert
    assertNotNull(result);
    assertEquals(roadEvent.getId(), result.getExternalId());
    assertEquals(roadEvent.getName(), result.getName());
    assertEquals("INACTIVE", result.getStatus().name());
    assertEquals("PLANNED_MOVING_AREA", result.getWorkZoneType().name());
    assertNull(result.getProject());
  }

  @Test
  void testRoadEventProtoToDbo_EmptyRoadSubEvents() {
    // Arrange
    var roadEvent =
        RoadEvent.newBuilder()
            .setId(faker.number().randomNumber())
            .setName(faker.lorem().sentence())
            .setStatus(RoadEvent.RoadEventActiveStatus.ROAD_EVENT_ACTIVE_STATUS_UNKNOWN)
            .setAreaType(WorkZoneType.WORK_ZONE_TYPE_STATIC)
            .setProjectId(faker.number().randomNumber())
            .setPolygon(CommonProtoFixtures.buildFakePolygonGeometry())
            .build();

    var roadSubEvents = List.<RoadSubEvent>of();
    var source = RoadEventFixtures.buildFakeDataHubUpdateSource(roadEvent.getId());
    var requestId = faker.number().numberBetween(0, Long.MAX_VALUE);
    // Act
    RoadEventDbo result =
        roadEventProtoMapper.roadEventProtoToDbo(roadEvent, roadSubEvents, source, requestId, null);

    // Assert
    assertNotNull(result);
    assertEquals(roadEvent.getId(), result.getExternalId());
    assertEquals(roadEvent.getName(), result.getName());
    assertEquals("UNKNOWN", result.getStatus().name());
    assertEquals("STATIC", result.getWorkZoneType().name());
    assertNotNull(result.getProject());
    assertEquals(roadEvent.getProjectId(), result.getProject().getKey());
  }

  // ... existing code ...

  @Test
  void testToPendingDto_ValidInput() {
    // Arrange
    var pendingDbo = RoadEventFixtures.buildFakeRoadEventDbo(faker.number().randomNumber());
    var existingDbo = RoadEventFixtures.buildFakeRoadEventDbo(faker.number().randomNumber());
    var sourceDbo = new RoadEventUpdateSourceDbo();
    sourceDbo.setId(faker.number().numberBetween(1L, Long.MAX_VALUE));
    sourceDbo.setRequestId(faker.number().numberBetween(1L, Long.MAX_VALUE));
    sourceDbo.setSourceType(UpdateSourceType.RECORDING_SUMMARY);
    sourceDbo.setCreatedAt(Instant.now());

    // Act
    PendingRoadEventDto result = roadEventMapper.toPendingDto(pendingDbo, existingDbo, sourceDbo);

    // Assert
    assertNotNull(result);
    assertNotNull(result.getPending());
    assertNotNull(result.getCurrent());
    assertNotNull(result.getSource());

    // Verify pending mapping
    assertEquals(pendingDbo.getId(), result.getPending().getId());
    assertEquals(pendingDbo.getName(), result.getPending().getName());
    assertEquals(pendingDbo.getDescription(), result.getPending().getDescription());

    // Verify current mapping
    assertEquals(existingDbo.getId(), result.getCurrent().getId());
    assertEquals(existingDbo.getName(), result.getCurrent().getName());
    assertEquals(existingDbo.getDescription(), result.getCurrent().getDescription());

    // Verify source mapping
    assertEquals(sourceDbo.getId(), result.getSource().getId());
    assertEquals(sourceDbo.getRequestId().toString(), result.getSource().getRequestId());
    assertEquals(sourceDbo.getSourceType(), result.getSource().getSourceType());
    assertEquals(sourceDbo.getCreatedAt(), result.getSource().getCreatedAt());
  }

  @Test
  void testToPendingDto_NullExisting() {
    // Arrange
    var pendingDbo = RoadEventFixtures.buildFakeRoadEventDbo(faker.number().randomNumber());
    RoadEventDbo existingDbo = null;
    var sourceDbo = new RoadEventUpdateSourceDbo();
    sourceDbo.setId(faker.number().numberBetween(1L, Long.MAX_VALUE));
    sourceDbo.setRequestId(faker.number().numberBetween(1L, Long.MAX_VALUE));
    sourceDbo.setSourceType(UpdateSourceType.FIELD_DEVICE_SUMMARIES);
    sourceDbo.setCreatedAt(Instant.now());

    // Act
    PendingRoadEventDto result = roadEventMapper.toPendingDto(pendingDbo, existingDbo, sourceDbo);

    // Assert
    assertNotNull(result);
    assertNotNull(result.getPending());
    assertNull(result.getCurrent());
    assertNotNull(result.getSource());

    // Verify pending mapping
    assertEquals(pendingDbo.getId(), result.getPending().getId());
    assertEquals(pendingDbo.getName(), result.getPending().getName());
    assertEquals(pendingDbo.getDescription(), result.getPending().getDescription());

    // Verify source mapping
    assertEquals(sourceDbo.getId(), result.getSource().getId());
    assertEquals(sourceDbo.getRequestId().toString(), result.getSource().getRequestId());
    assertEquals(sourceDbo.getSourceType(), result.getSource().getSourceType());
    assertEquals(sourceDbo.getCreatedAt(), result.getSource().getCreatedAt());
  }

  @Test
  void testToPendingDto_NullInput() {
    // Arrange
    RoadEventDbo pendingDbo = null;
    RoadEventDbo existingDbo = null;
    RoadEventUpdateSourceDbo sourceDbo = null;

    // Act
    PendingRoadEventDto result = roadEventMapper.toPendingDto(pendingDbo, existingDbo, sourceDbo);

    // Assert
    assertNull(result);
  }

  @Test
  void testToPendingDto_NullPendingAndSource() {
    // Arrange
    RoadEventDbo pendingDbo = null;
    var existingDbo = RoadEventFixtures.buildFakeRoadEventDbo(faker.number().randomNumber());
    RoadEventUpdateSourceDbo sourceDbo = null;

    // Act
    PendingRoadEventDto result = roadEventMapper.toPendingDto(pendingDbo, existingDbo, sourceDbo);

    // Assert
    assertNull(result.getPending());
  }

  @Test
  void testToPendingDto_WithAllSourceTypes() {
    // Arrange
    var pendingDbo = RoadEventFixtures.buildFakeRoadEventDbo(faker.number().randomNumber());
    var existingDbo = RoadEventFixtures.buildFakeRoadEventDbo(faker.number().randomNumber());

    // Test each source type
    for (UpdateSourceType sourceType : UpdateSourceType.values()) {
      var sourceDbo = new RoadEventUpdateSourceDbo();
      sourceDbo.setId(faker.number().numberBetween(1L, Long.MAX_VALUE));
      sourceDbo.setRequestId(faker.number().numberBetween(1L, Long.MAX_VALUE));
      sourceDbo.setSourceType(sourceType);
      sourceDbo.setCreatedAt(Instant.now());

      // Act
      PendingRoadEventDto result = roadEventMapper.toPendingDto(pendingDbo, existingDbo, sourceDbo);

      // Assert
      assertNotNull(result, "Result should not be null for source type: " + sourceType);
      assertNotNull(result.getSource(), "Source should not be null for source type: " + sourceType);
      assertEquals(
          sourceType,
          result.getSource().getSourceType(),
          "Source type should match for: " + sourceType);
    }
  }

  @Test
  void toUpdateAndApprovedProto_withBaseLayerLanes_preservesLaneTypeAndStatus() {
    RoadEventDbo roadEvent = RoadEventFixtures.buildFakeRoadEventDbo(faker.number().randomNumber());
    roadEvent.setExternalId(faker.number().numberBetween(1L, Long.MAX_VALUE));

    RoadSubEventDbo roadSubEvent = new RoadSubEventDbo();
    roadSubEvent.setExternalId(faker.number().numberBetween(1L, Long.MAX_VALUE));
    roadSubEvent.setRoute("I80");

    BaseLayerDbo baseLayer = new BaseLayerDbo();
    baseLayer.setVehicleImpact(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED);
    baseLayer.setRoadSurfaceType(RoadSurfaceType.PAVED);

    LaneDbo firstLane = new LaneDbo();
    firstLane.setLaneType(LANE_TYPE_GENERAL);
    firstLane.setLaneStatus(LANE_STATUS_OPEN);
    baseLayer.addLane(firstLane);

    LaneDbo secondLane = new LaneDbo();
    secondLane.setLaneType(LANE_TYPE_EXIT_RAMP);
    secondLane.setLaneStatus(LANE_STATUS_MERGE_RIGHT);
    baseLayer.addLane(secondLane);

    roadSubEvent.setBaseLayer(baseLayer);
    roadEvent.setRoadSubEvents(new java.util.LinkedHashSet<>(List.of(roadSubEvent)));

    RoadEventUpdated updatedProto = roadEventProtoMapper.toUpdateProto(roadEvent);
    RoadEventUpdateApproved approvedProto = roadEventProtoMapper.toApprovedProto(roadEvent, 99123L);

    assertFalse(updatedProto.getRoadSubEventsList().isEmpty());
    assertFalse(approvedProto.getRoadSubEventsList().isEmpty());

    List<Lane> updatedLanes = updatedProto.getRoadSubEvents(0).getBaseLayer().getLanesList();
    assertEquals(2, updatedLanes.size());
    assertEquals(wyo.dot.protobuf.LaneType.LANE_TYPE_GENERAL, updatedLanes.get(0).getType());
    assertEquals(wyo.dot.protobuf.LaneStatus.LANE_STATUS_OPEN, updatedLanes.get(0).getStatus());
    assertEquals(wyo.dot.protobuf.LaneType.LANE_TYPE_EXIT_RAMP, updatedLanes.get(1).getType());
    assertEquals(
        wyo.dot.protobuf.LaneStatus.LANE_STATUS_MERGE_RIGHT, updatedLanes.get(1).getStatus());

    List<Lane> approvedLanes = approvedProto.getRoadSubEvents(0).getBaseLayer().getLanesList();
    assertEquals(2, approvedLanes.size());
    assertEquals(wyo.dot.protobuf.LaneType.LANE_TYPE_GENERAL, approvedLanes.get(0).getType());
    assertEquals(wyo.dot.protobuf.LaneStatus.LANE_STATUS_OPEN, approvedLanes.get(0).getStatus());
    assertEquals(wyo.dot.protobuf.LaneType.LANE_TYPE_EXIT_RAMP, approvedLanes.get(1).getType());
    assertEquals(
        wyo.dot.protobuf.LaneStatus.LANE_STATUS_MERGE_RIGHT, approvedLanes.get(1).getStatus());
  }

  @Test
  void toUpdateProto_withRoadEvent_setsDeviceIdAndRoadEventExternalId() {
    FieldDeviceDbo device = new FieldDeviceDbo();
    device.setId(faker.internet().uuid());
    RoadEventDbo roadEvent = RoadEventFixtures.buildFakeRoadEventDbo(faker.number().randomNumber());

    UpdateFieldDevice result = roadEventProtoMapper.toUpdateProto(device, roadEvent);

    assertEquals(device.getId(), result.getFieldDevice().getId());
    assertTrue(result.getFieldDevice().hasRoadEventId());
    assertEquals(roadEvent.getExternalId(), result.getFieldDevice().getRoadEventId());
  }

  @Test
  void toUpdateProto_withDeviceIdOnly_setsDeviceIdAndNoRoadEventId() {
    String deviceId = faker.internet().uuid();

    UpdateFieldDevice result = roadEventProtoMapper.toUpdateProto(deviceId);

    assertEquals(deviceId, result.getFieldDevice().getId());
    assertFalse(result.getFieldDevice().hasRoadEventId());
  }
}
