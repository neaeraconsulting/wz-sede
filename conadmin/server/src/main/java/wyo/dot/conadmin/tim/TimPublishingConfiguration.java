package wyo.dot.conadmin.tim;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(TimPublishingProperties.class)
public class TimPublishingConfiguration {
  @Bean
  @ConditionalOnMissingBean(TimPublisher.class)
  TimPublisher timPublisher() {
    return new NoOpTimPublisher();
  }
}
