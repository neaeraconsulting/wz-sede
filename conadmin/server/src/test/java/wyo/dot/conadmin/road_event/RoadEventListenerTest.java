package wyo.dot.conadmin.road_event;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import net.datafaker.Faker;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import wyo.dot.conadmin.kafka.KafkaTopics;
import wyo.dot.conadmin.road_event.service.RoadEventService;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.RoadEventFixtures;
import wyo.dot.conadmin.util.RoadSubEventFixtures;
import wyo.dot.protobuf.CreateRoadEvent;
import wyo.dot.protobuf.DataHubRoadEventUpdate;
import wyo.dot.protobuf.RoadEvent;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.UpdateRoadEvent;

/**
 * Extends {@link BaseTestContainerTest} so the listener consumes from the shared Kafka container
 * rather than an embedded broker, and so the database is truncated between tests.
 */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = {
      "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
      "spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.ByteArraySerializer",
      "spring.kafka.listener.auto-startup=true"
    })
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class RoadEventListenerTest extends BaseTestContainerTest {

  @Autowired private KafkaTemplate<String, byte[]> kafkaTemplate;
  @Autowired private KafkaTopics topics;
  @MockitoBean private RoadEventService roadEventService;
  @InjectMocks private RoadEventListener listener;

  private final Faker faker = new Faker();

  @Test
  void whenCreateRoadEvent_thenHandlesWithoutException() {
    // the project doesn't need to be in the database for this test, since the service layer is
    // mocked

    var projectId = 124L;
    var roadSubEvents = new ArrayList<RoadSubEvent>();
    RoadSubEvent previous = null;
    for (int i = 0; i <= faker.number().numberBetween(1, 5); i++) {
      previous = RoadSubEventFixtures.buildFakeRoadSubEvent(projectId, true);
      roadSubEvents.add(previous);
    }

    CreateRoadEvent createRoadEvent =
        RoadEventFixtures.buildFakeCreateRoadEventWithProjectId(
            projectId, roadSubEvents, true, new ArrayList<>());

    DataHubRoadEventUpdate dataHubRoadEventUpdate =
        DataHubRoadEventUpdate.newBuilder()
            .setRequestId(faker.number().positive())
            .setCreated(createRoadEvent)
            .build();

    var sent =
        kafkaTemplate.send(
            topics.getDatahub().getWorkZone(),
            faker.internet().uuid(),
            dataHubRoadEventUpdate.toByteArray());
    Awaitility.await().atMost(3, TimeUnit.SECONDS).until(sent::isDone);

    Awaitility.await()
        .atMost(3, TimeUnit.SECONDS)
        .untilAsserted(
            () ->
                Mockito.verify(roadEventService, Mockito.times(1))
                    .addPendingRoadEvent(dataHubRoadEventUpdate));
  }

  @Test
  void whenUpdateRoadEvent_thenHandlesWithoutException() {
    RoadEvent roadEvent =
        RoadEvent.newBuilder()
            .setName(faker.lorem().sentence())
            .setDescription(faker.lorem().paragraph())
            .build();

    UpdateRoadEvent updateRoadEvent = UpdateRoadEvent.newBuilder().setRoadEvent(roadEvent).build();

    DataHubRoadEventUpdate dataHubRoadEventUpdate =
        DataHubRoadEventUpdate.newBuilder()
            .setRequestId(faker.number().positive())
            .setUpdated(updateRoadEvent)
            .build();

    var sent =
        kafkaTemplate.send(
            topics.getDatahub().getWorkZone(),
            faker.internet().uuid(),
            dataHubRoadEventUpdate.toByteArray());
    Awaitility.await().atMost(3, TimeUnit.SECONDS).until(sent::isDone);

    // Since the current implementation throws UnsupportedOperationException for updates,
    // we verify that no service interaction occurs
    Awaitility.await()
        .atMost(3, TimeUnit.SECONDS)
        .untilAsserted(() -> Mockito.verify(roadEventService, Mockito.times(0)));

    Awaitility.await()
        .atMost(3, TimeUnit.SECONDS)
        .untilAsserted(
            () ->
                Mockito.verify(roadEventService, Mockito.times(1))
                    .addPendingRoadEvent(dataHubRoadEventUpdate));
  }

  @Test
  void whenInvalidMessage_thenHandlesWithoutException() {
    // TODO: like the internal comment, when DLT is up and running, alter this test to confirm
    //  DLT deposit
    DataHubRoadEventUpdate update = DataHubRoadEventUpdate.newBuilder().build();
    var sent =
        kafkaTemplate.send(
            topics.getDatahub().getWorkZone(), faker.internet().uuid(), update.toByteArray());
    Awaitility.await().atMost(3, TimeUnit.SECONDS).until(sent::isDone);
    Awaitility.await()
        .atMost(3, TimeUnit.SECONDS)
        .untilAsserted(() -> Mockito.verify(roadEventService, Mockito.times(0)));
  }
}
