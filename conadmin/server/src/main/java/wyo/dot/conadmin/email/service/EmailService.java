package wyo.dot.conadmin.email.service;

import wyo.dot.conadmin.email.EmailNotification;

public interface EmailService {
  /**
   * Send a notification via email and record it in notification_history.
   * Overridden by {@link EmailNotificationHistoryDecorator} to add history tracking.
   */
  void notify(EmailNotification notification);
}
