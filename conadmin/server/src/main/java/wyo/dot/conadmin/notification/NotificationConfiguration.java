package wyo.dot.conadmin.notification;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class NotificationConfiguration {
  @Bean
  @ConditionalOnMissingBean(NotificationService.class)
  NotificationService notificationService() {
    return new NoOpNotificationService();
  }
}
