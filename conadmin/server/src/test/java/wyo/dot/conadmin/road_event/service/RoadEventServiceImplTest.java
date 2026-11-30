package wyo.dot.conadmin.road_event.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static wyo.dot.conadmin.util.RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents;

import com.google.protobuf.InvalidProtocolBufferException;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.datafaker.Faker;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.RevisionMetadata;
import org.springframework.data.history.Revisions;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import wyo.dot.conadmin.contact_type.ContactTypeDto;
import wyo.dot.conadmin.delay.DelayRepository;
import wyo.dot.conadmin.event_recurrence.repo.EventRecurrenceDbo;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.field_device.FieldDeviceService;
import wyo.dot.conadmin.internal.events.DatahubNotifier;
import wyo.dot.conadmin.internal.events.RoadEventDeletedEvent;
import wyo.dot.conadmin.internal.events.RoadEventRejectionEvent;
import wyo.dot.conadmin.internal.events.RoadEventUpdatedEvent;
import wyo.dot.conadmin.internal.events.TimSyncEvent;
import wyo.dot.conadmin.notification.NotificationService;
import wyo.dot.conadmin.notification.events.NotificationListener;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.project.service.ProjectGetDto;
import wyo.dot.conadmin.project.service.ProjectPutDto;
import wyo.dot.conadmin.project.service.ProjectService;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEvent;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventAction;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventHistory;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventHistoryRepository;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventRepository;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventRepository;
import wyo.dot.conadmin.road_event.repo.RoadEventStatus;
import wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType;
import wyo.dot.conadmin.road_sub_event.repo.LaneStatus;
import wyo.dot.conadmin.road_sub_event.repo.LaneType;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventRepository;
import wyo.dot.conadmin.road_sub_event.repo.VehicleImpact;
import wyo.dot.conadmin.road_sub_event.service.LanePutDto;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventMapper;
import wyo.dot.conadmin.tim.TimPublishingListener;
import wyo.dot.conadmin.town.repo.TownDbo;
import wyo.dot.conadmin.town.repo.TownRepository;
import wyo.dot.conadmin.town.service.TownGetDto;
import wyo.dot.conadmin.util.*;
import wyo.dot.protobuf.CreateRoadEvent;
import wyo.dot.protobuf.DataHubRoadEventUpdate;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.TypeOfWork;
import wyo.dot.protobuf.UpdateRoadEvent;
import wyo.dot.protobuf.WorkTypeName;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = {
      "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
      "spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.ByteArraySerializer",
      "spring.kafka.listener.auto-startup=false"
    })
class RoadEventServiceImplTest extends BaseTestContainerTest {

  @Autowired private RoadEventService roadEventService;
  @Autowired private RoadEventRepository roadEventRepository;
  @Autowired private FieldDeviceService fieldDeviceService;
  @Autowired private ProjectService projectService;
  @Autowired private RoadSubEventRepository roadSubEventRepository;
  @Autowired private DelayRepository delayRepository;
  @Autowired private PendingRoadEventHistoryRepository pendingRoadEventHistoryRepository;
  @Autowired private PendingRoadEventRepository pendingRoadEventRepository;
  @Autowired private RoadEventMapper roadEventMapper;
  @Autowired private RoadSubEventMapper roadSubEventMapper;
  @Autowired private RoadEventProtoMapper roadEventProtoMapper;

  @MockitoBean private DatahubNotifier datahubNotifier;
  @MockitoBean private NotificationListener notificationListener;
  @MockitoBean private NotificationService notificationService;
  @MockitoBean private KafkaTemplate<String, byte[]> kafkaTemplate;
  @MockitoBean private TimPublishingListener timPublishingListener;

  private final Faker faker = new Faker();
  @Autowired private ProjectRepository projectRepository;
  @Autowired private TownRepository townRepository;

  @AfterEach
  void tearDown() {
    pendingRoadEventRepository.deleteAll();
    pendingRoadEventHistoryRepository.deleteAll();
    roadEventRepository.deleteAll();
  }

  @Nested
  @DisplayName("Add and Update Road Events")
  class AddAndUpdateRoadEvents {
    @Test
    void givenRoadEventPutDtoWithoutId_add_createsNewRoadEvent() {
      // Arrange
      var roadEventPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);

      // Act
      var result = roadEventService.add(roadEventPutDto);

      // Assert
      assertNotNull(result);
      assertNotNull(result.getId());

      // Verify it was saved to the database
      var savedRoadEvent = roadEventRepository.findById(result.getId());
      assertTrue(savedRoadEvent.isPresent());
      assertEquals(result.getId(), savedRoadEvent.get().getId());
    }

    @Test
    void givenRoadEventPutDtoWithId_update_updatesExistingRoadEvent() {
      // Arrange - Create a road event first
      var testDelay = delayRepository.save(DelayFixtures.buildTestDelay("Update Delay"));

      var originalPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var created = roadEventService.add(originalPutDto);

      // Create an update with the same ID but different values
      var updatePutDto = RoadEventFixtures.buildFakeRoadEventPutDtoFromExisting(created);
      var firstRSE = updatePutDto.getRoadSubEvents().getFirst();
      firstRSE.setDelayCode(testDelay.getId());

      // Act
      var result = roadEventService.update(updatePutDto);

      // Assert
      assertNotNull(result);
      assertEquals(created.getId(), result.getId());
      assertEquals(updatePutDto.getName(), result.getName());
      assertEquals(updatePutDto.getDescription(), result.getDescription());

      // Verify delay persists through the update cycle
      var firstUpdatedSubEvent =
          result.getRoadSubEvents().stream()
              .filter(rse -> rse.getId().equals(firstRSE.getId()))
              .findFirst()
              .orElseThrow(() -> new AssertionError("RSE not found in updated road event"));
      assertNotNull(firstUpdatedSubEvent.getDelayCode(), "Delay should be present after update");
      assertEquals(
          testDelay.getId(),
          firstUpdatedSubEvent.getDelayCode().getCode(),
          "Delay code should match after update");

      // Verify it was updated in the database
      var updatedRoadEvent = roadEventRepository.findById(result.getId());
      assertTrue(updatedRoadEvent.isPresent());
      assertEquals(updatePutDto.getName(), updatedRoadEvent.get().getName());
      assertEquals(updatePutDto.getDescription(), updatedRoadEvent.get().getDescription());
    }

    @Test
    void givenNonExistentRoadEventId_update_throwsEntityNotFoundException() {
      // Arrange
      var roadEventPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(Long.MAX_VALUE);

      // Act & Assert
      assertThrows(EntityNotFoundException.class, () -> roadEventService.update(roadEventPutDto));
    }

    @Test
    void givenRoadEventWithSubEvents_add_handlesChildRecordsAndAudits() {
      // Arrange
      var testDelay = delayRepository.save(DelayFixtures.buildTestDelay("Test Delay"));

      var roadEventPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      roadEventPutDto.getRoadSubEvents().getFirst().setDelayCode(testDelay.getId());

      // Act
      var result = roadEventService.add(roadEventPutDto);

      // Assert
      assertNotNull(result);
      assertNotNull(result.getId());
      assertEquals(roadEventPutDto.getRoadSubEvents().size(), result.getRoadSubEvents().size());
      assertRoadEventAuditTrail(result.id, 1, RevisionMetadata.RevisionType.INSERT);

      // Verify delay round-trips on the GetDto
      var firstSubEvent = result.getRoadSubEvents().getFirst();
      assertNotNull(firstSubEvent.getDelayCode(), "Delay should be present on the returned GetDto");
      assertEquals(
          testDelay.getId(), firstSubEvent.getDelayCode().getCode(), "Delay code should match");

      // Verify child records saved
      var savedRoadEvent = roadEventRepository.findById(result.getId()).orElseThrow();
      assertEquals(
          roadEventPutDto.getRoadSubEvents().size(), savedRoadEvent.getRoadSubEvents().size());

      // Verify delay FK persisted on the DBO
      var firstDbo =
          savedRoadEvent.getRoadSubEvents().stream()
              .filter(dbo -> dbo.getId().equals(firstSubEvent.getId()))
              .findFirst()
              .orElseThrow();
      assertNotNull(firstDbo.getDelayCode(), "Delay FK should be persisted on the DBO");
      assertEquals(
          testDelay.getId(), firstDbo.getDelayCode().getId(), "DBO delay code should match");

      for (var rseDbo : savedRoadEvent.getRoadSubEvents()) {
        assertNotNull(rseDbo.getId());
        assertRoadSubEventAuditTrail(rseDbo.getId(), 1, RevisionMetadata.RevisionType.INSERT);
      }
    }

    @Test
    void givenRoadEventWithBaseLayerSubEvent_update_persistsLaneChanges() {
      // Arrange - create a road event with one BASE sub-event containing a single GENERAL/OPEN lane
      var clock = TestClocks.fixedUtc(Instant.now());
      var createDto =
          RoadEventFixtures.deterministicRoadEventPutDto(clock)
              .roadSubEvent(
                  RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
                      .baseImpact(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN)
                      .build())
              .build();

      var created = roadEventService.add(createDto);
      var createdRse = created.getRoadSubEvents().getFirst();
      assertThat(createdRse.getBaseLayer()).isNotNull();
      assertThat(createdRse.getBaseLayer().getLanes()).hasSize(1);
      assertThat(createdRse.getBaseLayer().getLanes())
          .singleElement()
          .extracting("laneType")
          .isEqualTo(LaneType.LANE_TYPE_GENERAL);

      // Act - update with a different lane (SHOULDER/CLOSED, no ID = new lane)
      var updateDto = RoadEventFixtures.buildFakeRoadEventPutDtoFromExisting(created);
      var rseUpdate =
          updateDto.getRoadSubEvents().stream()
              .filter(r -> r.getId().equals(createdRse.getId()))
              .findFirst()
              .orElseThrow();
      var newLane = new LanePutDto();
      newLane.setLaneType(LaneType.LANE_TYPE_SHOULDER);
      newLane.setLaneStatus(LaneStatus.LANE_STATUS_CLOSED);
      rseUpdate.getBaseLayer().setLanes(new ArrayList<>(List.of(newLane)));

      roadEventService.update(updateDto);

      // Assert - lane change must be reflected in the database
      var updatedDbo = roadEventRepository.findById(created.getId()).orElseThrow();
      var updatedRse =
          updatedDbo.getRoadSubEvents().stream()
              .filter(r -> r.getExternalId().equals(createdRse.getExternalId()))
              .findFirst()
              .orElseThrow();

      assertThat(updatedRse.getBaseLayer()).isNotNull();
      assertThat(updatedRse.getBaseLayer().getLanes()).hasSize(1);
      assertThat(updatedRse.getBaseLayer().getLanes())
          .singleElement()
          .satisfies(
              savedLane -> {
                assertThat(savedLane.getLaneType()).isEqualTo(LaneType.LANE_TYPE_SHOULDER);
                assertThat(savedLane.getLaneStatus()).isEqualTo(LaneStatus.LANE_STATUS_CLOSED);
              });
    }
  }

  @Nested
  @DisplayName("Delete Road Events")
  class DeleteRoadEvents {
    @Test
    void givenExistingRoadEvent_delete_removesRoadEvent() {
      // Arrange
      var roadEventPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var created = roadEventService.add(roadEventPutDto);
      assertTrue(roadEventRepository.existsById(created.getId()));

      // Act
      roadEventService.delete(created.getId());

      // Assert
      assertFalse(roadEventRepository.existsById(created.getId()));
    }

    @Test
    void givenExistingRoadEvent_delete_notifiesDatahub() {
      // Arrange
      var roadEventPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var created = roadEventService.add(roadEventPutDto);
      assertTrue(roadEventRepository.existsById(created.getId()));

      // Act
      roadEventService.delete(created.getId());

      // Assert
      var captor = ArgumentCaptor.forClass(RoadEventDeletedEvent.class);
      verify(datahubNotifier).onDeletedRoadEvent(captor.capture());
      assertEquals(
          captor.getValue().getRemoved().getRoadEventId(),
          created.getExternalId(),
          "Should notify datahub of deleted road event");
    }

    @Test
    void givenNonExistentRoadEventId_delete_throwsEntityNotFoundException() {
      // Arrange
      long nonExistentId = Long.MAX_VALUE;
      assertFalse(roadEventRepository.existsById(nonExistentId));

      // Act & Assert
      var exception =
          assertThrows(EntityNotFoundException.class, () -> roadEventService.delete(nonExistentId));
      assertTrue(
          exception.getMessage().contains("Road event with ID " + nonExistentId + " not found"));
    }
  }

  @Nested
  @DisplayName("Pending Road Event Lifecycle")
  class PendingRoadEventLifecycle {
    @Test
    void givenValidRoadEventCreate_addPendingRoadEvent_savesToPendingTables()
        throws InvalidProtocolBufferException {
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
          buildDataHubRoadEventUpdateRoadSubEvents(roadEventId, deviceIds);

      roadEventService.addPendingRoadEvent(dataHubRoadEventUpdate);

      // Assert that a PendingRoadEvent record was created
      PendingRoadEvent foundPendingRoadEvent =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(
              dataHubRoadEventUpdate.getRequestId());
      assertNotNull(foundPendingRoadEvent, "Should find a PendingRoadEvent by requestId");

      // Assert the saved PendingRoadEvent has correct properties
      assertPendingRoadEvent(
          dataHubRoadEventUpdate,
          foundPendingRoadEvent,
          dataHubRoadEventUpdate.getCreated().getRoadEvent().getId());

      // Assert that the initial PENDING history record is stored
      List<PendingRoadEventHistory> histories =
          pendingRoadEventHistoryRepository.findAllByPendingRoadEventId(
              foundPendingRoadEvent.getId());
      assertEquals(1, histories.size(), "Should find one history record");
      var history = histories.getFirst();
      assertEquals(foundPendingRoadEvent.getId(), history.getPendingRoadEventId());
      assertEquals(
          foundPendingRoadEvent.getId(),
          history.getPendingRoadEventId(),
          "Should store the pending_road_event ID");
      assertEquals(PendingRoadEventAction.SUBMITTED, history.getAction());

      verify(notificationListener).onPendingRoadEventReview(any());
    }

    @Test
    @DisplayName("Repeated pending updates for the same road event only send one task notification")
    void givenOpenPendingUpdate_whenAnotherUpdateArrivesForSameRoadEvent_skipsNotification() {
      var existingRoadEvent = addProjectRoadEvent();
      reset(notificationListener);

      roadEventService.addPendingRoadEvent(buildPendingUpdateProto(existingRoadEvent));
      roadEventService.addPendingRoadEvent(buildPendingUpdateProto(existingRoadEvent));
      roadEventService.addPendingRoadEvent(buildPendingUpdateProto(existingRoadEvent));

      assertEquals(
          3,
          pendingRoadEventRepository.countByExternalId(existingRoadEvent.getExternalId()),
          "Every update should still be queued for review");
      verify(notificationListener, times(1)).onPendingRoadEventReview(any());
    }

    @Test
    @DisplayName("A new pending update notifies again once the prior review queue is cleared")
    void givenPriorPendingUpdateRejected_whenNewUpdateArrives_sendsNotification() {
      var existingRoadEvent = addProjectRoadEvent();
      reset(notificationListener);

      var firstUpdate = buildPendingUpdateProto(existingRoadEvent);
      roadEventService.addPendingRoadEvent(firstUpdate);
      roadEventService.rejectPendingRoadEvent(firstUpdate.getRequestId());

      roadEventService.addPendingRoadEvent(buildPendingUpdateProto(existingRoadEvent));

      verify(notificationListener, times(2)).onPendingRoadEventReview(any());
    }

    @Test
    @DisplayName("Pending updates for different road events each send a task notification")
    void givenPendingUpdatesForDifferentRoadEvents_sendsNotificationForEach() {
      var firstRoadEvent = addProjectRoadEvent();
      var secondRoadEvent = addProjectRoadEvent();
      reset(notificationListener);

      roadEventService.addPendingRoadEvent(buildPendingUpdateProto(firstRoadEvent));
      roadEventService.addPendingRoadEvent(buildPendingUpdateProto(secondRoadEvent));

      verify(notificationListener, times(2)).onPendingRoadEventReview(any());
    }

    private RoadEventDbo addProjectRoadEvent() {
      ProjectGetDto added = projectService.add(ProjectFixtures.buildFakeProjectPutDto(null));
      return roadEventRepository.findById(added.getRoadEvent().getId()).orElseThrow();
    }

    private DataHubRoadEventUpdate buildPendingUpdateProto(RoadEventDbo existingRoadEvent) {
      return DataHubRoadEventUpdate.newBuilder()
          .setUpdated(
              RoadEventFixtures.buildFakeRoadEventUpdated(
                  existingRoadEvent, null, 0, roadSubEventMapper, roadEventProtoMapper))
          .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
          .build();
    }

    @Test
    void givenValidRoadEventUpdate_andRecordExists_savesToPendingTables()
        throws InvalidProtocolBufferException {

      ProjectPutDto projectPutDto = ProjectFixtures.buildFakeProjectPutDto(null);
      ProjectGetDto added = projectService.add(projectPutDto);
      var existingRoadEvent =
          roadEventRepository.findById(added.getRoadEvent().getId()).orElseThrow();
      var updatedRoadEventProto =
          RoadEventFixtures.buildFakeRoadEventUpdated(
              existingRoadEvent, null, 0, roadSubEventMapper, roadEventProtoMapper);

      DataHubRoadEventUpdate updateProto =
          DataHubRoadEventUpdate.newBuilder()
              .setUpdated(updatedRoadEventProto)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      roadEventService.addPendingRoadEvent(updateProto);

      // Assert that a PendingRoadEvent record was created
      PendingRoadEvent foundPendingRoadEvent =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());
      assertNotNull(foundPendingRoadEvent, "Should find a PendingRoadEvent by requestId");

      // Assert the saved PendingRoadEvent has correct properties
      assertPendingRoadEvent(
          updateProto, foundPendingRoadEvent, updatedRoadEventProto.getRoadEvent().getId());

      // Assert that the initial PENDING history record is stored
      List<PendingRoadEventHistory> histories =
          pendingRoadEventHistoryRepository.findAllByPendingRoadEventId(
              foundPendingRoadEvent.getId());
      assertEquals(1, histories.size(), "Should find one history record");
      var history = histories.getFirst();
      assertEquals(
          foundPendingRoadEvent.getId(),
          history.getPendingRoadEventId(),
          "Should store the pending_road_event ID");
      RoadEventDbo relatedRoadEvent =
          roadEventRepository.findById(history.getRelatedRoadEventId()).orElseThrow();
      assertEquals(
          updateProto.getUpdated().getRoadEvent().getId(),
          relatedRoadEvent.getExternalId(),
          "Should store the ID of the road_event record the update relates to");
      assertEquals(PendingRoadEventAction.SUBMITTED, history.getAction());
    }

    @Test
    void givenPendingRoadEvent_whenAccepting_roadEventCreated_andDatahubNotified()
        throws InvalidProtocolBufferException {
      // Setup
      var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
      CreateRoadEvent createRoadEvent = buildCreateRoadEvent(3, roadEventId, false, true, false);

      var requestId = faker.number().numberBetween(0, Long.MAX_VALUE);

      DataHubRoadEventUpdate updateProto =
          DataHubRoadEventUpdate.newBuilder()
              .setCreated(createRoadEvent)
              .setRequestId(requestId)
              .build();
      roadEventService.addPendingRoadEvent(updateProto);

      PendingRoadEvent pending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());
      var originalProto = DataHubRoadEventUpdate.parseFrom(pending.getProtobufData());
      var createdProto = originalProto.getCreated();
      var expected =
          roadEventProtoMapper.roadEventProtoToDbo(
              createdProto.getRoadEvent(),
              createdProto.getRoadSubEventsList(),
              createdProto.getSource(),
              updateProto.getRequestId(),
              pending);

      // it's a little easier and emulates the actual flow a little more directly to use the mapping
      // from dbo -> getDTO -> putDTO
      var getDto = roadEventMapper.toDto(expected);
      var roadEventPutDto = roadEventMapper.getDtoToPutDto(getDto);

      // Act
      roadEventService.approvePendingRoadEvent(roadEventPutDto, updateProto.getRequestId());

      // Verify
      assertTrue(
          pendingRoadEventRepository.findById(pending.getId()).isEmpty(),
          "Should delete the existing pending road event");

      var histories =
          pendingRoadEventHistoryRepository.findAllByPendingRoadEventId(pending.getId());
      assertEquals(2, histories.size(), "Should have two histories");
      var firstHistory = histories.getFirst();
      assertEquals(
          PendingRoadEventAction.SUBMITTED,
          firstHistory.getAction(),
          "Should have PENDING history");
      var secondHistory = histories.getLast();
      assertEquals(
          PendingRoadEventAction.ACCEPTED,
          secondHistory.getAction(),
          "Should have ACCEPTED history");

      RoadEventDbo actual =
          roadEventRepository.findByExternalId(createdProto.getRoadEvent().getId()).orElseThrow();
      assertEquals(
          actual.getId(),
          secondHistory.getRelatedRoadEventId(),
          "ACCEPTED history should record the newly created road event's ID");
      assertRoadEventStatesEqual(expected, actual);

      var revisions = roadEventRepository.findRevisions(actual.getId());
      assertEquals(1, revisions.getContent().size(), "Should have one revision");
      var firstRevision = revisions.getContent().getFirst();
      assertEquals(
          RevisionMetadata.RevisionType.INSERT,
          firstRevision.getMetadata().getRevisionType(),
          "The only revision should be INSERT");
    }

    @Test
    void givenPendingCreateRoadEvent_whenApproved_publishesTimSyncEvent()
        throws InvalidProtocolBufferException {
      // Arrange
      var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
      CreateRoadEvent createRoadEvent = buildCreateRoadEvent(3, roadEventId, false, true, false);
      var requestId = faker.number().numberBetween(0, Long.MAX_VALUE);

      DataHubRoadEventUpdate updateProto =
          DataHubRoadEventUpdate.newBuilder()
              .setCreated(createRoadEvent)
              .setRequestId(requestId)
              .build();
      roadEventService.addPendingRoadEvent(updateProto);

      PendingRoadEvent pending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());
      var originalProto = DataHubRoadEventUpdate.parseFrom(pending.getProtobufData());
      var createdProto = originalProto.getCreated();
      var expected =
          roadEventProtoMapper.roadEventProtoToDbo(
              createdProto.getRoadEvent(),
              createdProto.getRoadSubEventsList(),
              createdProto.getSource(),
              updateProto.getRequestId(),
              pending);
      var getDto = roadEventMapper.toDto(expected);
      var roadEventPutDto = roadEventMapper.getDtoToPutDto(getDto);

      // Act
      roadEventService.approvePendingRoadEvent(roadEventPutDto, updateProto.getRequestId());

      // Assert — TimPublishingListener must be notified to sync the newly-created road event
      var captor = ArgumentCaptor.forClass(TimSyncEvent.class);
      verify(timPublishingListener, times(1)).onTimSync(captor.capture());
      assertEquals(
          roadEventId,
          captor.getValue().getRoadEvent().getExternalId(),
          "TimSyncEvent should carry the approved road event");
    }

    @Test
    void givenPendingUpdateRoadEvent_whenApproved_publishesTimSyncEvent()
        throws InvalidProtocolBufferException {
      // Arrange — create an existing road event via a project
      ProjectPutDto projectPutDto = ProjectFixtures.buildFakeProjectPutDto(null);
      ProjectGetDto added = projectService.add(projectPutDto);
      var existingRoadEvent =
          roadEventRepository.findById(added.getRoadEvent().getId()).orElseThrow();

      var updatedRoadEvent =
          RoadEventFixtures.buildFakeRoadEventUpdated(
              existingRoadEvent, null, 1, roadSubEventMapper, roadEventProtoMapper);

      DataHubRoadEventUpdate updateProto =
          DataHubRoadEventUpdate.newBuilder()
              .setUpdated(updatedRoadEvent)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      roadEventService.addPendingRoadEvent(updateProto);

      PendingRoadEvent pending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());
      var originalProto = DataHubRoadEventUpdate.parseFrom(pending.getProtobufData());
      var updatedProto = originalProto.getUpdated();
      var expected =
          roadEventProtoMapper.roadEventProtoToDbo(
              updatedProto.getRoadEvent(),
              updatedProto.getRoadSubEventsList(),
              updatedProto.getSource(),
              updateProto.getRequestId(),
              pending);
      var getDto = roadEventMapper.toDto(expected);
      setIdsFromExistingState(getDto, existingRoadEvent);
      var roadEventPutDto = roadEventMapper.getDtoToPutDto(getDto);

      // Act
      roadEventService.approvePendingRoadEvent(roadEventPutDto, updateProto.getRequestId());

      // Assert — TimPublishingListener must be notified to sync the updated road event.
      // project creation (setup) also triggers a sync, so we use a captor to identify the
      // specific call from approval rather than asserting a fixed total invocation count.
      var captor = ArgumentCaptor.forClass(TimSyncEvent.class);
      verify(timPublishingListener, times(2)).onTimSync(captor.capture());
      assertTrue(
          captor.getAllValues().stream()
              .anyMatch(
                  e -> e.getRoadEvent().getExternalId().equals(existingRoadEvent.getExternalId())),
          "TimSyncEvent should be published for the approved (updated) road event");
    }

    @Test
    void givenEntriesInPendingTable_getAllPending_thenReturnsPageWithPendingUpdates() {
      var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);

      // Add a road event to the main table for reference in the update pending
      ProjectPutDto projectPutDto = ProjectFixtures.buildFakeProjectPutDto(null);
      ProjectGetDto added = projectService.add(projectPutDto);
      var existingRoadEvent =
          roadEventRepository.findById(added.getRoadEvent().getId()).orElseThrow();
      var createRoadEventProto =
          RoadEventFixtures.buildFakeRoadEventUpdated(
              existingRoadEvent, null, 0, roadSubEventMapper, roadEventProtoMapper);

      DataHubRoadEventUpdate updateProto =
          DataHubRoadEventUpdate.newBuilder()
              .setUpdated(createRoadEventProto)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      // add a pending update to the pending table related to the created road event
      roadEventService.addPendingRoadEvent(updateProto);
      var pendingUpdate =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());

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
          buildDataHubRoadEventUpdateRoadSubEvents(roadEventId, deviceIds);
      // add a pending create to the pending table (no related road event already in the system)
      roadEventService.addPendingRoadEvent(dataHubRoadEventUpdate);
      var pendingCreate =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(
              dataHubRoadEventUpdate.getRequestId());

      var pendingRoadEventDtos = roadEventService.getAllPending(Pageable.ofSize(10));

      // Assert that we have 2 pending road events returned
      assertEquals(
          2, pendingRoadEventDtos.getTotalElements(), "Should return 2 pending road events");
      assertEquals(
          2,
          pendingRoadEventDtos.getContent().size(),
          "Should have 2 road events in the current page");
      assertFalse(pendingRoadEventDtos.getContent().isEmpty(), "Page content should not be empty");

      // Extract the road event DTOs for comparison
      var pendingDtos = pendingRoadEventDtos.getContent();

      // Find the DTO that corresponds to the pending update (where a "current" event exists)
      var pendingUpdateDto =
          pendingDtos.stream()
              .filter(dto -> dto.getCurrent() != null)
              .findFirst()
              .orElseThrow(() -> new AssertionError("Should find a pending update DTO"));

      // Assert values for the pending update DTO
      // 'current' should match the road event contained in the created project
      assertEquals(
          added.getRoadEvent().getName(),
          pendingUpdateDto.getCurrent().getName(),
          "Current's Name should match createRoadEvent");
      assertEquals(
          added.getRoadEvent().getDescription(),
          pendingUpdateDto.getCurrent().getDescription(),
          "Current's Description should match createRoadEvent");
      assertNotNull(pendingUpdateDto.getCurrent().getId(), "Current's ID should be set");
      assertNotNull(
          pendingUpdateDto.getCurrent().getExternalId(), "Current's external ID should be set");
      assertNotNull(
          pendingUpdateDto.getCurrent().getCreatedAt(), "Current's CreatedAt should be set");
      assertNotNull(
          pendingUpdateDto.getCurrent().getLastUpdatedAt(),
          "Current's LastUpdatedAt should be set");

      // 'pending' should match the updateRoadEvent
      var updatedRoadEventProto = updateProto.getUpdated().getRoadEvent();
      assertEquals(
          updatedRoadEventProto.getId(),
          pendingUpdateDto.getPending().getExternalId(),
          "Pending's External ID should match updated road event");
      assertEquals(
          updatedRoadEventProto.getName(),
          pendingUpdateDto.getPending().getName(),
          "Pending's Name should match updated road event");
      assertEquals(
          updatedRoadEventProto.getDescription(),
          pendingUpdateDto.getPending().getDescription(),
          "Pending's Description should match updated road event");
      assertNull(
          pendingUpdateDto.getPending().getId(), "Pending's ID should not be set for pending data");
      assertEquals(
          pendingUpdate.getCreatedAt(),
          pendingUpdateDto.getPending().getCreatedAt(),
          "Pending's CreatedAt should match PendingRoadEvent");
      assertEquals(
          pendingUpdate.getLastUpdatedAt(),
          pendingUpdateDto.getPending().getLastUpdatedAt(),
          "Pending's LastUpdatedAt should match PendingRoadEvent");

      // Find the DTO that corresponds to the pending create (where "current" is null)
      var pendingCreateDto =
          pendingDtos.stream()
              .filter(dto -> dto.getCurrent() == null)
              .findFirst()
              .orElseThrow(() -> new AssertionError("Should find a pending create DTO"));

      // Assert values for the pending create DTO
      assertNull(pendingCreateDto.getCurrent(), "Current should be null for a new pending event");

      // 'pending' should match the dataHubRoadEventUpdate
      var createdRoadEventProto = dataHubRoadEventUpdate.getCreated().getRoadEvent();
      assertEquals(
          createdRoadEventProto.getId(),
          pendingCreateDto.getPending().getExternalId(),
          "Pending's External ID should match dataHubRoadEventUpdate");
      assertEquals(
          createdRoadEventProto.getName(),
          pendingCreateDto.getPending().getName(),
          "Pending's Name should match dataHubRoadEventUpdate");
      assertEquals(
          createdRoadEventProto.getDescription(),
          pendingCreateDto.getPending().getDescription(),
          "Pending's Description should match dataHubRoadEventUpdate");
      assertNull(
          pendingCreateDto.getPending().getId(), "Pending's ID should not be set for pending data");
      assertEquals(
          pendingCreate.getCreatedAt(),
          pendingCreateDto.getPending().getCreatedAt(),
          "Pending's CreatedAt should match PendingRoadEvent");
      assertEquals(
          pendingCreate.getLastUpdatedAt(),
          pendingCreateDto.getPending().getLastUpdatedAt(),
          "Pending's LastUpdatedAt should match PendingRoadEvent");
    }

    @Test
    void givenExistingPendingRoadEvent_whenRejecting_actionsTracked_andDatahubNotified() {
      // Prepare
      ProjectPutDto projectPutDto = ProjectFixtures.buildFakeProjectPutDto(null);
      ProjectGetDto added = projectService.add(projectPutDto);
      var existingRoadEvent =
          roadEventRepository.findById(added.getRoadEvent().getId()).orElseThrow();
      var updatedRoadEvent =
          RoadEventFixtures.buildFakeRoadEventUpdated(
              existingRoadEvent, null, 0, roadSubEventMapper, roadEventProtoMapper);

      DataHubRoadEventUpdate updateProto =
          DataHubRoadEventUpdate.newBuilder()
              .setUpdated(updatedRoadEvent)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      roadEventService.addPendingRoadEvent(updateProto);

      // Act
      var pendingRoadEvent =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());
      roadEventService.rejectPendingRoadEvent(pendingRoadEvent.getRequestId());

      // Assert

      Optional<PendingRoadEvent> deleted =
          pendingRoadEventRepository.findById(pendingRoadEvent.getId());
      assertTrue(deleted.isEmpty(), "The pending road event should be deleted");

      // The revision repository should have both an INSERT and a DELETE record for the
      // pendingRoadEvent
      Revisions<Integer, PendingRoadEvent> revisions =
          pendingRoadEventRepository.findRevisions(pendingRoadEvent.getId());
      assertEquals(2, revisions.getContent().size(), "Should have two revisions");
      var firstRev = revisions.getContent().getFirst();
      assertEquals(
          RevisionMetadata.RevisionType.INSERT,
          firstRev.getMetadata().getRevisionType(),
          "First revision should be INSERT");
      var secondRev = revisions.getContent().getLast();
      assertEquals(
          RevisionMetadata.RevisionType.DELETE,
          secondRev.getMetadata().getRevisionType(),
          "Second revision should be DELETE");

      // The history table should have two entries: one for PENDING and REJECTED
      var histories =
          pendingRoadEventHistoryRepository.findAllByPendingRoadEventId(pendingRoadEvent.getId());
      assertEquals(2, histories.size(), "Should have two histories");
      var firstHistory = histories.getFirst();
      assertEquals(
          PendingRoadEventAction.SUBMITTED,
          firstHistory.getAction(),
          "Should have PENDING history");
      var secondHistory = histories.getLast();
      assertEquals(
          PendingRoadEventAction.REJECTED,
          secondHistory.getAction(),
          "Should have REJECTED history");

      // Datahub should be notified about the rejection
      var captor = ArgumentCaptor.forClass(RoadEventRejectionEvent.class);
      verify(datahubNotifier, times(1)).onRoadEventRejection(captor.capture());
      var sentMessage = captor.getValue();
      assertNotNull(sentMessage.getRejected(), "Should send rejection");
      assertEquals(
          pendingRoadEvent.getRequestId(),
          sentMessage.getRejected().getOriginalRequestId(),
          "Should include the original request id in the rejection");
    }

    @Test
    void givenNoExistingPendingRoadEvent_whenRejecting_throwsException() {
      assertThrows(
          EntityNotFoundException.class,
          () -> roadEventService.rejectPendingRoadEvent(Long.MAX_VALUE));
    }

    @Test
    void givenExistingPendingRoadEvent_whenAccepting_existingRoadEventUpdated_andDatahubNotified()
        throws InvalidProtocolBufferException {
      // Setup
      ProjectPutDto projectPutDto = ProjectFixtures.buildFakeProjectPutDto(null);
      ProjectGetDto added = projectService.add(projectPutDto);
      var existingRoadEvent =
          roadEventRepository.findById(added.getRoadEvent().getId()).orElseThrow();
      var updatedRoadEvent =
          RoadEventFixtures.buildFakeRoadEventUpdated(
              existingRoadEvent, null, 1, roadSubEventMapper, roadEventProtoMapper);

      var workTypes = new ArrayList<TypeOfWork>();
      workTypes.add(
          TypeOfWork.newBuilder()
              .setTypeName(WorkTypeName.WORK_TYPE_NAME_MAINTENANCE)
              .setIsArchitecturalChange(false)
              .build());
      workTypes.add(
          TypeOfWork.newBuilder()
              .setTypeName(WorkTypeName.WORK_TYPE_NAME_SURFACE_WORK)
              .setIsArchitecturalChange(true)
              .build());

      // set modified RoadEvent with same id and new work types
      updatedRoadEvent.getRoadEventBuilder().addAllTypesOfWork(workTypes).build();

      DataHubRoadEventUpdate updateProto =
          DataHubRoadEventUpdate.newBuilder()
              .setUpdated(updatedRoadEvent)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      roadEventService.addPendingRoadEvent(updateProto);

      PendingRoadEvent pending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());
      var originalProto = DataHubRoadEventUpdate.parseFrom(pending.getProtobufData());
      UpdateRoadEvent updatedProto = originalProto.getUpdated();
      var expected =
          roadEventProtoMapper.roadEventProtoToDbo(
              updatedProto.getRoadEvent(),
              updatedProto.getRoadSubEventsList(),
              updatedProto.getSource(),
              updateProto.getRequestId(),
              pending);

      // it's a little easier and emulates the actual flow a little more directly to use the mapping
      // from dbo -> getDTO -> putDTO
      var getDto = roadEventMapper.toDto(expected);

      setIdsFromExistingState(getDto, existingRoadEvent);
      var roadEventPutDto = roadEventMapper.getDtoToPutDto(getDto);

      // Act
      roadEventService.approvePendingRoadEvent(roadEventPutDto, updateProto.getRequestId());

      // Verify
      assertTrue(
          pendingRoadEventRepository.findById(pending.getId()).isEmpty(),
          "Should delete the existing pending road event");

      var histories =
          pendingRoadEventHistoryRepository.findAllByPendingRoadEventId(pending.getId());
      assertEquals(2, histories.size(), "Should have two histories");
      var firstHistory = histories.getFirst();
      assertEquals(
          PendingRoadEventAction.SUBMITTED,
          firstHistory.getAction(),
          "Should have PENDING history");
      var secondHistory = histories.getLast();
      assertEquals(
          PendingRoadEventAction.ACCEPTED,
          secondHistory.getAction(),
          "Should have ACCEPTED history");

      RoadEventDbo actual =
          roadEventRepository.findByExternalId(updatedProto.getRoadEvent().getId()).orElseThrow();
      assertEquals(
          actual.getId(),
          secondHistory.getRelatedRoadEventId(),
          "ACCEPTED history should record the updated road event's ID");

      assertRoadEventStatesEqual(expected, actual, true);

      var revisions = roadEventRepository.findRevisions(actual.getId());
      assertEquals(2, revisions.getContent().size(), "Should have two revisions");
      var firstRevision = revisions.getContent().getFirst();
      assertEquals(
          RevisionMetadata.RevisionType.INSERT,
          firstRevision.getMetadata().getRevisionType(),
          "First revision should be INSERT");
      var secondRevision = revisions.getContent().getLast();
      assertEquals(
          RevisionMetadata.RevisionType.UPDATE,
          secondRevision.getMetadata().getRevisionType(),
          "Second revision should be UPDATE");

      verify(datahubNotifier, times(1)).onUpdateRoadEventApproval(any());
    }

    @Test
    void
        givenExistingPendingRoadEvent_whenApprovingWithEditedRoadSubEvent_changesPersistToDatabase()
            throws InvalidProtocolBufferException {
      // Arrange
      ProjectPutDto projectPutDto = ProjectFixtures.buildFakeProjectPutDto(null);
      ProjectGetDto added = projectService.add(projectPutDto);
      var existingRoadEvent =
          roadEventRepository.findById(added.getRoadEvent().getId()).orElseThrow();
      var updatedRoadEvent =
          RoadEventFixtures.buildFakeRoadEventUpdated(
              existingRoadEvent, null, 1, roadSubEventMapper, roadEventProtoMapper);

      DataHubRoadEventUpdate updateProto =
          DataHubRoadEventUpdate.newBuilder()
              .setUpdated(updatedRoadEvent)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      roadEventService.addPendingRoadEvent(updateProto);

      PendingRoadEvent pending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());
      var originalProto = DataHubRoadEventUpdate.parseFrom(pending.getProtobufData());
      UpdateRoadEvent updatedProto = originalProto.getUpdated();
      var expected =
          roadEventProtoMapper.roadEventProtoToDbo(
              updatedProto.getRoadEvent(),
              updatedProto.getRoadSubEventsList(),
              updatedProto.getSource(),
              updateProto.getRequestId(),
              pending);

      var getDto = roadEventMapper.toDto(expected);
      setIdsFromExistingState(getDto, existingRoadEvent);

      var editedSubEvent = getDto.getRoadSubEvents().getFirst();
      var editedExternalId = editedSubEvent.getExternalId();
      editedSubEvent.setRoute("ZZ1234");

      var roadEventPutDto = roadEventMapper.getDtoToPutDto(getDto);

      // Act
      roadEventService.approvePendingRoadEvent(roadEventPutDto, updateProto.getRequestId());

      // Assert
      var savedRoadEvent =
          roadEventRepository.findByExternalId(updatedProto.getRoadEvent().getId()).orElseThrow();
      var savedSubEvent =
          savedRoadEvent.getRoadSubEvents().stream()
              .filter(rse -> editedExternalId.equals(rse.getExternalId()))
              .findFirst()
              .orElseThrow();

      assertEquals(
          "ZZ1234", savedSubEvent.getRoute(), "Edited road sub event route should persist");
    }

    @Test
    void
        givenExistingPendingRoadEvent_whenApprovingWithNewRoadSubEvent_assignsExternalIdAndPersists()
            throws InvalidProtocolBufferException {
      // Arrange
      var testDelay = delayRepository.save(DelayFixtures.buildTestDelay("Pending New Delay"));
      ProjectPutDto projectPutDto = ProjectFixtures.buildFakeProjectPutDto(null);
      ProjectGetDto added = projectService.add(projectPutDto);
      var existingRoadEvent =
          roadEventRepository.findById(added.getRoadEvent().getId()).orElseThrow();
      var existingSubEventCount = existingRoadEvent.getRoadSubEvents().size();
      var updatedRoadEvent =
          RoadEventFixtures.buildFakeRoadEventUpdated(
              existingRoadEvent, null, 1, roadSubEventMapper, roadEventProtoMapper);

      DataHubRoadEventUpdate updateProto =
          DataHubRoadEventUpdate.newBuilder()
              .setUpdated(updatedRoadEvent)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      roadEventService.addPendingRoadEvent(updateProto);

      PendingRoadEvent pending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());
      var originalProto = DataHubRoadEventUpdate.parseFrom(pending.getProtobufData());
      UpdateRoadEvent updatedProto = originalProto.getUpdated();
      var expected =
          roadEventProtoMapper.roadEventProtoToDbo(
              updatedProto.getRoadEvent(),
              updatedProto.getRoadSubEventsList(),
              updatedProto.getSource(),
              updateProto.getRequestId(),
              pending);

      var getDto = roadEventMapper.toDto(expected);
      setIdsFromExistingState(getDto, existingRoadEvent);
      var roadEventPutDto = roadEventMapper.getDtoToPutDto(getDto);
      var newSubEvent = RoadSubEventFixtures.createRoadSubEventPutDto();
      newSubEvent.setExternalId(null);
      newSubEvent.setRoute("NEW001");
      newSubEvent.setDelayCode(testDelay.getId());
      roadEventPutDto.getRoadSubEvents().add(newSubEvent);

      // Act
      roadEventService.approvePendingRoadEvent(roadEventPutDto, updateProto.getRequestId());

      // Assert
      var savedRoadEvent =
          roadEventRepository.findByExternalId(updatedProto.getRoadEvent().getId()).orElseThrow();
      assertTrue(
          savedRoadEvent.getRoadSubEvents().size() > existingSubEventCount,
          "Road sub event count should increase");

      var savedNewSubEvent =
          savedRoadEvent.getRoadSubEvents().stream()
              .filter(rse -> "NEW001".equals(rse.getRoute()))
              .findFirst()
              .orElseThrow();
      assertNotNull(savedNewSubEvent.getExternalId(), "A new rse should have an external ID");
      assertNotNull(
          savedNewSubEvent.getDelayCode(), "Delay code should persist on new road sub event");
      assertEquals(
          testDelay.getId(),
          savedNewSubEvent.getDelayCode().getId(),
          "Delay code should match the approved pending value");
    }

    @Test
    void givenExistingPendingRoadEvent_whenUpdatingExistingMobileRoadEvent_autoApprove()
        throws InvalidProtocolBufferException {
      // Setup
      var testDelay = delayRepository.save(DelayFixtures.buildTestDelay("AutoApprove Delay"));
      var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
      CreateRoadEvent createRoadEvent = buildCreateRoadEvent(3, roadEventId, false, true, true);

      var requestId = faker.number().numberBetween(0, Long.MAX_VALUE);

      DataHubRoadEventUpdate updateProto =
          DataHubRoadEventUpdate.newBuilder()
              .setCreated(createRoadEvent)
              .setRequestId(requestId)
              .build();
      roadEventService.addPendingRoadEvent(updateProto);

      PendingRoadEvent pending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());
      var originalProto = DataHubRoadEventUpdate.parseFrom(pending.getProtobufData());
      var createdProto = originalProto.getCreated();
      var expected =
          roadEventProtoMapper.roadEventProtoToDbo(
              createdProto.getRoadEvent(),
              createdProto.getRoadSubEventsList(),
              createdProto.getSource(),
              updateProto.getRequestId(),
              pending);

      // it's a little easier and emulates the actual flow a little more directly to use the mapping
      // from dbo -> getDTO -> putDTO
      var getDto = roadEventMapper.toDto(expected);
      var roadEventPutDto = roadEventMapper.getDtoToPutDto(getDto);
      // Seed every sub-event with a delay code so the subsequent update passes the moving
      // work zone delay-code validator and can auto-approve.
      roadEventPutDto.getRoadSubEvents().forEach(rse -> rse.setDelayCode(testDelay.getId()));

      // Approve the initial mobile road event
      roadEventService.approvePendingRoadEvent(roadEventPutDto, updateProto.getRequestId());

      // Act
      // Now, create an update to the same road event
      var approvedRoadEvent = roadEventRepository.findByExternalId(roadEventId).orElseThrow();
      var existingSubEventExternalId =
          approvedRoadEvent.getRoadSubEvents().stream().findFirst().orElseThrow().getExternalId();
      var updatedSubEvent =
          buildBaseLayerSubEventUpdateWithLane(
              roadEventId,
              existingSubEventExternalId,
              wyo.dot.protobuf.LaneType.LANE_TYPE_GENERAL,
              wyo.dot.protobuf.LaneStatus.LANE_STATUS_OPEN);
      var updatedRoadEventProto =
          RoadEventFixtures.buildFakeRoadEventUpdated(
                  approvedRoadEvent, null, 0, roadSubEventMapper, roadEventProtoMapper)
              .clearRoadSubEvents()
              .addRoadSubEvents(updatedSubEvent)
              .build();
      DataHubRoadEventUpdate updatedProto =
          DataHubRoadEventUpdate.newBuilder()
              .setUpdated(updatedRoadEventProto)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      roadEventService.addPendingRoadEvent(updatedProto);

      // Verify that the pending road event was auto-approved
      PendingRoadEvent autoApprovedPending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updatedProto.getRequestId());
      assertNull(autoApprovedPending, "Pending road event should be auto-approved and removed");

      RoadEventDbo actual =
          roadEventRepository
              .findByExternalId(updatedRoadEventProto.getRoadEvent().getId())
              .orElseThrow();
      assertEquals(
          updatedRoadEventProto.getRoadEvent().getName(),
          actual.getName(),
          "Road event name should be updated after auto-approval");
      var updatedSubEventFromDb =
          actual.getRoadSubEvents().stream()
              .filter(rse -> existingSubEventExternalId.equals(rse.getExternalId()))
              .findFirst()
              .orElseThrow();
      assertNotNull(updatedSubEventFromDb.getBaseLayer(), "Base layer should persist");
      assertFalse(
          updatedSubEventFromDb.getBaseLayer().getLanes().isEmpty(), "Lanes should persist");
      assertThat(updatedSubEventFromDb.getBaseLayer().getLanes())
          .singleElement()
          .satisfies(
              lane -> {
                assertEquals(
                    LaneType.LANE_TYPE_GENERAL,
                    lane.getLaneType(),
                    "Lane type should persist after auto-approval");
                assertEquals(
                    LaneStatus.LANE_STATUS_OPEN,
                    lane.getLaneStatus(),
                    "Lane status should persist after auto-approval");
              });

      verify(datahubNotifier, times(1)).onUpdateRoadEventApproval(any());

      var lastRoadEventRevision =
          roadEventRepository.findLastChangeRevision(actual.getId()).orElseThrow();
      assertEquals(
          RevisionMetadata.RevisionType.UPDATE,
          lastRoadEventRevision.getMetadata().getRevisionType(),
          "Latest road event revision should be UPDATE after auto-approval");
    }

    @Test
    @DisplayName(
        "Moving work zone update with any sub-event missing a delay code routes to manual review")
    void givenMovingRoadEventUpdate_whenAnySubEventMissingDelayCode_routesToManualReview()
        throws InvalidProtocolBufferException {
      // Setup: create + approve a moving road event, but intentionally leave delay codes unset
      // so its persisted sub-events fail the validator on the subsequent update.
      var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
      CreateRoadEvent createRoadEvent = buildCreateRoadEvent(3, roadEventId, false, true, true);
      var createProto =
          DataHubRoadEventUpdate.newBuilder()
              .setCreated(createRoadEvent)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      roadEventService.addPendingRoadEvent(createProto);

      PendingRoadEvent pendingCreate =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(createProto.getRequestId());
      var createdPbo =
          DataHubRoadEventUpdate.parseFrom(pendingCreate.getProtobufData()).getCreated();
      var asDbo =
          roadEventProtoMapper.roadEventProtoToDbo(
              createdPbo.getRoadEvent(),
              createdPbo.getRoadSubEventsList(),
              createdPbo.getSource(),
              createProto.getRequestId(),
              pendingCreate);
      var initialPutDto = roadEventMapper.getDtoToPutDto(roadEventMapper.toDto(asDbo));
      // DO NOT set delay codes — persisted sub-events will have null delayCode.
      roadEventService.approvePendingRoadEvent(initialPutDto, createProto.getRequestId());
      reset(datahubNotifier);

      // Act: send an update whose proto sub-event matches an existing externalId
      var approvedRoadEvent = roadEventRepository.findByExternalId(roadEventId).orElseThrow();
      var existingSubEventExternalId =
          approvedRoadEvent.getRoadSubEvents().stream().findFirst().orElseThrow().getExternalId();
      var updatedSubEvent =
          buildBaseLayerSubEventUpdateWithLane(
              roadEventId,
              existingSubEventExternalId,
              wyo.dot.protobuf.LaneType.LANE_TYPE_GENERAL,
              wyo.dot.protobuf.LaneStatus.LANE_STATUS_OPEN);
      var updatedRoadEventProto =
          RoadEventFixtures.buildFakeRoadEventUpdated(
                  approvedRoadEvent, null, 0, roadSubEventMapper, roadEventProtoMapper)
              .clearRoadSubEvents()
              .addRoadSubEvents(updatedSubEvent)
              .build();
      var updatedProto =
          DataHubRoadEventUpdate.newBuilder()
              .setUpdated(updatedRoadEventProto)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      roadEventService.addPendingRoadEvent(updatedProto);

      // Verify: update was NOT auto-approved — pending row still exists for manual review
      PendingRoadEvent stillPending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updatedProto.getRequestId());
      assertNotNull(
          stillPending,
          "Pending road event should remain for manual review when delay code is missing");
      verify(datahubNotifier, never()).onUpdateRoadEventApproval(any());
    }

    @Test
    @DisplayName(
        "Moving work zone update with proto sub-event id not found in DB routes to manual review")
    void givenMovingRoadEventUpdate_whenProtoSubEventIdNotInDb_routesToManualReview()
        throws InvalidProtocolBufferException {
      // Setup: create + approve a moving road event with delay codes on every sub-event,
      // so the only way the validator fails is the unmatched proto externalId in the update.
      var testDelay = delayRepository.save(DelayFixtures.buildTestDelay("Unmatched Delay"));
      var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
      CreateRoadEvent createRoadEvent = buildCreateRoadEvent(3, roadEventId, false, true, true);
      var createProto =
          DataHubRoadEventUpdate.newBuilder()
              .setCreated(createRoadEvent)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      roadEventService.addPendingRoadEvent(createProto);

      PendingRoadEvent pendingCreate =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(createProto.getRequestId());
      var createdPbo =
          DataHubRoadEventUpdate.parseFrom(pendingCreate.getProtobufData()).getCreated();
      var asDbo =
          roadEventProtoMapper.roadEventProtoToDbo(
              createdPbo.getRoadEvent(),
              createdPbo.getRoadSubEventsList(),
              createdPbo.getSource(),
              createProto.getRequestId(),
              pendingCreate);
      var initialPutDto = roadEventMapper.getDtoToPutDto(roadEventMapper.toDto(asDbo));
      initialPutDto.getRoadSubEvents().forEach(rse -> rse.setDelayCode(testDelay.getId()));
      roadEventService.approvePendingRoadEvent(initialPutDto, createProto.getRequestId());
      reset(datahubNotifier);

      // Act: send an update whose proto sub-event references an externalId that is NOT in the DB
      var approvedRoadEvent = roadEventRepository.findByExternalId(roadEventId).orElseThrow();
      long bogusExternalId = Long.MAX_VALUE;
      var bogusSubEvent =
          buildBaseLayerSubEventUpdateWithLane(
              roadEventId,
              bogusExternalId,
              wyo.dot.protobuf.LaneType.LANE_TYPE_GENERAL,
              wyo.dot.protobuf.LaneStatus.LANE_STATUS_OPEN);
      var updatedRoadEventProto =
          RoadEventFixtures.buildFakeRoadEventUpdated(
                  approvedRoadEvent, null, 0, roadSubEventMapper, roadEventProtoMapper)
              .clearRoadSubEvents()
              .addRoadSubEvents(bogusSubEvent)
              .build();
      var updatedProto =
          DataHubRoadEventUpdate.newBuilder()
              .setUpdated(updatedRoadEventProto)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();
      roadEventService.addPendingRoadEvent(updatedProto);

      // Verify: update was NOT auto-approved — pending row still exists for manual review
      PendingRoadEvent stillPending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updatedProto.getRequestId());
      assertNotNull(
          stillPending,
          "Pending road event should remain for manual review when a proto sub-event's"
              + " externalId is not found in the database");
      verify(datahubNotifier, never()).onUpdateRoadEventApproval(any());
    }

    @Test
    @DisplayName("Moving work zone CREATE skips the validator and always routes to manual review")
    void givenMovingRoadEventCreate_skipsValidator_routesToManualReview() {
      var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
      CreateRoadEvent createRoadEvent = buildCreateRoadEvent(3, roadEventId, false, true, true);
      var createProto =
          DataHubRoadEventUpdate.newBuilder()
              .setCreated(createRoadEvent)
              .setRequestId(faker.number().numberBetween(0, Long.MAX_VALUE))
              .build();

      roadEventService.addPendingRoadEvent(createProto);

      PendingRoadEvent stillPending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(createProto.getRequestId());
      assertNotNull(
          stillPending, "Pending road event should remain for manual review on CREATE path");
      verify(datahubNotifier, never()).onUpdateRoadEventApproval(any());
    }
  }

  @Nested
  @DisplayName("Road Event Project Assignments")
  class RoadEventProjectAssignments {

    @AfterEach
    void tearDown() {
      reset(datahubNotifier);
    }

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
      roadEventService.assignToProject(roadEventGetDto.getId(), savedProject.getKey());

      // Verify
      var roadEventDbo = roadEventRepository.findById(roadEventGetDto.getId()).orElseThrow();
      assertEquals(
          roadEventDbo.getProject().getKey(),
          savedProject.getKey(),
          "Road Event should be assigned to project");
    }

    @Test
    void givenExistingRoadEvent_andExistingProject_notifiesDatahub() {
      var projectDbo = ProjectFixtures.getProjectDbo(OffsetDateTime.now(), OffsetDateTime.now());
      projectDbo.setKey(null);
      var savedProject = projectRepository.save(projectDbo);
      assertNotNull(savedProject);

      var roadEventDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var roadEventGetDto = roadEventService.add(roadEventDto);
      assertNotNull(roadEventGetDto);

      // Act
      roadEventService.assignToProject(roadEventGetDto.getId(), savedProject.getKey());

      // Verify
      var captor = ArgumentCaptor.forClass(RoadEventUpdatedEvent.class);
      verify(datahubNotifier).onUpdatedRoadEvent(captor.capture());
      var event = captor.getValue();
      assertEquals(
          savedProject.getKey(),
          event.getUpdated().getRoadEvent().getProjectId(),
          "Datahub should be notified that a road event is assigned to the project");
    }

    @Test
    void givenExistingRoadEvent_andNonExistentProject_throwsNotFoundException() {
      var roadEventDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var roadEventGetDto = roadEventService.add(roadEventDto);
      assertNotNull(roadEventGetDto);

      // Act
      assertThrows(
          EntityNotFoundException.class,
          () -> roadEventService.assignToProject(roadEventGetDto.getId(), Long.MAX_VALUE));
    }

    @Test
    void givenNonExistentRoadEvent_throwsNotFoundException() {
      assertThrows(
          EntityNotFoundException.class,
          () -> roadEventService.assignToProject(Long.MAX_VALUE, Long.MAX_VALUE));
    }

    @Test
    void givenExistingRoadEvent_andExistingProjectAssignment_removesProjectAssignment() {
      var projectDbo = ProjectFixtures.getProjectDbo(OffsetDateTime.now(), OffsetDateTime.now());
      projectDbo.setKey(null);
      var savedProject = projectRepository.save(projectDbo);
      assertNotNull(savedProject);

      var roadEventDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var roadEventGetDto = roadEventService.add(roadEventDto);
      assertNotNull(roadEventGetDto);

      roadEventService.assignToProject(roadEventGetDto.getId(), savedProject.getKey());

      roadEventService.unassignFromProject(roadEventGetDto.getId());

      // Verify
      var roadEventDbo = roadEventRepository.findById(roadEventGetDto.getId()).orElseThrow();
      assertNull(roadEventDbo.getProject(), "Road Event should not be assigned to any project");

      var captor = ArgumentCaptor.forClass(RoadEventUpdatedEvent.class);
      verify(datahubNotifier, times(2)).onUpdatedRoadEvent(captor.capture());
      var notification = captor.getAllValues().getLast();
      assertEquals(
          0L,
          notification.getUpdated().getRoadEvent().getProjectId(),
          "Should notify datahub of road event project assignment removal");
    }

    @Test
    void givenExistingRoadEvent_andEmptyProjectAssignment_doesNothing() {
      var roadEventDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var roadEventGetDto = roadEventService.add(roadEventDto);
      assertNotNull(roadEventGetDto);

      // Reset to ignore interactions from add() so we only verify unassign behavior
      reset(datahubNotifier);

      roadEventService.unassignFromProject(roadEventGetDto.getId());

      verifyNoInteractions(datahubNotifier);
    }

    @Test
    void givenNonExistentRoadEvent_unassign_throwsNotFoundException() {
      assertThrows(
          EntityNotFoundException.class,
          () -> roadEventService.unassignFromProject(Long.MAX_VALUE));
    }
  }

  @Nested
  @DisplayName("Get Operations")
  class GetOperations {

    @Test
    void givenExistingRoadEvents_getAll_withoutSearch_returnsPagedResults() {
      // Arrange
      var roadEvent1 = roadEventService.add(RoadEventFixtures.buildFakeRoadEventPutDto(null));
      var roadEvent2 = roadEventService.add(RoadEventFixtures.buildFakeRoadEventPutDto(null));

      // Act
      var result = roadEventService.getAll(Pageable.ofSize(10), null, true, null, null);

      // Assert
      assertNotNull(result);
      assertEquals(2, result.getTotalElements());
      assertTrue(
          result.getContent().stream().anyMatch(re -> re.getId().equals(roadEvent1.getId())));
      assertTrue(
          result.getContent().stream().anyMatch(re -> re.getId().equals(roadEvent2.getId())));
    }

    @Test
    void givenExistingRoadEvents_getAll_withSearch_returnsFilteredResults() {
      // Arrange
      var searchableName = "TestSearchableEvent";
      var roadEventPutDto1 = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      roadEventPutDto1.setName(searchableName);
      var roadEvent1 = roadEventService.add(roadEventPutDto1);
      var roadEvent2 = roadEventService.add(RoadEventFixtures.buildFakeRoadEventPutDto(null));

      // Act
      var result = roadEventService.getAll(Pageable.ofSize(10), searchableName, false, null, null);

      // Assert
      assertNotNull(result);
      assertTrue(
          result.getContent().stream().anyMatch(re -> re.getId().equals(roadEvent1.getId())));
      assertFalse(
          result.getContent().stream().anyMatch(re -> re.getId().equals(roadEvent2.getId())));
    }

    @Test
    void
        givenExistingRoadEvents_getAll_includeResultsWithProjectAssignmentsFalse_returnsOnlyUnassociatedEvents() {
      // Arrange
      // 1. Create an event without a project
      var roadEventNoProject =
          roadEventService.add(RoadEventFixtures.buildFakeRoadEventPutDto(null));

      // 2. Create an event with a project
      var roadEventWithProject =
          roadEventService.add(RoadEventFixtures.buildFakeRoadEventPutDto(null));
      var projectDbo = ProjectFixtures.getProjectDbo(OffsetDateTime.now(), OffsetDateTime.now());
      projectDbo.setKey(null);
      var savedProject = projectRepository.save(projectDbo);
      roadEventService.assignToProject(roadEventWithProject.getId(), savedProject.getKey());

      // Act
      var result = roadEventService.getAll(Pageable.ofSize(10), null, false, null, null);

      // Assert
      assertNotNull(result);
      assertEquals(1, result.getTotalElements());
      assertTrue(
          result.getContent().stream()
              .anyMatch(re -> re.getId().equals(roadEventNoProject.getId())));
      assertFalse(
          result.getContent().stream()
              .anyMatch(re -> re.getId().equals(roadEventWithProject.getId())));
    }

    @Test
    void
        givenExistingRoadEvents_getAll_includeResultsWithProjectAssignmentsTrue_returnsAllEvents() {
      // Arrange
      var roadEventNoProject =
          roadEventService.add(RoadEventFixtures.buildFakeRoadEventPutDto(null));

      // 2. Create event with project
      var roadEventWithProject =
          roadEventService.add(RoadEventFixtures.buildFakeRoadEventPutDto(null));
      var projectDbo = ProjectFixtures.getProjectDbo(OffsetDateTime.now(), OffsetDateTime.now());
      projectDbo.setKey(null);
      var savedProject = projectRepository.save(projectDbo);
      roadEventService.assignToProject(roadEventWithProject.getId(), savedProject.getKey());

      // Act
      var result = roadEventService.getAll(Pageable.ofSize(10), null, true, null, null);

      // Assert
      assertNotNull(result);
      assertEquals(2, result.getTotalElements());
      assertTrue(
          result.getContent().stream()
              .anyMatch(re -> re.getId().equals(roadEventNoProject.getId())));
      assertTrue(
          result.getContent().stream()
              .anyMatch(re -> re.getId().equals(roadEventWithProject.getId())));
    }

    @Test
    void givenExistingRoadEvents_getAll_withStatusFilter_returnsOnlyMatchingStatuses() {
      // Arrange
      var activePutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      activePutDto.setStatus(RoadEventStatus.ACTIVE);
      var activeEvent = roadEventService.add(activePutDto);

      var inactivePutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      inactivePutDto.setStatus(RoadEventStatus.INACTIVE);
      var inactiveEvent = roadEventService.add(inactivePutDto);

      // Act
      var result =
          roadEventService.getAll(Pageable.ofSize(10), null, true, List.of("ACTIVE"), null);

      // Assert
      assertNotNull(result);
      assertTrue(
          result.getContent().stream().anyMatch(re -> re.getId().equals(activeEvent.getId())));
      assertFalse(
          result.getContent().stream().anyMatch(re -> re.getId().equals(inactiveEvent.getId())));
    }

    @Test
    void givenExistingRoadEvents_getAll_withWorkZoneTypeFilter_returnsOnlyMatchingTypes() {
      // Arrange
      var staticPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      staticPutDto.setWorkZoneType(wyo.dot.conadmin.road_event.repo.WorkZoneType.STATIC);
      var staticEvent = roadEventService.add(staticPutDto);

      var plannedPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      plannedPutDto.setWorkZoneType(
          wyo.dot.conadmin.road_event.repo.WorkZoneType.PLANNED_MOVING_AREA);
      var plannedEvent = roadEventService.add(plannedPutDto);

      // Act
      var result =
          roadEventService.getAll(Pageable.ofSize(10), null, true, null, List.of("STATIC"));

      // Assert
      assertNotNull(result);
      assertTrue(
          result.getContent().stream().anyMatch(re -> re.getId().equals(staticEvent.getId())));
      assertFalse(
          result.getContent().stream().anyMatch(re -> re.getId().equals(plannedEvent.getId())));
    }

    @Test
    void givenExistingRoadEvents_getAll_withBothFilters_returnsOnlyMatchingBoth() {
      // Arrange
      var matchPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      matchPutDto.setStatus(RoadEventStatus.ACTIVE);
      matchPutDto.setWorkZoneType(wyo.dot.conadmin.road_event.repo.WorkZoneType.STATIC);
      var matchEvent = roadEventService.add(matchPutDto);

      var wrongStatusPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      wrongStatusPutDto.setStatus(RoadEventStatus.INACTIVE);
      wrongStatusPutDto.setWorkZoneType(wyo.dot.conadmin.road_event.repo.WorkZoneType.STATIC);
      var wrongStatusEvent = roadEventService.add(wrongStatusPutDto);

      var wrongTypePutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      wrongTypePutDto.setStatus(RoadEventStatus.ACTIVE);
      wrongTypePutDto.setWorkZoneType(
          wyo.dot.conadmin.road_event.repo.WorkZoneType.PLANNED_MOVING_AREA);
      var wrongTypeEvent = roadEventService.add(wrongTypePutDto);

      // Act
      var result =
          roadEventService.getAll(
              Pageable.ofSize(10), null, true, List.of("ACTIVE"), List.of("STATIC"));

      // Assert
      assertNotNull(result);
      assertEquals(1, result.getTotalElements());
      assertTrue(
          result.getContent().stream().anyMatch(re -> re.getId().equals(matchEvent.getId())));
      assertFalse(
          result.getContent().stream().anyMatch(re -> re.getId().equals(wrongStatusEvent.getId())));
      assertFalse(
          result.getContent().stream().anyMatch(re -> re.getId().equals(wrongTypeEvent.getId())));
    }

    @Test
    void givenExistingRoadEvent_getById_returnsCorrectRoadEvent() {
      // Arrange
      var roadEvent = roadEventService.add(RoadEventFixtures.buildFakeRoadEventPutDto(null));

      // Act
      var result = roadEventService.getById(roadEvent.getId());

      // Assert
      assertNotNull(result);
      assertEquals(roadEvent.getId(), result.getId());
      assertEquals(roadEvent.getName(), result.getName());
      assertEquals(roadEvent.getDescription(), result.getDescription());
    }

    @Test
    void givenNonExistentRoadEventId_getById_throwsEntityNotFoundException() {
      // Act & Assert
      assertThrows(EntityNotFoundException.class, () -> roadEventService.getById(Long.MAX_VALUE));
    }

    @Test
    void givenExistingRoadEvents_whenListFor511LiveMap_returnsCorrectRoadEvents() {
      // Arrange (fixed clock = stable "today/tomorrow/yesterday")
      var clock = TestClocks.fixedUtc(Instant.now());
      var today = OffsetDateTime.now(clock);
      var tomorrow = today.plusDays(1);
      var yesterday = today.minusDays(1);

      var laneClosureSubEvent =
          RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
              .disabled(false)
              .baseImpact(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED)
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

      var noImpactSubEvent =
          RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
              .disabled(false)
              .workersPresent(false)
              .build();

      // should be included - active event with lane closure
      var savedRoadEventWithLaneClosure =
          roadEventService.add(
              RoadEventFixtures.deterministicRoadEventPutDto(clock)
                  .name("INCLUDE: Road Event With Lane Closure")
                  .status(RoadEventStatus.ACTIVE)
                  .endDate(tomorrow.toInstant())
                  .roadSubEvent(laneClosureSubEvent)
                  .build());

      // should not be included - completion date in the past
      var savedRoadEventWithPastCompletionDate =
          roadEventService.add(
              RoadEventFixtures.deterministicRoadEventPutDto(clock)
                  .name("EXCLUDE: Road Event With Past Completion Date")
                  .status(RoadEventStatus.ACTIVE)
                  .endDate(yesterday.toInstant())
                  .roadSubEvent(laneClosureSubEvent)
                  .build());

      // should not be included - active event without traffic impact
      var savedRoadEventWithoutTrafficImpact =
          roadEventService.add(
              RoadEventFixtures.deterministicRoadEventPutDto(clock)
                  .name("EXCLUDE: Road Event Without Traffic Impact")
                  .status(RoadEventStatus.ACTIVE)
                  .endDate(tomorrow.toInstant())
                  .roadSubEvent(noImpactSubEvent)
                  .build());

      // should be included - active event with speed reduction
      var savedRoadEventWithSpeedReduction =
          roadEventService.add(
              RoadEventFixtures.deterministicRoadEventPutDto(clock)
                  .name("INCLUDE: Road Event With Speed Reduction")
                  .status(RoadEventStatus.ACTIVE)
                  .endDate(tomorrow.toInstant())
                  .roadSubEvent(speedReductionSubEvent)
                  .build());

      // should be included - active event with worker presence
      var savedRoadEventWithWorkerPresence =
          roadEventService.add(
              RoadEventFixtures.deterministicRoadEventPutDto(clock)
                  .name("INCLUDE: Road Event With Worker Presence")
                  .status(RoadEventStatus.ACTIVE)
                  .endDate(tomorrow.toInstant())
                  .roadSubEvent(workerPresenceSubEvent)
                  .build());

      // should not be included - inactive event even with traffic impact
      var savedRoadEventInactiveWithTrafficImpact =
          roadEventService.add(
              RoadEventFixtures.deterministicRoadEventPutDto(clock)
                  .name("EXCLUDE: Inactive Road Event With Traffic Impact")
                  .status(RoadEventStatus.INACTIVE)
                  .endDate(tomorrow.toInstant())
                  .roadSubEvent(laneClosureSubEvent)
                  .build());

      // should be included - active event with no end date but with traffic impact
      var savedRoadEventWithNoEndDate =
          roadEventService.add(
              RoadEventFixtures.deterministicRoadEventPutDto(clock)
                  .name("INCLUDE: Road Event With No End Date")
                  .status(RoadEventStatus.ACTIVE)
                  .endDate(null)
                  .roadSubEvent(
                      RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
                          .disabled(false)
                          .baseImpact(VehicleImpact.VEHICLE_IMPACT_ALTERNATING_ONE_WAY)
                          .build())
                  .build());

      // should not be included - active event with no end date and no traffic impact
      var savedRoadEventWithNoImpact =
          roadEventService.add(
              RoadEventFixtures.deterministicRoadEventPutDto(clock)
                  .name("EXCLUDE: Road Event With No Traffic Impact")
                  .status(RoadEventStatus.ACTIVE)
                  .endDate(null)
                  .roadSubEvent(noImpactSubEvent)
                  .build());

      // should not be included - project with completion date in the past even with
      // traffic-impacting road event
      var savedProjectWithPastCompletionDate =
          projectService.add(
              ProjectFixtures.deterministicProjectPutDto(clock)
                  .name("EXCLUDE: Project With Past Completion Date")
                  .endAt(yesterday)
                  .roadEvent(
                      RoadEventFixtures.deterministicRoadEventPutDto(clock)
                          .name("EXCLUDE: Project Road Event With Past Completion Date")
                          .status(RoadEventStatus.ACTIVE)
                          .endDate(tomorrow.toInstant())
                          .roadSubEvent(laneClosureSubEvent)
                          .build())
                  .build());

      // should be included - active project with no completion date and road event with traffic
      // impact
      var savedProjectWithNoCompletionDate =
          projectService.add(
              ProjectFixtures.deterministicProjectPutDto(clock)
                  .name("INCLUDE: Project With No Completion Date")
                  .endAt(null)
                  .roadEvent(
                      RoadEventFixtures.deterministicRoadEventPutDto(clock)
                          .name("INCLUDE: Project Road Event With No Completion Date")
                          .status(RoadEventStatus.ACTIVE)
                          .endDate(null)
                          .roadSubEvent(laneClosureSubEvent)
                          .build())
                  .build());

      // should not be included - active project with no completion date but road event without
      // traffic impact
      var savedProjectWithNoTrafficImpact =
          projectService.add(
              ProjectFixtures.deterministicProjectPutDto(clock)
                  .name("EXCLUDE: Project With No Traffic Impact")
                  .endAt(null)
                  .roadEvent(
                      RoadEventFixtures.deterministicRoadEventPutDto(clock)
                          .name("EXCLUDE: Project Road Event With No Traffic Impact")
                          .status(RoadEventStatus.ACTIVE)
                          .endDate(tomorrow.toInstant())
                          .roadSubEvent(noImpactSubEvent)
                          .build())
                  .build());

      // Act
      var result = roadEventService.listFor511LiveMap(null, null);

      // Assert
      assertNotNull(result, "Result should not be null");
      assertNotNull(result.getFeatures(), "Events list should not be null");

      // Verify the correct events are included
      var resultEventIds =
          result.getFeatures().stream()
              .map(event -> event.getProperties().getRoadSubEventKey())
              .collect(Collectors.toSet());

      assertTrue(
          resultEventIds.contains(
              savedRoadEventWithLaneClosure.getRoadSubEvents().getFirst().getId()),
          "Should include road sub event with lane closure");
      assertTrue(
          resultEventIds.contains(
              savedRoadEventWithSpeedReduction.getRoadSubEvents().getFirst().getId()),
          "Should include road sub event with speed reduction");
      assertTrue(
          resultEventIds.contains(
              savedRoadEventWithWorkerPresence.getRoadSubEvents().getFirst().getId()),
          "Should include road sub event with worker presence");
      assertTrue(
          resultEventIds.contains(
              savedRoadEventWithNoEndDate.getRoadSubEvents().getFirst().getId()),
          "Should include active road sub event with no end date but with traffic impact");
      assertTrue(
          resultEventIds.contains(
              savedProjectWithNoCompletionDate
                  .getRoadEvent()
                  .getRoadSubEvents()
                  .getFirst()
                  .getId()),
          "Should include road sub event from project with no completion date and traffic impact");
      assertFalse(
          resultEventIds.contains(savedRoadEventWithNoImpact.getRoadSubEvents().getFirst().getId()),
          "Should not include road sub event with no traffic impact");
      assertFalse(
          resultEventIds.contains(
              savedProjectWithPastCompletionDate
                  .getRoadEvent()
                  .getRoadSubEvents()
                  .getFirst()
                  .getId()),
          "Should not include road sub event from project with past completion date");
      assertFalse(
          resultEventIds.contains(
              savedProjectWithNoTrafficImpact.getRoadEvent().getRoadSubEvents().getFirst().getId()),
          "Should not include road sub event from project with no traffic impact");
      assertFalse(
          resultEventIds.contains(
              savedRoadEventWithPastCompletionDate.getRoadSubEvents().getFirst().getId()),
          "Should not include road sub event with past completion date");
      assertFalse(
          resultEventIds.contains(
              savedRoadEventWithoutTrafficImpact.getRoadSubEvents().getFirst().getId()),
          "Should not include active road sub event without traffic impact");
      assertFalse(
          resultEventIds.contains(
              savedRoadEventInactiveWithTrafficImpact.getRoadSubEvents().getFirst().getId()),
          "Should not include inactive road sub event even with traffic impact");

      // Should include 5 events that meet all criteria for inclusion
      assertEquals(
          5,
          result.getFeatures().size(),
          "Should return with 5 road sub events that impact traffic and are active with future/no completion dates");
    }

    @Test
    void givenSubEventWithUnknownVehicleImpact_whenListFor511LiveMap_includesEvent() {
      // Regression test: an UNKNOWN vehicle impact should be treated as impacting traffic rather
      // than excluded, since "unknown" is not the same as "no impact" (commit a29ca585).
      var clock = TestClocks.fixedUtc(Instant.now());
      var tomorrow = OffsetDateTime.now(clock).plusDays(1);

      var savedRoadEvent =
          roadEventService.add(
              RoadEventFixtures.deterministicRoadEventPutDto(clock)
                  .name("Road Event With Unknown Vehicle Impact")
                  .status(RoadEventStatus.ACTIVE)
                  .endDate(tomorrow.toInstant())
                  .roadSubEvent(
                      RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
                          .disabled(false)
                          .baseImpact(VehicleImpact.VEHICLE_IMPACT_UNKNOWN)
                          .build())
                  .build());

      var result = roadEventService.listFor511LiveMap(null, null);

      var resultEventIds =
          result.getFeatures().stream()
              .map(event -> event.getProperties().getRoadSubEventKey())
              .collect(Collectors.toSet());

      assertTrue(
          resultEventIds.contains(savedRoadEvent.getRoadSubEvents().getFirst().getId()),
          "Road sub event with UNKNOWN vehicle impact should be treated as impacting traffic");
    }

    @Test
    void givenSubEventWithAllLanesOpen_whenListFor511LiveMap_includesEvent() {
      var clock = TestClocks.fixedUtc(Instant.now());
      var tomorrow = OffsetDateTime.now(clock).plusDays(1);

      var savedRoadEvent =
          roadEventService.add(
              RoadEventFixtures.deterministicRoadEventPutDto(clock)
                  .name("Road Event With All Lanes Open")
                  .status(RoadEventStatus.ACTIVE)
                  .endDate(tomorrow.toInstant())
                  .roadSubEvent(
                      RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
                          .disabled(false)
                          .baseImpact(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN)
                          .surfaceType(RoadSurfaceType.PAVED)
                          .build())
                  .build());

      var result = roadEventService.listFor511LiveMap(null, null);

      var resultEventIds =
          result.getFeatures().stream()
              .map(event -> event.getProperties().getRoadSubEventKey())
              .collect(Collectors.toSet());

      assertTrue(
          resultEventIds.contains(savedRoadEvent.getRoadSubEvents().getFirst().getId()),
          "Base layer with ALL_LANES_OPEN should be included");
    }

    @Test
    void givenProjectWithSameDayStartAndEnd_whenListFor511LiveMap_includesProject() {
      // Regression test for bug #18225: same-day projects were incorrectly excluded from the
      // 511 feed because the project completion date (date-only string) was being compared as
      // UTC midnight, which is before local start-of-day in any US timezone.
      var clock = TestClocks.fixedUtc(Instant.now());
      var today = OffsetDateTime.now(clock);

      var savedProject =
          projectService.add(
              ProjectFixtures.deterministicProjectPutDto(clock)
                  .name("INCLUDE: Same-Day Project")
                  .startAt(today)
                  .endAt(today)
                  .roadEvent(
                      RoadEventFixtures.deterministicRoadEventPutDto(clock)
                          .name("Same-Day Road Event")
                          .status(RoadEventStatus.ACTIVE)
                          .endDate(today.plusHours(4).toInstant())
                          .roadSubEvent(
                              RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
                                  .disabled(false)
                                  .baseImpact(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED)
                                  .build())
                          .build())
                  .build());

      var result = roadEventService.listFor511LiveMap(null, null);

      var resultEventIds =
          result.getFeatures().stream()
              .map(event -> event.getProperties().getRoadSubEventKey())
              .collect(Collectors.toSet());

      assertTrue(
          resultEventIds.contains(
              savedProject.getRoadEvent().getRoadSubEvents().getFirst().getId()),
          "A project whose start and end date fall on the same calendar day should be included in the 511 feed");
    }

    @Test
    void givenProjectWithMultipleContacts_whenListFor511LiveMap_doesNotDuplicateLanes() {
      // Arrange
      var clock = TestClocks.fixedUtc(Instant.now());
      var tomorrow = OffsetDateTime.now(clock).plusDays(1);

      var residentEngineerContact = ProjectFixtures.buildFakeProjectContactPutDto();
      var residentEngineerContactType = new ContactTypeDto();
      residentEngineerContactType.setId(1);
      residentEngineerContactType.setName("Resident Engineer");
      residentEngineerContact.setContactType(residentEngineerContactType);

      var otherContact = ProjectFixtures.buildFakeProjectContactPutDto();
      var otherContactType = new ContactTypeDto();
      otherContactType.setId(3);
      otherContactType.setName("Other Contact");
      otherContact.setContactType(otherContactType);

      var savedProject =
          projectService.add(
              ProjectFixtures.deterministicProjectPutDto(clock)
                  .name("Project With Multiple Contacts And One Lane")
                  .endAt(tomorrow)
                  .addContact(residentEngineerContact)
                  .addContact(otherContact)
                  .roadEvent(
                      RoadEventFixtures.deterministicRoadEventPutDto(clock)
                          .name("Road Event With One Lane")
                          .status(RoadEventStatus.ACTIVE)
                          .endDate(tomorrow.toInstant())
                          .roadSubEvent(
                              RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
                                  .disabled(false)
                                  .baseImpact(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED)
                                  .build())
                          .build())
                  .build());
      var roadSubEventId = savedProject.getRoadEvent().getRoadSubEvents().getFirst().getId();

      // Act
      var result = roadEventService.listFor511LiveMap(null, null);

      // Assert
      var feature =
          result.getFeatures().stream()
              .filter(item -> item.getProperties().getRoadSubEventKey().equals(roadSubEventId))
              .findFirst()
              .orElseThrow();

      assertThat(feature.getProperties().getLanes())
          .as("Multiple project contacts should not duplicate the base-layer lane in the feed")
          .hasSize(1);
    }

    @Test
    void givenTownAndRouteFilters_whenListFor511LiveMap_returnsFilteredEvents() {
      // Arrange
      var clock = TestClocks.fixedUtc(Instant.now());
      var tomorrow = OffsetDateTime.now(clock).plusDays(1);

      // Setup Towns
      var town1 = new TownDbo();
      town1.setId(2001L);
      town1.setName("Laramie");
      townRepository.save(town1);

      var town2 = new TownDbo();
      town2.setId(2002L);
      town2.setName("Casper");
      townRepository.save(town2);

      var laramieEvent =
          roadEventService.add(
              RoadEventFixtures.deterministicRoadEventPutDto(clock)
                  .name("Laramie I-80 Event")
                  .status(RoadEventStatus.ACTIVE)
                  .endDate(tomorrow.toInstant())
                  .townIds(List.of(town1.getId()))
                  .roadSubEvent(
                      RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
                          .commonRouteName("I-80")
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
                  .townIds(List.of(town2.getId()))
                  .roadSubEvent(
                      RoadSubEventFixtures.deterministicRoadSubEventPutDto(clock)
                          .commonRouteName("I-25")
                          .disabled(false)
                          .speedReductionMph(35)
                          .build())
                  .build());

      // Act & Assert - Filter by town
      var laramieResult = roadEventService.listFor511LiveMap("Laramie", null);
      assertThat(laramieResult.getFeatures()).hasSize(1);
      assertThat(laramieResult.getFeatures().get(0).getProperties().getTowns()).contains("Laramie");

      // Act & Assert - Filter by route
      var i25Result = roadEventService.listFor511LiveMap(null, "I-25");
      assertThat(i25Result.getFeatures()).hasSize(1);
      assertThat(i25Result.getFeatures().get(0).getProperties().getRoads()).contains("I-25");

      // Act & Assert - Filter by both
      var bothResult = roadEventService.listFor511LiveMap("Laramie", "I-80");
      assertThat(bothResult.getFeatures()).hasSize(1);
      assertThat(bothResult.getFeatures().get(0).getProperties().getTowns()).contains("Laramie");
      assertThat(bothResult.getFeatures().get(0).getProperties().getRoads()).contains("I-80");

      // Act & Assert - No match
      var noMatchResult = roadEventService.listFor511LiveMap("Casper", "I-80");
      assertThat(noMatchResult.getFeatures()).isEmpty();
    }
  }

  @Nested
  @DisplayName("External ID Assignment")
  class ExternalIdAssignment {

    @Test
    void givenRoadEventWithSubEvents_add_assignsExternalIdsToAllEntities() {
      // Arrange
      var roadEventPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);

      // Act
      var result = roadEventService.add(roadEventPutDto);

      // Assert
      assertNotNull(result.getExternalId(), "Road event should have external ID");
      for (var subEvent : result.getRoadSubEvents()) {
        assertNotNull(subEvent.getExternalId(), "Road sub event should have external ID");
      }

      // Verify in database
      var savedRoadEvent = roadEventRepository.findById(result.getId()).orElseThrow();
      assertNotNull(savedRoadEvent.getExternalId());
      for (var subEvent : savedRoadEvent.getRoadSubEvents()) {
        assertNotNull(subEvent.getExternalId());
      }
    }

    @Test
    void givenRoadEventUpdate_withNewSubEvents_assignsExternalIdsOnlyToNewSubEvents() {
      // Arrange - Create initial road event
      var originalPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var created = roadEventService.add(originalPutDto);

      // Create update with additional sub events
      var updatePutDto = RoadEventFixtures.buildFakeRoadEventPutDtoFromExisting(created);
      var newSubEvent = RoadSubEventFixtures.createRoadSubEventPutDto();
      newSubEvent.setExternalId(null); // Simulate new sub event
      updatePutDto.getRoadSubEvents().add(newSubEvent);

      // Act
      var result = roadEventService.update(updatePutDto);

      // Assert
      assertEquals(created.getRoadSubEvents().size() + 1, result.getRoadSubEvents().size());

      // All sub events should have external IDs
      for (var subEvent : result.getRoadSubEvents()) {
        assertNotNull(subEvent.getExternalId(), "All road sub events should have external ID");
      }
    }
  }

  @Nested
  @DisplayName("Event Publishing")
  class EventPublishing {

    @Test
    void givenNewRoadEvent_add_publishesRoadEventCreatedEvent() {
      // Arrange
      var roadEventPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);

      // Act
      roadEventService.add(roadEventPutDto);

      // Assert - Verify RoadEventCreatedEvent was published
      var captor =
          ArgumentCaptor.forClass(wyo.dot.conadmin.internal.events.RoadEventCreatedEvent.class);
      verify(datahubNotifier).onCreatedRoadEvent(captor.capture());
      assertNotNull(captor.getValue().getCreated(), "Should publish a RoadEventCreatedEvent");
    }

    @Test
    void givenRoadEventUpdate_update_publishesRoadEventUpdatedEvent() {
      // Arrange
      var originalPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var created = roadEventService.add(originalPutDto);

      var updatePutDto = RoadEventFixtures.buildFakeRoadEventPutDtoFromExisting(created);

      // Act
      roadEventService.update(updatePutDto);

      // Assert - Verify event was published
      verify(datahubNotifier, times(1)).onUpdatedRoadEvent(any());
    }
  }

  @Nested
  @DisplayName("Town Associations")
  class TownAssociations {

    private TownDbo town1;
    private TownDbo town2;

    @BeforeEach
    void setUp() {
      town1 = new TownDbo();
      town1.setId(1001L);
      town1.setName("Test Town 1");

      town2 = new TownDbo();
      town2.setId(1002L);
      town2.setName("Test Town 2");

      townRepository.saveAll(List.of(town1, town2));
    }

    @Test
    void add_withTownIds_associatesTowns() {
      var dto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      var townIds = List.of(town1.getId(), town2.getId());
      dto.setTownIds(townIds);

      var result = roadEventService.add(dto);

      assertNotNull(result);
      assertNotNull(result.getTowns());
      assertEquals(2, result.getTowns().size());

      var savedTowns = roadEventService.getById(result.getId()).getTowns();
      var names = savedTowns.stream().map(TownGetDto::getName).toList();

      assertThat(names).hasSameElementsAs(List.of("Test Town 1", "Test Town 2"));
      assertEquals(2, savedTowns.size());
    }

    @ParameterizedTest
    @MethodSource("emptyTownInputs")
    void add_withNoTownIds_createsRoadEventWithNoTowns(List<Long> townIds) {
      var dto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      dto.setTownIds(townIds);

      var result = roadEventService.add(dto);

      assertNotNull(result);

      var fetched = roadEventService.getById(result.getId());
      assertTrue(fetched.getTowns().isEmpty());
    }

    @Test
    void add_withNonExistentTownIds_ignoresMissingTowns() {
      var dto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      dto.setTownIds(List.of(town1.getId(), 999999L));

      assertThrows(
          InvalidDataAccessApiUsageException.class,
          () -> roadEventService.add(dto),
          "Should prevent creation of road event with non-existent town IDs");
    }

    @Test
    void update_updatesTownAssociations() {
      var createDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      createDto.setTownIds(List.of(town1.getId()));

      var created = roadEventService.add(createDto);
      assertEquals(1, created.getTowns().size());

      var updateDto = RoadEventFixtures.buildFakeRoadEventPutDto(created.getId());
      updateDto.setTownIds(List.of(town1.getId(), town2.getId()));

      var result = roadEventService.update(updateDto);

      assertEquals(2, result.getTowns().size());
      assertEquals(2, roadEventService.getById(result.getId()).getTowns().size());
    }

    @ParameterizedTest
    @MethodSource("emptyTownInputs")
    void update_withNoTownIds_clearsTownAssociations(List<Long> townIds) {
      var createDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      createDto.setTownIds(List.of(town1.getId(), town2.getId()));

      var created = roadEventService.add(createDto);
      assertEquals(2, created.getTowns().size());

      var updateDto = RoadEventFixtures.buildFakeRoadEventPutDto(created.getId());
      updateDto.setTownIds(townIds);

      var result = roadEventService.update(updateDto);

      var fetched = roadEventService.getById(result.getId());
      assertTrue(fetched.getTowns().isEmpty());
    }

    @Test
    void update_canReplaceTownAssociations() {
      var createDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      createDto.setTownIds(List.of(town1.getId()));

      var created = roadEventService.add(createDto);
      assertEquals(1, created.getTowns().size());

      var updateDto = RoadEventFixtures.buildFakeRoadEventPutDto(created.getId());
      updateDto.setTownIds(List.of(town2.getId()));

      var result = roadEventService.update(updateDto);

      assertEquals(1, result.getTowns().size());
      assertEquals("Test Town 2", result.getTowns().getFirst().getName());
      assertEquals(
          "Test Town 2", roadEventService.getById(result.getId()).getTowns().getFirst().getName());
    }

    @Test
    void getById_returnsTownsInResponse() {
      var dto = RoadEventFixtures.buildFakeRoadEventPutDto(null);
      dto.setTownIds(List.of(town1.getId(), town2.getId()));

      var created = roadEventService.add(dto);
      var result = roadEventService.getById(created.getId());

      assertNotNull(result.getTowns());
      assertEquals(2, result.getTowns().size());

      var names = result.getTowns().stream().map(TownGetDto::getName).toList();
      assertThat(names).hasSameElementsAs(List.of("Test Town 1", "Test Town 2"));
    }

    static Stream<List<Long>> emptyTownInputs() {
      return Stream.of(null, List.of());
    }
  }

  @Nested
  @DisplayName("Error Handling")
  class ErrorHandling {

    @Test
    void givenNonExistentPendingRequestId_rejectPendingRoadEvent_throwsEntityNotFoundException() {
      // Act & Assert
      var exception =
          assertThrows(
              EntityNotFoundException.class,
              () -> roadEventService.rejectPendingRoadEvent(999999L));

      assertTrue(exception.getMessage().contains("Pending road event with ID 999999 not found"));
    }

    @Test
    void givenNonExistentPendingRequestId_approvePendingRoadEvent_throwsEntityNotFoundException() {
      // Arrange
      var roadEventPutDto = RoadEventFixtures.buildFakeRoadEventPutDto(null);

      // Act & Assert
      var exception =
          assertThrows(
              EntityNotFoundException.class,
              () -> roadEventService.approvePendingRoadEvent(roadEventPutDto, 999999L));

      assertTrue(
          exception.getMessage().contains("Pending Road Event with request ID: 999999 not found"));
    }

    @Test
    void
        givenPendingCreateRoadEvent_withNoMatchingExistingRoadEvent_approvePendingRoadEvent_createsNewRoadEvent()
            throws InvalidProtocolBufferException {
      // Arrange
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
          buildDataHubRoadEventUpdateRoadSubEvents(roadEventId, deviceIds);
      roadEventService.addPendingRoadEvent(dataHubRoadEventUpdate);

      PendingRoadEvent pending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(
              dataHubRoadEventUpdate.getRequestId());
      var originalProto = DataHubRoadEventUpdate.parseFrom(pending.getProtobufData());
      var createdProto = originalProto.getCreated();
      var expected =
          roadEventProtoMapper.roadEventProtoToDbo(
              createdProto.getRoadEvent(),
              createdProto.getRoadSubEventsList(),
              createdProto.getSource(),
              dataHubRoadEventUpdate.getRequestId(),
              pending);
      var getDto = roadEventMapper.toDto(expected);
      var roadEventPutDto = roadEventMapper.getDtoToPutDto(getDto);

      // Act - the service now looks up existing road events by external ID from the proto,
      // and creates a new road event when no match is found (instead of throwing)
      roadEventService.approvePendingRoadEvent(
          roadEventPutDto, dataHubRoadEventUpdate.getRequestId());

      // Verify a new road event was created
      assertTrue(
          roadEventRepository.findByExternalId(roadEventId).isPresent(),
          "Should create a new road event");
    }

    @Test
    void givenInvalidRoadEventDatahubUpdate_addPendingRoadEvent_noNotificationsSent() {
      assertThrows(
          Exception.class,
          () -> roadEventService.addPendingRoadEvent(DataHubRoadEventUpdate.newBuilder().build()));

      verifyNoInteractions(datahubNotifier, notificationListener);
    }
  }

  /**
   * Sets the IDs in the {@link RoadEventPutDto} object based on the existing state
   * in the {@link RoadEventDbo} object. Updates or assigns IDs for road sub-events
   * according to their presence in the existing state.
   *
   * @param roadEventDto the DTO containing road event details for updating or creating records
   * @param currentDbo the current state of the road event from the database
   */
  private void setIdsFromExistingState(RoadEventGetDto roadEventDto, RoadEventDbo currentDbo) {
    // first set the RoadEvent's ID to the persistent ID
    roadEventDto.setId(currentDbo.getId());
    var roadSubEventDbos = currentDbo.getRoadSubEvents();
    var roadSubEventPutDtos = roadEventDto.getRoadSubEvents();

    Map<Long, RoadSubEventDbo> currentDbosByExternalId =
        roadSubEventDbos.stream()
            .filter(rse -> rse.getExternalId() != null)
            .collect(Collectors.toMap(RoadSubEventDbo::getExternalId, Function.identity()));

    for (var roadSubEventDto : roadSubEventPutDtos) {
      RoadSubEventDbo existingRse = currentDbosByExternalId.get(roadSubEventDto.getExternalId());
      if (existingRse != null) {
        // this means there is an existing RSE in the database that we should update, to indicate
        // this to the service
        // we need to set the RSE's ID to the persisted ID
        roadSubEventDto.setId(existingRse.getId());
      }
    }
  }

  private void assertRoadEventStatesEqual(RoadEventDbo expected, RoadEventDbo actual) {
    assertRoadEventStatesEqual(expected, actual, false);
  }

  private void assertRoadEventStatesEqual(
      RoadEventDbo expected, RoadEventDbo actual, boolean skipCommonRouteNamesForProtos) {
    assertEquals(expected.getExternalId(), actual.getExternalId());
    assertEquals(expected.getName(), actual.getName());
    assertEquals(expected.getDescription(), actual.getDescription());
    assertEquals(expected.getStartDate(), actual.getStartDate());
    assertEquals(expected.getEndDate(), actual.getEndDate());
    assertEquals(expected.getStatus(), actual.getStatus());
    assertEquals(expected.getWorkZoneType(), actual.getWorkZoneType());
    assertNotNull(actual.getGeojson());
    assertEquals(expected.getGeojson(), actual.getGeojson());

    if (expected.getBbox() != null) {
      assertNotNull(actual.getBbox());
      assertEquals(expected.getBbox().toString(), actual.getBbox().toString());
    } else {
      assertNull(actual.getBbox());
    }

    if (expected.getProject() != null) {
      assertNotNull(actual.getProject());
      assertEquals(expected.getProject().getKey(), actual.getProject().getKey());
    }

    assertEventRecurrenceEqual(expected.getRoadEventRecurrence(), actual.getRoadEventRecurrence());

    var expectedWorkTypeCodes =
        expected.getWorkTypes().stream()
            .map((dbo -> dbo.getRoadEventWorkTypeId().getCode()))
            .collect(Collectors.toSet());
    var actualWorkTypeCodes =
        actual.getWorkTypes().stream()
            .map(dbo -> dbo.getRoadEventWorkTypeId().getCode())
            .collect(Collectors.toSet());
    assertEquals(expectedWorkTypeCodes, actualWorkTypeCodes);

    assertEquals(expected.getRoadSubEvents().size(), actual.getRoadSubEvents().size());
    var expectedSubEvents =
        expected.getRoadSubEvents().stream()
            .collect(Collectors.toMap(RoadSubEventDbo::getExternalId, r -> r));
    var actualSubEvents =
        actual.getRoadSubEvents().stream()
            .collect(Collectors.toMap(RoadSubEventDbo::getExternalId, r -> r));

    assertEquals(expectedSubEvents.keySet(), actualSubEvents.keySet());

    for (var externalId : expectedSubEvents.keySet()) {
      assertRoadSubEventStatesEqual(
          expectedSubEvents.get(externalId),
          actualSubEvents.get(externalId),
          skipCommonRouteNamesForProtos);
    }
  }

  private void assertBigDecimalsAtDBScale(BigDecimal expected, BigDecimal actual, String msg) {
    var scaledExpected = expected.setScale(2, RoundingMode.FLOOR);
    var scaledActual = actual.setScale(2, RoundingMode.FLOOR);
    assertEquals(scaledExpected, scaledActual, msg);
  }

  protected void assertRoadSubEventStatesEqual(RoadSubEventDbo expected, RoadSubEventDbo actual) {
    assertRoadSubEventStatesEqual(expected, actual, false);
  }

  protected void assertRoadSubEventStatesEqual(
      RoadSubEventDbo expected, RoadSubEventDbo actual, boolean skipCommonRouteNamesForProtos) {
    assertEquals(expected.getExternalId(), actual.getExternalId());
    assertEquals(expected.getEventType(), actual.getEventType());
    assertEquals(expected.getRoute(), actual.getRoute());

    if (!skipCommonRouteNamesForProtos) {
      var expectedCommonNames =
          expected.getCommonRouteNames().stream()
              .map(entity -> entity.getId().getCommonName())
              .collect(Collectors.toSet());
      var actualCommonNames =
          actual.getCommonRouteNames().stream()
              .map(entity -> entity.getId().getCommonName())
              .collect(Collectors.toSet());

      assertEquals(expectedCommonNames, actualCommonNames);
    }
    assertBigDecimalsAtDBScale(expected.getFromRm(), actual.getFromRm(), "FromRm should match");
    assertBigDecimalsAtDBScale(expected.getToRm(), actual.getToRm(), "ToRm should match");
    assertEquals(expected.isDisabled(), actual.isDisabled());
    assertEquals(expected.getCardinalDirection(), actual.getCardinalDirection());
    assertBigDecimalsAtDBScale(
        expected.getStartLongitude(), actual.getStartLongitude(), "Start longitudes should match");
    assertBigDecimalsAtDBScale(
        expected.getStartLatitude(), actual.getStartLatitude(), "Start latitudes should match");
    assertBigDecimalsAtDBScale(
        expected.getEndLongitude(), actual.getEndLongitude(), "Start longitudes should match");
    assertBigDecimalsAtDBScale(
        expected.getEndLatitude(), actual.getEndLatitude(), "Start latitudes should match");
    assertEquals(expected.getStartLocationType(), actual.getStartLocationType());
    assertEquals(expected.getEndLocationType(), actual.getEndLocationType());

    assertEquals(expected.getLayerType(), actual.getLayerType());
    assertNotNull(actual.getGeojson());
    assertEquals(expected.getGeojson(), actual.getGeojson());

    assertEventRecurrenceEqual(expected.getEventRecurrence(), actual.getEventRecurrence());

    if (expected.getLayerType() != null) {
      switch (expected.getLayerType()) {
        case BASE -> {
          assertNotNull(actual.getBaseLayer());
          assertNull(actual.getSpeedReductionLayer());
          assertNull(actual.getWorkerPresenceLayer());
          assertEquals(
              expected.getBaseLayer().getVehicleImpact(), actual.getBaseLayer().getVehicleImpact());
          assertEquals(
              expected.getBaseLayer().getRoadSurfaceType(),
              actual.getBaseLayer().getRoadSurfaceType());
        }
        case SPEED_REDUCTION -> {
          assertNotNull(actual.getSpeedReductionLayer());
          assertNull(actual.getBaseLayer());
          assertNull(actual.getWorkerPresenceLayer());
          assertEquals(
              expected.getSpeedReductionLayer().getReducedSpeedLimitMph(),
              actual.getSpeedReductionLayer().getReducedSpeedLimitMph());
        }
        case WORKER_PRESENCE -> {
          assertNotNull(actual.getWorkerPresenceLayer());
          assertNull(actual.getBaseLayer());
          assertNull(actual.getSpeedReductionLayer());
        }
      }
    }
  }

  private void assertEventRecurrenceEqual(EventRecurrenceDbo expected, EventRecurrenceDbo actual) {
    if (expected == null) {
      assertNull(actual);
      return;
    }
    assertNotNull(actual);
    assertEquals(expected.getStartDate(), actual.getStartDate());
    assertEquals(expected.getEndDate(), actual.getEndDate());
    assertEquals(expected.getStartTime(), actual.getStartTime());
    assertEquals(expected.getEndTime(), actual.getEndTime());
    assertEquals(expected.getSunday(), actual.getSunday());
    assertEquals(expected.getMonday(), actual.getMonday());
    assertEquals(expected.getTuesday(), actual.getTuesday());
    assertEquals(expected.getWednesday(), actual.getWednesday());
    assertEquals(expected.getThursday(), actual.getThursday());
    assertEquals(expected.getFriday(), actual.getFriday());
    assertEquals(expected.getSaturday(), actual.getSaturday());
  }

  private RoadSubEvent buildBaseLayerSubEventUpdateWithLane(
      long roadEventId,
      long subEventExternalId,
      wyo.dot.protobuf.LaneType laneType,
      wyo.dot.protobuf.LaneStatus laneStatus) {
    var lane = wyo.dot.protobuf.Lane.newBuilder().setType(laneType).setStatus(laneStatus).build();
    var baseLayer =
        RoadSubEvent.BaseLayer.newBuilder()
            .setVehicleImpact(wyo.dot.protobuf.VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED)
            .setSurfaceType(wyo.dot.protobuf.RoadSurfaceType.ROAD_SURFACE_TYPE_PAVED)
            .addLanes(lane)
            .build();

    return RoadSubEventFixtures.buildFakeRoadSubEvent(roadEventId, false).toBuilder()
        .setId(subEventExternalId)
        .setBaseLayer(baseLayer)
        .build();
  }

  @Nested
  @DisplayName("Pending Road Event Decisions")
  class PendingRoadEventDecisions {

    @Test
    void givenNewRoadEventProposalApproved_whenGettingDecisions_thenResolvesRelatedRoadEventId()
        throws InvalidProtocolBufferException {
      // Arrange - submit a brand-new work zone proposal (related_road_event_id is null at
      // submission since no existing road event matches it)
      var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
      CreateRoadEvent createRoadEvent = buildCreateRoadEvent(3, roadEventId, false, true, false);
      var requestId = faker.number().numberBetween(0, Long.MAX_VALUE);

      DataHubRoadEventUpdate updateProto =
          DataHubRoadEventUpdate.newBuilder()
              .setCreated(createRoadEvent)
              .setRequestId(requestId)
              .build();
      roadEventService.addPendingRoadEvent(updateProto);

      PendingRoadEvent pending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());
      var originalProto = DataHubRoadEventUpdate.parseFrom(pending.getProtobufData());
      var createdProto = originalProto.getCreated();
      var expected =
          roadEventProtoMapper.roadEventProtoToDbo(
              createdProto.getRoadEvent(),
              createdProto.getRoadSubEventsList(),
              createdProto.getSource(),
              updateProto.getRequestId(),
              pending);
      var getDto = roadEventMapper.toDto(expected);
      var roadEventPutDto = roadEventMapper.getDtoToPutDto(getDto);

      var start = Instant.now().minusSeconds(60);

      // Act - approve the pending road event; this creates a brand-new RoadEventDbo in the same
      // transaction the pending row is deleted in
      roadEventService.approvePendingRoadEvent(roadEventPutDto, updateProto.getRequestId());

      var newRoadEvent =
          roadEventRepository.findByExternalId(createdProto.getRoadEvent().getId()).orElseThrow();
      var end = Instant.now().plusSeconds(60);

      // Assert
      var decisions =
          roadEventService
              .getPendingRoadEventDecisions(start, end, Pageable.ofSize(20))
              .getContent();
      var acceptedDecision =
          decisions.stream()
              .filter(d -> d.getAction() == PendingRoadEventAction.ACCEPTED)
              .findFirst()
              .orElseThrow();

      assertEquals(pending.getId(), acceptedDecision.getPendingRoadEventId());
      assertEquals(
          newRoadEvent.getId(),
          acceptedDecision.getRelatedRoadEventId(),
          "Should resolve the newly created road event's ID");
      assertEquals(pending.getExternalId(), acceptedDecision.getExternalId());
    }

    @Test
    void givenNewRoadEventProposalRejected_whenGettingDecisions_thenRelatedRoadEventIdIsNull() {
      // Arrange - submit and then reject a brand-new work zone proposal
      var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
      var deviceIds = new ArrayList<String>();
      var fakeDevice =
          FieldDeviceProtoFixtures.buildFakeFieldDeviceBuilderWithRoadEventId(roadEventId);
      FieldDeviceDbo fieldDeviceDbo =
          fieldDeviceService.addDevice(
              FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fakeDevice),
              faker.internet().uuid());
      deviceIds.add(fieldDeviceDbo.getId());

      DataHubRoadEventUpdate updateProto =
          RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(roadEventId, deviceIds);
      roadEventService.addPendingRoadEvent(updateProto);

      var start = Instant.now().minusSeconds(60);

      // Act
      roadEventService.rejectPendingRoadEvent(updateProto.getRequestId());
      var end = Instant.now().plusSeconds(60);

      // Assert
      var decisions =
          roadEventService
              .getPendingRoadEventDecisions(start, end, Pageable.ofSize(20))
              .getContent();
      var rejectedDecision =
          decisions.stream()
              .filter(d -> d.getAction() == PendingRoadEventAction.REJECTED)
              .findFirst()
              .orElseThrow();

      assertNull(rejectedDecision.getRelatedRoadEventId());
    }

    @Test
    void givenDecisionOutsideTimeRange_whenGettingDecisions_thenExcluded() {
      // Arrange
      var roadEventId = faker.number().numberBetween(0, Long.MAX_VALUE);
      var deviceIds = new ArrayList<String>();
      var fakeDevice =
          FieldDeviceProtoFixtures.buildFakeFieldDeviceBuilderWithRoadEventId(roadEventId);
      FieldDeviceDbo fieldDeviceDbo =
          fieldDeviceService.addDevice(
              FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fakeDevice),
              faker.internet().uuid());
      deviceIds.add(fieldDeviceDbo.getId());

      DataHubRoadEventUpdate updateProto =
          RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(roadEventId, deviceIds);
      roadEventService.addPendingRoadEvent(updateProto);

      var pending =
          pendingRoadEventRepository.findPendingRoadEventByRequestId(updateProto.getRequestId());
      var submittedHistory =
          pendingRoadEventHistoryRepository.findAllByPendingRoadEventId(pending.getId()).getFirst();

      // A range that ends just before the SUBMITTED decision was recorded
      var beforeRange = submittedHistory.getActionTimestamp().minusSeconds(10);
      var afterRange = submittedHistory.getActionTimestamp().minusMillis(1);

      // Act
      var decisions =
          roadEventService
              .getPendingRoadEventDecisions(beforeRange, afterRange, Pageable.ofSize(20))
              .getContent();

      // Assert
      assertTrue(
          decisions.stream().noneMatch(d -> d.getPendingRoadEventId().equals(pending.getId())),
          "Decision timestamped outside the range should be excluded");
    }
  }

  private static void assertPendingRoadEvent(
      DataHubRoadEventUpdate dataHubRoadEventUpdate,
      PendingRoadEvent foundPendingRoadEvent,
      Long externalRoadEventId)
      throws InvalidProtocolBufferException {
    assertEquals(
        dataHubRoadEventUpdate.getRequestId(),
        foundPendingRoadEvent.getRequestId(),
        "RequestId should match");
    assertEquals(
        externalRoadEventId,
        foundPendingRoadEvent.getExternalId(),
        "ExternalId should match the road event ID");
    assertNotNull(foundPendingRoadEvent.getProtobufData(), "Protobuf data should not be null");
    assertNotNull(foundPendingRoadEvent.getCreatedAt(), "CreatedAt timestamp should be set");
    assertNotNull(
        foundPendingRoadEvent.getLastUpdatedAt(), "LastUpdatedAt timestamp should be set");

    var savedProto = DataHubRoadEventUpdate.parseFrom(foundPendingRoadEvent.getProtobufData());
    assertEquals(dataHubRoadEventUpdate, savedProto, "Protobuf data should match");
  }

  private @NotNull CreateRoadEvent buildCreateRoadEvent(
      int max,
      long roadEventId,
      boolean roadSubEventHasSchedule,
      boolean roadEventHasDefaultSchedule,
      boolean isMoving) {
    var deviceIds = new ArrayList<String>();
    for (int i = 0; i < faker.number().numberBetween(1, max); i++) {
      var fakeDevice = FieldDeviceProtoFixtures.buildFakeFieldDeviceWithProjectId(roadEventId);
      FieldDeviceDbo fieldDeviceDbo =
          fieldDeviceService.addDevice(
              FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fakeDevice),
              faker.internet().uuid());
      deviceIds.add(fieldDeviceDbo.getId());
    }

    var roadSubEvents = new ArrayList<RoadSubEvent>();
    for (int i = 0; i <= faker.number().numberBetween(1, max); i++) {
      var subEvent =
          RoadSubEventFixtures.buildFakeRoadSubEvent(roadEventId, roadSubEventHasSchedule);
      roadSubEvents.add(subEvent);
    }

    return RoadEventFixtures.buildFakeCreateRoadEvent(
        roadEventId, roadSubEvents, roadEventHasDefaultSchedule, deviceIds, isMoving);
  }

  /**
   * Helper method to assert the audit trail for a RoadEventDbo.
   *
   * @param roadEventId              The ID of the RoadEventDbo.
   * @param expectedRevisionCount    The expected total number of revisions.
   * @param expectedLastRevisionType The expected type of the last revision.
   */
  private void assertRoadEventAuditTrail(
      Long roadEventId,
      int expectedRevisionCount,
      RevisionMetadata.RevisionType expectedLastRevisionType) {
    Revisions<Integer, RoadEventDbo> revisions = roadEventRepository.findRevisions(roadEventId);
    assertNotNull(revisions, "Revisions should not be null for RoadEventDbo " + roadEventId);
    assertFalse(
        revisions.getContent().isEmpty(),
        "Revisions should not be empty for RoadEventDbo " + roadEventId);
    assertEquals(
        expectedRevisionCount,
        revisions.getContent().size(),
        "Expected " + expectedRevisionCount + " revisions for RoadEventDbo " + roadEventId);
    assertEquals(
        RevisionMetadata.RevisionType.INSERT,
        revisions.getContent().getFirst().getMetadata().getRevisionType(),
        "First revision should be INSERT for RoadEventDbo " + roadEventId);
    assertEquals(
        expectedLastRevisionType,
        revisions.getContent().getLast().getMetadata().getRevisionType(),
        "Last revision should be " + expectedLastRevisionType + " for RoadEventDbo " + roadEventId);
  }

  /**
   * Helper method to assert the audit trail for a RoadSubEventDbo.
   *
   * @param roadSubEventId           The ID of the RoadSubEventDbo.
   * @param expectedRevisionCount    The expected total number of revisions.
   * @param expectedLastRevisionType The expected type of the last revision.
   */
  private void assertRoadSubEventAuditTrail(
      Long roadSubEventId,
      int expectedRevisionCount,
      RevisionMetadata.RevisionType expectedLastRevisionType) {
    Revisions<Integer, RoadSubEventDbo> revisions =
        roadSubEventRepository.findRevisions(roadSubEventId);
    assertNotNull(revisions, "Revisions should not be null for RoadSubEventDbo " + roadSubEventId);
    assertFalse(
        revisions.getContent().isEmpty(),
        "Revisions should not be empty for RoadSubEventDbo " + roadSubEventId);
    assertEquals(
        expectedRevisionCount,
        revisions.getContent().size(),
        "Expected " + expectedRevisionCount + " revisions for RoadSubEventDbo " + roadSubEventId);
    assertEquals(
        RevisionMetadata.RevisionType.INSERT,
        revisions.getContent().getFirst().getMetadata().getRevisionType(),
        "First revision should be INSERT for RoadSubEventDbo " + roadSubEventId);
    assertEquals(
        expectedLastRevisionType,
        revisions.getContent().getLast().getMetadata().getRevisionType(),
        "Last revision should be "
            + expectedLastRevisionType
            + " for RoadSubEventDbo "
            + roadSubEventId);
  }
}
