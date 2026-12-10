package wyo.dot.conadmin.tim;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "tim.publishing")
public class TimPublishingProperties {
  private boolean enabled;
}
