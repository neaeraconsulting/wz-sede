package wyo.dot.conadmin.field_device;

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
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.FieldDeviceProtoFixtures;
import wyo.dot.protobuf.CreateFieldDevice;
import wyo.dot.protobuf.DataHubFieldDeviceUpdate;
import wyo.dot.protobuf.FieldDevice;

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
class FieldDeviceListenerTest extends BaseTestContainerTest {

  @Autowired private KafkaTemplate<String, byte[]> kafkaTemplate;

  @Autowired private KafkaTopics topics;
  private final Faker faker = new Faker();

  @MockitoBean private FieldDeviceService fieldDeviceService;
  @InjectMocks private FieldDeviceListener listener;

  @Test
  void whenCreateFieldDevice_thenHandlesWithoutException() {
    FieldDevice.Builder fieldDevice =
        FieldDeviceProtoFixtures.buildFakeFieldDeviceNoRoadEventOrProjectId();
    CreateFieldDevice createFieldDevice =
        FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fieldDevice);
    DataHubFieldDeviceUpdate dataHubFieldDeviceUpdate =
        DataHubFieldDeviceUpdate.newBuilder()
            .setRequestId(faker.number().positive())
            .setCreated(createFieldDevice)
            .build();
    var sent =
        kafkaTemplate.send(
            topics.getDatahub().getFieldDevice(),
            faker.internet().uuid(),
            dataHubFieldDeviceUpdate.toByteArray());
    Awaitility.await().atMost(3, TimeUnit.SECONDS).until(sent::isDone);

    Awaitility.await()
        .atMost(3, TimeUnit.SECONDS)
        .untilAsserted(
            () ->
                Mockito.verify(fieldDeviceService, Mockito.times(1))
                    .addDevice(
                        createFieldDevice,
                        String.valueOf(dataHubFieldDeviceUpdate.getRequestId())));
  }

  @Test
  void whenUpdateFieldDevice_thenHandlesWithoutException() {
    FieldDevice.Builder fieldDevice =
        FieldDeviceProtoFixtures.buildFakeFieldDeviceNoRoadEventOrProjectId();
    CreateFieldDevice createFieldDevice =
        FieldDeviceProtoFixtures.buildFakeCreateFieldDevice(fieldDevice);
    DataHubFieldDeviceUpdate dataHubFieldDeviceCreate =
        DataHubFieldDeviceUpdate.newBuilder()
            .setRequestId(faker.number().positive())
            .setCreated(createFieldDevice)
            .build();
    var sent =
        kafkaTemplate.send(
            topics.getDatahub().getFieldDevice(),
            faker.internet().uuid(),
            dataHubFieldDeviceCreate.toByteArray());

    Awaitility.await().atMost(3, TimeUnit.SECONDS).until(sent::isDone);
    // now update that same device
    var updateFieldDevice = FieldDeviceProtoFixtures.buildFakeUpdateFieldDevice(fieldDevice);
    DataHubFieldDeviceUpdate dataHubFieldDeviceUpdate =
        DataHubFieldDeviceUpdate.newBuilder()
            .setRequestId(faker.number().positive())
            .setUpdated(updateFieldDevice)
            .build();

    sent =
        kafkaTemplate.send(
            topics.getDatahub().getFieldDevice(),
            faker.internet().uuid(),
            dataHubFieldDeviceUpdate.toByteArray());
    Awaitility.await().atMost(3, TimeUnit.SECONDS).until(sent::isDone);

    Awaitility.await()
        .atMost(3, TimeUnit.SECONDS)
        .untilAsserted(
            () ->
                Mockito.verify(fieldDeviceService, Mockito.times(1))
                    .updateDevice(
                        updateFieldDevice.build(),
                        String.valueOf(dataHubFieldDeviceUpdate.getRequestId())));
  }

  @Test
  void whenInvalidMessage_thenHandlesWithoutException() {
    // TODO: like the internal comment, when DLT is up and running, alter this test to confirm
    //  DLT deposit
    DataHubFieldDeviceUpdate update = DataHubFieldDeviceUpdate.newBuilder().build();
    var sent =
        kafkaTemplate.send(
            topics.getDatahub().getFieldDevice(), faker.internet().uuid(), update.toByteArray());
    Awaitility.await().atMost(3, TimeUnit.SECONDS).until(sent::isDone);
    Awaitility.await()
        .atMost(3, TimeUnit.SECONDS)
        .untilAsserted(() -> Mockito.verify(fieldDeviceService, Mockito.times(0)));
  }
}
