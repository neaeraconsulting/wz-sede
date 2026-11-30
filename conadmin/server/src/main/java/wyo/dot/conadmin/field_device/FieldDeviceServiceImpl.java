package wyo.dot.conadmin.field_device;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceException;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.common.InvalidMessageException;
import wyo.dot.conadmin.internal.events.FieldDeviceUpdatedEvent;
import wyo.dot.conadmin.internal.events.RoadEventUpdatedEvent;
import wyo.dot.conadmin.kafka.KafkaTopics;
import wyo.dot.conadmin.mappers.FieldDeviceDboMapper;
import wyo.dot.conadmin.notification.NewUnassignedFieldDeviceNotification;
import wyo.dot.conadmin.notification.events.UnassignedFieldDeviceEvent;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.project.service.ProjectService;
import wyo.dot.conadmin.road_event.repo.FieldDeviceRoadEventAssignmentRepository;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventRepository;
import wyo.dot.conadmin.road_event.service.RoadEventProtoMapper;
import wyo.dot.protobuf.CreateFieldDevice;
import wyo.dot.protobuf.FieldDevice;
import wyo.dot.protobuf.UpdateFieldDevice;
import wyo.dot.protobuf.conadmin.ConAdminFieldDeviceUpdate;

/**
 * Service implementation for managing field devices, their assignments to projects and/or
 * road-sub-events, and the corresponding audit records. This class provides methods for adding,
 * updating, and retrieving field devices. It ensures data integrity and logs all actions for
 * audit purposes.
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class FieldDeviceServiceImpl implements FieldDeviceService {
  private final FieldDeviceAuditRepository auditRepository;
  private final FieldDeviceRepository deviceRepository;
  private final ProjectService projectService;
  private final FieldDeviceRoadEventAssignmentRepository roadEventAssignmentRepository;
  private final FieldDeviceDboMapper dboMapper;
  private final FieldDeviceItsInventoryIdRepository fieldDeviceItsInventoryIdRepository;
  private final FieldDeviceDboMapper fieldDeviceDboMapper;
  private final KafkaTemplate<String, byte[]> kafkaTemplate;
  private final KafkaTopics kafkaTopics;
  private final RoadEventRepository roadEventRepository;
  private final ProjectRepository projectRepository;
  private final ApplicationEventPublisher eventPublisher;
  private final RoadEventProtoMapper roadEventProtoMapper;

  /**
   * Adds a new field device to the system, logs the action, saves the device to the database,
   * creates an audit record, and assigns the device to a project or road event if applicable.
   *
   * @param createFieldDevice the object containing the details of the field device to be added
   * @param requestId the unique identifier for the request used for tracking and logging purposes
   * @return the saved FieldDeviceDbo object representing the newly added field device
   */
  @Override
  public FieldDeviceDbo addDevice(
      @NonNull CreateFieldDevice createFieldDevice, @NonNull String requestId) {
    var fieldDeviceProto = createFieldDevice.getFieldDevice();
    log.info(
        "Adding new field_device. RequestId: {}, Device: {}", requestId, fieldDeviceProto.getId());

    return addInternal(requestId, fieldDeviceProto);
  }

  private FieldDeviceDbo addInternal(@NonNull String requestId, FieldDevice fieldDeviceProto) {
    FieldDeviceDbo fieldDeviceDbo = dboMapper.toEntityFromProto(fieldDeviceProto);
    FieldDeviceDbo saved = deviceRepository.save(fieldDeviceDbo);

    FieldDeviceAuditDbo auditDbo = new FieldDeviceAuditDbo();
    auditDbo.setDevice(saved);
    auditDbo.setMessageId(requestId);
    auditDbo.setUpdateType(FieldDeviceAuditDbo.UpdateType.CREATE);
    auditDbo.setUpdateSource(FieldDeviceAuditDbo.UpdateSource.DATAHUB);
    auditRepository.save(auditDbo);

    if (fieldDeviceProto.hasProjectId()) {
      assignFieldDeviceToProject(saved, fieldDeviceProto.getProjectId());
    }
    if (fieldDeviceProto.hasRoadEventId()) {
      assignFieldDeviceToRoadEvent(saved, fieldDeviceProto.getRoadEventId());
    }
    if (!fieldDeviceProto.hasProjectId() && !fieldDeviceProto.hasRoadEventId()) {
      eventPublisher.publishEvent(
          new UnassignedFieldDeviceEvent(this, new NewUnassignedFieldDeviceNotification(saved)));
    }
    return saved;
  }

  private void assignFieldDeviceToProject(FieldDeviceDbo saved, long projectId) {
    if (!projectService.existsById(projectId)) {
      log.warn("Project {} not found", projectId);
      return;
    }

    var project =
        projectRepository
            .findById(projectId)
            .orElseThrow(() -> new EntityNotFoundException("Project " + projectId + " not found"));

    if (project.getRoadEvent() == null) {
      log.warn("Project {} is not associated with a road event", projectId);
      return;
    }

    assignFieldDeviceToRoadEvent(saved, project.getRoadEvent().getId());
    log.debug("Assigned field field_device {} to project {}", saved.getId(), projectId);
  }

  /**
   * Updates an existing field device in the database with the provided details.
   * Validates the existence of related entities (project and road events) before updating.
   * Also logs the operation and creates an audit entry for the update action.
   *
   * @param device The updated field device details encapsulated in an UpdateFieldDevice object. Must not be null.
   * @param requestId The unique identifier for the update request. Must not be null.
   * @return The updated FieldDeviceDbo object after persisting changes to the database.
   * @throws InvalidMessageException If the field device, project, or road event related to the update does not exist.
   */
  @Override
  public FieldDeviceDbo updateDevice(@NonNull UpdateFieldDevice device, @NonNull String requestId)
      throws InvalidMessageException {
    var fieldDevice = device.getFieldDevice();
    if (!deviceRepository.existsById(fieldDevice.getId())) {
      return addInternal(requestId, fieldDevice);
    }

    log.info("Updating field_device. RequestId: {}, Device: {}", requestId, fieldDevice.getId());
    var projectId = fieldDevice.getProjectId();
    if (fieldDevice.hasProjectId() && !projectService.existsById((projectId))) {
      throw new InvalidMessageException(
          String.format("Project %d in request %s does not exist", projectId, requestId));
    }

    var roadEventId = fieldDevice.getRoadEventId();
    if (fieldDevice.hasRoadEventId() && !roadEventRepository.existsByExternalId((roadEventId))) {
      throw new InvalidMessageException(
          String.format("RoadEvent %d in request %s does not exist", roadEventId, requestId));
    }

    FieldDeviceDbo fieldDeviceDbo = dboMapper.toEntityFromProto(fieldDevice);
    FieldDeviceDbo saved = deviceRepository.save(fieldDeviceDbo);

    FieldDeviceAuditDbo auditDbo = new FieldDeviceAuditDbo();
    auditDbo.setDevice(saved);
    auditDbo.setMessageId(requestId);
    auditDbo.setUpdateType(FieldDeviceAuditDbo.UpdateType.UPDATE);
    auditDbo.setUpdateSource(FieldDeviceAuditDbo.UpdateSource.DATAHUB);
    auditRepository.save(auditDbo);

    updateRoadEventAssignment(saved, fieldDevice);

    return saved;
  }

  private void updateRoadEventAssignment(FieldDeviceDbo saved, FieldDevice fieldDevice) {
    List<FieldDeviceRoadEventAssignmentDbo> assignments =
        roadEventAssignmentRepository.findByFieldDeviceId((saved.getId()));

    if (fieldDevice.hasProjectId()) {
      assignFieldDeviceToProject(saved, fieldDevice.getProjectId());
    }

    // if there is no id included, then datahub has no association on their side
    if (!fieldDevice.hasRoadEventId()) {
      // if assignments exist, this indicates the data hub has removed that assignment.
      // We should do the same.
      // Note, we are removing the assignment via the repository method that deletes by
      // field device id, as this supports the ingestion of messages from datahub,
      // and we don't want to send updates to datahub
      // when we are processing messages from datahub.
      if (!assignments.isEmpty() && !fieldDevice.hasProjectId()) {
        roadEventAssignmentRepository.deleteByFieldDeviceId(saved.getId());
      }
      // if assignment doesn't exist, we should not add one.
      return;
    }

    log.debug("Updating road sub event assignment for field device {}", saved.getId());

    // Check if assignment already exists to avoid duplicates
    if (assignments.stream()
        .noneMatch(a -> a.getRoadEvent().getId().equals(fieldDevice.getRoadEventId()))) {
      assignFieldDeviceToRoadEvent(saved, fieldDevice.getRoadEventId());
    }
  }

  private void assignFieldDeviceToRoadEvent(FieldDeviceDbo saved, long roadEventId) {
    Optional<RoadEventDbo> roadEvent = roadEventRepository.findById(roadEventId);
    if (roadEvent.isEmpty()) {
      log.warn("RoadEvent {} not found", roadEventId);
      return;
    }

    var roadEventAssignment = new FieldDeviceRoadEventAssignmentDbo();
    roadEventAssignment.setFieldDevice(saved);
    roadEventAssignment.setRoadEvent(roadEvent.get());
    roadEventAssignmentRepository.save(roadEventAssignment);

    log.debug("Added road event assignment for field device {}", saved.getId());
  }

  /**
   * Retrieves a FieldDeviceDbo object based on the field device identifier.
   *
   * @param deviceId the unique identifier of the field device to be retrieved. Must not be null.
   * @return the FieldDeviceDbo object corresponding to the given device identifier.
   * @throws PersistenceException if no field device is found with the given identifier.
   */
  @Override
  public FieldDeviceDbo getDevice(@NonNull String deviceId) {
    return deviceRepository
        .findById(deviceId)
        .orElseThrow(
            () -> new EntityNotFoundException("Device with id " + deviceId + " not found"));
  }

  @Override
  public FieldDeviceItsInventoryIdDbo getFieldDeviceInventoryId(@NonNull String deviceId) {
    return fieldDeviceItsInventoryIdRepository.findById(deviceId).orElse(null);
  }

  @Override
  public void addFieldDeviceInventoryId(@NonNull String deviceId, @NonNull Long inventoryId) {
    log.info("Adding ITS Inventory ID {} for field device {}", inventoryId, deviceId);
    var dbo = new FieldDeviceItsInventoryIdDbo();
    dbo.setItsInventoryDeviceId(inventoryId);
    dbo.setFieldDeviceId(deviceId);
    fieldDeviceItsInventoryIdRepository.save(dbo);
    log.info("ITS Inventory ID {} added for field device {}", inventoryId, deviceId);
  }

  @Override
  public void updateFieldDeviceInventoryId(@NonNull String deviceId, @NonNull Long inventoryId) {
    log.info("Updating ITS Inventory ID {} for field device {}", inventoryId, deviceId);

    var dbo =
        fieldDeviceItsInventoryIdRepository
            .findByFieldDeviceIdOrItsInventoryDeviceId(deviceId, inventoryId)
            .orElseThrow(
                () ->
                    new PersistenceException(
                        "No record found for deviceId "
                            + deviceId
                            + " and inventoryId "
                            + inventoryId));

    var updatedRecord = new FieldDeviceItsInventoryIdDbo();
    updatedRecord.setFieldDeviceId(dbo.getFieldDeviceId());
    updatedRecord.setItsInventoryDeviceId(inventoryId);
    updatedRecord.setCreatedAt(dbo.getCreatedAt());

    fieldDeviceItsInventoryIdRepository.save(updatedRecord);
    log.info("ITS Inventory ID {} updated for field device {}", inventoryId, deviceId);
  }

  @Override
  public Page<FieldDeviceDbo> listDevices(Pageable pageable) {
    return deviceRepository.findAll(pageable);
  }

  @Override
  public Page<FieldDeviceDbo> listUnassignedDevices(Pageable pageable) {
    // find all field_device records that do not have project or road_sub_event assignment
    return deviceRepository.findUnassignedDevices(pageable);
  }

  @Override
  public FieldDeviceDbo updateDevice(
      String id, @Valid FieldDeviceUpdateDto updateDto, String requestId) {
    var fieldDeviceDbo =
        deviceRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Device not found"));
    var updateDbo = fieldDeviceDboMapper.partialUpdate(updateDto, fieldDeviceDbo);
    var updated = deviceRepository.save(updateDbo);
    log.debug("Updated field device {}", updated.getId());

    // track audits
    FieldDeviceAuditDbo auditDbo = new FieldDeviceAuditDbo();
    auditDbo.setDevice(updated);
    auditDbo.setMessageId(requestId);
    auditDbo.setUpdateType(FieldDeviceAuditDbo.UpdateType.UPDATE);
    auditDbo.setUpdateSource(FieldDeviceAuditDbo.UpdateSource.TMC_OPERATOR);
    auditRepository.save(auditDbo);
    log.debug("Saved audit for field device {}", updated.getId());

    // send update to datahub
    ConAdminFieldDeviceUpdate update = ConAdminFieldDeviceUpdate.newBuilder().build();
    kafkaTemplate.send(kafkaTopics.getDatahub().getFieldDevice(), requestId, update.toByteArray());
    return updated;
  }

  @Override
  public List<FieldDeviceDbo> findByIds(List<String> linkedFieldDeviceIdsList) {
    return deviceRepository.findAllById(linkedFieldDeviceIdsList);
  }

  @Override
  public void assignDeviceToRoadEvent(String deviceId, Long roadEventId) {
    FieldDeviceDbo device = getDevice(deviceId);
    RoadEventDbo roadEvent =
        roadEventRepository
            .findById(roadEventId)
            .orElseThrow(
                () -> new EntityNotFoundException("Road event " + roadEventId + " not found"));

    if (roadEventAssignmentRepository
        .findByFieldDevice_IdAndRoadEvent_Id(deviceId, roadEventId)
        .isEmpty()) {
      FieldDeviceRoadEventAssignmentDbo assignment = new FieldDeviceRoadEventAssignmentDbo();
      assignment.setFieldDevice(device);
      assignment.setRoadEvent(roadEvent);
      roadEventAssignmentRepository.save(assignment);
      log.info("Assigned field device {} to road event {}", deviceId, roadEventId);

      eventPublisher.publishEvent(
          new RoadEventUpdatedEvent(this, roadEventProtoMapper.toUpdateProto(roadEvent)));

      eventPublisher.publishEvent(
          new FieldDeviceUpdatedEvent(this, roadEventProtoMapper.toUpdateProto(device, roadEvent)));
    }
  }

  @Override
  public void unassignDeviceFromRoadEvent(String deviceId, Long roadEventId) {
    RoadEventDbo roadEvent =
        roadEventRepository
            .findById(roadEventId)
            .orElseThrow(
                () -> new EntityNotFoundException("Road event " + roadEventId + " not found"));

    roadEventAssignmentRepository.deleteByFieldDeviceIdAndRoadEventId(deviceId, roadEventId);
    log.info("Unassigned field device {} from road event {}", deviceId, roadEventId);

    // Hibernate doesn't automatically update the road event's field device list when we delete the
    // assignment.
    roadEvent.getFieldDevices().removeIf(a -> a.getFieldDevice().getId().equals(deviceId));
    eventPublisher.publishEvent(
        new RoadEventUpdatedEvent(this, roadEventProtoMapper.toUpdateProto(roadEvent)));

    eventPublisher.publishEvent(
        new FieldDeviceUpdatedEvent(this, roadEventProtoMapper.toUpdateProto(deviceId)));
  }

  @Override
  public void assignDeviceToProject(String deviceId, Long projectId) {
    ProjectDbo project =
        projectRepository
            .findById(projectId)
            .orElseThrow(() -> new EntityNotFoundException("Project " + projectId + " not found"));

    if (project.getRoadEvent() == null) {
      throw new IllegalStateException(
          "Project " + projectId + " is not associated with a road event");
    }

    assignDeviceToRoadEvent(deviceId, project.getRoadEvent().getId());
    log.info("Assigned field device {} to project {}", deviceId, projectId);
  }

  @Override
  public void unassignDeviceFromProject(String deviceId, Long projectId) {
    ProjectDbo project =
        projectRepository
            .findById(projectId)
            .orElseThrow(() -> new EntityNotFoundException("Project " + projectId + " not found"));

    if (project.getRoadEvent() == null) {
      throw new IllegalStateException(
          "Project " + projectId + " is not associated with a road event");
    }

    unassignDeviceFromRoadEvent(deviceId, project.getRoadEvent().getId());
    log.info("Unassigned field device {} from project {}", deviceId, projectId);
  }
}
