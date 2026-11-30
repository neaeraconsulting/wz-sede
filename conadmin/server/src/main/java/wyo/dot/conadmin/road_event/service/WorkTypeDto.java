package wyo.dot.conadmin.road_event.service;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import wyo.dot.conadmin.road_event.repo.RoadEventWorkTypeDbo;
import wyo.dot.conadmin.road_event.repo.WorkType;

/**
 * JPA Buddy Generated DTO for {@link RoadEventWorkTypeDbo}
 */
@Data
@Schema(description = "Definition of the types of work happening in a Road Event")
public class WorkTypeDto implements Serializable {
  private WorkType code;
  private boolean isArchitecturalChange;
}
