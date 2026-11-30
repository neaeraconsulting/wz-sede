package wyo.dot.conadmin.notification;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class NotificationConfigurationTest {
  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner().withUserConfiguration(NotificationConfiguration.class);

  @Test
  void startsWithoutProviderOrTransportConfiguration() {
    contextRunner.run(
        context -> {
          assertThat(context).hasNotFailed().hasSingleBean(NotificationService.class);
          assertThat(context.getBean(NotificationService.class))
              .isInstanceOf(NoOpNotificationService.class);
        });
  }

  @Test
  void usesSuppliedProviderInsteadOfDefault() {
    NotificationService provider = notification -> {};
    contextRunner
        .withBean("customNotificationProvider", NotificationService.class, () -> provider)
        .run(
            context -> {
              assertThat(context).hasNotFailed().hasSingleBean(NotificationService.class);
              assertThat(context.getBean(NotificationService.class)).isSameAs(provider);
            });
  }
}
