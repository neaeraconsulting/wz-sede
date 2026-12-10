package wyo.dot.conadmin.tim;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import wyo.dot.conadmin.internal.events.TimDeleteEvent;
import wyo.dot.conadmin.internal.events.TimSyncEvent;

/** Forwards committed lifecycle changes to an optional TIM publisher. */
@Component
@Slf4j
@RequiredArgsConstructor
public class TimPublishingListener {
  private final TimPublisher publisher;
  private final TimPublishingProperties properties;

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onTimSync(TimSyncEvent event) {
    if (!properties.isEnabled()) return;
    try {
      publisher.publish(
          new TimPublication(event.getRoadEvent(), event.getProjectKey(), event.getWorkZoneType()));
    } catch (Exception e) {
      log.error("TIM publisher failed to process a road-event update", e);
    }
  }

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onTimDelete(TimDeleteEvent event) {
    if (!properties.isEnabled()) return;
    try {
      publisher.delete(event.getSubEventIds(), event.getWorkZoneType());
    } catch (Exception e) {
      log.error("TIM publisher failed to process sub-event removal", e);
    }
  }
}
