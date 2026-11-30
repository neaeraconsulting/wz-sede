package wyo.dot.conadmin.notification;

/** Extension point for application-specific notification delivery. */
public interface NotificationService {
  void notify(Notification notification);
}
