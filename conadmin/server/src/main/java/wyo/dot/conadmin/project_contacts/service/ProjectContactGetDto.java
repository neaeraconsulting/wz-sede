package wyo.dot.conadmin.project_contacts.service;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import wyo.dot.conadmin.contact.service.ContactGetDto;
import wyo.dot.conadmin.contact_type.ContactTypeDto;

@Data
@Schema(
    name = "ProjectContactGetDto",
    description = "Data transfer object for retrieving project contact association information")
public class ProjectContactGetDto {

  @Schema(
      description = "Unique identifier for the project contact association",
      example = "101",
      accessMode = Schema.AccessMode.READ_ONLY,
      requiredMode = Schema.RequiredMode.REQUIRED)
  Long id;

  @Schema(
      description = "Contact details for the project contact",
      requiredMode = Schema.RequiredMode.REQUIRED)
  ContactGetDto contact;

  @Schema(
      description =
          "Contact type details for the project contact (e.g., Resident Engineer, Traffic Control)",
      requiredMode = Schema.RequiredMode.REQUIRED)
  ContactTypeDto contactType;
}
