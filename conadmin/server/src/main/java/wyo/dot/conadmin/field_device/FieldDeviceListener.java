package wyo.dot.conadmin.field_device;

import com.google.protobuf.InvalidProtocolBufferException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import wyo.dot.protobuf.DataHubFieldDeviceUpdate;

@Slf4j
@Component
@RequiredArgsConstructor
public class FieldDeviceListener {

  private final FieldDeviceService service;

  @KafkaListener(
      topics = "${kafka.topics.datahub.field-device}",
      containerFactory = "kafkaListenerContainerFactory")
  public void listen(
      @Payload byte[] message,
      @Header(KafkaHeaders.RECEIVED_KEY) String key,
      @Header(KafkaHeaders.OFFSET) long offset,
      Acknowledgment acknowledgment) {
    try {
      var dataHubFieldDeviceUpdate = DataHubFieldDeviceUpdate.parseFrom(message);
      switch (dataHubFieldDeviceUpdate.getTypeCase()) {
        case CREATED ->
            service.addDevice(
                dataHubFieldDeviceUpdate.getCreated(),
                String.valueOf(dataHubFieldDeviceUpdate.getRequestId()));
        case UPDATED ->
            service.updateDevice(
                dataHubFieldDeviceUpdate.getUpdated(),
                String.valueOf(dataHubFieldDeviceUpdate.getRequestId()));
        case TYPE_NOT_SET ->
            log.warn(
                "Message with key {} and offset {} received with no type set. Ignoring.",
                key,
                offset);
      }
    } catch (InvalidProtocolBufferException e) {
      log.warn(
          "Message with key {} and offset {} received with invalid protobuf format: {}",
          key,
          offset,
          e.getMessage());
    } catch (Exception e) {
      // TODO: Once Dead Letter topic is configured, move this case over into the DLT
      log.error(
          "Message with key {} and offset {} received with invalid message. {}",
          key,
          offset,
          e.getMessage());
    } finally {
      acknowledgment.acknowledge();
    }
  }
}
