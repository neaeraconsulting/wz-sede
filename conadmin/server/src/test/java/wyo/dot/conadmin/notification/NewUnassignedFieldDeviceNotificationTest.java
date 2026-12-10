package wyo.dot.conadmin.notification;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.notification_history.HistoryRecordable.SubRecord;
import wyo.dot.conadmin.notification_history.repo.RecordType;
import wyo.dot.conadmin.util.FieldDeviceDboFixtures;

class NewUnassignedFieldDeviceNotificationTest {

  @Test
  @DisplayName("getBody() should render without error")
  void getBody_rendersWithoutError() {
    // Arrange
    FieldDeviceDbo fieldDevice = FieldDeviceDboFixtures.buildFakeFieldDevice();
    NewUnassignedFieldDeviceNotification notification =
        new NewUnassignedFieldDeviceNotification(fieldDevice);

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
    FieldDeviceDbo fieldDevice = FieldDeviceDboFixtures.buildFakeFieldDevice();
    NewUnassignedFieldDeviceNotification notification =
        new NewUnassignedFieldDeviceNotification(fieldDevice);

    // Act
    String details = notification.getSubjectDetails();

    // Assert
    assertNotNull(details);
    assertFalse(details.isEmpty());
  }

  @Test
  @DisplayName("getNotificationSubRecords() should include device id and type")
  void getNotificationSubRecords_includesDeviceIdAndType() {
    // Arrange
    FieldDeviceDbo fieldDevice = FieldDeviceDboFixtures.buildFakeFieldDevice();
    NewUnassignedFieldDeviceNotification notification =
        new NewUnassignedFieldDeviceNotification(fieldDevice);

    // Act
    List<SubRecord> subRecords = notification.getNotificationSubRecords();

    // Assert
    assertEquals(1, subRecords.size());
    assertEquals(RecordType.DEVICE, subRecords.getFirst().recordType());
    assertEquals(fieldDevice.getId(), subRecords.getFirst().recordId());
  }
}
