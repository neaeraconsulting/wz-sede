package wyo.dot.conadmin.notification.events;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import wyo.dot.conadmin.notification.NotificationService;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotificationListener {

  private final NotificationService notificationService;

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onPendingRoadEventReview(PendingRoadEventReviewEvent event) {
    log.info(
        "Submitting task notification for pending road event review: {}",
        event.getNotification().getSubjectDetails());
    notificationService.notify(event.getNotification());
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onUnassignedFieldDevice(UnassignedFieldDeviceEvent event) {
    log.info(
        "Submitting task notification for unassigned field device: {}",
        event.getNotification().getSubjectDetails());
    notificationService.notify(event.getNotification());
  }
}
