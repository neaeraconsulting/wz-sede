package wyo.dot.conadmin.internal.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.protobuf.UpdateFieldDevice;

@Getter
public class FieldDeviceUpdatedEvent extends ApplicationEvent {
  private final UpdateFieldDevice updated;

  public FieldDeviceUpdatedEvent(Object source, UpdateFieldDevice updated) {
    super(source);
    this.updated = updated;
  }
}
