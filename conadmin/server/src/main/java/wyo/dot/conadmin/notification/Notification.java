package wyo.dot.conadmin.notification;

import wyo.dot.conadmin.notification_history.HistoryRecordable;

/** A provider-neutral notification associated with an application resource. */
public interface Notification extends HistoryRecordable {
  String getSubjectDetails();

  String getBody();

  String getResourcePath();
}
