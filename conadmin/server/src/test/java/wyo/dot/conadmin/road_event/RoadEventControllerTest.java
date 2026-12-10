package wyo.dot.conadmin.road_event;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static wyo.dot.conadmin.mappers.EnumMapper.formatEnumWithPrefixStrip;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.datafaker.Faker;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.junit.jupiter.Testcontainers;
import wyo.dot.conadmin.contact.service.ContactPutDto;
import wyo.dot.conadmin.contact_type.ContactTypeDto;
import wyo.dot.conadmin.delay.DelayRepository;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.field_device.FieldDeviceService;
import wyo.dot.conadmin.geo.GeoJSONPoint;
import wyo.dot.conadmin.geo.Geometry;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.project.service.ProjectService;
import wyo.dot.conadmin.project_contacts.service.ProjectContactPutDto;
import wyo.dot.conadmin.road_event.feed.xml.RoadEventsXmlFeedDto;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventAction;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventRepository;
import wyo.dot.conadmin.road_event.pending.service.PendingRoadEventDecisionDto;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventRepository;
import wyo.dot.conadmin.road_event.repo.RoadEventStatus;
import wyo.dot.conadmin.road_event.repo.WorkType;
import wyo.dot.conadmin.road_event.service.ConstructionFeedDTO;
import wyo.dot.conadmin.road_event.service.LiveMapEventsDTO;
import wyo.dot.conadmin.road_event.service.PendingRoadEventDto;
import wyo.dot.conadmin.road_event.service.RoadEventGetDto;
import wyo.dot.conadmin.road_event.service.RoadEventService;
import wyo.dot.conadmin.road_event.service.WorkTypeDto;
import wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType;
import wyo.dot.conadmin.road_sub_event.repo.VehicleImpact;
import wyo.dot.conadmin.road_sub_event.service.CardinalDirectionDto;
import wyo.dot.conadmin.town.repo.TownDbo;
import wyo.dot.conadmin.town.repo.TownRepository;
import wyo.dot.conadmin.util.*;
import wyo.dot.protobuf.DataHubRoadEventUpdate;

@Testcontainers
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"spring.kafka.admin.auto-create=false", "spring.test.webtestclient.timeout=5m"})
class RoadEventControllerTest extends BaseTestContainerTest {

  @Autowired private WebTestClient webTestClient;
  @Autowired private RoadEventRepository roadEventRepository;
  @Autowired private PendingRoadEventRepository pendingRoadEventRepository;
  @Autowired private FieldDeviceService fieldDeviceService;
  @Autowired private RoadEventService roadEventService;
  @Autowired private ProjectRepository projectRepository;
  @Autowired private ProjectService projectService;
  @Autowired private TownRepository townRepository;
  @Autowired private DelayRepository delayRepository;
  @MockitoBean private KafkaTemplate<String, byte[]> kafkaTemplate;
  private static final Faker faker = new Faker();
  final String baseUrl = "/api/road-events";
  private BigDecimal testDelayCode;

  @org.junit.jupiter.api.BeforeEach
  void setUpTowns() {
    var town2 = new TownDbo();
    town2.setId(2L);
    town2.setName("Casper");

    var town3 = new TownDbo();
    town3.setId(3L);
    town3.setName("Laramie");

    townRepository.saveAll(List.of(town2, town3));

    testDelayCode = delayRepository.save(DelayFixtures.buildTestDelay("Test")).getId();
  }

  @Test
  void givenRunningService_whenRequestingRoadEvents_thenShouldReturn200() {
    webTestClient.get().uri(baseUrl).exchange().expectStatus().isOk();
  }

  @Test
  void givenRunningService_whenRequestingRoadEvents_thenShouldReturnPagedResults() {
    var uuid = UUID.randomUUID();
    // Create some road events first
    List<RoadEventDbo> roadEvents = new ArrayList<>();
    var event1 = RoadEventFixtures.buildFakeRoadEventDbo(null);
    event1.setName(uuid + " Event 1");
    roadEvents.add(event1);
    var event2 = RoadEventFixtures.buildFakeRoadEventDbo(null);
    event2.setName(uuid + " Event 2");
    roadEvents.add(event2);

    // Save them to the repository
    roadEventRepository.saveAll(roadEvents);

    // Request the road events
    var response =
        webTestClient
            .get()
            .uri(uriBuilder -> uriBuilder.path(baseUrl).queryParam("search", uuid).build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<TestPageImpl<RoadEventGetDto>>() {})
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    assertNotNull(response.getContent());
    assertEquals(2, response.getContent().size());
  }

  @Test
  void givenNoRoadEvents_whenRequestingRoadEvents_thenShouldReturnEmptyPage() {
    var uuid = UUID.randomUUID();
    var searchTerm = uuid.toString() + uuid;
    var response =
        webTestClient
            .get()
            .uri(uriBuilder -> uriBuilder.path(baseUrl).queryParam("search", searchTerm).build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<TestPageImpl<RoadEventGetDto>>() {})
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    assertTrue(response.getContent().isEmpty());
  }

  @Test
  void givenRoadEventExists_whenGettingById_shouldReturnCorrectRoadEvent() {
    var roadEventDbo = RoadEventFixtures.buildFakeRoadEventDbo(null);
    roadEventDbo.setName(UUID.randomUUID().toString());
    var savedEvent = roadEventRepository.save(roadEventDbo);

    var response =
        webTestClient
            .get()
            .uri(baseUrl + "/" + savedEvent.getId())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(RoadEventGetDto.class)
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    assertEquals(savedEvent.getId(), response.getId());
    assertEquals(savedEvent.getName(), response.getName());
  }

  @Test
  void givenRoadEventDoesNotExist_whenGettingById_shouldReturnNotFound() {
    webTestClient.get().uri(baseUrl + "/-1").exchange().expectStatus().isNotFound();
  }

  @Test
  void givenPendingRoadEventsExist_whenRequestingPending_thenShouldReturnPagedResults() {
    // Because the pending endpoint does not support searching, we'll clear the repo to ensure test
    // isolation
    pendingRoadEventRepository.deleteAll();

    var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
    var deviceIds = new ArrayList<String>();
    for (int i = 0; i < faker.number().numberBetween(1, 3); i++) {
      var fakeDevice =
          FieldDeviceProtoFixtures.buildFakeFieldDeviceBuilderWithRoadEventId(roadEventId);
      FieldDeviceDbo fieldDeviceDbo =
          fieldDeviceService.addDevice(
              FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fakeDevice),
              faker.internet().uuid());
      deviceIds.add(fieldDeviceDbo.getId());
    }

    DataHubRoadEventUpdate dataHubRoadEventUpdate =
        RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(roadEventId, deviceIds);
    // Use fixed geometry so the paging test is deterministic.
    var created = dataHubRoadEventUpdate.getCreated().toBuilder();
    created.setRoadEvent(
        created.getRoadEvent().toBuilder()
            .setLineString(CommonProtoFixtures.buildFakeLineStringGeometry(3)));
    var linearSubEvents =
        created.getRoadSubEventsList().stream()
            .map(
                subEvent ->
                    subEvent.toBuilder()
                        .setLineString(CommonProtoFixtures.buildFakeLineStringGeometry(3))
                        .build())
            .toList();
    created.clearRoadSubEvents().addAllRoadSubEvents(linearSubEvents);
    dataHubRoadEventUpdate = dataHubRoadEventUpdate.toBuilder().setCreated(created).build();

    roadEventService.addPendingRoadEvent(dataHubRoadEventUpdate);

    var response =
        webTestClient
            .get()
            .uri(baseUrl + "/pending")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<TestPageImpl<PendingRoadEventDto>>() {})
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    assertEquals(1, response.getContent().size());
    assertNotNull(response.getContent().getFirst().getPending());
    assertEquals(
        dataHubRoadEventUpdate.getCreated().getRoadEvent().getName(),
        response.getContent().getFirst().getPending().getName());
  }

  @Test
  void givenExistingRoadEvent_whenDeleting_shouldReturn204AndEventIsDeleted() {
    // Arrange - Create a road event first
    var roadEventDbo = RoadEventFixtures.buildFakeRoadEventDbo(null);
    var savedEvent = roadEventRepository.save(roadEventDbo);

    // Act
    webTestClient
        .delete()
        .uri(baseUrl + "/" + savedEvent.getId())
        .exchange()
        .expectStatus()
        .isNoContent();

    // Assert
    var deletedEvent = roadEventRepository.findById(savedEvent.getId());
    assertTrue(deletedEvent.isEmpty());
  }

  @Test
  void givenNonExistentRoadEvent_whenDeleting_shouldReturn404() {
    // Act & Assert
    webTestClient
        .delete()
        .uri(baseUrl + "/" + Long.MAX_VALUE)
        .exchange()
        .expectStatus()
        .isNotFound();
  }

  @Test
  void givenNoPendingRoadEvents_whenRequestingPending_thenShouldReturnEmptyPage() {
    // Because the pending endpoint does not support searching, we'll clear the repo to ensure test
    // isolation
    pendingRoadEventRepository.deleteAll();

    var response =
        webTestClient
            .get()
            .uri(baseUrl + "/pending")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<TestPageImpl<PendingRoadEventDto>>() {})
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    assertTrue(response.getContent().isEmpty());
  }

  @Test
  void givenRejectedPendingRoadEvent_whenRequestingDecisions_thenShouldReturnDecisionRecord() {
    // Setup: submit and reject a pending road event
    var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
    var deviceIds = new ArrayList<String>();
    var fakeDevice =
        FieldDeviceProtoFixtures.buildFakeFieldDeviceBuilderWithRoadEventId(roadEventId);
    FieldDeviceDbo fieldDeviceDbo =
        fieldDeviceService.addDevice(
            FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fakeDevice),
            faker.internet().uuid());
    deviceIds.add(fieldDeviceDbo.getId());

    DataHubRoadEventUpdate dataHubRoadEventUpdate =
        RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(roadEventId, deviceIds);
    roadEventService.addPendingRoadEvent(dataHubRoadEventUpdate);
    roadEventService.rejectPendingRoadEvent(dataHubRoadEventUpdate.getRequestId());

    var start = Instant.now().minusSeconds(60).toString();
    var end = Instant.now().plusSeconds(60).toString();

    // Act
    var response =
        webTestClient
            .get()
            .uri(
                uriBuilder ->
                    uriBuilder
                        .path(baseUrl + "/pending/decisions")
                        .queryParam("start", start)
                        .queryParam("end", end)
                        .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(
                new ParameterizedTypeReference<TestPageImpl<PendingRoadEventDecisionDto>>() {})
            .returnResult()
            .getResponseBody();

    // Assert
    assertNotNull(response);
    assertTrue(
        response.getContent().stream()
            .anyMatch(d -> d.getAction() == PendingRoadEventAction.REJECTED),
        "Should include the REJECTED decision");
  }

  @Test
  void givenMissingTimeRange_whenRequestingDecisions_thenShouldReturn400() {
    webTestClient
        .get()
        .uri(baseUrl + "/pending/decisions")
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void givenPendingRoadEventExists_whenRejectingPendingRoadEvent_thenShouldReturn204() {
    // Setup: Create a pending road event
    var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
    var deviceIds = new ArrayList<String>();
    for (int i = 0; i < faker.number().numberBetween(1, 3); i++) {
      var fakeDevice =
          FieldDeviceProtoFixtures.buildFakeFieldDeviceBuilderWithRoadEventId(roadEventId);
      FieldDeviceDbo fieldDeviceDbo =
          fieldDeviceService.addDevice(
              FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fakeDevice),
              faker.internet().uuid());
      deviceIds.add(fieldDeviceDbo.getId());
    }

    DataHubRoadEventUpdate dataHubRoadEventUpdate =
        RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(roadEventId, deviceIds);

    roadEventService.addPendingRoadEvent(dataHubRoadEventUpdate);

    // Find the created pending road event
    var pendingRoadEvents = roadEventService.getAllPending(Pageable.ofSize(10));
    assertNotNull(pendingRoadEvents);
    assertFalse(pendingRoadEvents.getContent().isEmpty());

    // Get the actual pending road event ID from the database
    var pendingRoadEventEntity =
        pendingRoadEventRepository.findPendingRoadEventByRequestId(
            dataHubRoadEventUpdate.getRequestId());
    assertNotNull(pendingRoadEventEntity);

    // Act: Reject the pending road event
    webTestClient
        .delete()
        .uri(baseUrl + "/pending/" + pendingRoadEventEntity.getRequestId())
        .exchange()
        .expectStatus()
        .isNoContent();

    // Verify the pending road event was deleted
    var deletedEntity = pendingRoadEventRepository.findById(pendingRoadEventEntity.getId());
    assertTrue(deletedEntity.isEmpty());
  }

  @Test
  void givenPendingRoadEventDoesNotExist_whenRejectingPendingRoadEvent_thenShouldReturn404() {
    var nonExistentId = faker.number().numberBetween(9000L, Long.MAX_VALUE);

    webTestClient
        .delete()
        .uri(baseUrl + "/pending/" + nonExistentId)
        .exchange()
        .expectStatus()
        .isNotFound();
  }

  @Test
  void givenMultiplePendingRoadEvents_whenRejectingSpecificOne_thenOnlyTargetedEventIsDeleted() {
    // Setup: Create multiple pending road events
    pendingRoadEventRepository.deleteAll();

    var firstRoadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
    var secondRoadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);

    // Create device for first road event
    var firstDeviceIds = new ArrayList<String>();
    var fakeDevice1 =
        FieldDeviceProtoFixtures.buildFakeFieldDeviceBuilderWithRoadEventId(firstRoadEventId);
    FieldDeviceDbo fieldDeviceDbo1 =
        fieldDeviceService.addDevice(
            FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fakeDevice1),
            faker.internet().uuid());
    firstDeviceIds.add(fieldDeviceDbo1.getId());

    // Create device for second road event
    var secondDeviceIds = new ArrayList<String>();
    var fakeDevice2 =
        FieldDeviceProtoFixtures.buildFakeFieldDeviceBuilderWithRoadEventId(secondRoadEventId);
    FieldDeviceDbo fieldDeviceDbo2 =
        fieldDeviceService.addDevice(
            FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fakeDevice2),
            faker.internet().uuid());
    secondDeviceIds.add(fieldDeviceDbo2.getId());

    DataHubRoadEventUpdate firstUpdate =
        RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(
            firstRoadEventId, firstDeviceIds);
    DataHubRoadEventUpdate secondUpdate =
        RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(
            secondRoadEventId, secondDeviceIds);

    roadEventService.addPendingRoadEvent(firstUpdate);
    roadEventService.addPendingRoadEvent(secondUpdate);

    // Find the pending road events
    var firstPendingEntity =
        pendingRoadEventRepository.findPendingRoadEventByRequestId(firstUpdate.getRequestId());
    var secondPendingEntity =
        pendingRoadEventRepository.findPendingRoadEventByRequestId(secondUpdate.getRequestId());

    assertNotNull(firstPendingEntity);
    assertNotNull(secondPendingEntity);

    // Act: Reject only the first pending road event
    webTestClient
        .delete()
        .uri(baseUrl + "/pending/" + firstPendingEntity.getRequestId())
        .exchange()
        .expectStatus()
        .isNoContent();

    // Verify only the first pending road event was deleted
    var deletedFirst = pendingRoadEventRepository.findById(firstPendingEntity.getId());
    var remainingSecond = pendingRoadEventRepository.findById(secondPendingEntity.getId());

    assertTrue(deletedFirst.isEmpty(), "First pending road event should be deleted");
    assertTrue(remainingSecond.isPresent(), "Second pending road event should remain");
  }

  @Test
  void givenPendingRoadEventDoesNotExist_whenApprovingPendingRoadEvent_thenShouldReturn404() {
    var nonExistentRequestId = faker.number().numberBetween(9000L, Long.MAX_VALUE);
    var approvedState = RoadEventFixtures.buildFakeRoadEventPutDto(null);
    approvedState.getRoadSubEvents().forEach(rse -> rse.setDelayCode(testDelayCode));

    webTestClient
        .put()
        .uri(baseUrl + "/pending/" + nonExistentRequestId)
        .bodyValue(approvedState)
        .exchange()
        .expectStatus()
        .isNotFound();
  }

  @Test
  void givenInvalidApprovedStateData_whenApprovingPendingRoadEvent_thenShouldReturn400() {
    // Setup: Create a pending road event
    var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
    var deviceIds = new ArrayList<String>();
    var fakeDevice =
        FieldDeviceProtoFixtures.buildFakeFieldDeviceBuilderWithRoadEventId(roadEventId);
    FieldDeviceDbo fieldDeviceDbo =
        fieldDeviceService.addDevice(
            FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fakeDevice),
            faker.internet().uuid());
    deviceIds.add(fieldDeviceDbo.getId());

    DataHubRoadEventUpdate dataHubRoadEventUpdate =
        RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(roadEventId, deviceIds);

    roadEventService.addPendingRoadEvent(dataHubRoadEventUpdate);

    // Create invalid approved state (missing required fields)
    var invalidApprovedState = RoadEventFixtures.buildFakeRoadEventPutDto(null);
    invalidApprovedState.setName(null); // Required field set to null
    invalidApprovedState.setStatus(null); // Required field set to null

    // Act: Try to approve with invalid data
    webTestClient
        .put()
        .uri(baseUrl + "/pending/" + dataHubRoadEventUpdate.getRequestId())
        .bodyValue(invalidApprovedState)
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void givenEmptyRequestBody_whenApprovingPendingRoadEvent_thenShouldReturn400() {
    // Setup: Create a pending road event
    var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
    var deviceIds = new ArrayList<String>();
    var fakeDevice =
        FieldDeviceProtoFixtures.buildFakeFieldDeviceBuilderWithRoadEventId(roadEventId);
    FieldDeviceDbo fieldDeviceDbo =
        fieldDeviceService.addDevice(
            FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fakeDevice),
            faker.internet().uuid());
    deviceIds.add(fieldDeviceDbo.getId());

    DataHubRoadEventUpdate dataHubRoadEventUpdate =
        RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(roadEventId, deviceIds);

    roadEventService.addPendingRoadEvent(dataHubRoadEventUpdate);

    // Act: Try to approve without request body
    webTestClient
        .put()
        .uri(baseUrl + "/pending/" + dataHubRoadEventUpdate.getRequestId())
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void givenNewRoadEventPutDto_whenSaving_thenShouldReturn200WithCreatedRoadEvent() {
    // Arrange
    var roadEventPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
    roadEventPutDto.getRoadSubEvents().forEach(rse -> rse.setDelayCode(testDelayCode));

    // Act
    var response =
        webTestClient
            .post()
            .uri(baseUrl)
            .bodyValue(roadEventPutDto)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(RoadEventGetDto.class)
            .returnResult()
            .getResponseBody();

    // Assert
    assertNotNull(response);
    assertNotNull(response.getId());

    // Verify it was saved to the database
    var savedRoadEvent = roadEventRepository.findById(response.getId());
    assertTrue(savedRoadEvent.isPresent());
    assertEquals(response.getId(), savedRoadEvent.get().getId());
  }

  @Test
  void givenInvalidRoadEventPutDto_whenSaving_thenShouldReturn400() {
    // Arrange - Create invalid DTO (missing required fields)
    var invalidRoadEventPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
    invalidRoadEventPutDto.setName(null);
    invalidRoadEventPutDto.setStatus(null);

    // Act
    webTestClient
        .put()
        .uri(baseUrl)
        .bodyValue(invalidRoadEventPutDto)
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  @Test
  @DisplayName("POST road event with empty lane list on base layer returns 400")
  void givenBaseLayerWithEmptyLanes_whenSaving_thenShouldReturn400() {
    var clock = TestClocks.fixedUtc(Instant.now());

    var subEvent =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .baseImpact(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN)
            .delayCode(testDelayCode)
            .build();
    subEvent.getBaseLayer().setLanes(List.of()); // empty lanes — the invalid part

    var workType = new WorkTypeDto();
    workType.setCode(WorkType.MAINTENANCE);

    var dto = RoadEventFixtures.deterministicRoadEventPutDto(clock).roadSubEvent(subEvent).build();
    dto.setWorkTypes(List.of(workType));

    webTestClient.post().uri(baseUrl).bodyValue(dto).exchange().expectStatus().isBadRequest();
  }

  @Test
  @DisplayName("POST road event with empty commonRouteNames on sub-event returns 400")
  void givenEmptyCommonRouteNames_whenSaving_thenShouldReturn400() {
    var clock = TestClocks.fixedUtc(Instant.now());

    var subEvent =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .baseImpact(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN)
            .delayCode(testDelayCode)
            .build();
    subEvent.setCommonRouteNames(List.of()); // empty route names — the invalid part

    var workType = new WorkTypeDto();
    workType.setCode(WorkType.MAINTENANCE);

    var dto = RoadEventFixtures.deterministicRoadEventPutDto(clock).roadSubEvent(subEvent).build();
    dto.setWorkTypes(List.of(workType));

    webTestClient.post().uri(baseUrl).bodyValue(dto).exchange().expectStatus().isBadRequest();
  }

  @Test
  @Disabled("Unable to introduce validation for null delayCode on sub-event at this time")
  @DisplayName("POST road event with null delayCode on sub-event returns 400")
  void givenNullDelayCode_whenSaving_thenShouldReturn400() {
    var clock = TestClocks.fixedUtc(Instant.now());

    // deterministicRoadSubEventPutDto defaults delayCode to null
    var subEvent =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .baseImpact(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN)
            .build();

    var workType = new WorkTypeDto();
    workType.setCode(WorkType.MAINTENANCE);

    var dto = RoadEventFixtures.deterministicRoadEventPutDto(clock).roadSubEvent(subEvent).build();
    dto.setWorkTypes(List.of(workType));

    webTestClient.post().uri(baseUrl).bodyValue(dto).exchange().expectStatus().isBadRequest();
  }

  @Test
  void givenExistingRoadEvents_whenListingFor511LiveMap_thenShouldReturnLiveMapEventsDto() {
    // Arrange - Create some road events
    var clock = TestClocks.fixedUtc(Instant.now());
    var today = OffsetDateTime.now(clock);
    var tomorrow = today.plusDays(1);
    var yesterday = today.minusDays(1);
    var laneClosureSubEvent =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .disabled(false)
            .baseImpact(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED)
            .surfaceType(RoadSurfaceType.DIRT)
            .build();

    var speedReductionSubEvent =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .disabled(false)
            .speedReductionMph(25)
            .build();

    var workerPresenceSubEvent =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .disabled(false)
            .workersPresent(true)
            .build();

    var savedRoadEventWithLaneClosure =
        roadEventService.add(
            RoadEventFixtures.deterministicRoadEventPutDto(clock)
                .name("INCLUDE: Road Event With Lane Closure")
                .status(RoadEventStatus.ACTIVE)
                .endDate(tomorrow.toInstant())
                .townIds(List.of(3L)) // Laramie
                .roadSubEvent(laneClosureSubEvent)
                .build());
    var savedRoadSubEventWithLaneClosureKey =
        savedRoadEventWithLaneClosure.getRoadSubEvents().getFirst().getId();

    var savedRoadEventWithSpeedReduction =
        roadEventService.add(
            RoadEventFixtures.deterministicRoadEventPutDto(clock)
                .name("INCLUDE: Road Event With Speed Reduction")
                .status(RoadEventStatus.ACTIVE)
                .startDate(yesterday.toInstant())
                .endDate(tomorrow.toInstant())
                .townIds(List.of(2L)) // Casper
                .roadSubEvent(speedReductionSubEvent)
                .build());
    var savedRoadSubEventWithSpeedReductionKey =
        savedRoadEventWithSpeedReduction.getRoadSubEvents().getFirst().getId();

    var savedRoadEventWithWorkerPresence =
        roadEventService.add(
            RoadEventFixtures.deterministicRoadEventPutDto(clock)
                .name("INCLUDE: Road Event With Worker Presence")
                .status(RoadEventStatus.ACTIVE)
                .endDate(tomorrow.toInstant())
                .roadSubEvent(workerPresenceSubEvent)
                .build());
    var savedRoadSubEventWithWorkerPresenceKey =
        savedRoadEventWithWorkerPresence.getRoadSubEvents().getFirst().getId();

    var residentEngineerContactDto = getProjectContactPutDto("Resident Engineer", 1);
    var otherContactDto = getProjectContactPutDto("Other Contact", 3);

    var savedProjectWithNoCompletionDate =
        projectService.add(
            ProjectFixtures.deterministicProjectPutDto(clock)
                .name("INCLUDE: Project With No Completion Date")
                .endAt(null)
                .addContact(residentEngineerContactDto)
                .addContact(otherContactDto)
                .roadEvent(
                    RoadEventFixtures.deterministicRoadEventPutDto(clock)
                        .name("INCLUDE: Project Road Event With No Completion Date")
                        .status(RoadEventStatus.ACTIVE)
                        .endDate(null)
                        .roadSubEvent(laneClosureSubEvent)
                        .build())
                .build());
    var savedRoadSubEventWithProjectNoCompletionDateKey =
        savedProjectWithNoCompletionDate.getRoadEvent().getRoadSubEvents().getFirst().getId();

    // Act
    var response =
        webTestClient
            .get()
            .uri(baseUrl + "/feeds/511-live-map")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<LiveMapEventsDTO>() {})
            .returnResult()
            .getResponseBody();

    // Assert
    assertNotNull(response);
    assertNotNull(response.getFeatures());

    var features = response.getFeatures();

    var featureWithLaneClosure =
        features.stream()
            .filter(
                f ->
                    f.getProperties()
                        .getRoadSubEventKey()
                        .equals(savedRoadSubEventWithLaneClosureKey))
            .findFirst()
            .orElseThrow();

    assertBasicLiveMapEventValues(
        response,
        savedRoadSubEventWithLaneClosureKey,
        savedRoadEventWithLaneClosure.getDescription(),
        laneClosureSubEvent.getMilePostStart(),
        laneClosureSubEvent.getMilePostEnd(),
        laneClosureSubEvent.getBaseLayer().getRoadSurfaceType().toString(),
        false,
        List.of("Laramie"),
        laneClosureSubEvent.getCommonRouteNames(),
        featureWithLaneClosure.getGeometry());
    assertBasicRoadEventValues(featureWithLaneClosure, savedRoadEventWithLaneClosure);
    assertEquals(
        formatEnumWithPrefixStrip(
            VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED.name(), "VEHICLE_IMPACT_"),
        featureWithLaneClosure.getProperties().getVehicleImpact(),
        "Vehicle impact should match");
    assertNotNull(featureWithLaneClosure.getProperties().getLanes(), "Lanes should not be null");

    var featureWithSpeedReduction =
        features.stream()
            .filter(
                f ->
                    f.getProperties()
                        .getRoadSubEventKey()
                        .equals(savedRoadSubEventWithSpeedReductionKey))
            .findFirst();
    assertTrue(
        featureWithSpeedReduction.isPresent(), "Feature with speed reduction should be present");
    assertBasicLiveMapEventValues(
        response,
        savedRoadSubEventWithSpeedReductionKey,
        savedRoadEventWithSpeedReduction.getDescription(),
        speedReductionSubEvent.getMilePostStart(),
        speedReductionSubEvent.getMilePostEnd(),
        null,
        false,
        List.of("Casper"),
        speedReductionSubEvent.getCommonRouteNames(),
        featureWithSpeedReduction.get().getGeometry());
    assertBasicRoadEventValues(featureWithSpeedReduction.get(), savedRoadEventWithSpeedReduction);
    assertEquals(
        25,
        featureWithSpeedReduction.get().getProperties().getReducedSpeedLimitMph(),
        "Reduced speed limit should match");

    var featureWithWorkerPresence =
        features.stream()
            .filter(
                f ->
                    f.getProperties()
                        .getRoadSubEventKey()
                        .equals(savedRoadSubEventWithWorkerPresenceKey))
            .findFirst();
    assertTrue(
        featureWithWorkerPresence.isPresent(), "Feature with worker presence should be present");
    assertBasicLiveMapEventValues(
        response,
        savedRoadSubEventWithWorkerPresenceKey,
        savedRoadEventWithWorkerPresence.getDescription(),
        workerPresenceSubEvent.getMilePostStart(),
        workerPresenceSubEvent.getMilePostEnd(),
        null,
        true,
        List.of(),
        workerPresenceSubEvent.getCommonRouteNames(),
        featureWithWorkerPresence.get().getGeometry());
    assertBasicRoadEventValues(featureWithWorkerPresence.get(), savedRoadEventWithWorkerPresence);

    var featureWithProjectNoCompletionDate =
        features.stream()
            .filter(
                f ->
                    f.getProperties()
                        .getRoadSubEventKey()
                        .equals(savedRoadSubEventWithProjectNoCompletionDateKey))
            .findFirst();
    assertTrue(
        featureWithProjectNoCompletionDate.isPresent(),
        "Feature with project no completion date should be present");
    assertBasicLiveMapEventValues(
        response,
        savedRoadSubEventWithProjectNoCompletionDateKey,
        savedProjectWithNoCompletionDate.getDescription(),
        laneClosureSubEvent.getMilePostStart(),
        laneClosureSubEvent.getMilePostEnd(),
        laneClosureSubEvent.getBaseLayer().getRoadSurfaceType().toString(),
        false,
        List.of(),
        laneClosureSubEvent.getCommonRouteNames(),
        featureWithProjectNoCompletionDate.get().getGeometry());
    assertEquals(
        savedProjectWithNoCompletionDate.getName(),
        featureWithProjectNoCompletionDate.get().getProperties().getProjectName(),
        "Project name should match");
    assertEquals(
        savedProjectWithNoCompletionDate.getNumber(),
        featureWithProjectNoCompletionDate.get().getProperties().getProjectNumber(),
        "Project number should match");

    assertEquals(
        savedProjectWithNoCompletionDate.getContractor().getName(),
        featureWithProjectNoCompletionDate.get().getProperties().getContractor().getName(),
        "Contractor name should match");
    assertEquals(
        savedProjectWithNoCompletionDate.getContacts().getFirst().getContact().getFirstName(),
        featureWithProjectNoCompletionDate.get().getProperties().getContact().getFirstName(),
        "Contact first name should match");
    assertEquals(
        savedProjectWithNoCompletionDate.getContacts().getFirst().getContact().getLastName(),
        featureWithProjectNoCompletionDate.get().getProperties().getContact().getLastName(),
        "Contact last name should match");
    assertEquals(
        savedProjectWithNoCompletionDate.getContacts().getFirst().getContact().getPhone(),
        featureWithProjectNoCompletionDate.get().getProperties().getContact().getPhone(),
        "Contact phone should match");
    assertEquals(
        savedProjectWithNoCompletionDate.getContacts().getFirst().getContact().getEmail(),
        featureWithProjectNoCompletionDate.get().getProperties().getContact().getEmail(),
        "Contact email should match");
  }

  @Test
  void givenLayerSubEventsOnSameSegment_whenListingFor511LiveMap_thenShouldMergeProperties() {
    var clock = TestClocks.fixedUtc(Instant.now());
    var tomorrow = OffsetDateTime.now(clock).plusDays(1);
    var base =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .disabled(false)
            .baseImpact(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED)
            .surfaceType(RoadSurfaceType.DIRT)
            .build();
    var speed =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .disabled(false)
            .speedReductionMph(35)
            .delayCode(testDelayCode)
            .build();
    var higherSpeed =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .disabled(false)
            .speedReductionMph(55)
            .build();
    var workers =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .disabled(false)
            .workersPresent(true)
            .build();

    var saved =
        roadEventService.add(
            RoadEventFixtures.deterministicRoadEventPutDto(clock)
                .name("Merged Live Map Layers")
                .status(RoadEventStatus.ACTIVE)
                .endDate(tomorrow.toInstant())
                .roadSubEvents(List.of(base, higherSpeed, workers, speed))
                .build());

    var response =
        webTestClient
            .get()
            .uri(baseUrl + "/feeds/511-live-map")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(LiveMapEventsDTO.class)
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    var matchingFeatures =
        response.getFeatures().stream()
            .filter(
                feature ->
                    "Merged Live Map Layers".equals(feature.getProperties().getProjectName()))
            .toList();
    assertEquals(1, matchingFeatures.size(), "same-segment layers should produce one feature");

    var feature = matchingFeatures.getFirst();
    var properties = feature.getProperties();
    var baseSubEventId =
        saved.getRoadSubEvents().stream()
            .filter(roadSubEvent -> roadSubEvent.getBaseLayer() != null)
            .findFirst()
            .orElseThrow()
            .getId();
    assertEquals(baseSubEventId, properties.getRoadSubEventKey());
    assertEquals("Dirt", properties.getRoadSurfaceType());
    assertEquals("Some Lanes Closed", properties.getVehicleImpact());
    assertEquals(35, properties.getReducedSpeedLimitMph());
    assertEquals("Test delay: Test", properties.getDelayCodeDescription());
    assertTrue(properties.getAreWorkersPresent());
    assertFalse(properties.getLanes().isEmpty());
    assertNotNull(properties.getLastUpdated());
  }

  @Test
  void givenTownAndRouteFilters_whenListingFor511LiveMap_thenShouldReturnFilteredEvents() {
    // Arrange
    var clock = TestClocks.fixedUtc(Instant.now());
    var tomorrow = OffsetDateTime.now(clock).plusDays(1);

    var laramieEvent =
        roadEventService.add(
            RoadEventFixtures.deterministicRoadEventPutDto(clock)
                .name("Laramie I-80 Event")
                .status(RoadEventStatus.ACTIVE)
                .endDate(tomorrow.toInstant())
                .townIds(List.of(3L)) // Laramie
                .roadSubEvent(
                    RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
                        .commonRouteNames(List.of("I-80"))
                        .disabled(false)
                        .speedReductionMph(25)
                        .build())
                .build());

    var casperEvent =
        roadEventService.add(
            RoadEventFixtures.deterministicRoadEventPutDto(clock)
                .name("Casper I-25 Event")
                .status(RoadEventStatus.ACTIVE)
                .endDate(tomorrow.toInstant())
                .townIds(List.of(2L)) // Casper
                .roadSubEvent(
                    RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
                        .commonRouteNames(List.of("I-25"))
                        .disabled(false)
                        .speedReductionMph(35)
                        .build())
                .build());

    // Act & Assert - Filter by town
    var laramieResponse =
        webTestClient
            .get()
            .uri(
                uriBuilder ->
                    uriBuilder
                        .path(baseUrl + "/feeds/511-live-map")
                        .queryParam("town", "Laramie")
                        .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(LiveMapEventsDTO.class)
            .returnResult()
            .getResponseBody();

    assertNotNull(laramieResponse);
    assertTrue(
        laramieResponse.getFeatures().stream()
            .allMatch(f -> f.getProperties().getTowns().contains("Laramie")));
    assertTrue(
        laramieResponse.getFeatures().stream()
            .noneMatch(f -> f.getProperties().getTowns().contains("Casper")));

    // Act & Assert - Filter by route
    var i25Response =
        webTestClient
            .get()
            .uri(
                uriBuilder ->
                    uriBuilder
                        .path(baseUrl + "/feeds/511-live-map")
                        .queryParam("route", "I-25")
                        .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(LiveMapEventsDTO.class)
            .returnResult()
            .getResponseBody();

    assertNotNull(i25Response);
    assertTrue(
        i25Response.getFeatures().stream()
            .allMatch(f -> f.getProperties().getRoads().contains("I-25")));
    assertTrue(
        i25Response.getFeatures().stream()
            .noneMatch(f -> f.getProperties().getRoads().contains("I-80")));

    // Act & Assert - Filter by both
    var bothResponse =
        webTestClient
            .get()
            .uri(
                uriBuilder ->
                    uriBuilder
                        .path(baseUrl + "/feeds/511-live-map")
                        .queryParam("town", "Laramie")
                        .queryParam("route", "I-80")
                        .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(LiveMapEventsDTO.class)
            .returnResult()
            .getResponseBody();

    assertNotNull(bothResponse);
    assertTrue(
        bothResponse.getFeatures().stream()
            .anyMatch(
                f ->
                    f.getProperties().getTowns().contains("Laramie")
                        && f.getProperties().getRoads().contains("I-80")));
  }

  @Test
  void
      givenExistingRoadEvents_whenRequestingConstructionFeed_thenShouldReturnConstructionFeedDto() {
    // Arrange - Create a road event
    var clock = TestClocks.fixedUtc(Instant.now());
    var tomorrow = OffsetDateTime.now(clock).plusDays(1);
    var laneClosureSubEvent =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .disabled(false)
            .baseImpact(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED)
            .surfaceType(RoadSurfaceType.PAVED)
            .build();

    var savedRoadEvent =
        roadEventService.add(
            RoadEventFixtures.deterministicRoadEventPutDto(clock)
                .name("Construction Feed Event")
                .status(RoadEventStatus.ACTIVE)
                .endDate(tomorrow.toInstant())
                .roadSubEvent(laneClosureSubEvent)
                .build());

    // Act
    var response =
        webTestClient
            .get()
            .uri(baseUrl + "/feeds/construction")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(ConstructionFeedDTO.class)
            .returnResult()
            .getResponseBody();

    // Assert
    assertNotNull(response, "Response should not be null");
    assertNotNull(response.getConstruction(), "Construction list should not be null");
    assertTrue(response.getConstructionCount() >= 1, "Construction count should be at least 1");
    assertNotNull(response.getDelayCodes(), "Delay codes reference data should not be null");
    assertNotNull(
        response.getSurfaceCodeDescriptions(),
        "Surface code descriptions reference data should not be null");
    assertFalse(
        response.getSurfaceCodeDescriptions().isEmpty(),
        "Surface code descriptions reference data should not be empty");

    var item =
        response.getConstruction().stream()
            .filter(i -> i.getName().equals("Construction Feed Event"))
            .findFirst()
            .orElseThrow(() -> new AssertionError("Expected construction item not found in feed"));

    assertEquals("Construction Feed Event", item.getName(), "Road event name in feed should match");
    assertEquals("ACTIVE", item.getStatus(), "Road event status in feed should match");
    assertTrue(item.getInclude(), "Include field should be true for enabled events");
    assertFalse(
        item.getSectionDisabled(), "Section disabled should be false for enabled events in feed");
    assertNotNull(item.getGeometry(), "Geometry should not be null");
    assertNotNull(item.getMidPoint(), "Midpoint geometry should not be null");

    assertNotNull(item.getHighways(), "Highways list should not be null");
    assertFalse(item.getHighways().isEmpty(), "Highways list should not be empty");
    assertTrue(
        item.getHighways().contains("I80"), "Highways should contain 'I80' from the fixture");

    // Verify coordinates and mileposts
    assertTrue(item.getLatitude() != 0.0, "Latitude should not be zero");
    assertTrue(item.getLongitude() != 0.0, "Longitude should not be zero");
    assertEquals(
        100.0f,
        item.getFromMilepost(),
        0.001f,
        "From milepost should match the fixture start milepost");
    assertEquals(
        101.0f, item.getToMilepost(), 0.001f, "To milepost should match the fixture end milepost");

    // Verify date format using ISO_OFFSET_DATE_TIME
    assertNotNull(item.getStartDate(), "Start date should not be null");
    assertDoesNotThrow(
        () -> OffsetDateTime.parse(item.getStartDate(), DateTimeFormatter.ISO_OFFSET_DATE_TIME),
        "Start date should be in ISO_OFFSET_DATE_TIME format: " + item.getStartDate());

    assertNotNull(item.getCompletionDate(), "Completion date should not be null");
    assertDoesNotThrow(
        () ->
            OffsetDateTime.parse(item.getCompletionDate(), DateTimeFormatter.ISO_OFFSET_DATE_TIME),
        "Completion date should be in ISO_OFFSET_DATE_TIME format: " + item.getCompletionDate());

    // Verify Mountain Time offset (America/Denver: -07:00 MST or -06:00 MDT)
    assertTrue(
        item.getStartDate().endsWith("-07:00") || item.getStartDate().endsWith("-06:00"),
        "Start date should have Mountain Time offset: " + item.getStartDate());
    assertFalse(
        item.getStartDate().contains("."),
        "Start date should not contain sub-second digits: " + item.getStartDate());
    assertTrue(
        item.getCompletionDate().endsWith("-07:00") || item.getCompletionDate().endsWith("-06:00"),
        "Completion date should have Mountain Time offset: " + item.getCompletionDate());
    assertFalse(
        item.getCompletionDate().contains("."),
        "Completion date should not contain sub-second digits: " + item.getCompletionDate());

    // Verify surface mapping ("PAVED" -> "P")
    assertNotNull(item.getSurface(), "Surface list should not be null");
    assertTrue(item.getSurface().contains("P"), "Surface list should contain 'P' for PAVED");

    // Verify delays (fixture default is empty, but the sub-event is lane closure)
    assertNotNull(item.getDelays(), "Delays list should not be null");
  }

  private static @NonNull ProjectContactPutDto getProjectContactPutDto(
      String typeName, Integer typeId) {
    var residentEngineerContactType = new ContactTypeDto();
    residentEngineerContactType.setName(typeName);
    residentEngineerContactType.setId(typeId);

    var residentEngineerContact = new ContactPutDto();
    residentEngineerContact.setActive(true);
    residentEngineerContact.setFirstName(faker.name().firstName());
    residentEngineerContact.setLastName(faker.name().lastName());
    residentEngineerContact.setEmail(faker.internet().emailAddress());
    residentEngineerContact.setPhone(faker.phoneNumber().phoneNumber());

    var residentEngineerContactDto = new ProjectContactPutDto();
    residentEngineerContactDto.setContactType(residentEngineerContactType);
    residentEngineerContactDto.setContact(residentEngineerContact);
    return residentEngineerContactDto;
  }

  private void assertBasicLiveMapEventValues(
      LiveMapEventsDTO actualDto,
      Long roadSubEventKey,
      String workDescription,
      BigDecimal fromRm,
      BigDecimal toRm,
      String roadSurfaceType,
      Boolean areWorkersPresent,
      List<String> towns,
      List<String> roads,
      Geometry geometry) {
    var feature =
        actualDto.getFeatures().stream()
            .filter(f -> f.getProperties().getRoadSubEventKey().equals(roadSubEventKey))
            .findFirst();
    assertTrue(
        feature.isPresent(),
        "Feature with roadSubEventKey " + roadSubEventKey + " should be present");
    var properties = feature.get().getProperties();
    assertEquals(workDescription, properties.getWorkDescription(), "Work description should match");
    assertEquals(
        fromRm.stripTrailingZeros(),
        properties.getFromRm().stripTrailingZeros(),
        "From RM should match");
    assertEquals(
        toRm.stripTrailingZeros(), properties.getToRm().stripTrailingZeros(), "To RM should match");
    assertEquals(
        formatEnumWithPrefixStrip(roadSurfaceType, ""),
        properties.getRoadSurfaceType(),
        "Road surface type should match");
    assertEquals(
        areWorkersPresent, properties.getAreWorkersPresent(), "Are workers present should match");
    assertEquals(towns, properties.getTowns(), "Towns should match");
    assertEquals(roads, properties.getRoads(), "Roads should match");

    assertNotNull(geometry, "Geometry should not be null");
    assertNotNull(properties.getLastUpdated(), "Last updated should not be null in properties");
    assertEquals(
        0,
        properties.getLastUpdated().getNano(),
        "Last updated should have no sub-second precision");

    GeoJSONPoint geoJSONPoint =
        assertInstanceOf(GeoJSONPoint.class, geometry, "Geometry should be of type GeoJSONPoint");
    assertEquals(2, geoJSONPoint.getCoordinates().size(), "Geometry should have 2 coordinates");
  }

  private void assertBasicRoadEventValues(
      LiveMapEventsDTO.LiveMapFeatureDTO actual, RoadEventGetDto expected) {
    // if road event, projectNumber, hyperlink, contractor, contact should be null
    assertNull(actual.getProperties().getProjectNumber(), "Project number should not be null");
    assertNull(actual.getProperties().getHyperlink(), "Hyperlink should be null");
    assertNull(
        actual.getProperties().getContractor(),
        "Contractor should be null because the contractor is only set for project road events");
    assertNull(
        actual.getProperties().getContact(),
        "Contact should be null because the contact is only publicly available for project road events");
    assertEquals(
        expected.getDescription(),
        actual.getProperties().getWorkDescription(),
        "Work description should match");
    if (expected.getRoadEventRecurrence() != null) {
      assertEquals(
          expected.getRoadEventRecurrence().getEndDate(),
          actual.getProperties().getRoadEventRecurrence().getEndDate(),
          "Road event recurrence end date should match");
      assertEquals(
          expected.getRoadEventRecurrence().getStartDate(),
          actual.getProperties().getRoadEventRecurrence().getStartDate(),
          "Road event recurrence start date should match");
      assertEquals(
          expected.getRoadEventRecurrence().getStartTime(),
          actual.getProperties().getRoadEventRecurrence().getStartTime(),
          "Road event recurrence start time should match");
      assertEquals(
          expected.getRoadEventRecurrence().getEndTime(),
          actual.getProperties().getRoadEventRecurrence().getEndTime(),
          "Road event recurrence end time should match");
      assertEquals(
          expected.getRoadEventRecurrence().getMonday(),
          actual.getProperties().getRoadEventRecurrence().getMonday(),
          "Road event recurrence Monday flag should match");
      assertEquals(
          expected.getRoadEventRecurrence().getTuesday(),
          actual.getProperties().getRoadEventRecurrence().getTuesday(),
          "Road event recurrence Tuesday flag should match");
      assertEquals(
          expected.getRoadEventRecurrence().getWednesday(),
          actual.getProperties().getRoadEventRecurrence().getWednesday(),
          "Road event recurrence Wednesday flag should match");
      assertEquals(
          expected.getRoadEventRecurrence().getThursday(),
          actual.getProperties().getRoadEventRecurrence().getThursday(),
          "Road event recurrence Thursday flag should match");
      assertEquals(
          expected.getRoadEventRecurrence().getFriday(),
          actual.getProperties().getRoadEventRecurrence().getFriday(),
          "Road event recurrence Friday flag should match");
      assertEquals(
          expected.getRoadEventRecurrence().getSaturday(),
          actual.getProperties().getRoadEventRecurrence().getSaturday(),
          "Road event recurrence Saturday flag should match");
      assertEquals(
          expected.getRoadEventRecurrence().getSunday(),
          actual.getProperties().getRoadEventRecurrence().getSunday(),
          "Road event recurrence Sunday flag should match");
    }
  }

  @Test
  void givenRoadEventPutDtoWithId_whenSaving_thenShouldReturn200WithUpdatedRoadEvent() {
    // Arrange - Create a road event first
    var putDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
    putDto.getRoadSubEvents().forEach(rse -> rse.setDelayCode(testDelayCode));
    var created =
        webTestClient
            .post()
            .uri(baseUrl)
            .bodyValue(putDto)
            .exchange()
            .expectBody(RoadEventGetDto.class)
            .returnResult()
            .getResponseBody();
    assertNotNull(created);

    // Create an update with the same ID but different values
    var updatePutDto = RoadEventFixtures.buildFakeRoadEventPutDtoFromExisting(created);
    updatePutDto.getRoadSubEvents().forEach(rse -> rse.setDelayCode(testDelayCode));

    // Act
    var response =
        webTestClient
            .put()
            .uri(baseUrl)
            .bodyValue(updatePutDto)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(RoadEventGetDto.class)
            .returnResult()
            .getResponseBody();

    // Assert
    assertNotNull(response);
    assertEquals(created.getId(), response.getId());
    assertEquals(updatePutDto.getName(), response.getName());
    assertEquals(updatePutDto.getDescription(), response.getDescription());
  }

  @Test
  void givenNonExistentRoadEventId_whenSaving_thenShouldReturn404() {
    // Arrange
    var roadEventPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(Long.MAX_VALUE);
    roadEventPutDto.getRoadSubEvents().forEach(rse -> rse.setDelayCode(testDelayCode));

    // Act
    webTestClient
        .put()
        .uri(baseUrl)
        .bodyValue(roadEventPutDto)
        .exchange()
        .expectStatus()
        .isNotFound();
  }

  @Test
  void givenExistingRoadEvents_whenRequestingXmlFeed_thenShouldReturnXmlContent() {
    // Arrange - Create a road event with a sub-event that has a base layer
    var clock = TestClocks.fixedUtc(Instant.now());
    var tomorrow = OffsetDateTime.now(clock).plusDays(1);

    var baseSubEvent =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .disabled(false)
            .baseImpact(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED)
            .surfaceType(RoadSurfaceType.DIRT)
            .build();
    baseSubEvent.setMilePostStart(BigDecimal.valueOf(141.0));
    baseSubEvent.setMilePostEnd(BigDecimal.valueOf(149.0));

    // Create a worker presence sub-event (non-BASE) for the same road event
    var workerSubEvent =
        RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
            .disabled(false)
            .workersPresent(true)
            .build();
    workerSubEvent.setMilePostStart(BigDecimal.valueOf(141.0));
    workerSubEvent.setMilePostEnd(BigDecimal.valueOf(149.0));

    roadEventService.add(
        RoadEventFixtures.deterministicRoadEventPutDto(clock)
            .name("XML Feed Event")
            .status(RoadEventStatus.ACTIVE)
            .endDate(tomorrow.toInstant())
            .roadSubEvents(List.of(baseSubEvent, workerSubEvent))
            .build());

    // Act
    var response =
        webTestClient
            .get()
            .uri(baseUrl + "/feeds/xml")
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType("application/xml")
            .expectBody(RoadEventsXmlFeedDto.class)
            .returnResult()
            .getResponseBody();

    // Assert
    assertNotNull(response);
    assertNotNull(response.getEvents());

    assertFalse(response.getEvents().isEmpty(), "Events list should not be empty");
    // Should have 2 events in feed (one for each RoadSubEvent)
    assertEquals(2, response.getEvents().size(), "Should have exactly 2 events");

    for (var xmlEvent : response.getEvents()) {
      assertNotNull(xmlEvent.getTimestamp());
      // Verify timestamp: parseable, Mountain Time offset, second-level precision
      var parsedTimestamp =
          OffsetDateTime.parse(xmlEvent.getTimestamp(), DateTimeFormatter.ISO_OFFSET_DATE_TIME);
      assertTrue(
          parsedTimestamp.getOffset().getId().equals("-07:00")
              || parsedTimestamp.getOffset().getId().equals("-06:00"),
          "Timestamp should have Mountain Time (America/Denver) offset: "
              + xmlEvent.getTimestamp());
      assertEquals(0, parsedTimestamp.getNano(), "Timestamp should have no sub-second precision");

      assertNotNull(xmlEvent.getConstruction());
      // Both sub-events should have surface code 3 (DIRT) from the BASE sibling
      assertEquals(3, xmlEvent.getConstruction().getSurfaceCode());
      assertEquals(8.0f, xmlEvent.getConstruction().getLength()); // |149.0 - 141.0| = 8.0
      assertNotNull(xmlEvent.getConstruction().getCompletion());
      // Verify completion: parseable, Mountain Time offset, second-level precision
      var parsedCompletion =
          OffsetDateTime.parse(
              xmlEvent.getConstruction().getCompletion(), DateTimeFormatter.ISO_OFFSET_DATE_TIME);
      assertTrue(
          parsedCompletion.getOffset().getId().equals("-07:00")
              || parsedCompletion.getOffset().getId().equals("-06:00"),
          "Completion should have Mountain Time (America/Denver) offset: "
              + xmlEvent.getConstruction().getCompletion());
      assertEquals(0, parsedCompletion.getNano(), "Completion should have no sub-second precision");

      assertNotNull(xmlEvent.getLocation());
      assertNotNull(xmlEvent.getLocation().getLrsLine());
      assertNotNull(xmlEvent.getLocation().getLrsLine().getRoute());
    }
  }

  @Nested
  @DisplayName("XML Feed Route Bidirectional Indicator")
  class XmlFeedRouteBidirectionalTests {

    @Test
    @DisplayName("Route ending in 'I' with BOTH direction should replace trailing 'I' with 'B'")
    void givenRouteEndingWithI_andBothDirection_whenRequestingXmlFeed_thenRouteShouldEndWithB() {
      var clock = TestClocks.fixedUtc(Instant.now());
      var tomorrow = OffsetDateTime.now(clock).plusDays(1);

      var subEvent =
          RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
              .disabled(false)
              .route("ML80I")
              .cardinalDirection(CardinalDirectionDto.BOTH)
              .baseImpact(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN)
              .build();

      roadEventService.add(
          RoadEventFixtures.deterministicRoadEventPutDto(clock)
              .name("XML Route I to B Test")
              .status(RoadEventStatus.ACTIVE)
              .endDate(tomorrow.toInstant())
              .roadSubEvent(subEvent)
              .build());

      var response =
          webTestClient
              .get()
              .uri(baseUrl + "/feeds/xml")
              .exchange()
              .expectStatus()
              .isOk()
              .expectBody(RoadEventsXmlFeedDto.class)
              .returnResult()
              .getResponseBody();

      assertNotNull(response);
      assertFalse(response.getEvents().isEmpty());
      assertTrue(
          response.getEvents().stream()
              .allMatch(e -> "ML80B".equals(e.getLocation().getLrsLine().getRoute())),
          "Route 'ML80I' with BOTH direction should become 'ML80B' in the XML feed");
    }

    @Test
    @DisplayName("Route ending in 'I' with non-BOTH direction should keep trailing 'I'")
    void givenRouteEndingWithI_andNonBothDirection_whenRequestingXmlFeed_thenRouteShouldKeepI() {
      var clock = TestClocks.fixedUtc(Instant.now());
      var tomorrow = OffsetDateTime.now(clock).plusDays(1);

      var subEvent =
          RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
              .disabled(false)
              .route("ML80I")
              .cardinalDirection(CardinalDirectionDto.INNER_LOOP)
              .baseImpact(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN)
              .build();

      roadEventService.add(
          RoadEventFixtures.deterministicRoadEventPutDto(clock)
              .name("XML Route I non-BOTH Test")
              .status(RoadEventStatus.ACTIVE)
              .endDate(tomorrow.toInstant())
              .roadSubEvent(subEvent)
              .build());

      var response =
          webTestClient
              .get()
              .uri(baseUrl + "/feeds/xml")
              .exchange()
              .expectStatus()
              .isOk()
              .expectBody(RoadEventsXmlFeedDto.class)
              .returnResult()
              .getResponseBody();

      assertNotNull(response);
      assertFalse(response.getEvents().isEmpty());
      assertTrue(
          response.getEvents().stream()
              .allMatch(e -> "ML80I".equals(e.getLocation().getLrsLine().getRoute())),
          "Route 'ML80I' with non-BOTH direction should remain 'ML80I' in the XML feed");
    }
  }

  @Nested
  @DisplayName("Project Assignment")
  class ProjectAssignmentTests {
    @Test
    void givenExistingRoadEvent_andExistingProject_assignsRoadEventToProject() {
      var projectDbo = ProjectFixtures.getProjectDbo(OffsetDateTime.now(), OffsetDateTime.now());
      projectDbo.setKey(null);
      var savedProject = projectRepository.save(projectDbo);
      assertNotNull(savedProject);

      var roadEventDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var roadEventGetDto = roadEventService.add(roadEventDto);
      assertNotNull(roadEventGetDto);

      // Act
      webTestClient
          .put()
          .uri(baseUrl + "/" + roadEventGetDto.getId() + "/project/" + savedProject.getKey())
          .exchange()
          .expectStatus()
          .isOk();

      // Verify
      var roadEventDbo = roadEventRepository.findById(roadEventGetDto.getId()).orElseThrow();
      assertEquals(
          roadEventDbo.getProject().getKey(),
          savedProject.getKey(),
          "Road Event should be assigned to project");
    }

    @Test
    void givenExistingRoadEvent_andNonExistentProject_returns404() {
      var roadEventDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var roadEventGetDto = roadEventService.add(roadEventDto);
      assertNotNull(roadEventGetDto);

      // Act
      webTestClient
          .put()
          .uri(baseUrl + "/" + roadEventGetDto.getId() + "/project/" + Long.MAX_VALUE)
          .exchange()
          .expectStatus()
          .isNotFound();
    }

    @Test
    void givenNonExistentRoadEvent_returns404() {
      webTestClient
          .put()
          .uri(baseUrl + "/" + Long.MAX_VALUE + "/project/" + Long.MAX_VALUE)
          .exchange()
          .expectStatus()
          .isNotFound();
    }

    @Test
    void givenExistingRoadEvent_andExistingProjectAssignment_returns200() {
      var projectDbo = ProjectFixtures.getProjectDbo(OffsetDateTime.now(), OffsetDateTime.now());
      projectDbo.setKey(null);
      var savedProject = projectRepository.save(projectDbo);
      assertNotNull(savedProject);

      var roadEventDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var roadEventGetDto = roadEventService.add(roadEventDto);
      assertNotNull(roadEventGetDto);

      // Assign to project
      webTestClient
          .put()
          .uri(baseUrl + "/" + roadEventGetDto.getId() + "/project/" + savedProject.getKey())
          .exchange()
          .expectStatus()
          .isOk();

      // Act
      webTestClient
          .delete()
          .uri(baseUrl + "/" + roadEventGetDto.getId() + "/project")
          .exchange()
          .expectStatus()
          .isOk();

      // Verify
      var roadEventDbo = roadEventRepository.findById(roadEventGetDto.getId()).orElseThrow();
      assertNull(roadEventDbo.getProject(), "Road Event should not be assigned to any project");
    }

    @Test
    void givenExistingRoadEvent_andEmptyProjectAssignment_returns200() {
      var roadEventDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var roadEventGetDto = roadEventService.add(roadEventDto);
      assertNotNull(roadEventGetDto);

      webTestClient
          .delete()
          .uri(baseUrl + "/" + roadEventGetDto.getId() + "/project")
          .exchange()
          .expectStatus()
          .isOk();
    }

    @Test
    void givenNonExistentRoadEvent_unassign_returns404() {
      webTestClient
          .delete()
          .uri(baseUrl + "/" + Long.MAX_VALUE + "/project")
          .exchange()
          .expectStatus()
          .isNotFound();
    }
  }
}
