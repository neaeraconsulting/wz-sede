package wyo.dot.conadmin.notification;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import wyo.dot.conadmin.notification_history.HistoryRecordable.SubRecord;
import wyo.dot.conadmin.notification_history.repo.RecordType;
import wyo.dot.conadmin.util.RoadEventFixtures;
import wyo.dot.protobuf.DataHubRoadEventUpdate;

class NewPendingRoadEventNotificationTest {

  @Test
  @DisplayName("getBody() should render without error")
  void getBody_rendersWithoutError() {
    // Arrange
    DataHubRoadEventUpdate update =
        RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(123L, new ArrayList<>());
    NewPendingRoadEventNotification notification = new NewPendingRoadEventNotification(update);

    // Act
    String body = notification.getBody();

    // Assert
    assertNotNull(body);
    assertNotNull(body);
    assertNotNull(notification.getResourcePath());
  }

  @Test
  @DisplayName("getSubjectDetails() should render without error")
  void getSubjectDetails_rendersWithoutError() {
    // Arrange
    DataHubRoadEventUpdate update =
        RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(123L, new ArrayList<>());
    NewPendingRoadEventNotification notification = new NewPendingRoadEventNotification(update);

    // Act
    String details = notification.getSubjectDetails();

    // Assert
    assertNotNull(details);
    assertFalse(details.isEmpty());
  }

  @Test
  @DisplayName("getNotificationSubRecords() should include road event id and type")
  void getNotificationSubRecords_includesRoadEventIdAndType() {
    // Arrange
    long roadEventId = 123L;
    DataHubRoadEventUpdate update =
        RoadEventFixtures.buildDataHubRoadEventUpdateRoadSubEvents(roadEventId, new ArrayList<>());
    NewPendingRoadEventNotification notification = new NewPendingRoadEventNotification(update);

    // Act
    List<SubRecord> subRecords = notification.getNotificationSubRecords();

    // Assert
    assertEquals(1, subRecords.size());
    assertEquals(RecordType.ROAD_EVENT, subRecords.get(0).recordType());
    assertEquals(String.valueOf(roadEventId), subRecords.get(0).recordId());
  }
}
