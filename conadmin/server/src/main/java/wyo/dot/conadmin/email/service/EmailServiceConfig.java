package wyo.dot.conadmin.email.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import wyo.dot.conadmin.email.EmailProperties;
import wyo.dot.conadmin.notification_history.repo.NotificationHistoryRepository;

@Configuration
@RequiredArgsConstructor
public class EmailServiceConfig {

  private final EmailProperties emailProps;

  @Bean
  EmailService emailService(
      @Autowired(required = false) JavaMailSender mailSender,
      TemplateEngine templateEngine,
      NotificationHistoryRepository repo) {
    EmailService service =
        emailProps.isEnabled() && mailSender != null
            ? new EmailServiceImpl(mailSender, templateEngine, emailProps)
            : new NoOpEmailService();

    return new EmailNotificationHistoryDecorator(service, repo);
  }
}
