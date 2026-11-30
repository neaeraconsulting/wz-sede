package wyo.dot.conadmin.admin;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.internal.events.ProjectUpdatedEvent;
import wyo.dot.conadmin.internal.events.RoadEventUpdatedEvent;
import wyo.dot.conadmin.mappers.ProjectProtoMapper;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventRepository;
import wyo.dot.conadmin.road_event.service.RoadEventProtoMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageRegenServiceImpl implements MessageRegenService {

  private final ProjectRepository projectRepository;
  private final RoadEventRepository roadEventRepository;
  private final ApplicationEventPublisher eventPublisher;
  private final ProjectProtoMapper projectProtoMapper;
  private final RoadEventProtoMapper roadEventProtoMapper;

  @Override
  @Transactional
  public void triggerRegen(Instant start, Instant end) {
    log.info("Starting message regeneration for range [{}, {}]", start, end);
    publishEvents(start, end);
    log.info("Message regeneration complete for range [{}, {}]", start, end);
  }

  private void publishEvents(Instant start, Instant end) {
    List<ProjectDbo> projectsInRange = projectRepository.findProjectsChangedBetween(start, end);
    List<RoadEventDbo> roadEventsInRange =
        roadEventRepository.findRoadEventsChangedBetween(start, end);

    Set<RoadEventDbo> roadEventsToEmit = new LinkedHashSet<>(roadEventsInRange);
    projectsInRange.stream()
        .map(ProjectDbo::getRoadEvent)
        .filter(Objects::nonNull)
        .forEach(roadEventsToEmit::add);

    Set<ProjectDbo> projectsToEmit = new LinkedHashSet<>(projectsInRange);
    roadEventsInRange.stream()
        .map(RoadEventDbo::getProject)
        .filter(Objects::nonNull)
        .forEach(projectsToEmit::add);

    log.info(
        "Emitting {} project event(s) and {} road event event(s)",
        projectsToEmit.size(),
        roadEventsToEmit.size());

    projectsToEmit.forEach(
        p ->
            eventPublisher.publishEvent(
                new ProjectUpdatedEvent(
                    this, projectProtoMapper.projectDboToProjectUpdatedProto(p))));

    roadEventsToEmit.forEach(
        re ->
            eventPublisher.publishEvent(
                new RoadEventUpdatedEvent(this, roadEventProtoMapper.toUpdateProto(re))));
  }
}
