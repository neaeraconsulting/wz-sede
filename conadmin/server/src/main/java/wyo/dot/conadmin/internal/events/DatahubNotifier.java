package wyo.dot.conadmin.internal.events;

import com.google.protobuf.Timestamp;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import wyo.dot.conadmin.kafka.KafkaMsgIdSequenceService;
import wyo.dot.conadmin.kafka.KafkaTopics;
import wyo.dot.protobuf.conadmin.ConAdminFieldDeviceUpdate;
import wyo.dot.protobuf.conadmin.ConAdminProjectUpdate;
import wyo.dot.protobuf.conadmin.ConAdminRoadEventApproval;
import wyo.dot.protobuf.conadmin.ConAdminRoadEventUpdate;

@Component
@Slf4j
@RequiredArgsConstructor
public class DatahubNotifier {
  private final KafkaMsgIdSequenceService kafkaMsgIdSequenceService;
  private final KafkaTemplate<String, byte[]> kafkaTemplate;
  private final KafkaTopics kafkaTopics;

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onProjectCreated(ProjectCreatedEvent event) {
    log.info("Received project created event: {}", event);

    var idempotencyKey = kafkaMsgIdSequenceService.getNextSequenceId();
    var conadminProjectUpdate = ConAdminProjectUpdate.newBuilder();
    conadminProjectUpdate.setRequestId(idempotencyKey);
    conadminProjectUpdate.setCreated(event.getProjectCreated());
    conadminProjectUpdate.setTimestamp(
        getTimestampProto(Instant.ofEpochMilli(event.getTimestamp())));

    kafkaTemplate.send(
        kafkaTopics.getConadmin().getProject(),
        UUID.randomUUID().toString(),
        conadminProjectUpdate.build().toByteArray());

    log.debug(
        "Sent project created event for project: {}",
        event.getProjectCreated().getProject().getId());
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onProjectUpdated(ProjectUpdatedEvent event) {
    log.info("Received project updated event: {}", event);
    var idempotencyKey = kafkaMsgIdSequenceService.getNextSequenceId();
    var conadminProjectUpdate = ConAdminProjectUpdate.newBuilder();
    conadminProjectUpdate.setRequestId(idempotencyKey);
    conadminProjectUpdate.setUpdated(event.getProjectUpdated());
    conadminProjectUpdate.setTimestamp(
        getTimestampProto(Instant.ofEpochMilli(event.getTimestamp())));

    kafkaTemplate.send(
        kafkaTopics.getConadmin().getProject(),
        UUID.randomUUID().toString(),
        conadminProjectUpdate.build().toByteArray());

    log.debug(
        "Sent project updated event for project: {}",
        event.getProjectUpdated().getProject().getId());
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onProjectDeleted(ProjectDeletedEvent event) {
    log.info("Received project deleted event: {}", event);
    var idempotencyKey = kafkaMsgIdSequenceService.getNextSequenceId();
    var conadminProjectUpdate = ConAdminProjectUpdate.newBuilder();
    conadminProjectUpdate.setRequestId(idempotencyKey);
    conadminProjectUpdate.setTimestamp(
        getTimestampProto(Instant.ofEpochMilli(event.getTimestamp())));
    conadminProjectUpdate.setRemoved(event.getDeletedProto());

    kafkaTemplate.send(
        kafkaTopics.getConadmin().getProject(),
        UUID.randomUUID().toString(),
        conadminProjectUpdate.build().toByteArray());

    log.debug("Sent project deleted event for project: {}", event.getDeletedProto().getProjectId());
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onFieldDeviceUpdated(FieldDeviceUpdatedEvent event) {
    log.info(
        "Transaction committed, sending field device updated notification to DataHub for device id {}",
        event.getUpdated().getFieldDevice().getId());
    var update =
        ConAdminFieldDeviceUpdate.newBuilder()
            .setRequestId(kafkaMsgIdSequenceService.getNextSequenceId())
            .setTimestamp(getTimestampProto(Instant.ofEpochMilli(event.getTimestamp())))
            .setUpdated(event.getUpdated())
            .build();
    kafkaTemplate.send(
        kafkaTopics.getConadmin().getFieldDevice(),
        UUID.randomUUID().toString(),
        update.toByteArray());
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onRoadEventRejection(RoadEventRejectionEvent event) {
    var rejection = event.getRejected();
    log.info(
        "Transaction committed, sending rejection notification to DataHub for request ID: {}",
        rejection.getOriginalRequestId());
    try {
      var timestampProto = getTimestampProto(Instant.ofEpochMilli(event.getTimestamp()));
      ConAdminRoadEventApproval rejectionEvent =
          ConAdminRoadEventApproval.newBuilder()
              .setRequestId(kafkaMsgIdSequenceService.getNextSequenceId())
              .setTimestamp(timestampProto)
              .setRejected(rejection)
              .build();

      kafkaTemplate.send(
          kafkaTopics.getConadmin().getRoadEventApproval(),
          UUID.randomUUID().toString(),
          rejectionEvent.toByteArray());
      log.info(
          "Sent rejection notification to DataHub for request ID: {}",
          rejection.getOriginalRequestId());
    } catch (Exception e) {
      log.warn(
          "Failed to send rejection notification to DataHub for request ID {}: {}",
          rejection.getOriginalRequestId(),
          e.getMessage(),
          e);
    }
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onNewRoadEventApproval(NewRoadEventApprovedEvent event) {
    log.info(
        "Transaction committed, sending road event approval notification to DataHub for original request id {}",
        event.getApproval().getOriginalRequestId());
    var timestampProto = getTimestampProto(Instant.ofEpochMilli(event.getTimestamp()));

    try {
      sendApproval(event, timestampProto);

      var roadEventUpdate =
          ConAdminRoadEventUpdate.newBuilder()
              .setRequestId(kafkaMsgIdSequenceService.getNextSequenceId())
              .setTimestamp(timestampProto)
              .setCreated(event.getApprovedCreatedState());

      sendRoadEventUpdate(roadEventUpdate.build());
    } catch (Exception e) {
      log.error(
          "Failed to send approval notification to DataHub for request ID {}: {}",
          event.getApproval().getOriginalRequestId(),
          e.getMessage(),
          e);
    }
  }

  private void sendApproval(RoadEventApprovalEvent event, Timestamp timestampProto) {
    var approval = event.getApproval();
    log.info(
        "Transaction committed, sending approval notification for road event {} (original request ID: {})",
        approval.getRoadEvent().getId(),
        approval.getOriginalRequestId());

    ConAdminRoadEventApproval approvalEvent =
        ConAdminRoadEventApproval.newBuilder()
            .setRequestId(kafkaMsgIdSequenceService.getNextSequenceId())
            .setTimestamp(timestampProto)
            .setApproved(approval)
            .build();

    kafkaTemplate.send(
        kafkaTopics.getConadmin().getRoadEventApproval(),
        UUID.randomUUID().toString(),
        approvalEvent.toByteArray());
    log.info(
        "Sent approval notification to DataHub for request ID: {}",
        approval.getOriginalRequestId());
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onUpdateRoadEventApproval(UpdateRoadEventApprovedEvent event) {
    log.info(
        "Transaction committed, sending road event update approval notification to DataHub for original request id {}",
        event.getApproval().getOriginalRequestId());
    var timestampProto = getTimestampProto(Instant.ofEpochMilli(event.getTimestamp()));

    try {
      sendApproval(event, timestampProto);

      var roadEventUpdate =
          ConAdminRoadEventUpdate.newBuilder()
              .setRequestId(kafkaMsgIdSequenceService.getNextSequenceId())
              .setTimestamp(timestampProto)
              .setUpdated(event.getApprovedUpdatedState());

      sendRoadEventUpdate(roadEventUpdate.build());
    } catch (Exception e) {
      log.error(
          "Failed to send approval notification to DataHub for request ID {}: {}",
          event.getApproval().getOriginalRequestId(),
          e.getMessage(),
          e);
    }
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onUpdatedRoadEvent(RoadEventUpdatedEvent event) {
    log.info(
        "Transaction committed, sending road event updated notification to DataHub for road event id {}",
        event.getUpdated().getRoadEvent().getId());
    var timestampProto = getTimestampProto(Instant.ofEpochMilli(event.getTimestamp()));

    try {
      var roadEventUpdate =
          ConAdminRoadEventUpdate.newBuilder()
              .setRequestId(kafkaMsgIdSequenceService.getNextSequenceId())
              .setTimestamp(timestampProto)
              .setUpdated(event.getUpdated());

      sendRoadEventUpdate(roadEventUpdate.build());
    } catch (Exception e) {
      log.error(
          "Failed to send road event update notification to Datahub for road event ID {}: {}",
          event.getUpdated().getRoadEvent().getId(),
          e.getMessage());
    }
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onCreatedRoadEvent(RoadEventCreatedEvent event) {
    log.info(
        "Transaction committed, sending road event created notification to DataHub for road event id {}",
        event.getCreated().getRoadEvent().getId());
    var timestampProto = getTimestampProto(Instant.ofEpochMilli(event.getTimestamp()));

    try {
      var roadEventUpdate =
          ConAdminRoadEventUpdate.newBuilder()
              .setRequestId(kafkaMsgIdSequenceService.getNextSequenceId())
              .setTimestamp(timestampProto)
              .setCreated(event.getCreated());

      sendRoadEventUpdate(roadEventUpdate.build());
    } catch (Exception e) {
      log.error(
          "Failed to send road event created notification to Datahub for road event ID {}: {}",
          event.getCreated().getRoadEvent().getId(),
          e.getMessage());
    }
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onDeletedRoadEvent(RoadEventDeletedEvent event) {
    log.info(
        "Transaction committed, sending notification to datahub for road event id {}",
        event.getRemoved().getRoadEventId());
    var timestampProto = getTimestampProto(Instant.ofEpochMilli(event.getTimestamp()));

    var removedRoadEvent =
        ConAdminRoadEventUpdate.newBuilder()
            .setRequestId(kafkaMsgIdSequenceService.getNextSequenceId())
            .setTimestamp(timestampProto)
            .setRemoved(event.getRemoved());

    kafkaTemplate.send(
        kafkaTopics.getConadmin().getRoadEventUpdate(),
        UUID.randomUUID().toString(),
        removedRoadEvent.build().toByteArray());
  }

  private void sendRoadEventUpdate(ConAdminRoadEventUpdate roadEventUpdate) {
    kafkaTemplate.send(
        kafkaTopics.getConadmin().getRoadEventUpdate(),
        UUID.randomUUID().toString(),
        roadEventUpdate.toByteArray());
  }

  private static Timestamp getTimestampProto(Instant now) {
    return Timestamp.newBuilder().setNanos(now.getNano()).setSeconds(now.getEpochSecond()).build();
  }
}
