package wyo.dot.conadmin.notification_history.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.notification_history.repo.NotificationHistoryDbo;
import wyo.dot.conadmin.notification_history.repo.NotificationHistoryRepository;
import wyo.dot.conadmin.notification_history.repo.NotificationTarget;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;
import wyo.dot.conadmin.util.BaseTestContainerTest;

@SpringBootTest
@Transactional
class NotificationHistoryServiceImplTest extends BaseTestContainerTest {

  @Autowired private NotificationHistoryServiceImpl service;
  @Autowired private NotificationHistoryRepository repo;

  private static final String RECORD_ID = "svc-test-road-event";
  private static final PageRequest PAGE = PageRequest.of(0, 20);

  @BeforeEach
  void setup() {
    var dbo = new NotificationHistoryDbo();
    dbo.setNotificationType(NotificationType.NEW_PENDING_ROAD_EVENT);
    dbo.setRecordType(RecordType.ROAD_EVENT);
    dbo.setRecordId(RECORD_ID);
    dbo.setTarget(NotificationTarget.TASK);
    dbo.setDestination("link");
    dbo.setCreatedAt(OffsetDateTime.now());
    dbo.setSuccessful(true);
    repo.save(dbo);
  }

  @Test
  void search_normalizesBlankRecordIdToNull() {
    // Blank recordId should be treated as null (no filter), so the seeded record is returned
    Page<?> result =
        service.search(NotificationType.NEW_PENDING_ROAD_EVENT, null, "   ", null, PAGE);
    assertTrue(result.getTotalElements() >= 1);
  }

  @Test
  void search_trimsAndMatchesNonBlankRecordId() {
    Page<NotificationHistoryGetDto> result =
        service.search(null, null, "  " + RECORD_ID + "  ", null, PAGE);
    assertEquals(1, result.getTotalElements());
    assertEquals(RECORD_ID, result.getContent().getFirst().getRecordId());
  }

  @Test
  void search_nullRecordId_returnsAllMatchingFilters() {
    Page<?> result =
        service.search(NotificationType.NEW_PENDING_ROAD_EVENT, null, null, null, PAGE);
    assertTrue(result.getTotalElements() >= 1);
  }

  @Test
  void search_noMatchingRecordId_returnsEmpty() {
    Page<?> result = service.search(null, null, "nonexistent-id", null, PAGE);
    assertEquals(0, result.getTotalElements());
  }
}
