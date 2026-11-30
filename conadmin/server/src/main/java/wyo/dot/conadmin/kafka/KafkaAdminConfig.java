package wyo.dot.conadmin.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@Configuration
public class KafkaAdminConfig {

  // 1-week retention in milliseconds
  // (7 days * 24 hours * 60 minutes * 60 seconds * 1000 milliseconds)
  private static final long ONE_WEEK_MS = 7L * 24 * 60 * 60 * 1000;
  private static final int DEFAULT_PARTITIONS = 1;
  private static final int DEFAULT_REPLICAS = 1;
  private static final String RETENTION_CONFIG_KEY = "retention.ms";

  private final KafkaTopics kafkaTopics;

  public KafkaAdminConfig(KafkaTopics kafkaTopics) {
    this.kafkaTopics = kafkaTopics;
  }

  @Bean
  public KafkaAdmin.NewTopics topics() {
    // Create all topics using the helper method
    return new KafkaAdmin.NewTopics(
        // ConAdmin Topics
        createStandardTopic(kafkaTopics.getConadmin().getFieldDevice()),
        createStandardTopic(kafkaTopics.getConadmin().getProject()),
        createStandardTopic(kafkaTopics.getConadmin().getRoadEventUpdate()),
        createStandardTopic(kafkaTopics.getConadmin().getRoadEventApproval()),

        // DataHub Topics
        createStandardTopic(kafkaTopics.getDatahub().getFieldDevice()),
        createStandardTopic(kafkaTopics.getDatahub().getWorkZone()));
  }

  private NewTopic createStandardTopic(String topicName) {
    return TopicBuilder.name(topicName)
        .partitions(DEFAULT_PARTITIONS)
        .replicas(DEFAULT_REPLICAS)
        .compact()
        .config(RETENTION_CONFIG_KEY, String.valueOf(ONE_WEEK_MS))
        .build();
  }
}
