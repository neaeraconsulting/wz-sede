package wyo.dot.conadmin.project_contacts.service;

import java.util.List;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo;

public interface ProjectContactService {

  List<ProjectContactDbo> getContactsForProject(Long projectId);

  ProjectContactDbo add(ProjectContactCreateDto contact, Long projectId);

  ProjectContactDbo update(ProjectContactUpdateDto contact, Long projectId);

  ProjectContactDbo addOrUpdate(ProjectContactPutDto contact, Long projectId);

  List<ProjectContactDbo> saveContactsForProject(
      Long projectId, List<ProjectContactPutDto> contacts);
}
