package wyo.dot.conadmin.notification.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.conadmin.notification.Notification;

@Getter
public class UnassignedFieldDeviceEvent extends ApplicationEvent {
  private final Notification notification;

  public UnassignedFieldDeviceEvent(Object source, Notification notification) {
    super(source);
    this.notification = notification;
  }
}
