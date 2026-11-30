package wyo.dot.conadmin.project_contacts.service;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(
    name = "ProjectContactFeedGetDto",
    description =
        "Data transfer object for retrieving project contact information for external feeds")
public class ProjectContactFeedGetDto {
  @Schema(description = "Contact's first name", example = "Jane")
  String firstName;

  @Schema(description = "Contact's last name", example = "Doe")
  String lastName;

  @Schema(description = "Contact's phone number", example = "123-456-7890")
  String phone;

  @Schema(description = "Contact's email address", example = "jane.doe@example.com")
  String email;
}
