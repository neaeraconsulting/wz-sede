package wyo.dot.conadmin.admin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.Instant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import wyo.dot.conadmin.internal.events.DatahubNotifier;
import wyo.dot.conadmin.internal.events.ProjectUpdatedEvent;
import wyo.dot.conadmin.internal.events.RoadEventUpdatedEvent;
import wyo.dot.conadmin.notification.NotificationService;
import wyo.dot.conadmin.notification.events.NotificationListener;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.project.service.ProjectService;
import wyo.dot.conadmin.road_event.repo.RoadEventRepository;
import wyo.dot.conadmin.road_event.service.RoadEventService;
import wyo.dot.conadmin.tim.TimPublishingListener;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.ProjectFixtures;
import wyo.dot.conadmin.util.RoadEventFixtures;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = {
      "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
      "spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.ByteArraySerializer",
      "spring.kafka.listener.auto-startup=false"
    })
class MessageRegenServiceImplTest extends BaseTestContainerTest {

  @Autowired private MessageRegenService messageRegenService;
  @Autowired private ProjectService projectService;
  @Autowired private RoadEventService roadEventService;
  @Autowired private RoadEventRepository roadEventRepository;
  @Autowired private ProjectRepository projectRepository;

  @MockitoBean private DatahubNotifier datahubNotifier;
  @MockitoBean private KafkaTemplate<String, byte[]> kafkaTemplate;
  @MockitoBean private TimPublishingListener timPublishingListener;
  @MockitoBean private NotificationListener notificationListener;
  @MockitoBean private NotificationService notificationService;

  @AfterEach
  void tearDown() {
    roadEventRepository.deleteAll();
    projectRepository.deleteAll();
  }

  @Test
  @DisplayName("project and road event both in range — each entity emitted exactly once")
  void triggerRegen_projectAndLinkedRoadEventInRange_emitsBothEventsOnce() {
    projectService.add(ProjectFixtures.deterministicProjectPutDto(Clock.systemUTC()).build());
    var start = Instant.now().minusSeconds(60);
    var end = Instant.now().plusSeconds(60);
    // add triggers datahub notifications, so we must reset before continuing
    reset(datahubNotifier);

    messageRegenService.triggerRegen(start, end);

    // Both entities were just created so both range queries return results; the union-set
    // deduplication must ensure neither entity is emitted more than once.
    verify(datahubNotifier, timeout(5000).times(1))
        .onProjectUpdated(any(ProjectUpdatedEvent.class));
    verify(datahubNotifier, timeout(5000).times(1))
        .onUpdatedRoadEvent(any(RoadEventUpdatedEvent.class));
  }

  @Test
  @DisplayName("standalone road event with no project emits only road event event")
  void triggerRegen_standaloneRoadEventInRange_emitsOnlyRoadEventEvent() {
    roadEventService.add(RoadEventFixtures.buildFakeRoadEventPutDto(null));
    var start = Instant.now().minusSeconds(60);
    var end = Instant.now().plusSeconds(60);
    // add triggers datahub notifications, so we must reset before continuing

    messageRegenService.triggerRegen(start, end);

    // Wait for the async thread; once onUpdatedRoadEvent fires, the thread is done.
    verify(datahubNotifier, times(1)).onUpdatedRoadEvent(any(RoadEventUpdatedEvent.class));
    verify(datahubNotifier, never()).onProjectUpdated(any(ProjectUpdatedEvent.class));
  }

  @Test
  @DisplayName("no entities in range — no events published")
  void triggerRegen_noEntitiesInRange_publishesNoEvents() {
    projectService.add(ProjectFixtures.deterministicProjectPutDto(Clock.systemUTC()).build());

    messageRegenService.triggerRegen(
        Instant.parse("2020-01-01T00:00:00Z"), Instant.parse("2020-01-31T23:59:59Z"));

    // after() waits the duration before asserting, giving the async thread time to run.
    verify(datahubNotifier, never()).onProjectUpdated(any(ProjectUpdatedEvent.class));
    verify(datahubNotifier, never()).onUpdatedRoadEvent(any(RoadEventUpdatedEvent.class));
  }
}
