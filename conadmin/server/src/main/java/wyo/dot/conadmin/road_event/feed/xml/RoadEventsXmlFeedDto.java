package wyo.dot.conadmin.road_event.feed.xml;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.List;
import lombok.Data;

@Data
@XmlRootElement(name = "events")
@XmlAccessorType(XmlAccessType.FIELD)
@Schema(description = "A feed of road events in XML format")
public class RoadEventsXmlFeedDto {

  @XmlElement(name = "event")
  @Schema(description = "List of road events")
  private List<RoadEventXmlDto> events;
}
