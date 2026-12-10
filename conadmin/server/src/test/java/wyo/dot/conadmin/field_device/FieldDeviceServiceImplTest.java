package wyo.dot.conadmin.field_device;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.notNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static wyo.dot.conadmin.util.FieldDeviceProtoFixtures.buildFakeCreateFieldDevice;
import static wyo.dot.conadmin.util.FieldDeviceProtoFixtures.buildFakeFieldDeviceBuilderWithRoadEventId;
import static wyo.dot.conadmin.util.FieldDeviceProtoFixtures.buildFakeFieldDeviceNoRoadEventOrProjectId;
import static wyo.dot.conadmin.util.FieldDeviceProtoFixtures.buildFakeFieldDeviceWithProjectId;
import static wyo.dot.conadmin.util.FieldDeviceProtoFixtures.buildFakeFieldDeviceWithRoadEventAndProjectId;
import static wyo.dot.conadmin.util.FieldDeviceProtoFixtures.buildFakeUpdateFieldDevice;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceException;
import net.datafaker.Faker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import wyo.dot.conadmin.common.InvalidMessageException;
import wyo.dot.conadmin.field_device.FieldDeviceAuditDbo.UpdateSource;
import wyo.dot.conadmin.internal.events.FieldDeviceUpdatedEvent;
import wyo.dot.conadmin.internal.events.RoadEventUpdatedEvent;
import wyo.dot.conadmin.kafka.KafkaTopics;
import wyo.dot.conadmin.mappers.FieldDeviceDboMapper;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.project.service.ProjectService;
import wyo.dot.conadmin.road_event.repo.FieldDeviceRoadEventAssignmentRepository;
import wyo.dot.conadmin.road_event.repo.RoadEventRepository;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.FieldDeviceDtoFixtures;
import wyo.dot.conadmin.util.ProjectFixtures;
import wyo.dot.conadmin.util.RoadEventFixtures;
import wyo.dot.protobuf.FieldDevice;

/**
 * Extends {@link BaseTestContainerTest} for the shared Kafka/Postgres containers and its per-test
 * truncation. This class creates field devices and road events and previously cleaned up nothing.
 */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = {
      "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
      "spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.ByteArraySerializer",
      "spring.kafka.listener.auto-startup=true"
    })
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@RecordApplicationEvents
class FieldDeviceServiceImplTest extends BaseTestContainerTest {

  private final Faker faker = new Faker();
  @Autowired private FieldDeviceService fieldDeviceService;
  @Autowired private ProjectService projectService;
  @Autowired private FieldDeviceRepository fieldDeviceRepository;
  @Autowired private FieldDeviceDboMapper fieldDeviceDboMapper;
  @Autowired private FieldDeviceAuditRepository fieldDeviceAuditRepository;
  @Autowired private RoadEventRepository roadEventRepository;
  @Autowired private ProjectRepository projectRepository;
  @Autowired private KafkaTopics kafkaTopics;

  @MockitoBean private KafkaTemplate<String, byte[]> kafkaTemplate;

  @Autowired
  private FieldDeviceRoadEventAssignmentRepository fieldDeviceRoadEventAssignmentRepository;

  @Autowired private ApplicationEvents applicationEvents;

  @Test
  void whenGivenCreateFieldDevice_andProjectIdIsPopulated_addDeviceAndAudit() {
    var addedProject = projectService.add(ProjectFixtures.buildFakeProjectPutDto(null));
    assertNotNull(addedProject);

    var fieldDeviceBuilder = buildFakeFieldDeviceWithProjectId(addedProject.getId());

    var createFieldDevice = buildFakeCreateFieldDevice(fieldDeviceBuilder);

    var requestId = faker.internet().uuid();
    var fieldDeviceDbo = fieldDeviceService.addDevice(createFieldDevice, requestId);
    assertNotNull(fieldDeviceDbo);
    // assert that the device was added to field_devices
    var savedDevice = fieldDeviceRepository.findById(fieldDeviceDbo.getId());
    assertTrue(savedDevice.isPresent());

    FieldDeviceDbo actualDeviceDbo = savedDevice.get();
    assertNotNull(actualDeviceDbo.getId());
    assertDeviceDetailsMatch(actualDeviceDbo, createFieldDevice.getFieldDevice().getCoreDetails());

    var expectedDeviceType =
        fieldDeviceDboMapper.mapDeviceType(createFieldDevice.getFieldDevice().getDeviceCase());
    assertEquals(expectedDeviceType, actualDeviceDbo.getType());
    assertGeometryMatches(actualDeviceDbo, fieldDeviceBuilder.build());

    var actualAudits = fieldDeviceAuditRepository.findByDeviceId(actualDeviceDbo.getId());
    assertFalse(actualAudits.isEmpty());

    var actualAudit = actualAudits.getFirst();
    assertAuditMatches(
        actualAudit, actualDeviceDbo, requestId, FieldDeviceAuditDbo.UpdateType.CREATE);

    assertProjectAssignment(actualDeviceDbo, addedProject.getId());
  }

  @Test
  void whenGivenCreateFieldDevice_deviceExists_throwException() {
    var fieldDeviceBuilder = buildFakeFieldDeviceNoRoadEventOrProjectId();
    var createFieldDevice = buildFakeCreateFieldDevice(fieldDeviceBuilder);

    var requestId = faker.internet().uuid();
    var fieldDeviceDbo = fieldDeviceService.addDevice(createFieldDevice, requestId);
    assertNotNull(fieldDeviceDbo);
    assertThrows(
        DataIntegrityViolationException.class,
        () -> fieldDeviceService.addDevice(createFieldDevice, requestId));
  }

  private void assertAuditMatches(
      FieldDeviceAuditDbo actualAudit,
      FieldDeviceDbo actualDeviceDbo,
      String requestId,
      FieldDeviceAuditDbo.UpdateType updateType) {
    assertNotNull(actualAudit.getId());
    assertEquals(actualDeviceDbo.getId(), actualAudit.getDevice().getId());
    assertEquals(requestId, actualAudit.getMessageId());
    assertEquals(updateType, actualAudit.getUpdateType());
    assertEquals(UpdateSource.DATAHUB, actualAudit.getUpdateSource());
    assertNotNull(actualAudit.getUpdateTimestamp());
  }

  private void assertProjectAssignment(FieldDeviceDbo actualDeviceDbo, Long projectId) {
    var project = projectRepository.findById(projectId).orElseThrow();
    var roadEventId = project.getRoadEvent().getId();
    var optionalAssignment =
        fieldDeviceRoadEventAssignmentRepository.findByFieldDevice_IdAndRoadEvent_Id(
            actualDeviceDbo.getId(), roadEventId);
    assertTrue(optionalAssignment.isPresent(), "Device should be assigned to project's road event");
  }

  private void assertRoadEventAssignment(FieldDeviceDbo actualDeviceDbo, Long roadEventId) {
    var assignments =
        fieldDeviceRoadEventAssignmentRepository.findByFieldDeviceId(actualDeviceDbo.getId());
    assertTrue(
        assignments.stream().anyMatch(a -> a.getRoadEvent().getId().equals(roadEventId)),
        "Device should be assigned to road event " + roadEventId);
  }

  @Test
  void whenGivenCreateFieldDevice_andRoadSubEventAndProjectIdIsPopulated_addDeviceAndAudit() {
    // Create project
    var addedProject = projectService.add(ProjectFixtures.buildFakeProjectPutDto(null));
    assertNotNull(addedProject);

    var roadEvent = RoadEventFixtures.buildFakeRoadEventDbo(null);
    var savedRoadEvent = roadEventRepository.save(roadEvent);
    assertNotNull(savedRoadEvent);

    // Create field device with both project and road sub event references
    var fieldDeviceBuilder =
        buildFakeFieldDeviceWithRoadEventAndProjectId(savedRoadEvent.getId(), addedProject.getId());
    var createFieldDevice = buildFakeCreateFieldDevice(fieldDeviceBuilder);

    var requestId = faker.internet().uuid();
    var fieldDeviceDbo = fieldDeviceService.addDevice(createFieldDevice, requestId);
    assertNotNull(fieldDeviceDbo);

    var savedDevice = fieldDeviceRepository.findById(fieldDeviceDbo.getId());
    assertTrue(savedDevice.isPresent());

    FieldDeviceDbo actualDeviceDbo = savedDevice.get();
    assertNotNull(actualDeviceDbo.getId());
    assertDeviceDetailsMatch(actualDeviceDbo, createFieldDevice.getFieldDevice().getCoreDetails());

    var expectedDeviceType =
        fieldDeviceDboMapper.mapDeviceType(createFieldDevice.getFieldDevice().getDeviceCase());
    assertEquals(expectedDeviceType, actualDeviceDbo.getType());
    assertGeometryMatches(actualDeviceDbo, fieldDeviceBuilder.build());

    var actualAudits = fieldDeviceAuditRepository.findByDeviceId(actualDeviceDbo.getId());
    assertFalse(actualAudits.isEmpty());

    var actualAudit = actualAudits.getFirst();
    assertAuditMatches(
        actualAudit, actualDeviceDbo, requestId, FieldDeviceAuditDbo.UpdateType.CREATE);

    assertProjectAssignment(actualDeviceDbo, addedProject.getId());
    assertRoadEventAssignment(actualDeviceDbo, savedRoadEvent.getId());
  }

  @Test
  void whenGivenCreateFieldDevice_andAuditInvalid_transactionRolledBack() {
    var fieldDeviceBuilder =
        buildFakeFieldDeviceBuilderWithRoadEventId(faker.number().randomNumber());

    var createFieldDevice = buildFakeCreateFieldDevice(fieldDeviceBuilder);

    assertThrows(
        DataIntegrityViolationException.class,
        () -> fieldDeviceService.addDevice(createFieldDevice, null));
    // assert that none of the entities were saved (transaction was rolled back)
    var savedDevice = fieldDeviceRepository.findById(createFieldDevice.getFieldDevice().getId());
    assertFalse(savedDevice.isPresent());
    var actualAudits =
        fieldDeviceAuditRepository.findByDeviceId(createFieldDevice.getFieldDevice().getId());
    assertTrue(actualAudits.isEmpty());
  }

  @Test
  void whenGivenUpdateFieldDevice_withNoAssignments_updateDeviceAndAuditAndAssignments()
      throws InvalidMessageException {
    var addedProject = projectService.add(ProjectFixtures.buildFakeProjectPutDto(null));
    assertNotNull(addedProject);

    var roadEvent = RoadEventFixtures.buildFakeRoadEventDbo(null);
    var savedRoadEvent = roadEventRepository.save(roadEvent);
    assertNotNull(savedRoadEvent);

    // Create field device with both project and road sub event references
    var fieldDeviceBuilder =
        buildFakeFieldDeviceWithRoadEventAndProjectId(savedRoadEvent.getId(), addedProject.getId());
    var createFieldDevice = buildFakeCreateFieldDevice(fieldDeviceBuilder);

    var fieldDeviceDbo = fieldDeviceService.addDevice(createFieldDevice, faker.internet().uuid());
    assertNotNull(fieldDeviceDbo);

    var savedDevice = fieldDeviceRepository.findById(fieldDeviceDbo.getId());
    assertTrue(savedDevice.isPresent());

    // Now send an update using the existing fieldDevice ID
    var requestId = faker.internet().uuid();
    fieldDeviceBuilder.setId(fieldDeviceDbo.getId());
    fieldDeviceBuilder.clearProjectId();
    fieldDeviceBuilder.clearRoadEventId();
    var updateFieldDevice = buildFakeUpdateFieldDevice(fieldDeviceBuilder);
    var updatedDevice = fieldDeviceService.updateDevice(updateFieldDevice.build(), requestId);
    assertNotNull(updatedDevice);
    assertEquals(fieldDeviceDbo.getId(), updatedDevice.getId());

    assertDeviceDetailsMatch(updatedDevice, updateFieldDevice.getFieldDevice().getCoreDetails());

    // assert that the change was tracked in the audit table
    var actualAudits = fieldDeviceAuditRepository.findByDeviceId(updatedDevice.getId());
    assertFalse(actualAudits.isEmpty());
    assertEquals(2, actualAudits.size());

    var updatedAudit = actualAudits.getLast();
    assertAuditMatches(
        updatedAudit, updatedDevice, requestId, FieldDeviceAuditDbo.UpdateType.UPDATE);

    var originalAudit = actualAudits.getFirst();
    assertNotEquals(originalAudit, updatedAudit);

    // Assert assignments updated
    var optionalRseAssignment =
        fieldDeviceRoadEventAssignmentRepository.findByFieldDeviceId(fieldDeviceDbo.getId());
    assertTrue(optionalRseAssignment.isEmpty());
  }

  @Test
  void whenGivenUpdateFieldDevice_updateDeviceAndAudit() throws InvalidMessageException {
    // Create field device without project or road sub event references
    var fieldDeviceBuilder = buildFakeFieldDeviceNoRoadEventOrProjectId();
    var createFieldDevice = buildFakeCreateFieldDevice(fieldDeviceBuilder);

    var fieldDeviceDbo = fieldDeviceService.addDevice(createFieldDevice, faker.internet().uuid());
    assertNotNull(fieldDeviceDbo);

    var savedDevice = fieldDeviceRepository.findById(fieldDeviceDbo.getId());
    assertTrue(savedDevice.isPresent());

    // Create project and road sub events
    var addedProject = projectService.add(ProjectFixtures.buildFakeProjectPutDto(null));
    assertNotNull(addedProject);

    var roadEvent = RoadEventFixtures.buildFakeRoadEventDbo(null);
    var savedRoadEvent = roadEventRepository.save(roadEvent);
    assertNotNull(savedRoadEvent);

    // Update field device with both project and road sub event references
    var requestId = faker.internet().uuid();
    fieldDeviceBuilder.setId(fieldDeviceDbo.getId());
    fieldDeviceBuilder.setProjectId(addedProject.getId());
    fieldDeviceBuilder.setRoadEventId(savedRoadEvent.getExternalId());

    var updateFieldDevice = buildFakeUpdateFieldDevice(fieldDeviceBuilder);
    var updatedDevice =
        fieldDeviceService.updateDevice(updateFieldDevice.build(), String.valueOf(requestId));
    assertNotNull(updatedDevice);
    assertEquals(fieldDeviceDbo.getId(), updatedDevice.getId());

    assertDeviceDetailsMatch(updatedDevice, updateFieldDevice.getFieldDevice().getCoreDetails());

    // assert that the change was tracked in the audit table
    var actualAudits = fieldDeviceAuditRepository.findByDeviceId(updatedDevice.getId());
    assertFalse(actualAudits.isEmpty());
    assertEquals(2, actualAudits.size());

    var updatedAudit = actualAudits.getLast();
    assertAuditMatches(
        updatedAudit, updatedDevice, requestId, FieldDeviceAuditDbo.UpdateType.UPDATE);

    var originalAudit = actualAudits.getFirst();
    assertNotEquals(originalAudit, updatedAudit);

    // Assert assignments updated
    assertProjectAssignment(fieldDeviceDbo, addedProject.getId());
  }

  @Test
  void updateDeviceThrowsExceptionWhenDeviceNotFound() {
    var fieldDeviceBuilder = buildFakeFieldDeviceNoRoadEventOrProjectId();
    var createFieldDevice = buildFakeCreateFieldDevice(fieldDeviceBuilder);
    FieldDeviceDbo fieldDeviceDbo =
        fieldDeviceService.addDevice(createFieldDevice, faker.internet().uuid());
    assertNotNull(fieldDeviceDbo);

    var updateFieldDevice = buildFakeUpdateFieldDevice(fieldDeviceBuilder);
    updateFieldDevice.getFieldDeviceBuilder().setRoadEventId(-1);
    var requestId = faker.internet().uuid();

    assertThrows(
        InvalidMessageException.class,
        () -> fieldDeviceService.updateDevice(updateFieldDevice.build(), requestId));
  }

  @Test
  void updateDeviceThrowsExceptionWhenProjectNotFound() {
    var fieldDeviceBuilder =
        buildFakeFieldDeviceNoRoadEventOrProjectId().setId("").setProjectId(-1L);
    var createFieldDevice = buildFakeCreateFieldDevice(fieldDeviceBuilder);
    fieldDeviceService.addDevice(createFieldDevice, faker.internet().uuid());

    var updateFieldDevice = buildFakeUpdateFieldDevice(fieldDeviceBuilder);
    var requestId = faker.internet().uuid();

    assertThrows(
        InvalidMessageException.class,
        () -> fieldDeviceService.updateDevice(updateFieldDevice.build(), requestId));
  }

  @Test
  void updateDeviceThrowsExceptionWhenRoadSubEventNotFound() {
    var fieldDeviceBuilder = buildFakeFieldDeviceBuilderWithRoadEventId(-1L);
    var createFieldDevice = buildFakeCreateFieldDevice(fieldDeviceBuilder);
    FieldDeviceDbo fieldDeviceDbo =
        fieldDeviceService.addDevice(createFieldDevice, faker.internet().uuid());
    assertNotNull(fieldDeviceDbo);

    var updateFieldDevice = buildFakeUpdateFieldDevice(fieldDeviceBuilder);
    var requestId = faker.internet().uuid();

    assertThrows(
        InvalidMessageException.class,
        () -> fieldDeviceService.updateDevice(updateFieldDevice.build(), requestId));
  }

  @Test
  void getDevice() {
    var createFieldDevice =
        buildFakeCreateFieldDevice(buildFakeFieldDeviceNoRoadEventOrProjectId());

    var requestId = faker.internet().uuid();
    var fieldDeviceDbo = fieldDeviceService.addDevice(createFieldDevice, requestId);
    assertNotNull(fieldDeviceDbo);

    var found = fieldDeviceService.getDevice(fieldDeviceDbo.getId());
    assertEquals(fieldDeviceDbo.getId(), found.getId());
    assertDeviceDetailsMatch(found, createFieldDevice.getFieldDevice().getCoreDetails());
    assertGeometryMatches(found, createFieldDevice.getFieldDevice());
  }

  @Test
  void addFieldDeviceInventoryId() {
    var createFieldDevice =
        buildFakeCreateFieldDevice(buildFakeFieldDeviceNoRoadEventOrProjectId());
    var requestId = faker.internet().uuid();
    var fieldDeviceDbo = fieldDeviceService.addDevice(createFieldDevice, requestId);
    assertNotNull(fieldDeviceDbo);

    var itsInventoryId = faker.number().randomNumber();
    fieldDeviceService.addFieldDeviceInventoryId(fieldDeviceDbo.getId(), itsInventoryId);

    var found = fieldDeviceService.getFieldDeviceInventoryId(fieldDeviceDbo.getId());
    assertEquals(itsInventoryId, found.getItsInventoryDeviceId());
    assertEquals(fieldDeviceDbo.getId(), found.getFieldDeviceId());
  }

  @Test
  void updateFieldDeviceInventoryId() {
    var createFieldDevice =
        buildFakeCreateFieldDevice(buildFakeFieldDeviceNoRoadEventOrProjectId());
    var requestId = faker.internet().uuid();
    var fieldDeviceDbo = fieldDeviceService.addDevice(createFieldDevice, requestId);
    assertNotNull(fieldDeviceDbo);
    var itsInventoryId = faker.number().randomNumber();
    fieldDeviceService.addFieldDeviceInventoryId(fieldDeviceDbo.getId(), itsInventoryId);

    var updatedInventoryId = faker.number().randomNumber();
    fieldDeviceService.updateFieldDeviceInventoryId(fieldDeviceDbo.getId(), updatedInventoryId);

    var found = fieldDeviceService.getFieldDeviceInventoryId(fieldDeviceDbo.getId());
    assertEquals(updatedInventoryId, found.getItsInventoryDeviceId());
  }

  @Test
  void whenNoFieldDeviceInventoryId_updateFieldDeviceInventoryId_throwException() {
    assertThrows(
        PersistenceException.class, () -> fieldDeviceService.updateFieldDeviceInventoryId("", -1L));
  }

  @Test
  void whenGivenPageable_returnPageOfFieldDevices() {
    for (int i = 0; i < 10; i++) {
      fieldDeviceService.addDevice(
          buildFakeCreateFieldDevice(buildFakeFieldDeviceNoRoadEventOrProjectId()),
          faker.internet().uuid());
    }

    var pageSize = faker.number().numberBetween(1, 10);
    var pageable = PageRequest.of(0, pageSize);
    var fieldDeviceDbos = fieldDeviceService.listDevices(pageable);
    assertNotNull(fieldDeviceDbos);
    assertEquals(
        pageSize,
        fieldDeviceDbos.get().toList().size(),
        "Should have returned %d devices".formatted(pageSize));
  }

  @Test
  void whenGivenPageable_returnPageOfUnassignedFieldDevices() {

    // assign some devices to projects and road_sub_events
    var addedProject = projectService.add(ProjectFixtures.buildFakeProjectPutDto(null));
    assertNotNull(addedProject);

    var roadEvent = RoadEventFixtures.buildFakeRoadEventDbo(null);
    var savedRoadEvent = roadEventRepository.save(roadEvent);
    assertNotNull(savedRoadEvent);

    for (int i = 0; i < 5; i++) {
      FieldDevice.Builder builder =
          buildFakeFieldDeviceWithRoadEventAndProjectId(roadEvent.getId(), addedProject.getId());
      buildFakeFieldDeviceNoRoadEventOrProjectId();
      fieldDeviceService.addDevice(buildFakeCreateFieldDevice(builder), faker.internet().uuid());
    }

    // add a few without project / road sub event assignments
    for (int i = 0; i < 5; i++) {
      fieldDeviceService.addDevice(
          buildFakeCreateFieldDevice(buildFakeFieldDeviceNoRoadEventOrProjectId()),
          faker.internet().uuid());
    }

    var pageable = PageRequest.of(0, 50, Sort.by(Sort.Direction.DESC, "createdAt"));
    var fieldDeviceDbos = fieldDeviceService.listUnassignedDevices(pageable);
    assertNotNull(fieldDeviceDbos);
    // for each fieldDevice returned, confirm via repo lookup that the field device id is not in
    // either assignment repo
    fieldDeviceDbos
        .get()
        .forEach(
            fieldDeviceDbo -> {
              var roadSubEventAssignment =
                  fieldDeviceRoadEventAssignmentRepository.findByFieldDeviceId(
                      fieldDeviceDbo.getId());
              assertTrue(
                  roadSubEventAssignment.isEmpty(),
                  "Assigned devices should not be contained in the response");
            });
  }

  @Test
  void whenGivenUpdateDto_thenUpdateFieldDeviceAndAudit() {
    var fieldDeviceBuilder = buildFakeFieldDeviceNoRoadEventOrProjectId();
    var createFieldDevice = buildFakeCreateFieldDevice(fieldDeviceBuilder);

    var fieldDeviceDbo = fieldDeviceService.addDevice(createFieldDevice, faker.internet().uuid());
    assertNotNull(fieldDeviceDbo);
    // now update
    var updateDto = FieldDeviceDtoFixtures.buildFakeUpdateDto();
    var updatedDevice =
        fieldDeviceService.updateDevice(fieldDeviceDbo.getId(), updateDto, faker.internet().uuid());
    assertNotNull(updatedDevice);
    assertEquals(fieldDeviceDbo.getId(), updatedDevice.getId());

    // assert audit
    var actualAudits = fieldDeviceAuditRepository.findByDeviceId(updatedDevice.getId());
    assertFalse(actualAudits.isEmpty());
    assertEquals(2, actualAudits.size());
    var updateAudit =
        actualAudits.stream()
            .filter(audit -> audit.getUpdateType() == FieldDeviceAuditDbo.UpdateType.UPDATE)
            .findFirst()
            .orElseThrow();
    assertEquals(
        UpdateSource.TMC_OPERATOR,
        updateAudit.getUpdateSource(),
        "Update source should be " + UpdateSource.TMC_OPERATOR.name());
    assertTrue(
        fieldDeviceDbo.getCreatedAt().isBefore(updateAudit.getUpdateTimestamp()),
        "Update timestamp should be after the original creation timestamp");

    // assert send update to kafka
    verify(kafkaTemplate, times(1))
        .send(eq(kafkaTopics.getDatahub().getFieldDevice()), notNull(), any(byte[].class));
  }

  @Test
  void whenGivenUpdateDto_andNotExists_thenThrowException() {
    var updateDto = FieldDeviceDtoFixtures.buildFakeUpdateDto();
    assertThrows(
        EntityNotFoundException.class,
        () -> fieldDeviceService.updateDevice("does-not-exist", updateDto, faker.internet().uuid()),
        "Should throw exception on update of non-existent device");
  }

  private void assertDeviceDetailsMatch(
      FieldDeviceDbo actual, FieldDevice.FieldDeviceCoreDetails expected) {
    assertEquals(expected.getName(), actual.getName());
    assertEquals(expected.getSerialNumber(), actual.getSerialNumber());
    assertEquals(expected.getMake(), actual.getMake());
    assertEquals(expected.getModel(), actual.getModel());
    assertEquals(expected.getFirmwareVersion(), actual.getFirmwareVersion());
  }

  private void assertGeometryMatches(FieldDeviceDbo actual, FieldDevice expected) {
    var expectedCoordinates = expected.getGeometry().getCoordinates();
    assertEquals(
        expectedCoordinates.getLatitude(), actual.getGeoJSON().getY(), "Latitude should match");
    assertEquals(
        expectedCoordinates.getLongitude(), actual.getGeoJSON().getX(), "Longitude should match");
  }

  @Test
  void testAssignAndUnassignRoadEvent() {
    // Setup
    var deviceBuilder = buildFakeFieldDeviceNoRoadEventOrProjectId();
    var createFieldDevice = buildFakeCreateFieldDevice(deviceBuilder);
    var device = fieldDeviceService.addDevice(createFieldDevice, faker.internet().uuid());

    var roadEvent = roadEventRepository.saveAndFlush(RoadEventFixtures.buildFakeRoadEventDbo(null));

    // Test Assign
    fieldDeviceService.assignDeviceToRoadEvent(device.getId(), roadEvent.getId());

    assertTrue(
        fieldDeviceRoadEventAssignmentRepository
            .findByFieldDevice_IdAndRoadEvent_Id(device.getId(), roadEvent.getId())
            .isPresent());

    // Verify RoadEventUpdatedEvent contains the assigned device id
    var roadEventUpdatedEvents = applicationEvents.stream(RoadEventUpdatedEvent.class).toList();
    assertEquals(1, roadEventUpdatedEvents.size());
    assertTrue(
        roadEventUpdatedEvents
            .getFirst()
            .getUpdated()
            .getRoadEvent()
            .getLinkedFieldDeviceIdsList()
            .contains(device.getId()),
        "linked_field_device_ids should contain the assigned device");

    // Verify FieldDeviceUpdatedEvent carries the correct device id and road event external id
    var fieldDeviceUpdatedEvents = applicationEvents.stream(FieldDeviceUpdatedEvent.class).toList();
    assertEquals(1, fieldDeviceUpdatedEvents.size());
    var assignUpdate = fieldDeviceUpdatedEvents.getFirst().getUpdated().getFieldDevice();
    assertEquals(device.getId(), assignUpdate.getId());
    assertEquals(roadEvent.getExternalId(), assignUpdate.getRoadEventId());

    // Test Unassign
    fieldDeviceService.unassignDeviceFromRoadEvent(device.getId(), roadEvent.getId());

    assertTrue(
        fieldDeviceRoadEventAssignmentRepository
            .findByFieldDevice_IdAndRoadEvent_Id(device.getId(), roadEvent.getId())
            .isEmpty());

    // Verify RoadEventUpdatedEvent has empty linked_field_device_ids after unassignment
    var allRoadEventUpdatedEvents = applicationEvents.stream(RoadEventUpdatedEvent.class).toList();
    assertEquals(2, allRoadEventUpdatedEvents.size());
    assertTrue(
        allRoadEventUpdatedEvents
            .getLast()
            .getUpdated()
            .getRoadEvent()
            .getLinkedFieldDeviceIdsList()
            .isEmpty(),
        "linked_field_device_ids should be empty after unassignment");

    // Verify FieldDeviceUpdatedEvent carries the device id but no road_event_id
    var allFieldDeviceUpdatedEvents =
        applicationEvents.stream(FieldDeviceUpdatedEvent.class).toList();
    assertEquals(2, allFieldDeviceUpdatedEvents.size());
    var unassignUpdate = allFieldDeviceUpdatedEvents.getLast().getUpdated().getFieldDevice();
    assertEquals(device.getId(), unassignUpdate.getId());
    assertFalse(
        unassignUpdate.hasRoadEventId(), "road_event_id should be absent after unassignment");
  }

  @Test
  void testAssignAndUnassignProject() {
    // Setup
    var deviceBuilder = buildFakeFieldDeviceNoRoadEventOrProjectId();
    var createFieldDevice = buildFakeCreateFieldDevice(deviceBuilder);
    var device = fieldDeviceService.addDevice(createFieldDevice, faker.internet().uuid());

    var projectGetDto = projectService.add(ProjectFixtures.buildFakeProjectPutDto(null));
    var project = projectRepository.findById(projectGetDto.getId()).orElseThrow();
    var roadEventId = project.getRoadEvent().getId();

    // Test Assign Project
    fieldDeviceService.assignDeviceToProject(device.getId(), project.getKey());

    // Should use project assignment repo to assign device to road event
    var roadEventAssignment =
        fieldDeviceRoadEventAssignmentRepository.findByFieldDevice_IdAndRoadEvent_Id(
            device.getId(), roadEventId);
    assertTrue(roadEventAssignment.isPresent());

    // Verify Event
    assertEquals(
        1,
        applicationEvents.stream(RoadEventUpdatedEvent.class).count(),
        "Should have published 1 event");

    // Test Unassign Project
    fieldDeviceService.unassignDeviceFromProject(device.getId(), project.getKey());

    // Should also unassign from road event
    roadEventAssignment =
        fieldDeviceRoadEventAssignmentRepository.findByFieldDevice_IdAndRoadEvent_Id(
            device.getId(), roadEventId);
    assertTrue(roadEventAssignment.isEmpty());
  }
}
