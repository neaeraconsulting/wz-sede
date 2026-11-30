package wyo.dot.conadmin.project_contacts.service;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wyo.dot.conadmin.contact.service.ContactService;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactRepository;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProjectContactServiceImpl implements ProjectContactService {

  private final ProjectContactRepository projectContactRepository;
  private final ProjectContactMapper projectContactMapper;
  private final ContactService contactService;
  private final ProjectRepository projectRepository;

  @Override
  public List<ProjectContactDbo> getContactsForProject(Long projectId) {
    return projectContactRepository.findByProject_KeyOrderByContactType_IdAscContact_IdAsc(
        projectId);
  }

  @Override
  public ProjectContactDbo add(ProjectContactCreateDto contact, Long projectId) {
    var project =
        projectRepository
            .findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found with id: " + projectId));

    ProjectContactDbo projectContactDbo = projectContactMapper.createDtoToDbo(contact);
    projectContactDbo.setProject(project);

    if (projectContactDbo.getContact().getId() == null) {
      var contactChoice = contactService.createContactChoice(projectContactDbo.getContact());
      projectContactDbo.setContact(contactChoice);
    } else {
      // Update existing contact
      var contactChoice = contactService.updateContactChoice(projectContactDbo.getContact());
      projectContactDbo.setContact(contactChoice);
    }

    return projectContactRepository.save(projectContactDbo);
  }

  @Override
  public ProjectContactDbo update(ProjectContactUpdateDto contact, Long projectId) {
    projectContactRepository
        .findById(contact.getId())
        .orElseThrow(
            () -> new RuntimeException("ProjectContact not found with id: " + contact.getId()));

    var project =
        projectRepository
            .findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found with id: " + projectId));

    ProjectContactDbo projectContactDbo = projectContactMapper.updateDtoToDbo(contact);
    projectContactDbo.setProject(project);

    if (projectContactDbo.getContact().getId() == null) {
      var contactChoice = contactService.createContactChoice(projectContactDbo.getContact());
      projectContactDbo.setContact(contactChoice);
    } else {
      // Update existing contact
      var contactChoice = contactService.updateContactChoice(projectContactDbo.getContact());
      projectContactDbo.setContact(contactChoice);
    }

    return projectContactRepository.save(projectContactDbo);
  }

  @Override
  public ProjectContactDbo addOrUpdate(ProjectContactPutDto contact, Long projectId) {
    if (contact.getId() == null) {
      var create = projectContactMapper.putToCreate(contact);
      return add(create, projectId);
    } else {
      var update = projectContactMapper.putToUpdate(contact);
      return update(update, projectId);
    }
  }

  @Override
  public List<ProjectContactDbo> saveContactsForProject(
      Long projectId, List<ProjectContactPutDto> contacts) {
    // Get existing contacts for this project
    List<ProjectContactDbo> existingContacts = getContactsForProject(projectId);

    // If contacts is null or empty, delete all existing contacts
    if (contacts == null || contacts.isEmpty()) {
      if (!existingContacts.isEmpty()) {
        projectContactRepository.deleteAll(existingContacts);
      }
      return List.of();
    }

    // Build list of contact IDs that should remain
    List<Long> contactIdsToKeep = new ArrayList<>();
    for (var contact : contacts) {
      if (contact.getId() != null) {
        contactIdsToKeep.add(contact.getId());
      }
    }

    // Delete project contacts that are not in the new list
    List<ProjectContactDbo> contactsToDelete = new ArrayList<>();
    for (var existingContact : existingContacts) {
      if (!contactIdsToKeep.contains(existingContact.getId())) {
        contactsToDelete.add(existingContact);
      }
    }
    if (!contactsToDelete.isEmpty()) {
      projectContactRepository.deleteAll(contactsToDelete);
    }

    // Add or update the contacts in the request
    List<ProjectContactDbo> savedContacts = new ArrayList<>();
    for (var contact : contacts) {
      savedContacts.add(addOrUpdate(contact, projectId));
    }

    return savedContacts;
  }
}
