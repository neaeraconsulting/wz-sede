package wyo.dot.conadmin.kafka;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "kafka.topics")
@Data
public class KafkaTopics {
  private ConAdminTopics conadmin = new ConAdminTopics();
  private DataHubTopics datahub = new DataHubTopics();

  @Data
  public static class ConAdminTopics {
    private String fieldDevice;
    private String project;
    private String roadEventUpdate;
    private String roadEventApproval;
  }

  @Data
  public static class DataHubTopics {
    private String fieldDevice;
    private String workZone;
  }
}
