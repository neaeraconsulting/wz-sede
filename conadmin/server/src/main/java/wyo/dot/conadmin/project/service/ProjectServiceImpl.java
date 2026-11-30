package wyo.dot.conadmin.project.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import wyo.dot.conadmin.common.SequenceService;
import wyo.dot.conadmin.contractor.ContractorChoiceDbo;
import wyo.dot.conadmin.contractor.ContractorService;
import wyo.dot.conadmin.internal.events.ProjectCreatedEvent;
import wyo.dot.conadmin.internal.events.ProjectDeletedEvent;
import wyo.dot.conadmin.internal.events.ProjectUpdatedEvent;
import wyo.dot.conadmin.internal.events.RoadEventCreatedEvent;
import wyo.dot.conadmin.internal.events.RoadEventDeletedEvent;
import wyo.dot.conadmin.internal.events.RoadEventUpdatedEvent;
import wyo.dot.conadmin.internal.events.TimDeleteEvent;
import wyo.dot.conadmin.internal.events.TimSyncEvent;
import wyo.dot.conadmin.mappers.ProjectProtoMapper;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo;
import wyo.dot.conadmin.project_contacts.service.ProjectContactService;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;
import wyo.dot.conadmin.road_event.service.RoadEventProtoMapper;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.protobuf.conadmin.ProjectRemoved;
import wyo.dot.protobuf.conadmin.RoadEventRemoved;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProjectServiceImpl implements ProjectService {

  private final ProjectRepository repo;
  private final ProjectMapper projectMapper;
  private final ProjectProtoMapper projectProtoMapper;
  private final ProjectContactService projectContactService;
  private final ContractorService contractorService;
  private final SequenceService sequenceService;
  private final ApplicationEventPublisher eventPublisher;
  private final RoadEventProtoMapper roadEventProtoMapper;

  @Override
  public Page<ProjectGetDto> getAll(
      Pageable pageable,
      boolean withoutRoadEvent,
      String search,
      List<Integer> districtIds,
      List<String> statuses,
      List<String> workZoneTypes) {
    String normalizedSearch = (search == null || search.isBlank()) ? "" : search.trim();
    boolean hasSearchFilter = !normalizedSearch.isEmpty();

    // Build district filters
    boolean hasDistrictFilter = districtIds != null && !districtIds.isEmpty();
    boolean districtId1 = hasDistrictFilter && districtIds.contains(1);
    boolean districtId2 = hasDistrictFilter && districtIds.contains(2);
    boolean districtId3 = hasDistrictFilter && districtIds.contains(3);
    boolean districtId4 = hasDistrictFilter && districtIds.contains(4);
    boolean districtId5 = hasDistrictFilter && districtIds.contains(5);

    boolean hasStatusFilter = statuses != null && !statuses.isEmpty();

    boolean hasWorkZoneTypeFilter = workZoneTypes != null && !workZoneTypes.isEmpty();
    List<WorkZoneType> workZoneTypeEnums =
        hasWorkZoneTypeFilter
            ? workZoneTypes.stream().map(WorkZoneType::valueOf).toList()
            : List.of();

    Page<ProjectDbo> projectPage =
        repo.findProjectsWithFilters(
            withoutRoadEvent,
            normalizedSearch,
            districtId1,
            districtId2,
            districtId3,
            districtId4,
            districtId5,
            statuses,
            workZoneTypeEnums,
            hasDistrictFilter,
            hasSearchFilter,
            hasStatusFilter,
            hasWorkZoneTypeFilter,
            pageable);

    if (projectPage.isEmpty()) {
      return projectPage.map(p -> projectMapper.toDto(p, null, List.of()));
    }

    return projectPage.map(
        dbo -> {
          ContractorChoiceDbo contractor = getContractorById(dbo.getContractorFk());
          List<ProjectContactDbo> contacts =
              projectContactService.getContactsForProject(dbo.getKey());
          return projectMapper.toDto(dbo, contractor, contacts);
        });
  }

  @Override
  public ProjectGetDto add(@Valid ProjectPutDto request) {
    ProjectDbo projectDbo = projectMapper.putDtoToDbo(request);

    if (request.getContractor() == null) {
      projectDbo.setContractorFk(null);
    } else {
      var contractor = contractorService.addOrUpdate(request.getContractor());
      projectDbo.setContractorFk(contractor.getId());
    }

    projectDbo.getRoadEvent().setExternalId(sequenceService.nextLong(RoadEventDbo.EXT_ID_SEQ));
    for (var subEvent : projectDbo.getRoadEvent().getRoadSubEvents()) {
      subEvent.setExternalId(sequenceService.nextLong(RoadSubEventDbo.EXT_ID_SEQ));
    }

    projectDbo.getRoadEvent().recalculateGeojson();

    ProjectDbo savedProject = repo.save(projectDbo);
    log.info("Saved project with key: {}", savedProject.getKey());

    List<ProjectContactDbo> savedContacts =
        projectContactService.saveContactsForProject(savedProject.getKey(), request.getContacts());

    eventPublisher.publishEvent(
        new ProjectCreatedEvent(
            this.getClass(), projectProtoMapper.projectDboToProjectCreated(savedProject)));

    if (savedProject.getRoadEvent() != null) {
      eventPublisher.publishEvent(
          new RoadEventCreatedEvent(
              this.getClass(), roadEventProtoMapper.toCreateProto(savedProject.getRoadEvent())));
      eventPublisher.publishEvent(
          new TimSyncEvent(
              this.getClass(),
              savedProject.getRoadEvent(),
              savedProject.getKey() != null ? savedProject.getKey().intValue() : null,
              savedProject.getRoadEvent().getWorkZoneType()));
    }

    ContractorChoiceDbo contractor = getContractorById(savedProject.getContractorFk());
    return projectMapper.toDto(savedProject, contractor, savedContacts);
  }

  @Override
  public ProjectGetDto getById(Long id) {
    ProjectDbo projectDbo =
        repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Project not found"));

    ContractorChoiceDbo contractor = getContractorById(projectDbo.getContractorFk());
    List<ProjectContactDbo> contacts =
        projectContactService.getContactsForProject(projectDbo.getKey());
    return projectMapper.toDto(projectDbo, contractor, contacts);
  }

  @Override
  public ProjectGetDto update(ProjectPutDto request) {
    ProjectDbo existing =
        repo.findById(request.getId())
            .orElseThrow(
                () -> new EntityNotFoundException("Project not found by id" + request.getId()));

    // Capture existing sub-event IDs before the merge so we can detect removals for TIM cleanup
    Set<Long> previousSubEventIds =
        existing.getRoadEvent() != null
            ? existing.getRoadEvent().getRoadSubEvents().stream()
                .map(RoadSubEventDbo::getId)
                .collect(Collectors.toSet())
            : Set.of();

    // Since this operation is executed within a transaction,
    // whenever there is a stateful query (e.g., getting the next value in a sequence),
    // the entity manager flushes the current entity state. This means we have to
    // set the externalIds for newly created sub events before we do any mapping
    // because the mappers alter the entities directly.
    for (var subEvent : request.getRoadEvent().getRoadSubEvents()) {
      if (subEvent.getExternalId() == null) {
        subEvent.setExternalId(sequenceService.nextLong(RoadSubEventDbo.EXT_ID_SEQ));
      }
    }

    var incoming = projectMapper.putDtoToDbo(request);

    if (request.getContractor() == null) {
      incoming.setContractorFk(null);
    } else {
      var contractor = contractorService.addOrUpdate(request.getContractor());
      incoming.setContractorFk(contractor.getId());
    }

    var mergedProject = projectMapper.partialUpdate(incoming, existing);

    mergedProject.getRoadEvent().recalculateGeojson();

    ProjectDbo updated = repo.save(mergedProject);
    log.info("Updated project with key: {}", updated.getKey());

    List<ProjectContactDbo> updatedContacts =
        projectContactService.saveContactsForProject(updated.getKey(), request.getContacts());

    eventPublisher.publishEvent(
        new ProjectUpdatedEvent(
            this.getClass(), projectProtoMapper.projectDboToProjectUpdatedProto(updated)));

    if (updated.getRoadEvent() != null) {
      // Determine which sub-events were removed during the update and delete their TIMs
      Set<Long> currentSubEventIds =
          updated.getRoadEvent().getRoadSubEvents().stream()
              .map(RoadSubEventDbo::getId)
              .collect(Collectors.toSet());
      List<Long> removedSubEventIds =
          previousSubEventIds.stream().filter(id -> !currentSubEventIds.contains(id)).toList();
      if (!removedSubEventIds.isEmpty()) {
        eventPublisher.publishEvent(
            new TimDeleteEvent(
                this.getClass(), removedSubEventIds, updated.getRoadEvent().getWorkZoneType()));
      }

      eventPublisher.publishEvent(
          new RoadEventUpdatedEvent(
              this.getClass(), roadEventProtoMapper.toUpdateProto(updated.getRoadEvent())));
      eventPublisher.publishEvent(
          new TimSyncEvent(
              this.getClass(),
              updated.getRoadEvent(),
              updated.getKey() != null ? updated.getKey().intValue() : null,
              updated.getRoadEvent().getWorkZoneType()));
    }

    ContractorChoiceDbo contractor = getContractorById(updated.getContractorFk());
    return projectMapper.toDto(updated, contractor, updatedContacts);
  }

  @Override
  public void delete(Long id) {
    log.debug("Deleting project with key: {}", id);

    var project =
        repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Project not found"));
    var originalRoadEvent = project.getRoadEvent();

    // Capture sub-event IDs before deletion so TimPublishingListener can clean up TIMs after commit
    if (originalRoadEvent != null) {
      var subEventIds =
          originalRoadEvent.getRoadSubEvents().stream().map(RoadSubEventDbo::getId).toList();
      eventPublisher.publishEvent(
          new TimDeleteEvent(this.getClass(), subEventIds, originalRoadEvent.getWorkZoneType()));
    }

    repo.delete(project);

    eventPublisher.publishEvent(
        new ProjectDeletedEvent(
            this.getClass(), ProjectRemoved.newBuilder().setProjectId(project.getKey()).build()));

    if (originalRoadEvent != null) {
      eventPublisher.publishEvent(
          new RoadEventDeletedEvent(
              this.getClass(),
              RoadEventRemoved.newBuilder().setRoadEventId(originalRoadEvent.getExternalId())));
    }

    log.info("Deleted project with key: {}", id);
  }

  @Override
  public boolean existsById(long projectId) {
    return repo.existsById(projectId);
  }

  private ContractorChoiceDbo getContractorById(Integer contractorId) {
    if (contractorId == null) {
      return null;
    }
    try {
      return contractorService.getContractorChoiceById(contractorId);
    } catch (Exception e) {
      log.warn("Could not fetch contractor with id {}: {}", contractorId, e.getMessage());
      return null;
    }
  }
}
