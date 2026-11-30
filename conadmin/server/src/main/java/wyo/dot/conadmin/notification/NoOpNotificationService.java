package wyo.dot.conadmin.notification;

/** Default implementation for installations without a notification provider. */
public class NoOpNotificationService implements NotificationService {
  @Override
  public void notify(Notification notification) {
    // Delivery is deliberately disabled. No delivery history is recorded.
  }
}
