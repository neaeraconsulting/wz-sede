package wyo.dot.conadmin.project_contacts.service;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import wyo.dot.conadmin.contact.service.ContactPutDto;
import wyo.dot.conadmin.contact_type.ContactTypeDto;

@Schema(
    description =
        "Project contact link definition for creating or updating project contact associations")
@Data
public class ProjectContactPutDto {

  @Schema(
      description = "ID of the project contact link. Null when creating a new link",
      example = "101")
  private Long id;

  @Schema(description = "The contact to be associated with the project")
  @NotNull private ContactPutDto contact;

  @Schema(description = "The contact type (e.g., Resident Engineer, Traffic Control)")
  @NotNull private ContactTypeDto contactType;
}
