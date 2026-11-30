package wyo.dot.conadmin.notification;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.contact.repo.ContactChoiceDbo;
import wyo.dot.conadmin.contact.repo.ContactChoiceRepository;
import wyo.dot.conadmin.contact_type.ContactTypeDbo;
import wyo.dot.conadmin.contact_type.ContactTypeRepository;
import wyo.dot.conadmin.email.notifications.ProjectMilestoneEmailNotification;
import wyo.dot.conadmin.email.service.EmailService;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactRepository;
import wyo.dot.conadmin.util.BaseTestContainerTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
class ProjectMilestoneScheduledTaskTest extends BaseTestContainerTest {

  @Autowired private ProjectMilestoneScheduledTask scheduledTask;
  @Autowired private ProjectRepository projectRepository;
  @Autowired private ProjectContactRepository projectContactRepository;
  @Autowired private ContactChoiceRepository contactChoiceRepository;
  @Autowired private ContactTypeRepository contactTypeRepository;

  @MockitoBean private NotificationService notificationService;
  @MockitoBean private EmailService emailService;
  @MockitoBean private KafkaTemplate<String, byte[]> kafkaTemplate;

  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
  private final String today = LocalDate.now().format(DATE_FORMATTER);
  private final String startTargetDate = LocalDate.now().plusDays(10).format(DATE_FORMATTER);
  private final String completionTargetDate = LocalDate.now().plusDays(10).format(DATE_FORMATTER);

  // --- Basic notification routing ---

  @Test
  void shouldSendStartNotifications() {
    projectRepository.save(projectWithStartDate(startTargetDate));
    projectRepository.save(projectWithStartDate(startTargetDate));

    scheduledTask.checkProjectMilestones();

    verify(notificationService, times(2)).notify(any(ProjectMilestoneNotification.class));
  }

  @Test
  void shouldSendCompletionNotifications() {
    projectRepository.save(projectWithCompletionDate(completionTargetDate));
    projectRepository.save(projectWithCompletionDate(completionTargetDate));

    scheduledTask.checkProjectMilestones();

    verify(notificationService, times(2)).notify(any(ProjectMilestoneNotification.class));
  }

  @Test
  void shouldNotSendNotificationsWhenNoProjectsFound() {
    String farFutureDate = LocalDate.now().plusDays(20).format(DATE_FORMATTER);
    projectRepository.save(projectWithStartDate(farFutureDate));

    scheduledTask.checkProjectMilestones();

    verify(notificationService, never()).notify(any());
    verify(emailService, never()).notify(any());
  }

  // --- Advance notice offset ---

  @Test
  void shouldNotSendStartNotificationsForProjectsStartingToday() {
    projectRepository.save(projectWithStartDate(today));

    scheduledTask.checkProjectMilestones();

    verify(notificationService, never()).notify(any(ProjectMilestoneNotification.class));
  }

  @Test
  void shouldNotSendCompletionNotificationsForProjectsCompletingToday() {
    projectRepository.save(projectWithCompletionDate(today));

    scheduledTask.checkProjectMilestones();

    verify(notificationService, never()).notify(any(ProjectMilestoneNotification.class));
  }

  // --- buildRecipients edge cases ---

  @Test
  void shouldAttemptEmailWithNoRecipientsWhenNoContactsMatchContactTypeCode() {
    projectRepository.save(projectWithStartDate(startTargetDate));

    scheduledTask.checkProjectMilestones();

    verify(emailService).notify(any(ProjectMilestoneEmailNotification.class));
    verify(notificationService).notify(any(ProjectMilestoneNotification.class));
  }

  @Test
  void shouldAttemptEmailWithNoRecipientsWhenContactTypeDoesNotMatch() {
    var project = projectRepository.save(projectWithStartDate(startTargetDate));
    addContact(project, contactWithEmail("other@test.com"), contactTypeWithCode("B"));

    scheduledTask.checkProjectMilestones();

    verify(emailService).notify(any(ProjectMilestoneEmailNotification.class));
    verify(notificationService).notify(any(ProjectMilestoneNotification.class));
  }

  @Test
  void shouldSendEmailWhenProjectHasMatchingContact() {
    var project = projectRepository.save(projectWithStartDate(startTargetDate));
    var contactType = contactTypeWithCode("A");
    addContact(project, contactWithEmail("recipient@test.com"), contactType);

    scheduledTask.checkProjectMilestones();

    verify(emailService).notify(any(ProjectMilestoneEmailNotification.class));
  }

  // --- Failure isolation ---

  @Test
  void taskFailureDoesNotBlockEmailNotification() {
    var project = projectRepository.save(projectWithStartDate(startTargetDate));
    var contactType = contactTypeWithCode("A");
    addContact(project, contactWithEmail("recipient@test.com"), contactType);
    doThrow(new RuntimeException("task down")).when(notificationService).notify(any());

    scheduledTask.checkProjectMilestones();

    verify(emailService).notify(any(ProjectMilestoneEmailNotification.class));
  }

  @Test
  void emailFailureDoesNotBlockNextProject() {
    var project1 = projectRepository.save(projectWithStartDate(startTargetDate));
    var project2 = projectRepository.save(projectWithStartDate(startTargetDate));
    var contactType = contactTypeWithCode("A");
    addContact(project1, contactWithEmail("first@test.com"), contactType);
    addContact(project2, contactWithEmail("second@test.com"), contactType);

    doThrow(new RuntimeException("SMTP error"))
        .doNothing()
        .when(emailService)
        .notify(any(ProjectMilestoneEmailNotification.class));

    scheduledTask.checkProjectMilestones();

    verify(emailService, times(2)).notify(any(ProjectMilestoneEmailNotification.class));
  }

  @Test
  void shouldContinueAfterNotificationFailure() {
    projectRepository.save(projectWithStartDate(startTargetDate));
    projectRepository.save(projectWithStartDate(startTargetDate));

    doThrow(new RuntimeException("task service error"))
        .doNothing()
        .when(notificationService)
        .notify(any(ProjectMilestoneNotification.class));

    scheduledTask.checkProjectMilestones();

    verify(notificationService, times(2)).notify(any(ProjectMilestoneNotification.class));
  }

  // --- Helpers ---

  private ProjectDbo projectWithStartDate(String startDate) {
    var project = new ProjectDbo();
    project.setProjectNumber("TEST-" + System.nanoTime());
    project.setName("Test Project");
    project.setStatus("A");
    project.setDistricts("-----");
    project.setStartDate(startDate);
    project.setCompletionDate("99991231");
    return project;
  }

  private ProjectDbo projectWithCompletionDate(String completionDate) {
    var project = projectWithStartDate("19000101");
    project.setCompletionDate(completionDate);
    return project;
  }

  private ContactChoiceDbo contactWithEmail(String email) {
    var contact = new ContactChoiceDbo();
    contact.setEmail(email);
    contact.setFirstName("Test");
    contact.setLastName("Contact");
    contact.setActive(true);
    return contactChoiceRepository.save(contact);
  }

  private ContactTypeDbo contactTypeWithCode(String code) {
    var contactType = new ContactTypeDbo();
    contactType.setCode(code);
    contactType.setName(code + " Contact Type");
    return contactTypeRepository.save(contactType);
  }

  private void addContact(
      ProjectDbo project, ContactChoiceDbo contact, ContactTypeDbo contactType) {
    var pc = new ProjectContactDbo();
    pc.setProject(project);
    pc.setContact(contact);
    pc.setContactType(contactType);
    projectContactRepository.save(pc);
  }
}
