package wyo.dot.conadmin.notification.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import wyo.dot.conadmin.notification.Notification;

@Getter
public class PendingRoadEventReviewEvent extends ApplicationEvent {
  private final Notification notification;

  public PendingRoadEventReviewEvent(Object source, Notification notification) {
    super(source);
    this.notification = notification;
  }
}
