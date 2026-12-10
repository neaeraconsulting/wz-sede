package wyo.dot.conadmin.contact.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * ContactCreateDto
 */
@Data
public class ContactCreateDto {
  @NotEmpty(message = "firstName cannot be empty") private String firstName;

  @NotEmpty(message = "lastName cannot be empty") private String lastName;

  @NotEmpty(message = "phone cannot be empty") @Schema(name = "phone", example = "1234567890", requiredMode = Schema.RequiredMode.REQUIRED)
  private String phone;

  @NotEmpty(message = "email cannot be empty") @jakarta.validation.constraints.Email @Schema(name = "email", example = "j.doe@mail.net", requiredMode = Schema.RequiredMode.REQUIRED)
  private String email;
}
