package wyo.dot.conadmin.road_event.service.events;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import wyo.dot.conadmin.internal.events.DatahubNotifier;
import wyo.dot.conadmin.internal.events.FieldDeviceUpdatedEvent;
import wyo.dot.conadmin.internal.events.NewRoadEventApprovedEvent;
import wyo.dot.conadmin.internal.events.ProjectCreatedEvent;
import wyo.dot.conadmin.internal.events.ProjectDeletedEvent;
import wyo.dot.conadmin.internal.events.ProjectUpdatedEvent;
import wyo.dot.conadmin.internal.events.RoadEventCreatedEvent;
import wyo.dot.conadmin.internal.events.RoadEventDeletedEvent;
import wyo.dot.conadmin.internal.events.RoadEventRejectionEvent;
import wyo.dot.conadmin.internal.events.RoadEventUpdatedEvent;
import wyo.dot.conadmin.internal.events.UpdateRoadEventApprovedEvent;
import wyo.dot.conadmin.kafka.KafkaMsgIdSequenceService;
import wyo.dot.conadmin.kafka.KafkaTopics;
import wyo.dot.conadmin.util.ProjectFixtures;
import wyo.dot.conadmin.util.RoadEventFixtures;
import wyo.dot.conadmin.util.RoadSubEventFixtures;
import wyo.dot.protobuf.FieldDevice;
import wyo.dot.protobuf.RoadEvent;
import wyo.dot.protobuf.UpdateFieldDevice;
import wyo.dot.protobuf.conadmin.ConAdminFieldDeviceUpdate;
import wyo.dot.protobuf.conadmin.ConAdminProjectUpdate;
import wyo.dot.protobuf.conadmin.ConAdminRoadEventApproval;
import wyo.dot.protobuf.conadmin.ConAdminRoadEventUpdate;
import wyo.dot.protobuf.conadmin.RoadEventCreated;
import wyo.dot.protobuf.conadmin.RoadEventRemoved;
import wyo.dot.protobuf.conadmin.RoadEventUpdateApproved;
import wyo.dot.protobuf.conadmin.RoadEventUpdateRejected;
import wyo.dot.protobuf.conadmin.RoadEventUpdated;

@ExtendWith(MockitoExtension.class)
class DatahubNotifierTest {

  @Mock private KafkaMsgIdSequenceService kafkaMsgIdSequenceService;
  @Mock private KafkaTemplate<String, byte[]> kafkaTemplate;
  @Mock private KafkaTopics kafkaTopics;

  @InjectMocks private DatahubNotifier roadEventKafkaNotifier;

  private final Faker faker = new Faker();

  @BeforeEach
  void setUp() {
    var conadminTopics = new KafkaTopics.ConAdminTopics();
    conadminTopics.setFieldDevice("conadmin.field_device");
    conadminTopics.setRoadEventUpdate("conadmin.road_event_update");
    conadminTopics.setRoadEventApproval("conadmin.road_event_approval");

    when(kafkaTopics.getConadmin()).thenReturn(conadminTopics);
    reset(new KafkaTemplate[] {kafkaTemplate});
  }

  @Nested
  @DisplayName("on project")
  class OnProjectTests {
    @Test
    void onProjectCreated_success_sendsKafkaNotification() throws InvalidProtocolBufferException {
      var createdProto = ProjectFixtures.buildFakeCreatedEvent();
      var event = new ProjectCreatedEvent(this.getClass(), createdProto);
      ArgumentCaptor<byte[]> messageCaptor = ArgumentCaptor.forClass(byte[].class);

      // Act
      roadEventKafkaNotifier.onProjectCreated(event);

      // Assert
      verify(kafkaTemplate, times(1))
          .send(eq(kafkaTopics.getConadmin().getProject()), any(), messageCaptor.capture());

      var actualProto = ConAdminProjectUpdate.parseFrom(messageCaptor.getValue());
      assertTrue(actualProto.hasTimestamp());
      assertTrue(actualProto.hasRequestId());
      assertTrue(actualProto.hasCreated());
      assertEquals(actualProto.getCreated(), createdProto, "Protobufs should match");
    }

    @Test
    void onProjectUpdated_success_sendsKafkaNotification() throws InvalidProtocolBufferException {
      var updatedProto = ProjectFixtures.buildFakeUpdatedEvent();
      var event = new ProjectUpdatedEvent(this.getClass(), updatedProto);
      ArgumentCaptor<byte[]> messageCaptor = ArgumentCaptor.forClass(byte[].class);

      // Act
      roadEventKafkaNotifier.onProjectUpdated(event);

      // Assert
      verify(kafkaTemplate, times(1))
          .send(eq(kafkaTopics.getConadmin().getProject()), any(), messageCaptor.capture());

      var actualProto = ConAdminProjectUpdate.parseFrom(messageCaptor.getValue());
      assertTrue(actualProto.hasTimestamp());
      assertTrue(actualProto.hasRequestId());
      assertTrue(actualProto.hasUpdated());
      assertEquals(actualProto.getUpdated(), updatedProto, "Protobufs should match");
    }

    @Test
    void onProjectDeleted_success_sendsKafkaNotification() {
      var deletedProto = ProjectFixtures.buildFakeRemovedEvent();
      var event = new ProjectDeletedEvent(this.getClass(), deletedProto);

      roadEventKafkaNotifier.onProjectDeleted(event);

      verify(kafkaTemplate)
          .send(eq(kafkaTopics.getConadmin().getProject()), any(), any(byte[].class));
    }
  }

  @Nested
  @DisplayName("on field device update")
  class OnFieldDeviceUpdatedTests {

    @Test
    void onFieldDeviceUpdated_assign_sendsKafkaNotification()
        throws InvalidProtocolBufferException {
      // Arrange
      String deviceId = faker.internet().uuid();
      long roadEventId = faker.number().randomNumber();
      UpdateFieldDevice updateFieldDevice =
          UpdateFieldDevice.newBuilder()
              .setFieldDevice(
                  FieldDevice.newBuilder().setId(deviceId).setRoadEventId(roadEventId).build())
              .build();
      FieldDeviceUpdatedEvent event =
          new FieldDeviceUpdatedEvent(this.getClass(), updateFieldDevice);

      long sequenceId = faker.number().randomNumber();
      when(kafkaMsgIdSequenceService.getNextSequenceId()).thenReturn(sequenceId);

      ArgumentCaptor<byte[]> messageCaptor = ArgumentCaptor.forClass(byte[].class);

      // Act
      roadEventKafkaNotifier.onFieldDeviceUpdated(event);

      // Assert
      verify(kafkaTemplate, times(1))
          .send(eq(kafkaTopics.getConadmin().getFieldDevice()), any(), messageCaptor.capture());

      ConAdminFieldDeviceUpdate sentMessage =
          ConAdminFieldDeviceUpdate.parseFrom(messageCaptor.getValue());

      assertEquals(sequenceId, sentMessage.getRequestId());
      assertTrue(sentMessage.hasTimestamp());
      assertTrue(sentMessage.hasUpdated());
      assertEquals(deviceId, sentMessage.getUpdated().getFieldDevice().getId());
      assertEquals(roadEventId, sentMessage.getUpdated().getFieldDevice().getRoadEventId());
    }

    @Test
    void onFieldDeviceUpdated_unassign_sendsKafkaNotificationWithNoRoadEventId()
        throws InvalidProtocolBufferException {
      // Arrange
      String deviceId = faker.internet().uuid();
      UpdateFieldDevice updateFieldDevice =
          UpdateFieldDevice.newBuilder()
              .setFieldDevice(FieldDevice.newBuilder().setId(deviceId).build())
              .build();
      FieldDeviceUpdatedEvent event =
          new FieldDeviceUpdatedEvent(this.getClass(), updateFieldDevice);

      long sequenceId = faker.number().randomNumber();
      when(kafkaMsgIdSequenceService.getNextSequenceId()).thenReturn(sequenceId);

      ArgumentCaptor<byte[]> messageCaptor = ArgumentCaptor.forClass(byte[].class);

      // Act
      roadEventKafkaNotifier.onFieldDeviceUpdated(event);

      // Assert
      verify(kafkaTemplate, times(1))
          .send(eq(kafkaTopics.getConadmin().getFieldDevice()), any(), messageCaptor.capture());

      ConAdminFieldDeviceUpdate sentMessage =
          ConAdminFieldDeviceUpdate.parseFrom(messageCaptor.getValue());

      assertEquals(sequenceId, sentMessage.getRequestId());
      assertTrue(sentMessage.hasTimestamp());
      assertTrue(sentMessage.hasUpdated());
      assertEquals(deviceId, sentMessage.getUpdated().getFieldDevice().getId());
      assertFalse(sentMessage.getUpdated().getFieldDevice().hasRoadEventId());
    }
  }

  @Nested
  @DisplayName("on rejection")
  class OnRoadEventRejectionTests {

    @Test
    void onRoadEventRejection_success_sendsKafkaNotification()
        throws InvalidProtocolBufferException {
      // Arrange
      long originalRequestId = faker.number().randomNumber();
      RoadEventUpdateRejected rejectionProto =
          RoadEventUpdateRejected.newBuilder().setOriginalRequestId(originalRequestId).build();
      RoadEventRejectionEvent event = new RoadEventRejectionEvent(this.getClass(), rejectionProto);

      long sequenceId = faker.number().randomNumber();
      when(kafkaMsgIdSequenceService.getNextSequenceId()).thenReturn(sequenceId);

      ArgumentCaptor<byte[]> messageCaptor = ArgumentCaptor.forClass(byte[].class);

      // Act
      roadEventKafkaNotifier.onRoadEventRejection(event);

      // Assert
      verify(kafkaTemplate, times(1))
          .send(
              eq(kafkaTopics.getConadmin().getRoadEventApproval()), any(), messageCaptor.capture());

      ConAdminRoadEventApproval sentMessage =
          ConAdminRoadEventApproval.parseFrom(messageCaptor.getValue());

      assertEquals(sequenceId, sentMessage.getRequestId());
      assertEquals(originalRequestId, sentMessage.getRejected().getOriginalRequestId());
      assert (sentMessage.hasTimestamp());
    }

    @Test
    void onRoadEventRejection_kafkaSendFails_logsWarningAndContinues() {
      // Arrange
      long originalRequestId = faker.number().randomNumber();
      RoadEventUpdateRejected rejectionProto =
          RoadEventUpdateRejected.newBuilder().setOriginalRequestId(originalRequestId).build();
      RoadEventRejectionEvent event = new RoadEventRejectionEvent(this.getClass(), rejectionProto);

      when(kafkaMsgIdSequenceService.getNextSequenceId()).thenReturn(faker.number().randomNumber());
      doThrow(new RuntimeException("Kafka send failed"))
          .when(kafkaTemplate)
          .send(any(String.class), any(), any(byte[].class));

      // Act
      assertDoesNotThrow(() -> roadEventKafkaNotifier.onRoadEventRejection(event));
    }
  }

  @Nested
  @DisplayName("on approval")
  class OnRoadEventApprovalTests {

    @Test
    void onNewRoadEventApproval_success_sendsKafkaNotification()
        throws InvalidProtocolBufferException {
      // Arrange
      long originalRequestId = faker.number().randomNumber();
      RoadEvent roadEvent =
          RoadEventFixtures.buildFakeRoadEvent(
              faker.number().randomNumber(), null, false, new ArrayList<>(), false);
      RoadEventUpdateApproved approvalProto =
          RoadEventUpdateApproved.newBuilder()
              .setOriginalRequestId(originalRequestId)
              .setRoadEvent(roadEvent)
              .build();

      RoadEventCreated roadEventCreated =
          RoadEventCreated.newBuilder()
              .addRoadSubEvents(
                  RoadSubEventFixtures.buildFakeRoadSubEvent(roadEvent.getId(), false))
              .setRoadEvent(roadEvent)
              .build();

      NewRoadEventApprovedEvent event =
          new NewRoadEventApprovedEvent(this.getClass(), approvalProto, roadEventCreated);

      long sequenceId = faker.number().randomNumber();
      when(kafkaMsgIdSequenceService.getNextSequenceId()).thenReturn(sequenceId);

      ArgumentCaptor<byte[]> messageCaptor = ArgumentCaptor.forClass(byte[].class);

      // Act
      roadEventKafkaNotifier.onNewRoadEventApproval(event);

      // Assert
      verify(kafkaTemplate, times(1))
          .send(
              eq(kafkaTopics.getConadmin().getRoadEventApproval()), any(), messageCaptor.capture());
      verify(kafkaTemplate, times(1))
          .send(eq(kafkaTopics.getConadmin().getRoadEventUpdate()), any(), messageCaptor.capture());

      var captured = messageCaptor.getAllValues();
      ConAdminRoadEventApproval sentApproval =
          ConAdminRoadEventApproval.parseFrom(captured.getFirst());

      assertEquals(sequenceId, sentApproval.getRequestId());
      assertEquals(originalRequestId, sentApproval.getApproved().getOriginalRequestId());
      assertTrue(sentApproval.hasTimestamp());

      var sentUpdated = ConAdminRoadEventUpdate.parseFrom(captured.getLast());
      assertEquals(sequenceId, sentUpdated.getRequestId());
      assertEquals(roadEventCreated, sentUpdated.getCreated());
      assertTrue(sentUpdated.hasTimestamp());
    }

    @Test
    void onUpdateRoadEventApproval_success_sendsKafkaNotification()
        throws InvalidProtocolBufferException {
      // Arrange
      long originalRequestId = faker.number().randomNumber();
      RoadEvent roadEvent =
          RoadEventFixtures.buildFakeRoadEvent(
              faker.number().randomNumber(), null, false, new ArrayList<>(), false);
      RoadEventUpdateApproved approvalProto =
          RoadEventUpdateApproved.newBuilder()
              .setOriginalRequestId(originalRequestId)
              .setRoadEvent(roadEvent)
              .build();

      var roadEventUpdated =
          RoadEventUpdated.newBuilder()
              .addRoadSubEvents(
                  RoadSubEventFixtures.buildFakeRoadSubEvent(roadEvent.getId(), false))
              .setRoadEvent(roadEvent)
              .build();

      var event =
          new UpdateRoadEventApprovedEvent(this.getClass(), approvalProto, roadEventUpdated);

      long sequenceId = faker.number().randomNumber();
      when(kafkaMsgIdSequenceService.getNextSequenceId()).thenReturn(sequenceId);

      ArgumentCaptor<byte[]> messageCaptor = ArgumentCaptor.forClass(byte[].class);

      // Act
      roadEventKafkaNotifier.onUpdateRoadEventApproval(event);

      // Assert
      verify(kafkaTemplate, times(1))
          .send(
              eq(kafkaTopics.getConadmin().getRoadEventApproval()), any(), messageCaptor.capture());
      verify(kafkaTemplate, times(1))
          .send(eq(kafkaTopics.getConadmin().getRoadEventUpdate()), any(), messageCaptor.capture());

      var captured = messageCaptor.getAllValues();
      ConAdminRoadEventApproval sentApproval =
          ConAdminRoadEventApproval.parseFrom(captured.getFirst());

      assertEquals(sequenceId, sentApproval.getRequestId());
      assertEquals(originalRequestId, sentApproval.getApproved().getOriginalRequestId());
      assertTrue(sentApproval.hasTimestamp());

      var sentUpdated = ConAdminRoadEventUpdate.parseFrom(captured.getLast());
      assertEquals(sequenceId, sentUpdated.getRequestId());
      assertEquals(roadEventUpdated, sentUpdated.getUpdated());
      assertTrue(sentUpdated.hasTimestamp());
    }
  }

  @Nested
  @DisplayName("on road event updates")
  class OnRoadEventUpdateTests {

    @Test
    void onUpdatedRoadEvent_success_sendsKafkaNotification() throws InvalidProtocolBufferException {
      // Arrange
      RoadEvent roadEvent =
          RoadEventFixtures.buildFakeRoadEvent(
              faker.number().randomNumber(), null, false, new ArrayList<>(), false);
      RoadEventUpdated roadEventUpdated =
          RoadEventUpdated.newBuilder()
              .addRoadSubEvents(
                  RoadSubEventFixtures.buildFakeRoadSubEvent(roadEvent.getId(), false))
              .setRoadEvent(roadEvent)
              .build();

      RoadEventUpdatedEvent event = new RoadEventUpdatedEvent(this.getClass(), roadEventUpdated);

      long sequenceId = faker.number().randomNumber();
      when(kafkaMsgIdSequenceService.getNextSequenceId()).thenReturn(sequenceId);

      ArgumentCaptor<byte[]> messageCaptor = ArgumentCaptor.forClass(byte[].class);

      // Act
      roadEventKafkaNotifier.onUpdatedRoadEvent(event);

      // Assert
      verify(kafkaTemplate, times(1))
          .send(eq(kafkaTopics.getConadmin().getRoadEventUpdate()), any(), messageCaptor.capture());

      ConAdminRoadEventUpdate sentMessage =
          ConAdminRoadEventUpdate.parseFrom(messageCaptor.getValue());

      assertEquals(sequenceId, sentMessage.getRequestId());
      assertEquals(roadEventUpdated, sentMessage.getUpdated());
      assertTrue(sentMessage.hasTimestamp());
    }

    @Test
    void onCreatedRoadEvent_success_sendsKafkaNotification() throws InvalidProtocolBufferException {
      // Arrange
      RoadEvent roadEvent =
          RoadEventFixtures.buildFakeRoadEvent(
              faker.number().randomNumber(), null, false, new ArrayList<>(), false);
      RoadEventCreated roadEventCreated =
          RoadEventCreated.newBuilder()
              .addRoadSubEvents(
                  RoadSubEventFixtures.buildFakeRoadSubEvent(roadEvent.getId(), false))
              .setRoadEvent(roadEvent)
              .build();

      RoadEventCreatedEvent event = new RoadEventCreatedEvent(this.getClass(), roadEventCreated);

      long sequenceId = faker.number().randomNumber();
      when(kafkaMsgIdSequenceService.getNextSequenceId()).thenReturn(sequenceId);

      ArgumentCaptor<byte[]> messageCaptor = ArgumentCaptor.forClass(byte[].class);

      // Act
      roadEventKafkaNotifier.onCreatedRoadEvent(event);

      // Assert
      verify(kafkaTemplate, times(1))
          .send(eq(kafkaTopics.getConadmin().getRoadEventUpdate()), any(), messageCaptor.capture());

      ConAdminRoadEventUpdate sentMessage =
          ConAdminRoadEventUpdate.parseFrom(messageCaptor.getValue());

      assertEquals(sequenceId, sentMessage.getRequestId());
      assertEquals(roadEventCreated, sentMessage.getCreated());
      assertTrue(sentMessage.hasTimestamp());
    }

    @Test
    void onDeletedRoadEvent_success_sendsKafkaNotification() throws InvalidProtocolBufferException {
      // Arrange
      long roadEventId = faker.number().randomNumber();
      RoadEventRemoved.Builder removedBuilder =
          RoadEventRemoved.newBuilder().setRoadEventId(roadEventId);

      RoadEventDeletedEvent event = new RoadEventDeletedEvent(this.getClass(), removedBuilder);

      ArgumentCaptor<byte[]> messageCaptor = ArgumentCaptor.forClass(byte[].class);

      // Act
      roadEventKafkaNotifier.onDeletedRoadEvent(event);

      // Assert
      verify(kafkaTemplate, times(1))
          .send(eq(kafkaTopics.getConadmin().getRoadEventUpdate()), any(), messageCaptor.capture());

      ConAdminRoadEventUpdate sentMessage =
          ConAdminRoadEventUpdate.parseFrom(messageCaptor.getValue());

      assertEquals(roadEventId, sentMessage.getRemoved().getRoadEventId());
      assertTrue(sentMessage.hasTimestamp());
      // Note: onDeletedRoadEvent doesn't set requestId, so we don't check for it
    }
  }
}
