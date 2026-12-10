package wyo.dot.conadmin.contact.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

/**
 * ContactCreateDto
 */
@Data
public class ContactUpdateDto {
  @NotNull @PositiveOrZero private Integer id;
  @NotEmpty private String firstName;
  @NotEmpty private String lastName;

  @NotEmpty @Schema(name = "phone", example = "1234567890", requiredMode = Schema.RequiredMode.REQUIRED)
  private String phone;

  @NotEmpty @Email @Schema(name = "email", example = "j.doe@mail.net", requiredMode = Schema.RequiredMode.REQUIRED)
  private String email;

  @NotNull(message = "active cannot be null") @Schema(
      name = "active",
      description = "If the contact is active and available for use",
      example = "true",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private boolean active;
}
