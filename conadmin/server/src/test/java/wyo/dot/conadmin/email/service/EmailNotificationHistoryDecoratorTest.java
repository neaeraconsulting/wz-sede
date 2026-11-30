package wyo.dot.conadmin.email.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.email.EmailNotification;
import wyo.dot.conadmin.notification_history.HistoryRecordable.SubRecord;
import wyo.dot.conadmin.notification_history.repo.NotificationHistoryDbo;
import wyo.dot.conadmin.notification_history.repo.NotificationHistoryRepository;
import wyo.dot.conadmin.notification_history.repo.NotificationTarget;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;
import wyo.dot.conadmin.util.BaseTestContainerTest;

@SpringBootTest
@Transactional
class EmailNotificationHistoryDecoratorTest extends BaseTestContainerTest {

  @Autowired private NotificationHistoryRepository repo;

  @Mock private EmailService service;
  @Mock private EmailNotification notification;

  private EmailNotificationHistoryDecorator decorator;

  @BeforeEach
  void setup() {
    decorator = new EmailNotificationHistoryDecorator(service, repo);
    decorator = new EmailNotificationHistoryDecorator(service, repo);

    when(notification.getNotificationType()).thenReturn(NotificationType.PROJECT_START_MILESTONE);
    when(notification.getDestination()).thenReturn("recipient@test.com");
    when(notification.getNotificationSubRecords())
        .thenReturn(List.of(new SubRecord(RecordType.PROJECT, "42")));
  }

  private List<NotificationHistoryDbo> findSaved(NotificationType type, String recordId) {
    return repo.search(type, null, recordId, null, Pageable.unpaged()).getContent();
  }

  @Test
  void notify_success_savesSuccessfulRecord() {
    decorator.notify(notification);

    List<NotificationHistoryDbo> saved = findSaved(NotificationType.PROJECT_START_MILESTONE, "42");
    assertEquals(1, saved.size());

    NotificationHistoryDbo record = saved.getFirst();
    assertTrue(record.isSuccessful());
    assertNull(record.getErrorMessage());
    assertEquals(NotificationType.PROJECT_START_MILESTONE, record.getNotificationType());
    assertEquals(RecordType.PROJECT, record.getRecordType());
    assertEquals("42", record.getRecordId());
    assertEquals(NotificationTarget.EMAIL, record.getTarget());
    assertEquals("recipient@test.com", record.getDestination());
  }

  @Test
  void notify_failure_recordsErrorAndRethrows() {
    RuntimeException cause = new RuntimeException("SMTP error");
    doThrow(cause).when(service).notify(notification);

    RuntimeException thrown =
        assertThrows(RuntimeException.class, () -> decorator.notify(notification));
    assertSame(cause, thrown);

    List<NotificationHistoryDbo> saved = findSaved(NotificationType.PROJECT_START_MILESTONE, "42");
    assertEquals(1, saved.size());

    NotificationHistoryDbo record = saved.getFirst();
    assertFalse(record.isSuccessful());
    assertEquals("SMTP error", record.getErrorMessage());
  }

  @Test
  void notify_multipleSubRecords_savesOneRecordEach() {
    when(notification.getNotificationType()).thenReturn(NotificationType.PROJECT_END_MILESTONE);
    when(notification.getNotificationSubRecords())
        .thenReturn(
            List.of(
                new SubRecord(RecordType.PROJECT, "10"), new SubRecord(RecordType.PROJECT, "11")));

    decorator.notify(notification);

    List<NotificationHistoryDbo> saved = findSaved(NotificationType.PROJECT_END_MILESTONE, null);
    assertEquals(2, saved.size());
    assertTrue(saved.stream().allMatch(NotificationHistoryDbo::isSuccessful));
  }

  @Test
  void notify_repoSaveFailure_doesNotMaskOriginalException() {
    // Use an all-mock decorator to simulate repo failure without affecting the real DB.
    NotificationHistoryRepository mockRepo = mock(NotificationHistoryRepository.class);
    EmailNotificationHistoryDecorator isolatedDecorator =
        new EmailNotificationHistoryDecorator(service, mockRepo);

    RuntimeException emailEx = new RuntimeException("SMTP error");
    doThrow(emailEx).when(service).notify(notification);
    doThrow(new RuntimeException("DB down")).when(mockRepo).saveAll(any());

    RuntimeException thrown =
        assertThrows(RuntimeException.class, () -> isolatedDecorator.notify(notification));

    // The original email exception must propagate, not the repo exception.
    assertSame(emailEx, thrown);
  }
}
