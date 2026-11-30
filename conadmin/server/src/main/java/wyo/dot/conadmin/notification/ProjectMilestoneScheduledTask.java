package wyo.dot.conadmin.notification;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import wyo.dot.conadmin.email.EmailProperties;
import wyo.dot.conadmin.email.EmailProperties.ProjectMilestones;
import wyo.dot.conadmin.email.notifications.ProjectMilestoneEmailNotification;
import wyo.dot.conadmin.email.service.EmailService;
import wyo.dot.conadmin.notification.ProjectMilestoneNotification.MilestoneType;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectMilestoneScheduledTask {

  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

  private final ProjectRepository projectRepository;
  private final ProjectContactRepository projectContactRepository;
  private final NotificationService notificationService;
  private final EmailService emailService;
  private final EmailProperties emailProperties;

  private ProjectMilestones milestoneEmailProps() {
    return emailProperties.getNotifications().getProjectMilestones();
  }

  /** Runs daily at 7:00 AM Mountain Time. */
  @Scheduled(cron = "0 0 7 * * *", zone = "America/Denver")
  public void checkProjectMilestones() {
    log.info("Starting daily project milestone check");

    LocalDate today = LocalDate.now();
    String todayFormatted = formatDate(today);

    notifyProjectsStarting(today, todayFormatted);
    notifyProjectsCompleting(today, todayFormatted);

    log.info("Completed daily project milestone check");
  }

  private void notifyProjectsStarting(LocalDate today, String todayFormatted) {
    int daysBeforeStart = milestoneEmailProps().getStartAdvanceNoticeDays();
    String targetDate =
        daysBeforeStart > 0 ? formatDate(today.plusDays(daysBeforeStart)) : todayFormatted;

    List<ProjectDbo> projects = projectRepository.findByStartDate(targetDate);
    log.info(
        "Found {} projects with start date {} ({} day advance notice)",
        projects.size(),
        targetDate,
        daysBeforeStart);

    projects.forEach(project -> sendMilestoneNotifications(project, MilestoneType.START));
  }

  private void notifyProjectsCompleting(LocalDate today, String todayFormatted) {
    int daysBeforeCompletion = milestoneEmailProps().getCompletionAdvanceNoticeDays();
    String targetDate =
        daysBeforeCompletion > 0
            ? formatDate(today.plusDays(daysBeforeCompletion))
            : todayFormatted;

    List<ProjectDbo> projects = projectRepository.findByCompletionDate(targetDate);
    log.info(
        "Found {} projects with completion date {} ({} day advance notice)",
        projects.size(),
        targetDate,
        daysBeforeCompletion);

    projects.forEach(project -> sendMilestoneNotifications(project, MilestoneType.COMPLETION));
  }

  private void sendMilestoneNotifications(ProjectDbo project, MilestoneType milestoneType) {
    sendNotification(project, milestoneType);
    sendEmailNotification(project, milestoneType, buildRecipients(project));
  }

  private void sendNotification(ProjectDbo project, MilestoneType milestoneType) {
    try {
      notificationService.notify(new ProjectMilestoneNotification(project, milestoneType));
    } catch (Exception e) {
      log.error(
          "Failed to send task milestone notification for project (Key={}) {}",
          project.getKey(),
          project.getName(),
          e);
    }
  }

  private void sendEmailNotification(
      ProjectDbo project, MilestoneType milestoneType, List<String> recipients) {
    try {
      emailService.notify(
          new ProjectMilestoneEmailNotification(project, milestoneType, recipients));
    } catch (Exception e) {
      log.error(
          "Email milestone notification failed for project (Key={}) {}",
          project.getKey(),
          project.getName(),
          e);
    }
  }

  private List<String> buildRecipients(ProjectDbo project) {
    String contactTypeCode = milestoneEmailProps().getContactTypeCode();

    return projectContactRepository
        .findByProject_KeyAndContactType_Code(project.getKey(), contactTypeCode)
        .stream()
        .map(pc -> pc.getContact().getEmail())
        .filter(email -> email != null && !email.isBlank())
        .toList();
  }

  private String formatDate(LocalDate date) {
    return date.format(DATE_FORMATTER);
  }
}
