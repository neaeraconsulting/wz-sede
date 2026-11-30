package wyo.dot.conadmin.email.service;

/** Thrown by {@link NoOpEmailService} to signal that email notifications are disabled. */
public class EmailNotificationsDisabledException extends RuntimeException {

  public EmailNotificationsDisabledException() {
    super("Email notifications are disabled");
  }
}
