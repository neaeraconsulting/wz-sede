package wyo.dot.conadmin.email;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Collections;
import java.util.List;
import lombok.Data;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

@Configuration
@ConfigurationProperties(prefix = "email")
@Validated
@Data
public class EmailProperties {

  private boolean enabled = false;

  @Email(message = "email.from-address must be a valid email address") @NotBlank(message = "email.from-address must be configured") private String fromAddress;

  private String applicationName = "ConAdmin";

  @URL(message = "email.conadmin-url must be a valid URL")
  @NotBlank(message = "email.conadmin-url must be configured") private String conadminUrl;

  private List<@Email(message = "email.bcc must contain valid email addresses") String> bcc =
      Collections.emptyList();
  private Notifications notifications = new Notifications();

  @AssertTrue(
      message =
          "email.notifications.project-milestones.contact-type-code must not be blank when email.enabled=true")
  public boolean isContactTypeCodeConfiguredWhenEnabled() {
    if (!enabled) return true;
    String code = notifications.getProjectMilestones().getContactTypeCode();
    return code != null && !code.isBlank();
  }

  @Data
  public static class Notifications {
    private ProjectMilestones projectMilestones = new ProjectMilestones();
  }

  @Data
  public static class ProjectMilestones {
    private String contactTypeCode = "";
    private int startAdvanceNoticeDays = 10;
    private int completionAdvanceNoticeDays = 10;
  }
}
