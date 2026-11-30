package wyo.dot.conadmin.notification;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;
import wyo.dot.conadmin.project.repo.ProjectDbo;

/**
 * Notification for projects reaching their start or completion dates.
 */
@Slf4j
@RequiredArgsConstructor
public class ProjectMilestoneNotification implements Notification {

  private final ProjectDbo project;
  private final MilestoneType milestoneType;

  public enum MilestoneType {
    START,
    COMPLETION
  }

  @Override
  public String getSubjectDetails() {
    return String.format(
        "Project[key=%d, projectNumber='%s']", project.getKey(), project.getProjectNumber());
  }

  @Override
  public String getResourcePath() {
    return "/#/projects/edit/" + project.getKey();
  }

  @Override
  public NotificationType getNotificationType() {
    return milestoneType == MilestoneType.START
        ? NotificationType.PROJECT_START_MILESTONE
        : NotificationType.PROJECT_END_MILESTONE;
  }

  @Override
  public List<SubRecord> getNotificationSubRecords() {
    return List.of(new SubRecord(RecordType.PROJECT, project.getKey().toString()));
  }

  @Override
  public String getBody() {
    StringBuilder html = new StringBuilder();

    String milestoneTypeLabel = milestoneType == MilestoneType.START ? "Start" : "Completion";
    String dateValue =
        milestoneType == MilestoneType.START ? project.getStartDate() : project.getCompletionDate();

    html.append("<h3>ConAdmin Notice: Project ")
        .append(milestoneTypeLabel)
        .append(" Date Reached</h3>");
    html.append("<p>Project ")
        .append(project.getName())
        .append(" has reached its ")
        .append(milestoneTypeLabel.toLowerCase())
        .append(" date (")
        .append(NotificationDateFormatter.formatDate(dateValue))
        .append(").</p>");

    html.append("<h4>Project Details</h4>");
    html.append("<ul>");
    html.append("<li><strong>Project Number</strong>: ")
        .append(project.getProjectNumber())
        .append("</li>");
    html.append("<li><strong>Name</strong>: ").append(project.getName()).append("</li>");

    if (project.getDescription() != null && !project.getDescription().isEmpty()) {
      html.append("<li><strong>Description</strong>: ")
          .append(project.getDescription())
          .append("</li>");
    }

    html.append("<li><strong>Status</strong>: ").append(project.getStatus()).append("</li>");

    if (project.getStartDate() != null) {
      html.append("<li><strong>Start Date</strong>: ")
          .append(NotificationDateFormatter.formatDate(project.getStartDate()))
          .append("</li>");
    }

    if (project.getCompletionDate() != null) {
      html.append("<li><strong>Completion Date</strong>: ")
          .append(NotificationDateFormatter.formatDate(project.getCompletionDate()))
          .append("</li>");
    }

    html.append("</ul>");

    // If it's the completion date, tell users they need to update the completion date if the
    // project isn't actually complete
    if (milestoneType == MilestoneType.COMPLETION) {
      html.append(
          "<p><em><strong>Note: Please review the status of this project and update the completion date if the work is still in progress.</strong></em></p>");
    }

    return html.toString();
  }
}
