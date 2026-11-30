package wyo.dot.conadmin.email.notifications;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import wyo.dot.conadmin.email.EmailMessage;
import wyo.dot.conadmin.email.EmailNotification;
import wyo.dot.conadmin.notification.NotificationDateFormatter;
import wyo.dot.conadmin.notification.ProjectMilestoneNotification.MilestoneType;
import wyo.dot.conadmin.notification_history.repo.NotificationType;
import wyo.dot.conadmin.notification_history.repo.RecordType;
import wyo.dot.conadmin.project.repo.ProjectDbo;

/** Email notification for projects reaching their start or completion dates. */
@RequiredArgsConstructor
public class ProjectMilestoneEmailNotification implements EmailNotification {

  private final ProjectDbo project;
  private final MilestoneType milestoneType;
  private final List<String> recipients;

  @Override
  public EmailMessage toEmailMessage() {
    String milestoneTypeLabel = milestoneType == MilestoneType.START ? "Start" : "Completion";
    String dateValue =
        milestoneType == MilestoneType.START ? project.getStartDate() : project.getCompletionDate();

    return EmailMessage.builder()
        .to(recipients)
        .subject(
            String.format(
                "Project %s Date Reached: %s", milestoneTypeLabel, project.getProjectNumber()))
        .templateName("project-milestone")
        .templateVariables(
            Map.ofEntries(
                Map.entry("milestoneType", milestoneType.name()),
                Map.entry("milestoneTypeLabel", milestoneTypeLabel),
                Map.entry(
                    "dateValue",
                    Objects.toString(NotificationDateFormatter.formatDate(dateValue), "")),
                Map.entry("projectName", Objects.toString(project.getName(), "")),
                Map.entry("projectNumber", Objects.toString(project.getProjectNumber(), "")),
                Map.entry("description", Objects.toString(project.getDescription(), "")),
                Map.entry("status", Objects.toString(project.getStatus(), "")),
                Map.entry(
                    "startDate",
                    Objects.toString(
                        NotificationDateFormatter.formatDate(project.getStartDate()), "")),
                Map.entry(
                    "completionDate",
                    Objects.toString(
                        NotificationDateFormatter.formatDate(project.getCompletionDate()), "")),
                Map.entry("actionUrl", "/#/projects/edit/" + project.getKey())))
        .build();
  }

  @Override
  public String getDestination() {
    return String.join(", ", recipients);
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
}
