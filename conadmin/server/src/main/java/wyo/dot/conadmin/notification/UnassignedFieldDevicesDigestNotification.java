package wyo.dot.conadmin.notification;

import java.util.List;
import lombok.RequiredArgsConstructor;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;

/**
 * Daily notification digest notification listing all unassigned field devices in the system.
 */
@RequiredArgsConstructor
public class UnassignedFieldDevicesDigestNotification implements Notification {

  private final List<FieldDeviceDbo> fieldDevices;

  @Override
  public String getSubjectDetails() {
    return String.format("UnassignedFieldDevicesDigest[count=%d]", fieldDevices.size());
  }

  @Override
  public String getResourcePath() {
    return "/#/field-devices/";
  }

  @Override
  public NotificationType getNotificationType() {
    return NotificationType.UNASSIGNED_DEVICES_DIGEST;
  }

  @Override
  public List<SubRecord> getNotificationSubRecords() {
    return fieldDevices.stream().map(d -> new SubRecord(RecordType.DEVICE, d.getId())).toList();
  }

  @Override
  public String getBody() {
    StringBuilder html = new StringBuilder();

    html.append("<h3>ConAdmin Notice: Unassigned Field Devices</h3>");
    html.append("<p>The following ")
        .append(fieldDevices.size())
        .append(" field device(s) are not assigned to any project or road event.</p>");

    html.append("<ul>");
    for (FieldDeviceDbo device : fieldDevices) {
      html.append("<li>")
          .append("<strong>")
          .append(device.getName())
          .append("</strong>")
          .append(" &dash; ")
          .append(device.getMake())
          .append(" ")
          .append(device.getModel())
          .append(", S/N: ")
          .append(device.getSerialNumber())
          .append("</li>");
    }
    html.append("</ul>");
    html.append(
        "<p><strong>Action Required</strong>: Please review these devices and assign each to the most relevant Project or Road Event.</p>");

    return html.toString();
  }
}
