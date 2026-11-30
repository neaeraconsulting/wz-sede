package wyo.dot.conadmin.email.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import jakarta.mail.Address;
import jakarta.mail.Message.RecipientType;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import wyo.dot.conadmin.email.EmailMessage;
import wyo.dot.conadmin.email.EmailNotification;
import wyo.dot.conadmin.email.EmailProperties;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

  @Mock private JavaMailSender mailSender;

  @Mock private TemplateEngine templateEngine;

  @Mock private MimeMessage mimeMessage;

  @Mock private EmailNotification notification;

  private EmailProperties emailProps;
  private EmailServiceImpl emailService;

  @BeforeEach
  void setUp() {
    emailProps = new EmailProperties();
    emailProps.setEnabled(true);
    emailProps.setFromAddress("noreply@test.com");
    emailProps.setApplicationName("TestApp");
    emailProps.setConadminUrl("http://localhost:8080");

    emailService = new EmailServiceImpl(mailSender, templateEngine, emailProps);
  }

  @Test
  void shouldRenderTemplateAndSendEmail() throws Exception {
    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    when(templateEngine.process(eq("email/example-notification"), any(Context.class)))
        .thenReturn("<html>rendered</html>");
    when(notification.toEmailMessage())
        .thenReturn(
            EmailMessage.builder()
                .to(List.of("user@test.com"))
                .subject("Test Subject")
                .templateName("example-notification")
                .templateVariables(Map.of("heading", "Hello"))
                .build());

    emailService.notify(notification);

    verify(templateEngine).process(eq("email/example-notification"), any(Context.class));
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void shouldInjectApplicationNameAndConadminUrl() throws Exception {
    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    ArgumentCaptor<Context> contextCaptor = ArgumentCaptor.forClass(Context.class);
    when(templateEngine.process(eq("email/example-notification"), contextCaptor.capture()))
        .thenReturn("<html>rendered</html>");
    when(notification.toEmailMessage())
        .thenReturn(
            EmailMessage.builder()
                .to(List.of("user@test.com"))
                .subject("Test")
                .templateName("example-notification")
                .build());

    emailService.notify(notification);

    Context capturedContext = contextCaptor.getValue();
    assertThat(capturedContext.getVariable("applicationName")).isEqualTo("TestApp");
    assertThat(capturedContext.getVariable("conadminUrl")).isEqualTo("http://localhost:8080");
  }

  @Test
  void shouldIncludeCcRecipientsWhenProvided() throws Exception {
    MimeMessage realMessage = new MimeMessage((Session) null);
    when(mailSender.createMimeMessage()).thenReturn(realMessage);
    when(templateEngine.process(any(String.class), any(Context.class)))
        .thenReturn("<html>test</html>");
    when(notification.toEmailMessage())
        .thenReturn(
            EmailMessage.builder()
                .to(List.of("user@test.com"))
                .cc(List.of("cc@test.com"))
                .subject("Test")
                .templateName("example-notification")
                .build());

    emailService.notify(notification);

    Address[] cc = realMessage.getRecipients(RecipientType.CC);
    assertThat(cc).isNotNull().hasSize(1);
    assertThat(cc[0].toString()).isEqualTo("cc@test.com");
  }

  @Test
  void shouldIncludeBccFromConfigWhenProvided() throws Exception {
    emailProps.setBcc(List.of("tmc@example.org"));
    MimeMessage realMessage = new MimeMessage((Session) null);
    when(mailSender.createMimeMessage()).thenReturn(realMessage);
    when(templateEngine.process(any(String.class), any(Context.class)))
        .thenReturn("<html>test</html>");
    when(notification.toEmailMessage())
        .thenReturn(
            EmailMessage.builder()
                .to(List.of("user@test.com"))
                .subject("Test")
                .templateName("example-notification")
                .build());

    emailService.notify(notification);

    Address[] bcc = realMessage.getRecipients(RecipientType.BCC);
    assertThat(bcc).isNotNull().hasSize(1);
    assertThat(bcc[0].toString()).isEqualTo("tmc@example.org");
  }

  @Test
  void shouldNotSetBccWhenConfigBccIsEmpty() throws Exception {
    emailProps.setBcc(Collections.emptyList());
    MimeMessage realMessage = new MimeMessage((Session) null);
    when(mailSender.createMimeMessage()).thenReturn(realMessage);
    when(templateEngine.process(any(String.class), any(Context.class)))
        .thenReturn("<html>test</html>");
    when(notification.toEmailMessage())
        .thenReturn(
            EmailMessage.builder()
                .to(List.of("user@test.com"))
                .subject("Test")
                .templateName("example-notification")
                .build());

    emailService.notify(notification);

    Address[] bcc = realMessage.getRecipients(RecipientType.BCC);
    assertThat(bcc).isNullOrEmpty();
  }

  @Test
  void shouldThrowIllegalStateExceptionWhenToIsEmpty() {
    when(notification.toEmailMessage())
        .thenReturn(
            EmailMessage.builder()
                .to(List.of())
                .subject("Test")
                .templateName("example-notification")
                .build());

    assertThatThrownBy(() -> emailService.notify(notification))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void shouldWrapMessagingExceptionAsRuntimeException() throws Exception {
    MimeMessage realMessage = new MimeMessage((Session) null);
    when(mailSender.createMimeMessage()).thenReturn(realMessage);
    when(templateEngine.process(any(String.class), any(Context.class)))
        .thenReturn("<html>test</html>");

    // Cause MimeMessageHelper to throw MessagingException by using an invalid from address.
    emailProps.setFromAddress("not-a-valid-address(((");
    when(notification.toEmailMessage())
        .thenReturn(
            EmailMessage.builder()
                .to(List.of("user@test.com"))
                .subject("Test")
                .templateName("example-notification")
                .build());

    assertThatThrownBy(() -> emailService.notify(notification))
        .isInstanceOf(RuntimeException.class)
        .hasCauseInstanceOf(MessagingException.class);
  }

  @Test
  void shouldThrowRuntimeExceptionOnMailFailure() {
    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    when(templateEngine.process(any(String.class), any(Context.class)))
        .thenReturn("<html>test</html>");
    doThrow(new RuntimeException("SMTP error")).when(mailSender).send(any(MimeMessage.class));
    when(notification.toEmailMessage())
        .thenReturn(
            EmailMessage.builder()
                .to(List.of("user@test.com"))
                .subject("Test")
                .templateName("example-notification")
                .build());

    assertThatThrownBy(() -> emailService.notify(notification))
        .isInstanceOf(RuntimeException.class);
  }
}
