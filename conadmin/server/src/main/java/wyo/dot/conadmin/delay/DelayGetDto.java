package wyo.dot.conadmin.delay;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

/**
 * DTO for {@link wyo.dot.conadmin.road_sub_event.repo.DelayChoicesV2}
 */
@Data
@Schema(description = "Delay information")
public class DelayGetDto {
  @Schema(description = "The delay code identifier")
  private BigDecimal code;

  @Schema(description = "Brief description of the delay")
  private String shortDesc;

  @Schema(description = "Detailed description of the delay")
  private String description;

  @Schema(description = "Display order for UI presentation")
  private BigDecimal sortOrder;
}
