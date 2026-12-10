package wyo.dot.conadmin.contractor;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
@Schema(
    name = "ContractorFeedGetDto",
    description = "Data transfer object for retrieving contractor information for external feeds")
public class ContractorFeedGetDto {
  @Schema(
      description = "Legal name of the contracting company",
      example = "Example Construction Company",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotEmpty String name;

  @Schema(
      description = "Primary street address of the contractor",
      example = "123 Example Street",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotEmpty String addr1;

  @Schema(
      description = "Secondary address information (suite, floor, etc.)",
      example = "P.O. Box 101")
  String addr2;

  @Schema(
      description = "City where the contractor is located",
      example = "Cheyenne",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotEmpty String city;

  @Schema(
      description = "State code where the contractor is located",
      example = "WY",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotEmpty String state;

  @Schema(
      description = "Zip or postal code",
      example = "82007",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotEmpty String zip;

  @Schema(
      description = "Contact phone number for the contractor",
      example = "307-555-0100",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotEmpty String phone;
}
