package wyo.dot.conadmin.email.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import wyo.dot.conadmin.email.EmailNotification;
import wyo.dot.conadmin.email.EmailProperties;

@Slf4j
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

  private final JavaMailSender mailSender;
  private final TemplateEngine templateEngine;
  private final EmailProperties emailProps;

  @Override
  public void notify(EmailNotification notification) {
    var message = notification.toEmailMessage();
    if (message.getTo().isEmpty()) {
      throw new IllegalStateException("No recipients found for this email");
    }

    log.info("Sending email to {} with subject '{}'", message.getTo(), message.getSubject());

    try {
      Context context = new Context();
      context.setVariables(message.getTemplateVariables());
      context.setVariable("applicationName", emailProps.getApplicationName());
      context.setVariable("conadminUrl", emailProps.getConadminUrl());

      String htmlBody = templateEngine.process("email/" + message.getTemplateName(), context);

      MimeMessage mimeMessage = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

      helper.setFrom(emailProps.getFromAddress());
      helper.setTo(message.getTo().toArray(new String[0]));
      if (!message.getCc().isEmpty()) {
        helper.setCc(message.getCc().toArray(new String[0]));
      }
      if (!emailProps.getBcc().isEmpty()) {
        helper.setBcc(emailProps.getBcc().toArray(new String[0]));
      }
      helper.setSubject(message.getSubject());
      helper.setText(htmlBody, true);

      mailSender.send(mimeMessage);
      log.info("Email sent successfully to {}", message.getTo());
    } catch (MessagingException e) {
      log.error("Failed to send email to {}: {}", message.getTo(), e.getMessage(), e);
      throw new RuntimeException("Failed to send email", e);
    }
  }
}
