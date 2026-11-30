package wyo.dot.conadmin.contact.service;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "Contact definition for creating or updating records")
@Data
public class ContactPutDto {
  @Schema(
      description =
          "The ID of the contact. Null when creating a new contact, non-null when updating",
      example = "2001")
  private Integer id;

  @Schema(description = "First name of the contact", example = "Janet")
  private String firstName;

  @Schema(description = "Last name of the contact", example = "Dough")
  private String lastName;

  @Schema(description = "Phone number of the contact", example = "307-555-1234")
  private String phone;

  @Schema(description = "Email address of the contact", example = "j.doe@example.com")
  private String email;

  @Schema(
      description = "Indicates whether the contact is active and available for use",
      example = "true")
  private Boolean active;
}
