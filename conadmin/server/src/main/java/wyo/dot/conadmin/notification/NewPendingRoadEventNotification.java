package wyo.dot.conadmin.notification;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;
import wyo.dot.protobuf.DataHubRoadEventUpdate;
import wyo.dot.protobuf.RoadEvent;

/**
 * Notification for pending road events received from the Datahub.
 * This includes both previously unknown road events and updates to existing ones.
 */
@Slf4j
@RequiredArgsConstructor
public class NewPendingRoadEventNotification implements Notification {

  private final DataHubRoadEventUpdate update;

  @Override
  public String getSubjectDetails() {
    RoadEvent roadEvent = extractRoadEvent(update);
    String name = roadEvent.getName();

    StringBuilder details = new StringBuilder("PendingRoadEvent[");
    if (!name.isEmpty()) {
      details.append(", name='").append(name).append("'");
    }

    details.append("]");
    return details.toString();
  }

  @Override
  public String getBody() {
    RoadEvent roadEvent = extractRoadEvent(update);

    StringBuilder html = new StringBuilder();
    html.append("<h3>ConAdmin Review Required: ")
        .append(determineUpdateType(update))
        .append("</h3>");
    html.append("<p>A road event requires review in ConAdmin.</p>");
    html.append("<h4>Details</h4>");
    html.append("<ul>");

    String name = roadEvent.getName();
    if (!name.isEmpty()) {
      html.append("<li><strong>Name</strong>: ").append(name).append("</li>");
    }

    String description = roadEvent.getDescription();
    if (!description.isEmpty()) {
      html.append("<li><strong>Description</strong>: ").append(description).append("</li>");
    }

    if (roadEvent.hasStartDate()) {
      html.append("<li><strong>Start Date</strong>: ")
          .append(NotificationDateFormatter.formatTimestamp(roadEvent.getStartDate()))
          .append("</li>");
    }

    if (roadEvent.hasEndDate()) {
      html.append("<li><strong>End Date</strong>: ")
          .append(NotificationDateFormatter.formatTimestamp(roadEvent.getEndDate()))
          .append("</li>");
    }

    if (roadEvent.getAreaType() != wyo.dot.protobuf.WorkZoneType.WORK_ZONE_TYPE_UNKNOWN) {
      html.append("<li><strong>Work Zone</strong>: ")
          .append(roadEvent.getAreaType().name())
          .append("</li>");
    }

    html.append("</ul>");
    html.append("<p><strong>Action Required</strong>: Review Road Event in ConAdmin</p>");

    return html.toString();
  }

  private RoadEvent extractRoadEvent(DataHubRoadEventUpdate update) {
    if (update.hasCreated()) {
      return update.getCreated().getRoadEvent();
    } else if (update.hasUpdated()) {
      return update.getUpdated().getRoadEvent();
    } else {
      throw new IllegalArgumentException(
          "Invalid DataHubRoadEventUpdate: neither created nor updated");
    }
  }

  private String determineUpdateType(DataHubRoadEventUpdate update) {
    if (update.hasCreated()) {
      return "New Road Event";
    } else if (update.hasUpdated()) {
      return "Update to Existing Road Event";
    } else {
      throw new IllegalArgumentException(
          "Invalid DataHubRoadEventUpdate: neither created nor updated");
    }
  }

  @Override
  public NotificationType getNotificationType() {
    return NotificationType.NEW_PENDING_ROAD_EVENT;
  }

  @Override
  public List<SubRecord> getNotificationSubRecords() {
    return List.of(
        new SubRecord(RecordType.ROAD_EVENT, String.valueOf(extractRoadEvent(update).getId())));
  }

  @Override
  public String getResourcePath() {
    return "/#/pending-road-events";
  }
}
