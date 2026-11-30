package wyo.dot.conadmin.notification_history;

import java.util.List;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;

/**
 * Implemented by any notification type that should be recorded in notification history.
 * Provides the information needed to write a history record regardless of delivery channel
 * (task, email, etc.).
 */
public interface HistoryRecordable {

  NotificationType getNotificationType();

  List<SubRecord> getNotificationSubRecords();

  record SubRecord(RecordType recordType, String recordId) {}
}
