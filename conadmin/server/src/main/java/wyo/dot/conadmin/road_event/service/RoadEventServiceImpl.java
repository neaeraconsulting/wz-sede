package wyo.dot.conadmin.road_event.service;

import com.google.protobuf.InvalidProtocolBufferException;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.common.SequenceService;
import wyo.dot.conadmin.internal.events.NewRoadEventApprovedEvent;
import wyo.dot.conadmin.internal.events.RoadEventCreatedEvent;
import wyo.dot.conadmin.internal.events.RoadEventDeletedEvent;
import wyo.dot.conadmin.internal.events.RoadEventRejectionEvent;
import wyo.dot.conadmin.internal.events.RoadEventUpdatedEvent;
import wyo.dot.conadmin.internal.events.TimDeleteEvent;
import wyo.dot.conadmin.internal.events.TimSyncEvent;
import wyo.dot.conadmin.internal.events.UpdateRoadEventApprovedEvent;
import wyo.dot.conadmin.mappers.DateTimeMapper;
import wyo.dot.conadmin.notification.NewPendingRoadEventNotification;
import wyo.dot.conadmin.notification.events.PendingRoadEventReviewEvent;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.road_event.feed.xml.RoadEventXmlMapper;
import wyo.dot.conadmin.road_event.feed.xml.RoadEventsXmlFeedDto;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEvent;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventAction;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventHistory;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventHistoryRepository;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventRepository;
import wyo.dot.conadmin.road_event.pending.service.PendingRoadEventDecisionDto;
import wyo.dot.conadmin.road_event.pending.service.PendingRoadEventMapper;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventRepository;
import wyo.dot.conadmin.road_event.repo.RoadEventStatus;
import wyo.dot.conadmin.road_event.repo.RoadEventUpdateSourceDbo;
import wyo.dot.conadmin.road_event.service.update_source.DataHubUpdateSourceMapper;
import wyo.dot.conadmin.road_event.validation.MovingWorkZoneDelayCodeGuard;
import wyo.dot.conadmin.road_sub_event.repo.DelayChoicesV2Repository;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventRepository;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventMapper;
import wyo.dot.protobuf.CreateRoadEvent;
import wyo.dot.protobuf.DataHubRoadEventUpdate;
import wyo.dot.protobuf.UpdateRoadEvent;
import wyo.dot.protobuf.WorkZoneType;
import wyo.dot.protobuf.conadmin.RoadEventRemoved;
import wyo.dot.protobuf.conadmin.RoadEventUpdateRejected;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class RoadEventServiceImpl implements RoadEventService {
  private final RoadEventMapper roadEventMapper;
  private final RoadEventRepository roadEventRepository;
  private final DataHubUpdateSourceMapper dataHubUpdateSourceMapper;
  private final RoadSubEventRepository roadSubEventRepository;
  private final PendingRoadEventMapper pendingRoadEventMapper;
  private final PendingRoadEventRepository pendingRoadEventRepository;
  private final PendingRoadEventHistoryRepository pendingRoadEventHistoryRepository;
  private final ApplicationEventPublisher eventPublisher;
  private final RoadEventProtoMapper roadEventProtoMapper;
  private final SequenceService sequenceService;
  private final ProjectRepository projectRepository;
  private final LiveMapEventsMapper liveMapEventMapper;
  private final ConstructionFeedMapper constructionFeedMapper;
  private final DelayChoicesV2Repository delayChoicesV2Repository;
  private final DateTimeMapper dateTimeMapper;
  private final RoadEventXmlMapper roadEventXmlMapper;
  private final RoadSubEventMapper roadSubEventMapper;

  @Override
  public Page<RoadEventGetDto> getAll(
      Pageable pageable,
      String search,
      boolean includeResultsWithProjectAssignments,
      List<String> statuses,
      List<String> workZoneTypes) {
    boolean hasStatusFilter = statuses != null && !statuses.isEmpty();
    List<RoadEventStatus> statusEnums =
        hasStatusFilter ? statuses.stream().map(RoadEventStatus::valueOf).toList() : List.of();

    boolean hasWorkZoneTypeFilter = workZoneTypes != null && !workZoneTypes.isEmpty();
    List<wyo.dot.conadmin.road_event.repo.WorkZoneType> workZoneTypeEnums =
        hasWorkZoneTypeFilter
            ? workZoneTypes.stream()
                .map(wyo.dot.conadmin.road_event.repo.WorkZoneType::valueOf)
                .toList()
            : List.of();

    Page<RoadEventDbo> roadEventPage =
        roadEventRepository.findAllWithFilters(
            includeResultsWithProjectAssignments,
            search,
            statusEnums,
            workZoneTypeEnums,
            hasStatusFilter,
            hasWorkZoneTypeFilter,
            pageable);

    return roadEventMapper.toDto(roadEventPage);
  }

  @Override
  public RoadEventGetDto getById(Long id) {
    RoadEventDbo roadEventDbo =
        roadEventRepository
            .findByIdWithFieldDevices(id)
            .orElseThrow(
                () -> new EntityNotFoundException("Road event with ID " + id + " not found"));
    return roadEventMapper.toDto(roadEventDbo);
  }

  @Override
  public RoadEventGetDto add(RoadEventPutDto roadEventPutDto) {
    log.info("Creating new road event: {}", roadEventPutDto.getName());

    RoadEventDbo roadEventDbo = roadEventMapper.putToDbo(roadEventPutDto);
    roadEventDbo.setExternalId(sequenceService.nextLong(RoadEventDbo.EXT_ID_SEQ));
    for (var subEvent : roadEventDbo.getRoadSubEvents()) {
      subEvent.setExternalId(sequenceService.nextLong(RoadSubEventDbo.EXT_ID_SEQ));
    }

    roadEventDbo.recalculateGeojson();

    RoadEventDbo savedRoadEvent = roadEventRepository.save(roadEventDbo);

    eventPublisher.publishEvent(
        new RoadEventCreatedEvent(
            this.getClass(), roadEventProtoMapper.toCreateProto(savedRoadEvent)));

    var createProject = savedRoadEvent.getProject();
    eventPublisher.publishEvent(
        new TimSyncEvent(
            this.getClass(),
            savedRoadEvent,
            createProject != null && createProject.getKey() != null
                ? createProject.getKey().intValue()
                : null,
            savedRoadEvent.getWorkZoneType()));

    log.info("Successfully created road event with ID: {}", savedRoadEvent.getId());
    return roadEventMapper.toDto(savedRoadEvent);
  }

  @Override
  public RoadEventGetDto update(RoadEventPutDto roadEventPutDto) {
    Long id = roadEventPutDto.getId();
    log.info("Updating road event with ID: {}", id);

    RoadEventDbo existingRoadEvent =
        roadEventRepository
            .findById(id)
            .orElseThrow(
                () -> new EntityNotFoundException("Road event with ID " + id + " not found"));

    // Capture existing sub-event IDs before the merge so we can detect removals for TIM cleanup
    Set<Long> previousSubEventIds =
        existingRoadEvent.getRoadSubEvents().stream()
            .map(RoadSubEventDbo::getId)
            .collect(Collectors.toSet());

    RoadEventDbo incomingState = roadEventMapper.putToDbo(roadEventPutDto);
    for (var subEvent : incomingState.getRoadSubEvents()) {
      // end users may be creating a new sub event while updating
      if (subEvent.getExternalId() == null) {
        subEvent.setExternalId(sequenceService.nextLong(RoadSubEventDbo.EXT_ID_SEQ));
      }
    }

    RoadEventDbo mergedState = roadEventMapper.partialUpdate(incomingState, existingRoadEvent);

    mergedState.recalculateGeojson();

    RoadEventDbo savedRoadEvent = roadEventRepository.save(mergedState);

    // Delete TIMs for any sub-events that were removed during this update
    Set<Long> currentSubEventIds =
        savedRoadEvent.getRoadSubEvents().stream()
            .map(RoadSubEventDbo::getId)
            .collect(Collectors.toSet());
    List<Long> removedSubEventIds =
        previousSubEventIds.stream().filter(sid -> !currentSubEventIds.contains(sid)).toList();
    if (!removedSubEventIds.isEmpty()) {
      eventPublisher.publishEvent(
          new TimDeleteEvent(
              this.getClass(), removedSubEventIds, savedRoadEvent.getWorkZoneType()));
    }

    eventPublisher.publishEvent(
        new RoadEventUpdatedEvent(
            this.getClass(), roadEventProtoMapper.toUpdateProto(savedRoadEvent)));

    var updateProject = savedRoadEvent.getProject();
    eventPublisher.publishEvent(
        new TimSyncEvent(
            this.getClass(),
            savedRoadEvent,
            updateProject != null && updateProject.getKey() != null
                ? updateProject.getKey().intValue()
                : null,
            savedRoadEvent.getWorkZoneType()));

    log.info("Successfully updated road event with ID: {}", id);
    return roadEventMapper.toDto(savedRoadEvent);
  }

  @Override
  public void delete(Long id) {
    log.info("Deleting road event with ID: {}", id);
    var roadEvent =
        roadEventRepository
            .findById(id)
            .orElseThrow(
                () -> new EntityNotFoundException("Road event with ID " + id + " not found"));

    // Capture sub-event IDs before deletion so TimPublishingListener can clean up TIMs after commit
    var subEventIds = roadEvent.getRoadSubEvents().stream().map(RoadSubEventDbo::getId).toList();
    if (!subEventIds.isEmpty()) {
      eventPublisher.publishEvent(
          new TimDeleteEvent(this.getClass(), subEventIds, roadEvent.getWorkZoneType()));
    }

    roadEventRepository.deleteById(id);

    eventPublisher.publishEvent(
        new RoadEventDeletedEvent(
            this.getClass(),
            RoadEventRemoved.newBuilder().setRoadEventId(roadEvent.getExternalId())));

    eventPublisher.publishEvent(
        new TimDeleteEvent(
            this.getClass(),
            roadEvent.getRoadSubEvents().stream().map(RoadSubEventDbo::getId).toList(),
            roadEvent.getWorkZoneType()));
    log.info("Successfully deleted road event with ID: {}", id);
  }

  @Override
  public void assignToProject(Long roadEventId, Long projectId) {
    log.info("Assigning road event {} to project with ID: {}", roadEventId, projectId);
    var roadEvent =
        roadEventRepository
            .findById(roadEventId)
            .orElseThrow(
                () ->
                    new EntityNotFoundException(
                        "Road event with ID " + roadEventId + " not found"));
    var project =
        projectRepository
            .findById(projectId)
            .orElseThrow(
                () -> new EntityNotFoundException("Project with ID " + projectId + " not found"));

    roadEvent.setProject(project);
    RoadEventDbo saved = roadEventRepository.save(roadEvent);

    eventPublisher.publishEvent(
        new RoadEventUpdatedEvent(this.getClass(), roadEventProtoMapper.toUpdateProto(saved)));
    eventPublisher.publishEvent(
        new TimSyncEvent(
            this.getClass(),
            saved,
            project.getKey() != null ? project.getKey().intValue() : null,
            saved.getWorkZoneType()));

    log.debug("Successfully assigned road event to project with ID: {}", projectId);
  }

  @Override
  public void unassignFromProject(Long roadEventId) {
    log.info("Unassigning road event with ID {} from project", roadEventId);
    var roadEvent =
        roadEventRepository
            .findById(roadEventId)
            .orElseThrow(
                () ->
                    new EntityNotFoundException(
                        "Road event with ID " + roadEventId + " not found"));

    if (roadEvent.getProject() == null) {
      log.info("Road event has no existing project assignment");
      return;
    }

    roadEvent.setProject(null);
    RoadEventDbo saved = roadEventRepository.save(roadEvent);

    eventPublisher.publishEvent(
        new RoadEventUpdatedEvent(this.getClass(), roadEventProtoMapper.toUpdateProto(saved)));
    eventPublisher.publishEvent(
        new TimSyncEvent(this.getClass(), saved, null, saved.getWorkZoneType()));

    log.debug("Successfully unassigned road event from project with ID: {}", roadEventId);
  }

  @Override
  public void addPendingRoadEvent(DataHubRoadEventUpdate roadEventUpdate) {
    log.info(
        "Processing road event update request with requestId={}", roadEventUpdate.getRequestId());

    // TODO: should we do any input validation or just trust the proto is valid enough?
    var pendingRoadEvent = pendingRoadEventMapper.toPendingRoadEvent(roadEventUpdate);

    PendingRoadEvent savedPending = pendingRoadEventRepository.save(pendingRoadEvent);
    log.debug("Saved PendingRoadEvent {}", savedPending.getId());

    var relatedRoadEvent =
        roadEventRepository.findByExternalId(roadEventUpdate.getUpdated().getRoadEvent().getId());
    Long relatedRoadEventId = relatedRoadEvent.map(RoadEventDbo::getId).orElse(null);
    var history =
        pendingRoadEventMapper.toPendingRoadEventHistory(
            savedPending, PendingRoadEventAction.SUBMITTED, relatedRoadEventId);
    var savedHistory = pendingRoadEventHistoryRepository.save(history);
    log.info("Saved PendingRoadEventHistory {}", savedHistory.getId());

    // We want to automatically approve moving work zone updates without human intervention
    // so the TMC Operators are not bogged down with trivial updates to already approved moving work
    // zones. Auto-approval is gated on every referenced sub-event having a delay code set on the
    // persisted record, since the external datahub source cannot supply delay codes.
    if (roadEventUpdate.hasUpdated()
        && relatedRoadEvent.isPresent()
        && WorkZoneType.WORK_ZONE_TYPE_MOVING.equals(
            roadEventUpdate.getUpdated().getRoadEvent().getAreaType())) {
      var validation = MovingWorkZoneDelayCodeGuard.check(roadEventUpdate, relatedRoadEvent.get());
      if (!validation.valid()) {
        log.warn(
            "Moving work zone update requestId={} failed delay code validation;"
                + " routing to manual review. invalidSubEvents={} reason={}",
            roadEventUpdate.getRequestId(),
            validation.invalidSubEventExternalIds(),
            validation.reason());
      } else {
        log.info(
            "Auto-approving moving work zone update for requestId={}",
            roadEventUpdate.getRequestId());
        try {
          var roadEventPutDto =
              roadEventProtoMapper.toRoadEventPutDto(roadEventUpdate.getUpdated());
          approvePendingRoadEvent(roadEventPutDto, roadEventUpdate.getRequestId());
          log.info(
              "Successfully auto-approved moving work zone update for requestId={}",
              roadEventUpdate.getRequestId());
          return;
        } catch (InvalidProtocolBufferException e) {
          log.error(
              "Failed to auto-approve moving work zone update for requestId={}: {}",
              roadEventUpdate.getRequestId(),
              e.getMessage());
          // Fall through to the normal pending approval process below if auto-approval fails
        }
      }
    }

    if (hasOtherOpenPendingReview(savedPending)) {
      log.info(
          "Pending review already open for road event externalId={}; skipping task notification"
              + " for requestId={}",
          savedPending.getExternalId(),
          roadEventUpdate.getRequestId());
      return;
    }

    // Send task notification for new pending road event
    eventPublisher.publishEvent(
        new PendingRoadEventReviewEvent(
            this.getClass(), new NewPendingRoadEventNotification(roadEventUpdate)));
  }

  @Override
  public void rejectPendingRoadEvent(Long pendingRequestId) {
    log.info("Processing rejection of pending road event with ID: {}", pendingRequestId);

    // Find the pending road event or throw exception if not found
    PendingRoadEvent pendingRoadEvent =
        pendingRoadEventRepository.findPendingRoadEventByRequestId(pendingRequestId);
    if (pendingRoadEvent == null) {
      throw new EntityNotFoundException(
          "Pending road event with ID " + pendingRequestId + " not found");
    }

    log.debug(
        "Found pending road event with ID: {} and request ID: {}",
        pendingRoadEvent.getId(),
        pendingRoadEvent.getRequestId());

    // Create history record for the rejection
    Long relatedRoadEventId = null;
    try {
      DataHubRoadEventUpdate dataHubUpdate =
          DataHubRoadEventUpdate.parseFrom(pendingRoadEvent.getProtobufData());
      relatedRoadEventId = getRelatedRoadEventId(dataHubUpdate);
    } catch (InvalidProtocolBufferException e) {
      log.warn(
          "Failed to parse protobuf data for pending road event {}: {}",
          pendingRequestId,
          e.getMessage());
    }

    var rejectionHistory =
        pendingRoadEventMapper.toPendingRoadEventHistory(
            pendingRoadEvent, PendingRoadEventAction.REJECTED, relatedRoadEventId);
    var savedHistory = pendingRoadEventHistoryRepository.save(rejectionHistory);
    log.debug("Saved rejection history record: {}", savedHistory.getId());

    // Delete the pending road event (Envers will create DELETE revision automatically)
    pendingRoadEventRepository.delete(pendingRoadEvent);
    log.debug("Deleted pending road event with ID: {}", pendingRequestId);

    var rejectionProto =
        RoadEventUpdateRejected.newBuilder()
            .setOriginalRequestId(pendingRoadEvent.getRequestId())
            .build();
    eventPublisher.publishEvent(new RoadEventRejectionEvent(this.getClass(), rejectionProto));

    log.info("Successfully rejected pending road event with ID: {}", pendingRequestId);
  }

  @Override
  public void approvePendingRoadEvent(RoadEventPutDto roadEventPutDto, Long pendingRequestId)
      throws InvalidProtocolBufferException {
    log.info(
        "Processing pending road event approval for road event with request ID: {}",
        pendingRequestId);

    var pendingUpdate =
        pendingRoadEventRepository.findPendingRoadEventByRequestId(pendingRequestId);
    if (pendingUpdate == null) {
      log.error("No pending road event update found for request ID: {}", pendingRequestId);
      throw new EntityNotFoundException(
          "Pending Road Event with request ID: " + pendingRequestId + " not found.");
    }
    var originalProto = DataHubRoadEventUpdate.parseFrom(pendingUpdate.getProtobufData());
    var originalPendingState = convertToDbo(originalProto, pendingUpdate);
    RoadEventDbo existing = getExistingRoadEvent(originalPendingState.getExternalId());

    // The pending update is approved, so we delete it from the table.
    // It's audited, so we automatically get a revision record to store the state at deletion
    pendingRoadEventRepository.delete(pendingUpdate);
    log.debug("Removed pending road event for request ID: {}", pendingRequestId);

    RoadEventDbo newState = mergeRoadEventStates(roadEventPutDto, originalPendingState, existing);
    assignMissingRoadSubEventExternalIds(newState);
    var savedState = roadEventRepository.save(newState);

    // Recorded after the save so relatedRoadEventId always reflects the real road event —
    // whether newly created or an existing one that was updated — instead of only the
    // pre-approval "existing" lookup above, which is null for brand-new work zone proposals.
    var approvalHistory = new PendingRoadEventHistory();
    approvalHistory.setPendingRoadEventId(pendingUpdate.getId());
    approvalHistory.setAction(PendingRoadEventAction.ACCEPTED);
    approvalHistory.setRelatedRoadEventId(savedState.getId());
    pendingRoadEventHistoryRepository.save(approvalHistory);
    log.debug(
        "Saved pending road event history to track ACCEPTED state for request ID: {}",
        pendingRequestId);

    roadSubEventRepository.saveAll(savedState.getRoadSubEvents());

    var savedProject = savedState.getProject();
    eventPublisher.publishEvent(
        new TimSyncEvent(
            this.getClass(),
            savedState,
            savedProject != null && savedProject.getKey() != null
                ? savedProject.getKey().intValue()
                : null,
            savedState.getWorkZoneType()));

    var approvalProto = roadEventProtoMapper.toApprovedProto(savedState, pendingRequestId);

    if (existing == null) {
      log.info(
          "Created a new Road Event during the approval process. Notifying external systems of new Road Event.");
      var approvedState = roadEventProtoMapper.toCreateProto(savedState);
      eventPublisher.publishEvent(
          new NewRoadEventApprovedEvent(this.getClass(), approvalProto, approvedState));
    } else {
      log.info(
          "Updated an existing Road Event during the approval process. Notifying external systems of current state.");
      var approvedState = roadEventProtoMapper.toUpdateProto(savedState);
      eventPublisher.publishEvent(
          new UpdateRoadEventApprovedEvent(this.getClass(), approvalProto, approvedState));
    }
  }

  private RoadEventDbo mergeRoadEventStates(
      RoadEventPutDto roadEventPutDto,
      RoadEventDbo originalPendingState,
      @Nullable RoadEventDbo existing) {
    var incomingState = roadEventMapper.putToDbo(roadEventPutDto);
    // since we don't allow the API to set various properties (e.g., externalId and updateSource) we
    // must merge the
    // API provided state and the pending protobuf states to get a complete DBO representation
    var mergedProtoPutState = roadEventMapper.partialUpdate(incomingState, originalPendingState);

    RoadEventDbo mergedState;
    if (existing != null) {
      log.info(
          "Found pending road event state. Will update existing road event: {}", existing.getId());
      mergedState = roadEventMapper.partialUpdate(mergedProtoPutState, existing);
    } else {
      log.info("No pending road event state found. Will create new Road Event");
      mergedState = mergedProtoPutState;
    }

    assignMissingRoadSubEventExternalIds(mergedState);

    return mergedState;
  }

  private void assignMissingRoadSubEventExternalIds(RoadEventDbo roadEventDbo) {
    if (roadEventDbo.getRoadSubEvents() == null || roadEventDbo.getRoadSubEvents().isEmpty()) {
      return;
    }

    for (var subEvent : roadEventDbo.getRoadSubEvents()) {
      if (subEvent.getExternalId() == null) {
        subEvent.setExternalId(sequenceService.nextLong(RoadSubEventDbo.EXT_ID_SEQ));
      }
    }
  }

  private RoadEventDbo convertToDbo(
      DataHubRoadEventUpdate originalProto, PendingRoadEvent pendingRoadEvent)
      throws InvalidProtocolBufferException {

    switch (originalProto.getTypeCase()) {
      case CREATED -> {
        CreateRoadEvent protoCreated = originalProto.getCreated();
        return roadEventProtoMapper.roadEventProtoToDbo(
            protoCreated.getRoadEvent(),
            protoCreated.getRoadSubEventsList(),
            protoCreated.getSource(),
            originalProto.getRequestId(),
            pendingRoadEvent);
      }
      case UPDATED -> {
        UpdateRoadEvent protoUpdated = originalProto.getUpdated();
        return roadEventProtoMapper.roadEventProtoToDbo(
            protoUpdated.getRoadEvent(),
            protoUpdated.getRoadSubEventsList(),
            protoUpdated.getSource(),
            originalProto.getRequestId(),
            pendingRoadEvent);
      }
      default -> {
        // To get to this point, the getAll method must have been able to parse the original proto
        // message, so we should throw the exception up.
        // A parsing error in this scenario means the data must have been corrupted between the time
        // the TMC operator viewed it and the time they approved it. OR, the API is used directly
        // incorrectly. Both are unmanageable error states.
        log.error(
            "Pending road event protobuf message does not contain created or updated Road Event.");
        throw new InvalidProtocolBufferException(
            "Pending road event protobuf message does not contain Road Event. Cannot proceed.");
      }
    }
  }

  private @Nullable RoadEventDbo getExistingRoadEvent(@Nullable Long externalId) {
    if (externalId == null) {
      return null;
    }

    return roadEventRepository.findByExternalId(externalId).orElse(null);
  }

  // Only the first pending update for a road event publishes a notification; later ones queue
  // silently.
  private boolean hasOtherOpenPendingReview(PendingRoadEvent savedPending) {
    return pendingRoadEventRepository.countByExternalId(savedPending.getExternalId()) > 1;
  }

  @Override
  public Page<@Nullable PendingRoadEventDto> getAllPending(Pageable pageable) {
    // Get all pending road events from the repository
    Page<PendingRoadEvent> pendingRoadEvents = pendingRoadEventRepository.findAll(pageable);

    // Convert each PendingRoadEvent to RoadEventGetDto by parsing the protobuf data excluding null
    // values
    return pendingRoadEvents.map(this::getPendingRoadEventDto);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<PendingRoadEventDecisionDto> getPendingRoadEventDecisions(
      Instant start, Instant end, Pageable pageable) {
    return pendingRoadEventHistoryRepository.findDecisions(start, end, pageable);
  }

  @Nullable PendingRoadEventDto getPendingRoadEventDto(PendingRoadEvent pendingRoadEvent) {
    DataHubRoadEventUpdate dataHubUpdate = null;
    try {
      // Parse the protobuf data back to DataHubRoadEventUpdate
      dataHubUpdate = DataHubRoadEventUpdate.parseFrom(pendingRoadEvent.getProtobufData());
      RoadEventDbo pending = null;
      RoadEventUpdateSourceDbo source = null;
      // This may not exist yet when we have a pending NEW road event
      RoadEventDbo current = null;

      // Extract the RoadEvent proto from either created or updated
      switch (dataHubUpdate.getTypeCase()) {
        case CREATED -> {
          var createProto = dataHubUpdate.getCreated();
          pending =
              roadEventProtoMapper.roadEventProtoToDbo(
                  createProto.getRoadEvent(),
                  createProto.getRoadSubEventsList(),
                  createProto.getSource(),
                  dataHubUpdate.getRequestId(),
                  pendingRoadEvent);
          source =
              dataHubUpdateSourceMapper.mapUpdateSource(
                  createProto.getSource(), pending, dataHubUpdate.getRequestId());
        }
        case UPDATED -> {
          var updateProto = dataHubUpdate.getUpdated();
          pending =
              roadEventProtoMapper.roadEventProtoToDbo(
                  updateProto.getRoadEvent(),
                  updateProto.getRoadSubEventsList(),
                  updateProto.getSource(),
                  dataHubUpdate.getRequestId(),
                  pendingRoadEvent);
          source =
              dataHubUpdateSourceMapper.mapUpdateSource(
                  updateProto.getSource(), pending, dataHubUpdate.getRequestId());

          Optional<RoadEventDbo> foundCurrent =
              roadEventRepository.findByExternalId(updateProto.getRoadEvent().getId());
          if (foundCurrent.isEmpty()) {
            log.warn(
                "No existing road event found with external id {}",
                updateProto.getRoadEvent().getId());
          } else {
            current = foundCurrent.get();
          }
        }
        case TYPE_NOT_SET -> {
          log.warn("Invalid DataHubRoadEventUpdate: TYPE_NOT_SET");
          return null;
        }
      }
      return roadEventMapper.toPendingDto(pending, current, source);
    } catch (InvalidProtocolBufferException e) {
      // TODO: we probably want to alert someone of this issue so they can diagnose and
      // resolve
      // only catch and log the exception because we want to continue to convert others for
      // the TMC Operator to view
      log.error("Failed to parse protobuf data for pending road event: {}", e.getMessage());
      return null;
    } catch (Exception e) {
      var requestId =
          dataHubUpdate == null ? "no DataHubRoadEventUpdate" : dataHubUpdate.getRequestId();
      log.error(
          "Failed to convert pending road event to DTO with requestId: {} Error Message: {}",
          requestId,
          e.getMessage());
      return null;
    }
  }

  /**
   * List road events for 511 live map. Only returns data from road events/projects that are:
   * - Active
   * - Have a completion date of today or in the future
   * - Impact traffic
   *
   * @return Page of LiveMapEventDTO
   */
  @Override
  @Transactional(readOnly = true)
  public LiveMapEventsDTO listFor511LiveMap(String town, String route) {
    var roadSubEvents =
        roadSubEventRepository.findAllByDisabledIsFalseAndInTownAndOnRoute(town, route);
    var subEventsWithTrafficImpacts =
        roadSubEvents.stream().filter(removeSubEventsWithoutDriverImpact());
    var subEventsWithActiveProjectOrRoadEvent =
        subEventsWithTrafficImpacts.filter(removeInactiveOrPastEvents()).toList();
    return liveMapEventMapper.toDto(subEventsWithActiveProjectOrRoadEvent);
  }

  @Override
  @Transactional(readOnly = true)
  public RoadEventsXmlFeedDto getXmlFeed() {
    var roadSubEvents = roadSubEventRepository.findAllByDisabledIsFalse();
    var subEventsWithActiveProjectOrRoadEvent =
        roadSubEvents.stream().filter(removeInactiveOrPastEvents()).toList();
    return roadEventXmlMapper.toFeedDto(
        subEventsWithActiveProjectOrRoadEvent, roadSubEventMapper, liveMapEventMapper);
  }

  @Override
  @Transactional(readOnly = true)
  public ConstructionFeedDTO getConstructionFeed() {
    var roadSubEvents = roadSubEventRepository.findAllByDisabledIsFalse();
    var subEventsWithTrafficImpacts =
        roadSubEvents.stream().filter(removeSubEventsWithoutDriverImpact());
    var subEventsWithActiveProjectOrRoadEvent =
        subEventsWithTrafficImpacts.filter(removeInactiveOrPastEvents()).toList();

    var delayChoices = delayChoicesV2Repository.findAll();
    var surfaceCodeDescriptions =
        Map.of(
            "P", "Paved",
            "G", "Gravel",
            "D", "Dirt",
            "M", "Grooved");

    return constructionFeedMapper.toFeedDto(
        subEventsWithActiveProjectOrRoadEvent, delayChoices, surfaceCodeDescriptions);
  }

  private static @NonNull Predicate<RoadSubEventDbo> removeSubEventsWithoutDriverImpact() {
    return subEvent -> {
      switch (subEvent.getLayerType()) {
        case BASE -> {
          return removeBaseLayersWithoutDriverImpact(subEvent);
        }
        case SPEED_REDUCTION -> {
          return removeSpeedReductionLayersWithoutDriverImpact(subEvent);
        }
        case WORKER_PRESENCE -> {
          return removeWorkerPresenceLayersWithoutDriverImpact(subEvent);
        }
      }
      return false;
    };
  }

  private static boolean removeWorkerPresenceLayersWithoutDriverImpact(RoadSubEventDbo subEvent) {
    // filter out any worker presence sub-events where workers are not present
    var workerPresenceLayer = subEvent.getWorkerPresenceLayer();
    if (workerPresenceLayer == null) {
      return false;
    }
    return workerPresenceLayer.isAreWorkersPresent();
  }

  private static boolean removeSpeedReductionLayersWithoutDriverImpact(RoadSubEventDbo subEvent) {
    // filter out any speed reduction sub-events where speed reduction is not set or is zero
    var speedReductionLayer = subEvent.getSpeedReductionLayer();
    if (speedReductionLayer == null) {
      return false;
    }
    return speedReductionLayer.getReducedSpeedLimitMph() != null
        && speedReductionLayer.getReducedSpeedLimitMph() > 0;
  }

  private static boolean removeBaseLayersWithoutDriverImpact(RoadSubEventDbo subEvent) {
    // all base layers are included, including ALL_LANES_OPEN
    return subEvent.getBaseLayer() != null;
  }

  private @NonNull Predicate<RoadSubEventDbo> removeInactiveOrPastEvents() {
    return subEvent -> {
      // filter out any road events/projects that are not active
      var roadEvent = subEvent.getRoadEvent();
      var roadEventActive =
          roadEvent.getStatus() != null && roadEvent.getStatus().equals(RoadEventStatus.ACTIVE);
      var project = roadEvent.getProject();
      var projectActive = project != null && project.getStatus().equals("A");
      if (!roadEventActive && !projectActive) {
        return false;
      }
      var today = LocalDate.now();
      var startOfToday =
          OffsetDateTime.now()
              .toLocalDate()
              .atStartOfDay()
              .atOffset(OffsetDateTime.now().getOffset());
      // filter out any road events/projects that have a completion date in the past despite being
      // active
      var completionLocalDate =
          project != null ? dateTimeMapper.stringToLocalDate(project.getCompletionDate()) : null;
      // a project is considered active if a completion date exists, and it is today or in the
      // future — compare as LocalDate to avoid timezone/midnight edge cases
      var projectCompletionDateNotReached =
          completionLocalDate == null || !completionLocalDate.isBefore(today);
      // a road event is considered active if an end date exists, and it is today or in the future
      var roadEventEndDateNotReached =
          roadEvent.getEndDate() == null
              || roadEvent.getEndDate().isAfter(startOfToday.toInstant());

      var startLocalDate =
          project != null ? dateTimeMapper.stringToLocalDate(project.getStartDate()) : null;
      // a project is considered within the starting window if it starts within one week of today
      var projectStartingWithinOneWeek =
          startLocalDate == null || !startLocalDate.isAfter(today.plusWeeks(1));

      return projectCompletionDateNotReached
          && roadEventEndDateNotReached
          && projectStartingWithinOneWeek;
    };
  }

  private @Nullable Long getRelatedRoadEventId(DataHubRoadEventUpdate roadEventUpdate) {
    if (!roadEventUpdate.hasUpdated()) {
      return null;
    }

    Optional<RoadEventDbo> byExternalId =
        roadEventRepository.findByExternalId(roadEventUpdate.getUpdated().getRoadEvent().getId());
    if (byExternalId.isPresent()) {
      return byExternalId.get().getId();
    } else {
      log.warn("No existing road event found by external_id for UpdateRoadEvent");
      return null;
    }
  }
}
