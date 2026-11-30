package wyo.dot.conadmin.tim;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import wyo.dot.conadmin.internal.events.TimDeleteEvent;
import wyo.dot.conadmin.internal.events.TimSyncEvent;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;

class TimPublishingListenerTest {
  private final TimPublisher publisher = mock(TimPublisher.class);
  private final TimPublishingProperties properties = new TimPublishingProperties();
  private final TimPublishingListener listener = new TimPublishingListener(publisher, properties);

  @Test
  void skipsPublishingAndDeletionWhenDisabled() {
    listener.onTimSync(new TimSyncEvent(this, new RoadEventDbo(), null, WorkZoneType.STATIC));
    listener.onTimDelete(new TimDeleteEvent(this, List.of(1L), WorkZoneType.STATIC));
    verifyNoInteractions(publisher);
  }

  @Test
  void passesDomainDataToProviderWithoutProviderSpecificFiltering() {
    properties.setEnabled(true);
    var roadEvent = new RoadEventDbo();
    listener.onTimSync(new TimSyncEvent(this, roadEvent, null, WorkZoneType.MOVING));
    verify(publisher).publish(new TimPublication(roadEvent, null, WorkZoneType.MOVING));
  }

  @Test
  void passesApplicationIdsUnchangedForDeletion() {
    properties.setEnabled(true);
    listener.onTimDelete(new TimDeleteEvent(this, List.of(7L, 8L), WorkZoneType.STATIC));
    verify(publisher).delete(List.of(7L, 8L), WorkZoneType.STATIC);
  }

  @Test
  void isolatesProviderFailuresFromTheCommittedOperation() {
    properties.setEnabled(true);
    doThrow(new IllegalStateException("Provider unavailable")).when(publisher).publish(any());
    doThrow(new IllegalStateException("Provider unavailable"))
        .when(publisher)
        .delete(anyList(), any());
    assertDoesNotThrow(
        () ->
            listener.onTimSync(
                new TimSyncEvent(this, new RoadEventDbo(), 42, WorkZoneType.STATIC)));
    assertDoesNotThrow(
        () -> listener.onTimDelete(new TimDeleteEvent(this, List.of(1L), WorkZoneType.STATIC)));
  }
}
