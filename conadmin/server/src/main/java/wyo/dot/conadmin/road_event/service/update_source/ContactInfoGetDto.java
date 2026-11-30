package wyo.dot.conadmin.road_event.service.update_source;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

@Schema(description = "Contact information for a person associated with a road event")
@Data
public class ContactInfoGetDto implements Serializable {
  @Schema(description = "Contact's first name", example = "Belcalis")
  private String firstName;

  @Schema(description = "Contact's last name", example = "Almanzar")
  private String lastName;

  @Schema(description = "Contact's email address", example = "cardi.b@example.com")
  private String email;

  @Schema(description = "Phone country code", example = "1")
  private Integer phoneCountryCode;

  @Schema(description = "Phone area code", example = "307")
  private Integer phoneAreaCode;

  @Schema(description = "Phone number", example = "555-1234")
  private String phoneNumber;
}
