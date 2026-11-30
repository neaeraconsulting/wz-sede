package wyo.dot.conadmin.project_contacts.service;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import lombok.Data;
import wyo.dot.conadmin.contact.service.ContactPutDto;
import wyo.dot.conadmin.contact_type.ContactTypeDto;

/**
 * DTO for creating {@link wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo}
 */
@Data
public class ProjectContactCreateDto implements Serializable {
  @NotNull ContactPutDto contact;
  @NotNull ContactTypeDto contactType;
}
