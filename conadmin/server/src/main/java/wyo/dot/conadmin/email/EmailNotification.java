package wyo.dot.conadmin.email;

import wyo.dot.conadmin.notification_history.HistoryRecordable;

/**
 * Implemented by any notification type that is delivered via email.
 * Extends {@link HistoryRecordable} so the delivery is automatically recorded in
 * notification_history by the {@link wyo.dot.conadmin.email.service.EmailNotificationHistoryDecorator}.
 */
public interface EmailNotification extends HistoryRecordable {

  /** Builds the email message to send. */
  EmailMessage toEmailMessage();

  /** Human-readable destination label for history records (typically comma-joined recipients). */
  String getDestination();
}
