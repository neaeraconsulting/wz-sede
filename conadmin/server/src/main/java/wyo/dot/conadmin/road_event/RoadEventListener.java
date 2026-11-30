package wyo.dot.conadmin.road_event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import wyo.dot.conadmin.road_event.service.RoadEventService;
import wyo.dot.protobuf.DataHubRoadEventUpdate;

@Slf4j
@Component
@RequiredArgsConstructor
public class RoadEventListener {

  private final RoadEventService service;

  @KafkaListener(
      topics = "${kafka.topics.datahub.work-zone}",
      containerFactory = "kafkaListenerContainerFactory")
  public void listen(
      @Payload byte[] message,
      @Header(KafkaHeaders.RECEIVED_KEY) String key,
      @Header(KafkaHeaders.OFFSET) long offset,
      Acknowledgment acknowledgment) {
    try {
      var dataHubRoadEventUpdate = DataHubRoadEventUpdate.parseFrom(message);
      switch (dataHubRoadEventUpdate.getTypeCase()) {
        case CREATED, UPDATED -> service.addPendingRoadEvent(dataHubRoadEventUpdate);
        case TYPE_NOT_SET ->
            log.warn(
                "Message with key {} and offset {} received with no type set. Ignoring.",
                key,
                offset);
      }
    } catch (Exception e) {
      // TODO: Once Dead Letter topic is configured, move this case over into the DLT
      log.warn(
          "Message with key {} and offset {} received with invalid message: {}",
          key,
          offset,
          e.getMessage());
      // TODO: publish a REJECT message to indicate a bad state?
    } finally {
      acknowledgment.acknowledge();
    }
  }
}
