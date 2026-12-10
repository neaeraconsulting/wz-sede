package wyo.dot.conadmin.email.service;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import wyo.dot.conadmin.email.EmailNotification;
import wyo.dot.conadmin.notification_history.HistoryRecordable.SubRecord;
import wyo.dot.conadmin.notification_history.repo.NotificationHistoryDbo;
import wyo.dot.conadmin.notification_history.repo.NotificationHistoryRepository;
import wyo.dot.conadmin.notification_history.repo.NotificationTarget;

/**
 * Wraps an {@link EmailService} and records every {@link #notify} attempt to
 * notification_history, regardless of success or failure.
 */
@Slf4j
@RequiredArgsConstructor
public class EmailNotificationHistoryDecorator implements EmailService {

  private final EmailService delegate;
  private final NotificationHistoryRepository repo;

  @Override
  public void notify(EmailNotification notification) {
    OffsetDateTime now = OffsetDateTime.now();
    List<SubRecord> subRecords = notification.getNotificationSubRecords();

    List<NotificationHistoryDbo> records =
        subRecords.stream()
            .map(
                sub -> {
                  var h = new NotificationHistoryDbo();
                  h.setNotificationType(notification.getNotificationType());
                  h.setRecordType(sub.recordType());
                  h.setRecordId(sub.recordId());
                  h.setTarget(NotificationTarget.EMAIL);
                  h.setDestination(notification.getDestination());
                  h.setCreatedAt(now);
                  h.setSuccessful(false);
                  return h;
                })
            .toList();

    try {
      delegate.notify(notification);
      records.forEach(h -> h.setSuccessful(true));
    } catch (Exception e) {
      log.error("Email notification failed for {}", notification.getDestination(), e);
      records.forEach(h -> h.setErrorMessage(e.getMessage()));
      throw e;
    } finally {
      try {
        repo.saveAll(records);
      } catch (Exception saveEx) {
        log.error(
            "Failed to persist notification history for {}", notification.getDestination(), saveEx);
      }
    }
  }
}
