package wyo.dot.conadmin.notification_history.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import lombok.Data;
import wyo.dot.conadmin.notification_history.repo.NotificationTarget;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;

@Data
@Schema(name = "NotificationHistoryGetDto", description = "A record of a notification attempt")
public class NotificationHistoryGetDto {

  @Schema(description = "Unique identifier", accessMode = Schema.AccessMode.READ_ONLY)
  private Long id;

  @Schema(description = "The type of notification that was sent")
  private NotificationType notificationType;

  @Schema(description = "The type of record this notification is associated with")
  private RecordType recordType;

  @Schema(description = "The ID of the record this notification is associated with")
  private String recordId;

  @Schema(description = "The notification delivery target")
  private NotificationTarget target;

  @Schema(description = "The destination the notification was sent to (email address or URL)")
  private String destination;

  @Schema(description = "When the notification was attempted")
  private OffsetDateTime createdAt;

  @Schema(description = "Whether the notification was delivered successfully")
  private boolean successful;

  @Schema(description = "Error message if the notification failed")
  private String errorMessage;
}
