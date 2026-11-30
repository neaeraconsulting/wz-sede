package wyo.dot.conadmin.notification;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.notification_history.HistoryRecordable.SubRecord;
import wyo.dot.conadmin.notification_history.repo.RecordType;
import wyo.dot.conadmin.util.FieldDeviceDboFixtures;

class UnassignedFieldDevicesDigestNotificationTest {

  @Test
  @DisplayName("getBody() should include all device names in description")
  void getBody_includesAllDevices() {
    FieldDeviceDbo device1 = FieldDeviceDboFixtures.buildFakeFieldDevice();
    FieldDeviceDbo device2 = FieldDeviceDboFixtures.buildFakeFieldDevice();
    var notification = new UnassignedFieldDevicesDigestNotification(List.of(device1, device2));

    String body = notification.getBody();

    assertNotNull(body);
    assertTrue(body.contains(device1.getName()));
    assertTrue(body.contains(device2.getName()));
  }

  @Test
  @DisplayName("getSubjectDetails() should include device count")
  void getSubjectDetails_includesCount() {
    FieldDeviceDbo device = FieldDeviceDboFixtures.buildFakeFieldDevice();
    var notification = new UnassignedFieldDevicesDigestNotification(List.of(device));

    String details = notification.getSubjectDetails();

    assertTrue(details.contains("1"));
  }

  @Test
  @DisplayName("getNotificationSubRecords() should include one record per device with id and type")
  void getNotificationSubRecords_includesAllDeviceIdsAndTypes() {
    FieldDeviceDbo device1 = FieldDeviceDboFixtures.buildFakeFieldDevice();
    FieldDeviceDbo device2 = FieldDeviceDboFixtures.buildFakeFieldDevice();
    var notification = new UnassignedFieldDevicesDigestNotification(List.of(device1, device2));

    List<SubRecord> subRecords = notification.getNotificationSubRecords();

    assertEquals(2, subRecords.size());
    assertTrue(subRecords.stream().allMatch(r -> r.recordType() == RecordType.DEVICE));
    assertTrue(subRecords.stream().anyMatch(r -> device1.getId().equals(r.recordId())));
    assertTrue(subRecords.stream().anyMatch(r -> device2.getId().equals(r.recordId())));
  }
}
