package wyo.dot.conadmin.notification_history;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import wyo.dot.conadmin.notification_history.repo.NotificationTarget;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;
import wyo.dot.conadmin.notification_history.service.NotificationHistoryGetDto;
import wyo.dot.conadmin.notification_history.service.NotificationHistoryServiceImpl;

@RestController
@RequestMapping("/api/notification-history")
@RequiredArgsConstructor
public class NotificationHistoryController {

  private final NotificationHistoryServiceImpl service;

  @GetMapping
  @Operation(
      summary = "List notification history",
      description =
          "Returns a paginated list of notification history records. Optionally filter by"
              + " notification type, record ID, or target.",
      operationId = "listNotificationHistory")
  public Page<NotificationHistoryGetDto> list(
      @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
          Pageable pageable,
      @RequestParam(required = false) NotificationType notificationType,
      @RequestParam(required = false) RecordType recordType,
      @RequestParam(required = false) String recordId,
      @RequestParam(required = false) NotificationTarget target) {
    return service.search(notificationType, recordType, recordId, target, pageable);
  }
}
