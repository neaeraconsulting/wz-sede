package wyo.dot.conadmin.tim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class TimPublishingConfigurationTest {
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner().withUserConfiguration(TimPublishingConfiguration.class);

  @Test
  void startsWithoutProviderOrTransportSettings() {
    runner.run(
        context -> {
          assertThat(context).hasNotFailed().hasSingleBean(TimPublisher.class);
          assertThat(context.getBean(TimPublisher.class)).isInstanceOf(NoOpTimPublisher.class);
          assertThat(context.getBean(TimPublishingProperties.class).isEnabled()).isFalse();
        });
  }

  @Test
  void usesSuppliedProviderAndBindsPublishingFlag() {
    TimPublisher provider = mock(TimPublisher.class);
    runner
        .withBean("customTimPublisher", TimPublisher.class, () -> provider)
        .withPropertyValues("tim.publishing.enabled=true")
        .run(
            context -> {
              assertThat(context).hasNotFailed().hasSingleBean(TimPublisher.class);
              assertThat(context.getBean(TimPublisher.class)).isSameAs(provider);
              assertThat(context.getBean(TimPublishingProperties.class).isEnabled()).isTrue();
            });
  }
}
