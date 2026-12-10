package wyo.dot.conadmin.notification_history.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.notification_history.repo.NotificationHistoryRepository;
import wyo.dot.conadmin.notification_history.repo.NotificationTarget;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationHistoryServiceImpl {

  private final NotificationHistoryRepository repo;
  private final NotificationHistoryMapper mapper;

  public Page<NotificationHistoryGetDto> search(
      NotificationType notificationType,
      RecordType recordType,
      String recordId,
      NotificationTarget target,
      Pageable pageable) {

    String normalizedRecordId = (recordId == null || recordId.isBlank()) ? null : recordId.trim();

    return repo.search(notificationType, recordType, normalizedRecordId, target, pageable)
        .map(mapper::toDto);
  }
}
