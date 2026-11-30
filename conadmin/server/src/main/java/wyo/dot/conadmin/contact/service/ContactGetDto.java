package wyo.dot.conadmin.contact.service;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(
    name = "ContactGetDto",
    description = "Data transfer object for retrieving contact information")
public class ContactGetDto {
  @Schema(
      description = "Unique identifier for the contact",
      example = "1",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Integer id;

  @Schema(description = "Contact's first name", example = "John")
  String firstName;

  @Schema(description = "Contact's last name", example = "Doe")
  String lastName;

  @Schema(description = "Contact's phone number", example = "1234567890")
  String phone;

  @Schema(description = "Contact's email address", example = "j.doe@mail.net")
  String email;
}
