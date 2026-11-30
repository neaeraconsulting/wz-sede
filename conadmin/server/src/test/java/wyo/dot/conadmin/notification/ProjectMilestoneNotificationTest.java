package wyo.dot.conadmin.notification;

import static org.junit.jupiter.api.Assertions.*;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import wyo.dot.conadmin.notification.ProjectMilestoneNotification.MilestoneType;
import wyo.dot.conadmin.notification_history.HistoryRecordable.SubRecord;
import wyo.dot.conadmin.notification_history.repo.RecordType;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.util.ProjectFixtures;

class ProjectMilestoneNotificationTest {

  @Test
  @DisplayName("getBody() should render without error for start date")
  void getBody_startDate_rendersWithoutError() {
    // Arrange
    ProjectDbo project =
        ProjectFixtures.getProjectDbo(OffsetDateTime.now(), OffsetDateTime.now().plusDays(30));
    ProjectMilestoneNotification notification =
        new ProjectMilestoneNotification(project, MilestoneType.START);

    // Act
    String body = notification.getBody();

    // Assert
    assertNotNull(body);
    assertNotNull(body);
    assertNotNull(notification.getResourcePath());
  }

  @Test
  @DisplayName("getBody() should render without error for completion date")
  void getBody_completionDate_rendersWithoutError() {
    // Arrange
    ProjectDbo project =
        ProjectFixtures.getProjectDbo(OffsetDateTime.now(), OffsetDateTime.now().plusDays(30));
    ProjectMilestoneNotification notification =
        new ProjectMilestoneNotification(project, MilestoneType.COMPLETION);

    // Act
    String body = notification.getBody();

    // Assert
    assertNotNull(body);
    assertNotNull(body);
    assertNotNull(notification.getResourcePath());
  }

  @Test
  @DisplayName("getSubjectDetails() should render without error")
  void getSubjectDetails_rendersWithoutError() {
    // Arrange
    ProjectDbo project =
        ProjectFixtures.getProjectDbo(OffsetDateTime.now(), OffsetDateTime.now().plusDays(30));
    ProjectMilestoneNotification notification =
        new ProjectMilestoneNotification(project, MilestoneType.START);

    // Act
    String details = notification.getSubjectDetails();

    // Assert
    assertNotNull(details);
    assertFalse(details.isEmpty());
  }

  @Test
  @DisplayName("getNotificationSubRecords() should include project key and type")
  void getNotificationSubRecords_includesProjectKeyAndType() {
    // Arrange
    ProjectDbo project =
        ProjectFixtures.getProjectDbo(OffsetDateTime.now(), OffsetDateTime.now().plusDays(30));
    ProjectMilestoneNotification notification =
        new ProjectMilestoneNotification(project, MilestoneType.START);

    // Act
    List<SubRecord> subRecords = notification.getNotificationSubRecords();

    // Assert
    assertEquals(1, subRecords.size());
    assertEquals(RecordType.PROJECT, subRecords.get(0).recordType());
    assertEquals(project.getKey().toString(), subRecords.get(0).recordId());
  }
}
