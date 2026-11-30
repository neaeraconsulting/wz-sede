package wyo.dot.conadmin.project_contacts.service;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.io.Serializable;
import lombok.Data;
import wyo.dot.conadmin.contact.service.ContactPutDto;
import wyo.dot.conadmin.contact_type.ContactTypeDto;

/**
 * DTO for updating {@link wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo}
 */
@Data
public class ProjectContactUpdateDto implements Serializable {
  @NotNull @PositiveOrZero Long id;
  @NotNull ContactPutDto contact;
  @NotNull ContactTypeDto contactType;
}
