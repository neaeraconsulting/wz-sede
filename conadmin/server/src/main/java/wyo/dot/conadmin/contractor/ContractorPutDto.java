package wyo.dot.conadmin.contractor;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;
import lombok.Data;

/**
 * DTO for creating or updating {@link ContractorChoiceDbo}
 * When id is null, creates a new contractor
 * When id is present, updates existing contractor
 */
@Schema(description = "Contractor definition for creating or updating records")
@Data
public class ContractorPutDto implements Serializable {
  @Schema(
      description = "Contractor ID. Null for creating new contractors, required for updates",
      example = "123")
  private Integer id;

  @Schema(description = "Whether the contractor is active", example = "true")
  private Boolean active;

  @Schema(description = "Contractor company name", example = "ABC Construction LLC")
  @NotEmpty private String name;

  @Schema(description = "Primary address line", example = "123 Main Street")
  private String addr1;

  @Schema(description = "Secondary address line", example = "Suite 100")
  private String addr2;

  @Schema(description = "City name", example = "Cheyenne")
  private String city;

  @Schema(description = "State abbreviation", example = "WY")
  private String state;

  @Schema(description = "ZIP postal code", example = "82001")
  private String zip;

  @Schema(description = "Contact phone number", example = "(307) 555-1234")
  private String phone;
}
