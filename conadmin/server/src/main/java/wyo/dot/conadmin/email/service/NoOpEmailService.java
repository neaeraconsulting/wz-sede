package wyo.dot.conadmin.email.service;

import lombok.extern.slf4j.Slf4j;
import wyo.dot.conadmin.email.EmailNotification;

@Slf4j
public class NoOpEmailService implements EmailService {

  public NoOpEmailService() {
    log.warn(
        "Email is not enabled. Emails will be logged locally only. "
            + "If this is unexpected, set email.enabled=true in configuration.");
  }

  @Override
  public void notify(EmailNotification notification) {
    throw new EmailNotificationsDisabledException();
  }
}
