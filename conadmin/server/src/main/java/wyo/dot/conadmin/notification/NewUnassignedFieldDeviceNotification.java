package wyo.dot.conadmin.notification;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;

/**
 * Notification for new unassigned field devices detected in ConAdmin.
 */
@Slf4j
@RequiredArgsConstructor
public class NewUnassignedFieldDeviceNotification implements Notification {

  private final FieldDeviceDbo fieldDevice;

  @Override
  public String getSubjectDetails() {
    return String.format(
        "UnassignedFieldDevice[id='%s', name='%s']", fieldDevice.getId(), fieldDevice.getName());
  }

  @Override
  public String getResourcePath() {
    return "/#/field-devices/";
  }

  @Override
  public String getBody() {
    StringBuilder html = new StringBuilder();

    html.append("<h3>ConAdmin Action Required: Unassigned Field Device</h3>");
    html.append(
        "<p>A field device has been detected that is not assigned to any project or road event.</p>");

    html.append("<h4>Device Details</h4>");
    html.append("<ul>");
    html.append("<li><strong>Name</strong>: ").append(fieldDevice.getName()).append("</li>");
    html.append("<li><strong>Serial Number</strong>: ")
        .append(fieldDevice.getSerialNumber())
        .append("</li>");
    html.append("<li><strong>Make</strong>: ").append(fieldDevice.getMake()).append("</li>");
    html.append("<li><strong>Model</strong>: ").append(fieldDevice.getModel()).append("</li>");

    if (fieldDevice.getFirmwareVersion() != null && !fieldDevice.getFirmwareVersion().isEmpty()) {
      html.append("<li><strong>Firmware Version</strong>: ")
          .append(fieldDevice.getFirmwareVersion())
          .append("</li>");
    }

    html.append("</ul>");
    html.append(
        "<p><strong>Action Required</strong>: Please review this device and assign it to the most relevant Project or Road Event.</p>");

    return html.toString();
  }

  @Override
  public NotificationType getNotificationType() {
    return NotificationType.NEW_UNASSIGNED_DEVICE;
  }

  @Override
  public List<SubRecord> getNotificationSubRecords() {
    return List.of(new SubRecord(RecordType.DEVICE, fieldDevice.getId()));
  }
}
