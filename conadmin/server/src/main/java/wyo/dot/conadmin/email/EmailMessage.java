package wyo.dot.conadmin.email;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class EmailMessage {

  List<String> to;

  @Builder.Default List<String> cc = Collections.emptyList();

  String subject;

  String templateName;

  @Builder.Default Map<String, Object> templateVariables = Collections.emptyMap();
}
