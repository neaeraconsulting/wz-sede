package wyo.dot.conadmin.notification_history;

import static org.junit.jupiter.api.Assertions.*;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.web.reactive.server.WebTestClient;
import wyo.dot.conadmin.notification_history.repo.NotificationHistoryDbo;
import wyo.dot.conadmin.notification_history.repo.NotificationHistoryRepository;
import wyo.dot.conadmin.notification_history.repo.NotificationTarget;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;
import wyo.dot.conadmin.notification_history.service.NotificationHistoryGetDto;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.TestPageImpl;

/**
 * Extends {@link BaseTestContainerTest} for its per-test truncation. Without it these records
 * accumulate in the reused Testcontainers database and the exact-count assertion below drifts
 * upwards on every run of the suite.
 *
 * <p>Re-declares {@code @SpringBootTest} because {@link WebTestClient} needs a real port; this
 * overrides the base class's {@code WebEnvironment.NONE}.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NotificationHistoryControllerTest extends BaseTestContainerTest {

  @Autowired private WebTestClient webTestClient;
  @Autowired private NotificationHistoryRepository repo;

  private static final String BASE_URL = "/api/notification-history";

  private void saveRecord(NotificationType type, RecordType recordType, String recordId) {
    var dbo = new NotificationHistoryDbo();
    dbo.setNotificationType(type);
    dbo.setRecordType(recordType);
    dbo.setRecordId(recordId);
    dbo.setTarget(NotificationTarget.TASK);
    dbo.setDestination("link");
    dbo.setCreatedAt(OffsetDateTime.now());
    dbo.setSuccessful(true);
    repo.save(dbo);
  }

  @Test
  void list_returnsOk() {
    saveRecord(NotificationType.NEW_PENDING_ROAD_EVENT, RecordType.ROAD_EVENT, "ctrl-re-1");

    webTestClient
        .get()
        .uri(BASE_URL)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(new ParameterizedTypeReference<TestPageImpl<NotificationHistoryGetDto>>() {})
        .value(Assertions::assertNotNull);
  }

  @Test
  void list_filterByNotificationType_returnsMatchingRecords() {
    saveRecord(NotificationType.NEW_PENDING_ROAD_EVENT, RecordType.ROAD_EVENT, "ctrl-type-test");
    saveRecord(NotificationType.NEW_UNASSIGNED_DEVICE, RecordType.DEVICE, "ctrl-type-test");

    webTestClient
        .get()
        .uri(
            uriBuilder ->
                uriBuilder
                    .path(BASE_URL)
                    .queryParam("notificationType", "NEW_PENDING_ROAD_EVENT")
                    .queryParam("recordId", "ctrl-type-test")
                    .build())
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(new ParameterizedTypeReference<TestPageImpl<NotificationHistoryGetDto>>() {})
        .value(
            page -> {
              assertEquals(1, page.getContent().size());
              assertEquals(
                  NotificationType.NEW_PENDING_ROAD_EVENT,
                  page.getContent().getFirst().getNotificationType());
            });
  }

  @Test
  void list_filterByRecordId_returnsMatchingRecords() {
    saveRecord(
        NotificationType.NEW_PENDING_ROAD_EVENT, RecordType.ROAD_EVENT, "ctrl-recordid-test");

    webTestClient
        .get()
        .uri(
            uriBuilder ->
                uriBuilder.path(BASE_URL).queryParam("recordId", "ctrl-recordid-test").build())
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(new ParameterizedTypeReference<TestPageImpl<NotificationHistoryGetDto>>() {})
        .value(
            page -> {
              assertFalse(page.getContent().isEmpty());
              page.getContent()
                  .forEach(dto -> assertEquals("ctrl-recordid-test", dto.getRecordId()));
            });
  }

  @Test
  void list_invalidEnumParam_returns400() {
    webTestClient
        .get()
        .uri(
            uriBuilder ->
                uriBuilder.path(BASE_URL).queryParam("notificationType", "INVALID").build())
        .exchange()
        .expectStatus()
        .isBadRequest();
  }
}
