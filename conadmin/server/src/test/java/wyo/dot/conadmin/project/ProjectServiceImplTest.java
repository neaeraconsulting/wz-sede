package wyo.dot.conadmin.project;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.Revision;
import org.springframework.data.history.RevisionMetadata.RevisionType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import wyo.dot.conadmin.contact.service.ContactService;
import wyo.dot.conadmin.contact_type.ContactTypeService;
import wyo.dot.conadmin.contractor.ContractorService;
import wyo.dot.conadmin.delay.DelayRepository;
import wyo.dot.conadmin.internal.events.DatahubNotifier;
import wyo.dot.conadmin.internal.events.ProjectCreatedEvent;
import wyo.dot.conadmin.internal.events.ProjectDeletedEvent;
import wyo.dot.conadmin.internal.events.ProjectUpdatedEvent;
import wyo.dot.conadmin.internal.events.RoadEventCreatedEvent;
import wyo.dot.conadmin.internal.events.RoadEventDeletedEvent;
import wyo.dot.conadmin.internal.events.RoadEventUpdatedEvent;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.project.service.ProjectPutDto;
import wyo.dot.conadmin.project.service.ProjectService;
import wyo.dot.conadmin.project.service.ProjectStatusDto;
import wyo.dot.conadmin.road_event.repo.RoadEventRepository;
import wyo.dot.conadmin.road_event.repo.RoadEventUpdateSourceDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventUpdateSourceRepository;
import wyo.dot.conadmin.road_event.repo.RoadEventWorkTypeDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventWorkTypeRepository;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventRepository;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.ContactFixtures;
import wyo.dot.conadmin.util.ContractorFixtures;
import wyo.dot.conadmin.util.DelayFixtures;
import wyo.dot.conadmin.util.ProjectFixtures;

/**
 * Extends {@link BaseTestContainerTest} for the shared Kafka/Postgres containers and its per-test
 * truncation. This class writes projects, road events and sub-events and previously cleaned up
 * nothing, so its rows leaked into every class that ran after it.
 */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = {
      "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
      "spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.ByteArraySerializer",
      "spring.kafka.listener.auto-startup=true"
    })
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ProjectServiceImplTest extends BaseTestContainerTest {

  @Autowired private ProjectService projectService;
  @Autowired private ContactService contactService;
  @Autowired private ContactTypeService contactTypeService;
  @Autowired private ContractorService contractorService;
  @Autowired private ProjectRepository projectRepository;
  @Autowired private RoadEventRepository roadEventRepository;
  @Autowired private RoadSubEventRepository roadSubEventRepository;
  @Autowired private DelayRepository delayRepository;
  @Autowired private RoadEventWorkTypeRepository roadEventWorkTypeDboRepository;
  @Autowired private RoadEventUpdateSourceRepository roadEventUpdateSourceRepository;

  @MockitoBean private DatahubNotifier roadEventKafkaNotifier;

  @Test
  void whenGetAllProjects_thenShouldReturnListOfProjects() {
    for (int i = 0; i < 25; i++) {
      projectService.add(ProjectFixtures.buildFakeProjectPutDto(null));
    }
    var all = projectService.getAll(Pageable.ofSize(20), false, null, null, List.of(), null);
    assertNotNull(all);
    assertEquals(20, all.getContent().size(), "Should return 20 projects");
    assertTrue(all.getTotalElements() >= 25, "Should return at least 25 projects available");
  }

  @Test
  void whenGetAllProjectsWithSearch_thenShouldReturnFilteredProjects() {
    var uniqueSuffix = UUID.randomUUID().toString();
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("Project 1" + uniqueSuffix);
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("Project 2" + uniqueSuffix);
    var request3 = ProjectFixtures.buildFakeProjectPutDto(null);
    request3.setName("Project 3" + uniqueSuffix);

    projectService.add(request1);
    projectService.add(request2);
    projectService.add(request3);

    var results =
        projectService.getAll(Pageable.ofSize(10), false, uniqueSuffix, null, List.of(), null);
    assertNotNull(results);
    assertTrue(
        results.getContent().size() >= 2,
        "Should return at least 2 projects containing the unique suffix");
    assertTrue(
        results.getContent().stream()
            .allMatch(p -> p.getName().toLowerCase().contains(uniqueSuffix)),
        "All results should contain the unique suffix in the name");
  }

  @Test
  void whenGetAllProjectsWithoutRoadEvent_thenShouldReturnOnlyProjectsWithoutRoadEvents() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create project with road event
    var projectWithRoadEvent = ProjectFixtures.buildFakeProjectPutDto(null);
    projectWithRoadEvent.setName("WithRoadEvent-" + uniqueSuffix);
    projectService.add(projectWithRoadEvent);

    // Create another project, then simulate road event deletion via repository
    var projectToRemoveRoadEvent = ProjectFixtures.buildFakeProjectPutDto(null);
    projectToRemoveRoadEvent.setName("WithoutRoadEvent-" + uniqueSuffix);
    var created = projectService.add(projectToRemoveRoadEvent);

    // Simulate road event being deleted by removing it directly
    var projectDbo = projectRepository.findById(created.getId()).orElseThrow();
    roadEventRepository.delete(projectDbo.getRoadEvent());

    // Query with withoutRoadEvent=true
    var resultsWithoutRoadEvent =
        projectService.getAll(Pageable.ofSize(100), true, uniqueSuffix, null, List.of(), null);
    assertNotNull(resultsWithoutRoadEvent);
    assertEquals(1, resultsWithoutRoadEvent.getContent().size(), "Should return only one project");
    assertTrue(
        resultsWithoutRoadEvent.getContent().stream().allMatch(p -> p.getRoadEvent() == null),
        "All results should have no road event");
    assertEquals(
        "WithoutRoadEvent-" + uniqueSuffix,
        resultsWithoutRoadEvent.getContent().getFirst().getName(),
        "Should return the project without road event");
  }

  @Test
  void whenGetAllProjectsWithRoadEventFilter_thenShouldReturnAllMatchingProjects() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create project with road event
    var projectWithRoadEvent = ProjectFixtures.buildFakeProjectPutDto(null);
    projectWithRoadEvent.setName("WithRoadEvent-" + uniqueSuffix);
    projectService.add(projectWithRoadEvent);

    // Create another project, then simulate road event deletion via repository
    var projectToRemoveRoadEvent = ProjectFixtures.buildFakeProjectPutDto(null);
    projectToRemoveRoadEvent.setName("WithoutRoadEvent-" + uniqueSuffix);
    var created = projectService.add(projectToRemoveRoadEvent);

    // Simulate road event being deleted by removing it directly
    var projectDbo = projectRepository.findById(created.getId()).orElseThrow();
    roadEventRepository.delete(projectDbo.getRoadEvent());

    // Query with withoutRoadEvent=false (should return both)
    var allResults =
        projectService.getAll(Pageable.ofSize(100), false, uniqueSuffix, null, List.of(), null);
    assertNotNull(allResults);
    assertEquals(2, allResults.getContent().size(), "Should return both projects");
  }

  @Test
  void whenGetProjectById_thenShouldReturnProject() {
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var project = projectService.add(request);
    assertNotNull(project);
    var found = projectService.getById(project.getId());
    assertNotNull(found);
    assertEquals(project.getId(), found.getId(), "Should return the same project ID");
    assertEquals(request.getName(), found.getName(), "Should return the same project name");
    assertEquals(request.getNumber(), found.getNumber(), "Should return the same project number");
    assertEquals(
        request.getDescription(),
        found.getDescription(),
        "Should return the same project description");
    assertEquals(request.getNotes(), found.getNotes(), "Should return the same project notes");
    assertEquals(
        request.getHyperlink(), found.getHyperlink(), "Should return the same project hyperlink");
    assertEquals(
        request.getStatus().getValue(),
        found.getStatus().getValue(),
        "Should return the same project status");
    assertEquals(
        found.getRoadEvent().getRoadSubEvents().size(),
        project.getRoadEvent().getRoadSubEvents().size(),
        "Should return the same project road sub events");
  }

  @Test
  void whenGetProjectByInvalidId_thenShouldReturnEntityNotFoundException() {
    assertThrows(EntityNotFoundException.class, () -> projectService.getById(Long.MAX_VALUE));
  }

  @Test
  void whenCreateProject_thenShouldReturnSavedProjectId() {
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var project = projectService.add(request);
    assertNotNull(project);
    assertTrue(project.getId() > 0, "Should return a positive project ID");
  }

  @Test
  void whenCreateProjectWithExistingContacts_ShouldLinkContacts() {
    var existing = contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var origFirst = existing.getFirstName();
    var origLast = existing.getLastName();
    var origEmail = existing.getEmail();
    var origPhone = existing.getPhone();

    var projectContact = ProjectFixtures.buildFakeProjectContactPutDto();
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var reqC = projectContact.getContact();
    reqC.setId(existing.getId());
    reqC.setFirstName(origFirst);
    reqC.setLastName(origLast);
    reqC.setEmail(origEmail);
    reqC.setPhone(origPhone);
    reqC.setActive(existing.isActive());
    projectContact.setContactType(contactType);

    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    request.setContacts(List.of(projectContact));

    var project = projectService.add(request);
    var pc = project.getContacts().getFirst();
    var linked = pc.getContact();

    assertAll(
        () -> assertNotNull(project),
        () -> assertEquals(1, project.getContacts().size(), "one contact"),
        () -> assertNotNull(linked),
        () -> assertEquals(existing.getId(), linked.getId(), "links existing id"));

    var persisted = contactService.getContactChoiceById(existing.getId());
    assertAll(
        () -> assertEquals(origFirst, persisted.getFirstName(), "first unchanged"),
        () -> assertEquals(origLast, persisted.getLastName(), "last unchanged"),
        () -> assertEquals(origEmail, persisted.getEmail(), "email unchanged"),
        () -> assertEquals(origPhone, persisted.getPhone(), "phone unchanged"));
  }

  @Test
  void whenCreateProjectWithChangesToExistingContacts_ShouldUpdateAndLinkContacts() {
    var existing = contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var newFirst = existing.getFirstName() + " UPDATED";
    var newLast = existing.getLastName() + " UPDATED";
    var newEmail = "updated." + existing.getEmail();
    var newPhone = "555-UPDATED";
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var projectContact = ProjectFixtures.buildFakeProjectContactPutDto();
    var reqC = projectContact.getContact();
    reqC.setId(existing.getId());
    reqC.setFirstName(newFirst);
    reqC.setLastName(newLast);
    reqC.setEmail(newEmail);
    reqC.setPhone(newPhone);
    reqC.setActive(existing.isActive());
    projectContact.setContactType(contactType);
    request.setContacts(List.of(projectContact));

    var project = projectService.add(request);
    var projectContactRes = project.getContacts().getFirst();
    var contact = projectContactRes.getContact();

    assertAll(
        () -> assertNotNull(project),
        () -> assertEquals(1, project.getContacts().size(), "one contact"),
        () -> assertNotNull(contact),
        () -> assertEquals(existing.getId(), contact.getId(), "same contact id"),
        () ->
            assertEquals(
                contactType.getId(), projectContactRes.getContactType().getId(), "contact type id"),
        () -> assertEquals(newFirst, contact.getFirstName(), "first"),
        () -> assertEquals(newLast, contact.getLastName(), "last"),
        () -> assertEquals(newEmail, contact.getEmail(), "email"),
        () -> assertEquals(newPhone, contact.getPhone(), "phone"));

    var persisted = contactService.getContactChoiceById(existing.getId());
    assertAll(
        () -> assertEquals(newFirst, persisted.getFirstName(), "db first"),
        () -> assertEquals(newLast, persisted.getLastName(), "db last"),
        () -> assertEquals(newEmail, persisted.getEmail(), "db email"),
        () -> assertEquals(newPhone, persisted.getPhone(), "db phone"));
  }

  @Test
  void whenCreateProjectWithNewContact_ShouldCreateContactAndLink() {
    var req = ProjectFixtures.buildFakeProjectPutDto(null);
    var reqContactType = contactTypeService.getAllContactTypes().getFirst();

    var link = ProjectFixtures.buildFakeProjectContactPutDto();
    link.setContactType(reqContactType);
    var reqContact = link.getContact();
    req.setContacts(List.of(link));

    var project = projectService.add(req);
    var pc = project.getContacts().getFirst();
    var contact = pc.getContact();
    var contactType = pc.getContactType();

    assertAll(
        () -> assertNotNull(project),
        () -> assertEquals(1, project.getContacts().size(), "one contact"),
        () -> assertNotNull(contact),
        () -> assertNotNull(contactType),
        () -> assertTrue(contact.getId() > 0, "new contact has positive id"),
        // matches request payload
        () -> assertEquals(reqContact.getFirstName(), contact.getFirstName(), "first"),
        () -> assertEquals(reqContact.getLastName(), contact.getLastName(), "last"),
        () -> assertEquals(reqContact.getEmail(), contact.getEmail(), "email"),
        () -> assertEquals(reqContact.getPhone(), contact.getPhone(), "phone"),
        () -> assertEquals(reqContactType.getId(), contactType.getId(), "contact type id"));
  }

  @Test
  void whenCreateProjectWithInvalidData_thenShouldReturnException() {
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    request.setNumber(null);

    assertThrows(DataIntegrityViolationException.class, () -> projectService.add(request));
  }

  @Test
  void whenUpdateProject_thenShouldReturnUpdatedProject() {
    // TODO: When implementing features for creating/updating
    // contacts,contractors,devices,etc. include
    //  assertions that those entities were also updated in this flow
    var testDelay = delayRepository.save(DelayFixtures.buildTestDelay("Proj Delay"));

    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var project = projectService.add(request);
    assertNotNull(project);

    ProjectPutDto updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);
    // Set the delay code for all sub-events
    updateRequest
        .getRoadEvent()
        .getRoadSubEvents()
        .forEach(subEvent -> subEvent.setDelayCode(testDelay.getId()));
    var updated = projectService.update(updateRequest);

    assertNotNull(updated);
    assertEquals(project.getId(), updated.getId(), "Should return the same project ID");
    assertEquals(updateRequest.getName(), updated.getName(), "Should return the same project name");
    assertEquals(
        updateRequest.getNumber(), updated.getNumber(), "Should return the same project number");
    assertEquals(
        updateRequest.getDescription(),
        updated.getDescription(),
        "Should return the same project description");
    assertEquals(
        updateRequest.getNotes(), updated.getNotes(), "Should return the same project notes");
    assertEquals(
        updateRequest.getHyperlink(),
        updated.getHyperlink(),
        "Should return the same project hyperlink");

    // Verify all sub events delay round-trips through project update
    updated
        .getRoadEvent()
        .getRoadSubEvents()
        .forEach(
            subEvent -> {
              assertNotNull(
                  subEvent.getDelayCode(), "Delay should be present after project update");
              assertEquals(
                  testDelay.getId(),
                  subEvent.getDelayCode().getCode(),
                  "Delay code should match after project update");
            });
  }

  @Test
  void whenUpdateProjectWithInvalidId_thenShouldReturnEntityNotFoundException() {
    var projectUpdateRequest = new ProjectPutDto();
    projectUpdateRequest.setId(Long.MAX_VALUE);
    assertThrows(EntityNotFoundException.class, () -> projectService.update(projectUpdateRequest));
  }

  @Test
  void whenCreateProjectWithMultipleContacts_ShouldLinkAllContacts() {
    var existingContact1 =
        contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var existingContact2 =
        contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType1 = contactTypeService.getAllContactTypes().getFirst();
    var contactType2 =
        contactTypeService.getAllContactTypes().stream().skip(1).findFirst().orElse(contactType1);

    var contactPutDto1 = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact1 = contactPutDto1.getContact();
    contact1.setId(existingContact1.getId());
    contact1.setFirstName(existingContact1.getFirstName());
    contact1.setLastName(existingContact1.getLastName());
    contact1.setEmail(existingContact1.getEmail());
    contact1.setPhone(existingContact1.getPhone());
    contact1.setActive(existingContact1.isActive());
    contactPutDto1.setContactType(contactType1);

    var contactPutDto2 = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact2 = contactPutDto2.getContact();
    contact2.setId(existingContact2.getId());
    contact2.setFirstName(existingContact2.getFirstName());
    contact2.setLastName(existingContact2.getLastName());
    contact2.setEmail(existingContact2.getEmail());
    contact2.setPhone(existingContact2.getPhone());
    contact2.setActive(existingContact2.isActive());
    contactPutDto2.setContactType(contactType2);

    request.setContacts(List.of(contactPutDto1, contactPutDto2));

    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(2, project.getContacts().size(), "Should have exactly two contacts");

    var contactIds =
        project.getContacts().stream()
            .map(pc -> pc.getContact().getId())
            .collect(java.util.stream.Collectors.toSet());

    assertTrue(
        contactIds.contains(existingContact1.getId()),
        "Project should be linked to first existing contact");
    assertTrue(
        contactIds.contains(existingContact2.getId()),
        "Project should be linked to second existing contact");
  }

  @Test
  void whenCreateProjectWithMixOfNewAndExistingContacts_ShouldHandleBoth() {
    var existingContact =
        contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var existingContactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact = existingContactPutDto.getContact();
    contact.setId(existingContact.getId());
    contact.setFirstName(existingContact.getFirstName());
    contact.setLastName(existingContact.getLastName());
    contact.setEmail(existingContact.getEmail());
    contact.setPhone(existingContact.getPhone());
    contact.setActive(existingContact.isActive());
    existingContactPutDto.setContactType(contactType);

    var newContactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    newContactPutDto.setContactType(contactType);

    request.setContacts(List.of(existingContactPutDto, newContactPutDto));

    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(2, project.getContacts().size(), "Should have exactly two contacts");

    var hasExistingContact =
        project.getContacts().stream()
            .anyMatch(pc -> pc.getContact().getId().equals(existingContact.getId()));
    var hasNewContact =
        project.getContacts().stream()
            .anyMatch(pc -> !pc.getContact().getId().equals(existingContact.getId()));

    assertTrue(hasExistingContact, "Project should include the existing contact");
    assertTrue(hasNewContact, "Project should include the new contact");
  }

  @Test
  void whenCreateProjectWithSameContactMultipleTimes_ShouldCreateMultipleLinks() {
    var existingContact =
        contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType1 = contactTypeService.getAllContactTypes().getFirst();
    var contactType2 =
        contactTypeService.getAllContactTypes().stream().skip(1).findFirst().orElse(contactType1);

    var contactPutDto1 = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact1 = contactPutDto1.getContact();
    contact1.setId(existingContact.getId());
    contact1.setFirstName(existingContact.getFirstName());
    contact1.setLastName(existingContact.getLastName());
    contact1.setEmail(existingContact.getEmail());
    contact1.setPhone(existingContact.getPhone());
    contact1.setActive(existingContact.isActive());
    contactPutDto1.setContactType(contactType1);

    var contactPutDto2 = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact2 = contactPutDto2.getContact();
    contact2.setId(existingContact.getId());
    contact2.setFirstName(existingContact.getFirstName());
    contact2.setLastName(existingContact.getLastName());
    contact2.setEmail(existingContact.getEmail());
    contact2.setPhone(existingContact.getPhone());
    contact2.setActive(existingContact.isActive());
    contactPutDto2.setContactType(contactType2);

    request.setContacts(List.of(contactPutDto1, contactPutDto2));

    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(2, project.getContacts().size(), "Should have two project-contact links");

    var allContactsSame =
        project.getContacts().stream()
            .allMatch(pc -> pc.getContact().getId().equals(existingContact.getId()));
    assertTrue(allContactsSame, "All project contacts should reference the same contact");

    var contactTypes =
        project.getContacts().stream()
            .map(pc -> pc.getContactType().getId())
            .collect(java.util.stream.Collectors.toSet());
    assertEquals(2, contactTypes.size(), "Should have different contact types");
  }

  @Test
  void whenCreateProjectWithEmptyContactsList_ShouldCreateProjectWithoutContacts() {
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    request.setContacts(List.of());

    var project = projectService.add(request);
    assertNotNull(project);
    assertTrue(project.getContacts().isEmpty(), "Project should have no contacts");
  }

  @Test
  void whenCreateProjectWithNullContactsList_ShouldCreateProjectWithoutContacts() {
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    request.setContacts(null);

    var project = projectService.add(request);
    assertNotNull(project);
    assertTrue(
        project.getContacts() == null || project.getContacts().isEmpty(),
        "Project should have no contacts");
  }

  @Test
  void whenCreateProjectWithContactHavingNullEmail_ShouldCreateContact() {
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var contactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    contactPutDto.getContact().setEmail(null);
    contactPutDto.setContactType(contactType);

    request.setContacts(List.of(contactPutDto));

    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(1, project.getContacts().size(), "Should have one contact");
    var projectContact = project.getContacts().getFirst();
    assertNull(projectContact.getContact().getEmail(), "Contact email should be null");
  }

  @Test
  void whenCreateProjectWithContactHavingNullPhone_ShouldCreateContact() {
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var contactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    contactPutDto.getContact().setPhone(null);
    contactPutDto.setContactType(contactType);

    request.setContacts(List.of(contactPutDto));

    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(1, project.getContacts().size(), "Should have one contact");
    var projectContact = project.getContacts().getFirst();
    assertNull(projectContact.getContact().getPhone(), "Contact phone should be null");
  }

  @Test
  void whenUpdateProjectAddingNewContacts_ShouldAddContacts() {
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    request.setContacts(List.of());
    var project = projectService.add(request);
    assertNotNull(project);
    assertTrue(project.getContacts().isEmpty(), "Project should start with no contacts");

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var newContactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    newContactPutDto.setContactType(contactType);
    updateRequest.setContacts(List.of(newContactPutDto));

    var updatedProject = projectService.update(updateRequest);
    assertNotNull(updatedProject);

    assertEquals(
        1, updatedProject.getContacts().size(), "Project should have one contact after update");
  }

  @Test
  void whenUpdateProjectWithExistingContactsAndAddNew_ShouldAddNewContact() {
    var existingContact =
        contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var contactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact = contactPutDto.getContact();
    contact.setId(existingContact.getId());
    contact.setFirstName(existingContact.getFirstName());
    contact.setLastName(existingContact.getLastName());
    contact.setEmail(existingContact.getEmail());
    contact.setPhone(existingContact.getPhone());
    contact.setActive(existingContact.isActive());
    contactPutDto.setContactType(contactType);

    request.setContacts(List.of(contactPutDto));
    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(1, project.getContacts().size(), "Project should start with one contact");

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);
    var existingContactForUpdate = ProjectFixtures.buildFakeProjectContactPutDto();
    var existingContactData = existingContactForUpdate.getContact();
    existingContactData.setId(existingContact.getId());
    existingContactData.setFirstName(existingContact.getFirstName());
    existingContactData.setLastName(existingContact.getLastName());
    existingContactData.setEmail(existingContact.getEmail());
    existingContactData.setPhone(existingContact.getPhone());
    existingContactData.setActive(existingContact.isActive());
    existingContactForUpdate.setContactType(contactType);
    existingContactForUpdate.setId(project.getContacts().getFirst().getId());

    var newContactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    newContactPutDto.setContactType(contactType);

    updateRequest.setContacts(List.of(existingContactForUpdate, newContactPutDto));

    var updatedProject = projectService.update(updateRequest);
    assertNotNull(updatedProject);

    assertEquals(
        2, updatedProject.getContacts().size(), "Project should have two contacts after update");
  }

  @Test
  void whenUpdateProjectRemovingAllContacts_ShouldRemoveContacts() {
    var existingContact =
        contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var contactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact = contactPutDto.getContact();
    contact.setId(existingContact.getId());
    contact.setFirstName(existingContact.getFirstName());
    contact.setLastName(existingContact.getLastName());
    contact.setEmail(existingContact.getEmail());
    contact.setPhone(existingContact.getPhone());
    contact.setActive(existingContact.isActive());
    contactPutDto.setContactType(contactType);

    request.setContacts(List.of(contactPutDto));
    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(1, project.getContacts().size(), "Project should start with one contact");

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);
    updateRequest.setContacts(List.of()); // Remove all contacts

    var updatedProject = projectService.update(updateRequest);
    assertNotNull(updatedProject);
    assertTrue(
        updatedProject.getContacts().isEmpty(), "Project should have no contacts after update");
  }

  @Test
  void whenUpdateProjectRemovingOneOfManyContacts_ShouldRemoveOnlySpecifiedContact() {
    var existingContact1 =
        contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var existingContact2 =
        contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var contactPutDto1 = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact1 = contactPutDto1.getContact();
    contact1.setId(existingContact1.getId());
    contact1.setFirstName(existingContact1.getFirstName());
    contact1.setLastName(existingContact1.getLastName());
    contact1.setEmail(existingContact1.getEmail());
    contact1.setPhone(existingContact1.getPhone());
    contact1.setActive(existingContact1.isActive());
    contactPutDto1.setContactType(contactType);

    var contactPutDto2 = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact2 = contactPutDto2.getContact();
    contact2.setId(existingContact2.getId());
    contact2.setFirstName(existingContact2.getFirstName());
    contact2.setLastName(existingContact2.getLastName());
    contact2.setEmail(existingContact2.getEmail());
    contact2.setPhone(existingContact2.getPhone());
    contact2.setActive(existingContact2.isActive());
    contactPutDto2.setContactType(contactType);

    request.setContacts(List.of(contactPutDto1, contactPutDto2));
    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(2, project.getContacts().size(), "Project should start with two contacts");

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);
    // Only include the first contact in the update - should remove the second
    updateRequest.setContacts(List.of(contactPutDto1));

    var updatedProject = projectService.update(updateRequest);
    assertNotNull(updatedProject);

    assertEquals(
        1, updatedProject.getContacts().size(), "Project should have one contact after update");
    assertTrue(
        updatedProject.getContacts().stream()
            .anyMatch(pc -> pc.getContact().getId().equals(existingContact1.getId())),
        "Project should still contain first contact");
    assertFalse(
        updatedProject.getContacts().stream()
            .anyMatch(pc -> pc.getContact().getId().equals(existingContact2.getId())),
        "Project should not contain second contact");
  }

  @Test
  void whenUpdateProjectModifyingExistingContactInfo_ShouldUpdateContactInfo() {
    var existingContact =
        contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var contactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact = contactPutDto.getContact();
    contact.setId(existingContact.getId());
    contact.setFirstName(existingContact.getFirstName());
    contact.setLastName(existingContact.getLastName());
    contact.setEmail(existingContact.getEmail());
    contact.setPhone(existingContact.getPhone());
    contact.setActive(existingContact.isActive());
    contactPutDto.setContactType(contactType);

    request.setContacts(List.of(contactPutDto));
    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(1, project.getContacts().size(), "Project should start with one contact");

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);
    var modifiedContactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    var modifiedContact = modifiedContactPutDto.getContact();
    modifiedContact.setId(existingContact.getId());
    modifiedContact.setFirstName(existingContact.getFirstName() + " MODIFIED");
    modifiedContact.setLastName(existingContact.getLastName() + " MODIFIED");
    modifiedContact.setEmail("modified." + existingContact.getEmail());
    modifiedContact.setPhone(existingContact.getPhone());
    modifiedContact.setActive(existingContact.isActive());
    modifiedContactPutDto.setContactType(contactType);

    updateRequest.setContacts(List.of(modifiedContactPutDto));

    var updatedProject = projectService.update(updateRequest);
    assertNotNull(updatedProject);

    assertEquals(
        1, updatedProject.getContacts().size(), "Project should have one contact after update");
    var updatedProjectContact = updatedProject.getContacts().getFirst();
    assertEquals(
        modifiedContact.getFirstName(),
        updatedProjectContact.getContact().getFirstName(),
        "Contact first name should be updated");
    assertEquals(
        modifiedContact.getLastName(),
        updatedProjectContact.getContact().getLastName(),
        "Contact last name should be updated");
    assertEquals(
        modifiedContact.getEmail(),
        updatedProjectContact.getContact().getEmail(),
        "Contact email should be updated");
  }

  @Test
  void whenUpdateProjectChangingContactType_ShouldUpdateContactType() {
    var existingContact =
        contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType1 = contactTypeService.getAllContactTypes().getFirst();
    var contactType2 =
        contactTypeService.getAllContactTypes().stream().skip(1).findFirst().orElse(contactType1);

    var contactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact = contactPutDto.getContact();
    contact.setId(existingContact.getId());
    contact.setFirstName(existingContact.getFirstName());
    contact.setLastName(existingContact.getLastName());
    contact.setEmail(existingContact.getEmail());
    contact.setPhone(existingContact.getPhone());
    contact.setActive(existingContact.isActive());
    contactPutDto.setContactType(contactType1);

    request.setContacts(List.of(contactPutDto));
    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(1, project.getContacts().size(), "Project should start with one contact");

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);
    var modifiedContactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    var modifiedContact = modifiedContactPutDto.getContact();
    modifiedContact.setId(existingContact.getId());
    modifiedContact.setFirstName(existingContact.getFirstName());
    modifiedContact.setLastName(existingContact.getLastName());
    modifiedContact.setEmail(existingContact.getEmail());
    modifiedContact.setPhone(existingContact.getPhone());
    modifiedContact.setActive(existingContact.isActive());
    modifiedContactPutDto.setContactType(contactType2); // Change contact type

    updateRequest.setContacts(List.of(modifiedContactPutDto));

    var updatedProject = projectService.update(updateRequest);
    assertNotNull(updatedProject);

    assertEquals(
        1, updatedProject.getContacts().size(), "Project should have one contact after update");
    var updatedProjectContact = updatedProject.getContacts().getFirst();
    assertEquals(
        contactType2.getId(),
        updatedProjectContact.getContactType().getId(),
        "Contact type should be updated");
  }

  @Test
  void whenUpdateProjectWithNullContacts_ShouldRemoveAllContacts() {
    var existingContact =
        contactService.createContactChoice(ContactFixtures.buildFakeContactCreateDto());
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var contactPutDto = ProjectFixtures.buildFakeProjectContactPutDto();
    var contact = contactPutDto.getContact();
    contact.setId(existingContact.getId());
    contact.setFirstName(existingContact.getFirstName());
    contact.setLastName(existingContact.getLastName());
    contact.setEmail(existingContact.getEmail());
    contact.setPhone(existingContact.getPhone());
    contact.setActive(existingContact.isActive());
    contactPutDto.setContactType(contactType);

    request.setContacts(List.of(contactPutDto));
    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(1, project.getContacts().size(), "Project should start with one contact");

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);
    updateRequest.setContacts(null); // Set contacts to null

    var updatedProject = projectService.update(updateRequest);
    assertNotNull(updatedProject);

    assertTrue(
        updatedProject.getContacts() == null || updatedProject.getContacts().isEmpty(),
        "Project should have no contacts after update");
  }

  @Test
  void whenCreateProjectWithDuplicateContactsInList_ShouldHandleGracefully() {
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var contactType = contactTypeService.getAllContactTypes().getFirst();

    var contactPutDto1 = ProjectFixtures.buildFakeProjectContactPutDto();
    contactPutDto1.setContactType(contactType);

    var contactPutDto2 = ProjectFixtures.buildFakeProjectContactPutDto();
    contactPutDto2.getContact().setFirstName(contactPutDto1.getContact().getFirstName());
    contactPutDto2.getContact().setLastName(contactPutDto1.getContact().getLastName());
    contactPutDto2.getContact().setEmail(contactPutDto1.getContact().getEmail());
    contactPutDto2.getContact().setPhone(contactPutDto1.getContact().getPhone());
    contactPutDto2.setContactType(contactType);

    request.setContacts(List.of(contactPutDto1, contactPutDto2));

    var project = projectService.add(request);
    assertNotNull(project);
    assertEquals(2, project.getContacts().size(), "Should create two separate contact records");
  }

  @Test
  void whenUpdateProjectWithNoContractor_thenShouldRemoveExistingContractor() {
    var contractorRequest = ContractorFixtures.buildFakeContractorCreateDto();
    var existingContractor = contractorService.add(contractorRequest);

    var createRequest = ProjectFixtures.buildFakeProjectPutDto(null);
    createRequest.setContractor(
        ContractorFixtures.buildFakeContractorPutDto(existingContractor.getId()));
    var project = projectService.add(createRequest);

    assertNotNull(project.getContractor(), "Project should initially have a contractor");

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);
    updateRequest.setContractor(null);

    var updatedProject = projectService.update(updateRequest);

    assertNotNull(updatedProject, "Project should be updated");
    assertNull(updatedProject.getContractor(), "Project contractor should be removed");
  }

  @Test
  void whenUpdateProjectWithNewContractor_thenShouldCreateContractorAndLinkToProject() {
    var createRequest = ProjectFixtures.buildFakeProjectPutDto(null);
    var project = projectService.add(createRequest);

    assertNull(project.getContractor(), "Project should initially have no contractor");

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);
    updateRequest.setContractor(ContractorFixtures.buildFakeContractorPutDto());

    var updatedProject = projectService.update(updateRequest);

    assertNotNull(updatedProject, "Project should be updated");
    assertNotNull(updatedProject.getContractor(), "Project should have a contractor");
    assertNotNull(updatedProject.getContractor().getId(), "Contractor should have an ID");
    assertEquals(
        updateRequest.getContractor().getName(),
        updatedProject.getContractor().getName(),
        "Contractor names should match");
    assertEquals(
        updateRequest.getContractor().getAddr1(),
        updatedProject.getContractor().getAddr1(),
        "Contractor addresses should match");
  }

  @Test
  void whenUpdateProjectWithExistingContractorEdit_thenShouldUpdateContractorDetails() {
    var contractorRequest = ContractorFixtures.buildFakeContractorCreateDto();
    var existingContractor = contractorService.add(contractorRequest);

    var createRequest = ProjectFixtures.buildFakeProjectPutDto(null);
    createRequest.setContractor(
        ContractorFixtures.buildFakeContractorPutDto(existingContractor.getId()));
    var project = projectService.add(createRequest);

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);
    var contractorUpdate = ContractorFixtures.buildFakeContractorPutDto(existingContractor.getId());
    contractorUpdate.setName("Updated Contractor Name");
    contractorUpdate.setAddr1("Updated Address");
    updateRequest.setContractor(contractorUpdate);

    var updatedProject = projectService.update(updateRequest);

    assertNotNull(updatedProject, "Project should be updated");
    assertNotNull(updatedProject.getContractor(), "Project should have a contractor");
    assertEquals(
        existingContractor.getId(),
        updatedProject.getContractor().getId(),
        "Should be the same contractor ID");
    assertEquals(
        "Updated Contractor Name",
        updatedProject.getContractor().getName(),
        "Contractor name should be updated");
    assertEquals(
        "Updated Address",
        updatedProject.getContractor().getAddr1(),
        "Contractor address should be updated");
  }

  @Test
  void whenGetAllProjects_thenShouldReturnProjectsWithContractors() {
    var contractorRequest = ContractorFixtures.buildFakeContractorCreateDto();
    var contractor = contractorService.add(contractorRequest);
    assertNotNull(contractor);

    var projectRequest = ProjectFixtures.buildFakeProjectPutDto(null);
    projectRequest.setContractor(ContractorFixtures.buildFakeContractorPutDto(contractor.getId()));
    var project = projectService.add(projectRequest);
    assertNotNull(project);
    assertNotNull(project.getContractor());

    var allProjects =
        projectService
            .getAll(Pageable.ofSize(1000), false, null, null, List.of(), null)
            .getContent();
    assertNotNull(allProjects);
    assertFalse(allProjects.isEmpty(), "Should return at least one project");

    var foundProject =
        allProjects.stream()
            .filter(p -> p.getId().equals(project.getId()))
            .findFirst()
            .orElse(null);
    assertNotNull(foundProject, "Should find the created project in the list");
    assertNotNull(foundProject.getContractor(), "Project should have a contractor");
    assertEquals(
        contractor.getId(), foundProject.getContractor().getId(), "Contractor IDs should match");
  }

  @Test
  void whenGetProjectById_thenShouldReturnProjectWithContractor() {
    var contractorRequest = ContractorFixtures.buildFakeContractorCreateDto();
    var contractor = contractorService.add(contractorRequest);
    assertNotNull(contractor);

    var projectRequest = ProjectFixtures.buildFakeProjectPutDto(null);
    projectRequest.setContractor(ContractorFixtures.buildFakeContractorPutDto(contractor.getId()));
    var project = projectService.add(projectRequest);
    assertNotNull(project);
    assertNotNull(project.getContractor());

    var foundProject = projectService.getById(project.getId());
    assertNotNull(foundProject, "Should find the created project by ID");
    assertNotNull(foundProject.getContractor(), "Project should have a contractor");
    assertEquals(
        contractor.getId(), foundProject.getContractor().getId(), "Contractor IDs should match");
  }

  @Test
  void
      givenExistingProject_whenDeleteProject_projectAndAllRelatedResourcesDeleted_andAuditTrailCreated() {
    var projectRequest = ProjectFixtures.buildFakeProjectPutDto(null);
    var projectGetDto = projectService.add(projectRequest);
    var project = projectRepository.findById(projectGetDto.getId()).orElseThrow();

    projectService.delete(project.getKey());

    // Confirm all resources deleted
    Set<Long> subEventIds =
        project.getRoadEvent().getRoadSubEvents().stream()
            .map(RoadSubEventDbo::getId)
            .collect(Collectors.toSet());
    var roadEventWorkTypeIds =
        project.getRoadEvent().getWorkTypes().stream()
            .map(RoadEventWorkTypeDbo::getRoadEventWorkTypeId)
            .collect(Collectors.toSet());
    var updateSourceIds =
        project.getRoadEvent().getUpdateSources().stream()
            .map(RoadEventUpdateSourceDbo::getId)
            .collect(Collectors.toSet());
    assertTrue(projectRepository.findById(project.getKey()).isEmpty(), "Project should be deleted");
    assertTrue(
        roadEventRepository.findById(project.getRoadEvent().getId()).isEmpty(),
        "Road Event should be deleted");
    assertTrue(
        roadSubEventRepository.findAllById(subEventIds).isEmpty(),
        "All Sub Events should be deleted");
    assertTrue(
        roadEventWorkTypeDboRepository.findAllById(roadEventWorkTypeIds).isEmpty(),
        "Road Event Work Types should be deleted");
    assertTrue(
        roadEventUpdateSourceRepository.findAllById(updateSourceIds).isEmpty(),
        "Road Event Update Sources should be deleted");

    // Confirm all audit trails are maintained

    Optional<Revision<Integer, ProjectDbo>> lastProjectRevision =
        projectRepository.findLastChangeRevision(project.getKey());
    assertTrue(lastProjectRevision.isPresent(), "Project deletion should be tracked");
    assertEquals(
        RevisionType.DELETE,
        lastProjectRevision.get().getMetadata().getRevisionType(),
        "Last revision should be of type deleted");

    var lastRoadEventRevision =
        roadEventRepository.findLastChangeRevision(project.getRoadEvent().getId());
    assertTrue(lastRoadEventRevision.isPresent(), "Road Event Work deletion should be tracked");
    assertEquals(
        RevisionType.DELETE,
        lastRoadEventRevision.get().getMetadata().getRevisionType(),
        "Last revision should be of type deleted");

    for (var subEventId : subEventIds) {
      var lastSubEventRevision = roadSubEventRepository.findLastChangeRevision(subEventId);
      assertTrue(lastSubEventRevision.isPresent(), "Sub Event deletion should be tracked");
      assertEquals(
          RevisionType.DELETE,
          lastSubEventRevision.get().getMetadata().getRevisionType(),
          "Last revision should be of type deleted");
    }

    for (var roadEventWorkTypeId : roadEventWorkTypeIds) {
      var lastRoadEventWorkTypeRevision =
          roadEventWorkTypeDboRepository.findLastChangeRevision(roadEventWorkTypeId);
      assertTrue(
          lastRoadEventWorkTypeRevision.isPresent(),
          "Road Event Work Type deletion should be tracked");
      assertEquals(
          RevisionType.DELETE,
          lastRoadEventWorkTypeRevision.get().getMetadata().getRevisionType(),
          "Last revision should be of type deleted");
    }

    for (var updateSourceId : updateSourceIds) {
      var lastUpdateSourceRevision =
          roadEventUpdateSourceRepository.findLastChangeRevision(updateSourceId);
      assertTrue(
          lastUpdateSourceRevision.isPresent(),
          "Road Event Update Source deletion should be tracked");
      assertEquals(
          RevisionType.DELETE,
          lastProjectRevision.get().getMetadata().getRevisionType(),
          "Last revision should be of type deleted");
    }
  }

  @Test
  void givenExistingProject_whenDeleteProject_sendsProjectDeletedEvent() {
    var projectRequest = ProjectFixtures.buildFakeProjectPutDto(null);
    var projectGetDto = projectService.add(projectRequest);
    var project = projectRepository.findById(projectGetDto.getId()).orElseThrow();

    projectService.delete(project.getKey());

    // Datahub should be notified about the deletion/removal
    var captor = ArgumentCaptor.forClass(ProjectDeletedEvent.class);
    Mockito.verify(roadEventKafkaNotifier).onProjectDeleted(captor.capture());
    var sentMessage = captor.getValue();
    assertNotNull(sentMessage.getDeletedProto(), "Should send deleted");
    assertEquals(
        project.getKey(),
        sentMessage.getDeletedProto().getProjectId(),
        "Should include the project ID in the deletion");
  }

  @Test
  void givenProjectDoesNotExist_whenDeleteProject_returnsEntityNotFound() {
    assertThrows(
        EntityNotFoundException.class,
        () -> projectService.delete(-1L),
        "Project should not be found");
  }

  @Test
  void whenAddProject_sendsProjectCreatedEvent() {
    var projectRequest = ProjectFixtures.buildFakeProjectPutDto(null);

    projectService.add(projectRequest);

    // Verify ProjectCreatedEvent was sent
    var projectCaptor = ArgumentCaptor.forClass(ProjectCreatedEvent.class);
    Mockito.verify(roadEventKafkaNotifier).onProjectCreated(projectCaptor.capture());
    var sentProjectEvent = projectCaptor.getValue();
    assertNotNull(sentProjectEvent.getProjectCreated(), "Should send project created");
    assertNotNull(sentProjectEvent.getProjectCreated().getProject(), "Should include project data");
  }

  @Test
  void whenAddProjectWithRoadEvent_sendsRoadEventCreatedEvent() {
    var projectRequest = ProjectFixtures.buildFakeProjectPutDto(null);

    projectService.add(projectRequest);

    // Verify RoadEventCreatedEvent was sent
    var roadEventCaptor = ArgumentCaptor.forClass(RoadEventCreatedEvent.class);
    Mockito.verify(roadEventKafkaNotifier).onCreatedRoadEvent(roadEventCaptor.capture());
    var sentRoadEventEvent = roadEventCaptor.getValue();
    assertNotNull(sentRoadEventEvent.getCreated(), "Should send road event created");
    assertNotNull(sentRoadEventEvent.getCreated().getRoadEvent(), "Should include road event data");
  }

  @Test
  void whenUpdateProject_sendsProjectUpdatedEvent() {
    var projectRequest = ProjectFixtures.buildFakeProjectPutDto(null);
    var project = projectService.add(projectRequest);

    // Reset mock to clear the add() calls
    Mockito.reset(roadEventKafkaNotifier);

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);

    projectService.update(updateRequest);

    // Verify ProjectUpdatedEvent was sent
    var projectCaptor = ArgumentCaptor.forClass(ProjectUpdatedEvent.class);
    Mockito.verify(roadEventKafkaNotifier).onProjectUpdated(projectCaptor.capture());
    var sentProjectEvent = projectCaptor.getValue();
    assertNotNull(sentProjectEvent.getProjectUpdated(), "Should send project updated");
    assertNotNull(sentProjectEvent.getProjectUpdated().getProject(), "Should include project data");
  }

  @Test
  void whenUpdateProjectWithRoadEvent_sendsRoadEventUpdatedEvent() {
    var projectRequest = ProjectFixtures.buildFakeProjectPutDto(null);
    var project = projectService.add(projectRequest);

    // Reset mock to clear the add() calls
    Mockito.reset(roadEventKafkaNotifier);

    var updateRequest = ProjectFixtures.buildFakeProjectPutDtoFromExisting(project);

    projectService.update(updateRequest);

    // Verify RoadEventUpdatedEvent was sent
    var roadEventCaptor = ArgumentCaptor.forClass(RoadEventUpdatedEvent.class);
    Mockito.verify(roadEventKafkaNotifier).onUpdatedRoadEvent(roadEventCaptor.capture());
    var sentRoadEventEvent = roadEventCaptor.getValue();
    assertNotNull(sentRoadEventEvent.getUpdated(), "Should send road event updated");
    assertNotNull(sentRoadEventEvent.getUpdated().getRoadEvent(), "Should include road event data");
  }

  @Test
  void givenExistingProjectWithRoadEvent_whenDeleteProject_sendsRoadEventDeletedEvent() {
    var projectRequest = ProjectFixtures.buildFakeProjectPutDto(null);
    var projectGetDto = projectService.add(projectRequest);
    var project = projectRepository.findById(projectGetDto.getId()).orElseThrow();

    // Reset mock to clear the add() calls
    Mockito.reset(roadEventKafkaNotifier);

    projectService.delete(project.getKey());

    // Verify RoadEventDeletedEvent was sent
    var roadEventCaptor = ArgumentCaptor.forClass(RoadEventDeletedEvent.class);
    Mockito.verify(roadEventKafkaNotifier).onDeletedRoadEvent(roadEventCaptor.capture());
    var sentRoadEventEvent = roadEventCaptor.getValue();
    assertNotNull(sentRoadEventEvent.getRemoved(), "Should send road event deleted");
    assertTrue(
        sentRoadEventEvent.getRemoved().getRoadEventId() > 0, "Should include road event ID");
  }

  @Test
  void givenExistingProject_whenDeleteProject_sendsProjectAndRoadEventDeletedEvents() {
    var projectRequest = ProjectFixtures.buildFakeProjectPutDto(null);
    var projectGetDto = projectService.add(projectRequest);
    var project = projectRepository.findById(projectGetDto.getId()).orElseThrow();

    // Reset mock to clear the add() calls
    Mockito.reset(roadEventKafkaNotifier);

    projectService.delete(project.getKey());

    // Verify both events were sent
    var projectCaptor = ArgumentCaptor.forClass(ProjectDeletedEvent.class);
    Mockito.verify(roadEventKafkaNotifier).onProjectDeleted(projectCaptor.capture());

    var roadEventCaptor = ArgumentCaptor.forClass(RoadEventDeletedEvent.class);
    Mockito.verify(roadEventKafkaNotifier).onDeletedRoadEvent(roadEventCaptor.capture());

    var sentProjectEvent = projectCaptor.getValue();
    var sentRoadEventEvent = roadEventCaptor.getValue();

    assertNotNull(sentProjectEvent.getDeletedProto(), "Should send project deleted");
    assertEquals(
        project.getKey(),
        sentProjectEvent.getDeletedProto().getProjectId(),
        "Should include project ID");

    assertNotNull(sentRoadEventEvent.getRemoved(), "Should send road event deleted");
    assertEquals(
        project.getRoadEvent().getExternalId(),
        sentRoadEventEvent.getRemoved().getRoadEventId(),
        "Should include road event external ID");
  }

  @Test
  void whenGetAllProjectsWithDistrictFilter_thenShouldReturnProjectsWithMatchingDistricts() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create a project with districts "12345"
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setDistrictIds(List.of(1, 2, 3, 4, 5));
    request1.setName("AllDistricts-" + uniqueSuffix);
    projectService.add(request1);

    // Create a project with districts "13" (districts 1 and 3)
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("Districts1And3-" + uniqueSuffix);
    var projectDbo2 =
        projectRepository.findById(projectService.add(request2).getId()).orElseThrow();
    projectDbo2.setDistricts("1-3--");
    projectRepository.save(projectDbo2);

    // Create a project with districts "2" (only district 2)
    var request3 = ProjectFixtures.buildFakeProjectPutDto(null);
    request3.setName("District2Only-" + uniqueSuffix);
    var projectDbo3 =
        projectRepository.findById(projectService.add(request3).getId()).orElseThrow();
    projectDbo3.setDistricts("-2---");
    projectRepository.save(projectDbo3);

    // Filter by district 1 - should return projects with "AllDistricts" and "Districts1And3"
    var resultsDistrict1 =
        projectService.getAll(
            Pageable.ofSize(100), false, uniqueSuffix, List.of(1), List.of(), null);
    assertNotNull(resultsDistrict1);
    assertEquals(
        2, resultsDistrict1.getContent().size(), "Should return 2 projects with district 1");
    assertTrue(
        resultsDistrict1.getContent().stream()
            .allMatch(
                p ->
                    p.getName().contains("AllDistricts") || p.getName().contains("Districts1And3")),
        "Should only return projects containing district 1");
  }

  @Test
  void
      whenGetAllProjectsWithMultipleDistrictFilters_thenShouldReturnProjectsWithAnyOfTheDistricts() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create a project with district 1
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("District1-" + uniqueSuffix);
    var projectDbo1 =
        projectRepository.findById(projectService.add(request1).getId()).orElseThrow();
    projectDbo1.setDistricts("1----");
    projectRepository.save(projectDbo1);

    // Create a project with district 3
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("District3-" + uniqueSuffix);
    var projectDbo2 =
        projectRepository.findById(projectService.add(request2).getId()).orElseThrow();
    projectDbo2.setDistricts("--3--");
    projectRepository.save(projectDbo2);

    // Create a project with district 5
    var request3 = ProjectFixtures.buildFakeProjectPutDto(null);
    request3.setName("District5-" + uniqueSuffix);
    var projectDbo3 =
        projectRepository.findById(projectService.add(request3).getId()).orElseThrow();
    projectDbo3.setDistricts("----5");
    projectRepository.save(projectDbo3);

    // Filter by districts 1 and 3 - should return projects with district 1 OR district 3
    var results =
        projectService.getAll(
            Pageable.ofSize(100), false, uniqueSuffix, List.of(1, 3), List.of(), null);
    assertNotNull(results);
    assertEquals(2, results.getContent().size(), "Should return 2 projects with district 1 or 3");
    assertTrue(
        results.getContent().stream()
            .allMatch(p -> p.getName().contains("District1") || p.getName().contains("District3")),
        "Should only return projects with district 1 or 3");
  }

  @Test
  void
      whenGetAllProjectsWithDistrictAndSearchFilters_thenShouldReturnProjectsMatchingBothFilters() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create project with district 1 and matching name
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("Main Project-" + uniqueSuffix);
    var projectDbo1 =
        projectRepository.findById(projectService.add(request1).getId()).orElseThrow();
    projectDbo1.setDistricts("1----");
    projectRepository.save(projectDbo1);

    // Create project with district 2 and matching name
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("Main Project-" + uniqueSuffix);
    var projectDbo2 =
        projectRepository.findById(projectService.add(request2).getId()).orElseThrow();
    projectDbo2.setDistricts("-2---");
    projectRepository.save(projectDbo2);

    // Create project with district 1 but different name
    var request3 = ProjectFixtures.buildFakeProjectPutDto(null);
    request3.setName("Other Project-" + uniqueSuffix);
    var projectDbo3 =
        projectRepository.findById(projectService.add(request3).getId()).orElseThrow();
    projectDbo3.setDistricts("1----");
    projectRepository.save(projectDbo3);

    // Filter by district 1 AND search for "Main" - should only return first project
    var results =
        projectService.getAll(Pageable.ofSize(100), false, "Main", List.of(1), List.of(), null);
    assertNotNull(results);
    assertEquals(1, results.getContent().size(), "Should return 1 project matching both filters");
    assertEquals(
        "Main Project-" + uniqueSuffix,
        results.getContent().getFirst().getName(),
        "Should return the project matching both district 1 and search term");
  }

  @Test
  void whenGetAllProjectsWithEmptyDistrictList_thenShouldReturnProjectsIgnoringDistrictFilter() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create projects with different districts
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("Project1-" + uniqueSuffix);
    var projectDbo1 =
        projectRepository.findById(projectService.add(request1).getId()).orElseThrow();
    projectDbo1.setDistricts("1----");
    projectRepository.save(projectDbo1);

    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("Project2-" + uniqueSuffix);
    var projectDbo2 =
        projectRepository.findById(projectService.add(request2).getId()).orElseThrow();
    projectDbo2.setDistricts("-2---");
    projectRepository.save(projectDbo2);

    // Filter with empty district list - should return both projects
    var results =
        projectService.getAll(
            Pageable.ofSize(100), false, uniqueSuffix, List.of(), List.of(), null);
    assertNotNull(results);
    assertEquals(
        2, results.getContent().size(), "Should return all projects when district filter is empty");
  }

  @Test
  void whenGetAllProjectsWithNullDistrictIds_thenShouldIgnoreDistrictFilter() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create projects with different districts
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("Project-" + uniqueSuffix);
    var projectDbo1 =
        projectRepository.findById(projectService.add(request1).getId()).orElseThrow();
    projectDbo1.setDistricts("1----");
    projectRepository.save(projectDbo1);

    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("Project-" + uniqueSuffix);
    var projectDbo2 =
        projectRepository.findById(projectService.add(request2).getId()).orElseThrow();
    projectDbo2.setDistricts("----5");
    projectRepository.save(projectDbo2);

    // Filter with null district list - should return both projects
    var results =
        projectService.getAll(Pageable.ofSize(100), false, uniqueSuffix, null, List.of(), null);
    assertNotNull(results);
    assertEquals(
        2, results.getContent().size(), "Should return all projects when district filter is null");
  }

  @Test
  void whenGetAllProjectsWithInvalidDistrictId_thenShouldNotReturnProjectsWithoutThatDistrict() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create a project with district 1
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("District1Project-" + uniqueSuffix);
    var projectDbo1 =
        projectRepository.findById(projectService.add(request1).getId()).orElseThrow();
    projectDbo1.setDistricts("1----");
    projectRepository.save(projectDbo1);

    // Filter by district 3 - should return no results
    var results =
        projectService.getAll(
            Pageable.ofSize(100), false, uniqueSuffix, List.of(3), List.of(), null);
    assertNotNull(results);
    assertEquals(
        0,
        results.getContent().size(),
        "Should return no projects when filtering by district not in the project");
  }

  @Test
  void whenGetAllProjectsWithStatusFilter_thenShouldReturnProjectsWithMatchingStatus() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create a project with active status ("A")
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("ActiveProject-" + uniqueSuffix);
    request1.setStatus(ProjectStatusDto.ACTIVE);
    projectService.add(request1);

    // Create a project with suspended status ("S")
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("SuspendedProject-" + uniqueSuffix);
    request2.setStatus(ProjectStatusDto.SUSPENDED);
    projectService.add(request2);

    // Filter by status "A" - should return only the active project
    var resultsActive =
        projectService.getAll(Pageable.ofSize(100), false, uniqueSuffix, null, List.of("A"), null);
    assertNotNull(resultsActive);
    assertEquals(
        1, resultsActive.getContent().size(), "Should return 1 project with active status");
    assertTrue(
        resultsActive.getContent().stream().allMatch(p -> p.getName().contains("ActiveProject")),
        "Should only return the active project");
  }

  @Test
  void whenGetAllProjectsWithMultipleStatusFilters_thenShouldReturnProjectsWithAnyStatus() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create a project with active status ("A")
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("ActiveProject-" + uniqueSuffix);
    request1.setStatus(ProjectStatusDto.ACTIVE);
    projectService.add(request1);

    // Create a project with suspended status ("S")
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("SuspendedProject-" + uniqueSuffix);
    request2.setStatus(ProjectStatusDto.SUSPENDED);
    projectService.add(request2);

    // Filter by both statuses "A" and "S" - should return both projects
    var resultsWithAorS =
        projectService.getAll(
            Pageable.ofSize(100), false, uniqueSuffix, null, List.of("A", "S"), null);
    assertNotNull(resultsWithAorS);
    assertEquals(
        2, resultsWithAorS.getContent().size(), "Should return 2 projects with status A or S");
    assertTrue(
        resultsWithAorS.getContent().stream().anyMatch(p -> p.getName().contains("ActiveProject")),
        "Should include the active project");
    assertTrue(
        resultsWithAorS.getContent().stream()
            .anyMatch(p -> p.getName().contains("SuspendedProject")),
        "Should include the suspended project");
  }

  @Test
  void whenGetAllProjectsWithStatusAndSearchFilters_thenShouldReturnProjectsMatchingBothFilters() {
    var uniqueSuffix = UUID.randomUUID().toString();
    var otherUniqueSuffix = UUID.randomUUID().toString();

    // Create an active project matching search term
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("MainProject-" + uniqueSuffix);
    request1.setStatus(ProjectStatusDto.ACTIVE);
    projectService.add(request1);

    // Create a suspended project matching search term
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("MainProject-" + uniqueSuffix);
    request2.setStatus(ProjectStatusDto.SUSPENDED);
    projectService.add(request2);

    // Create an active project not matching search term
    var request3 = ProjectFixtures.buildFakeProjectPutDto(null);
    request3.setName("OtherProject-" + otherUniqueSuffix);
    request3.setStatus(ProjectStatusDto.ACTIVE);
    projectService.add(request3);

    var results =
        projectService.getAll(Pageable.ofSize(100), false, uniqueSuffix, null, List.of("A"), null);
    assertNotNull(results);
    assertEquals(
        1,
        results.getContent().size(),
        "Should return 1 project matching both status and search filters");
    assertTrue(
        results.getContent().stream().allMatch(p -> p.getName().contains("MainProject")),
        "Should return project matching search term");
    assertTrue(
        results.getContent().stream().allMatch(p -> p.getStatus().equals(ProjectStatusDto.ACTIVE)),
        "Should return project with active status");
  }

  @Test
  void
      whenGetAllProjectsWithStatusAndDistrictFilters_thenShouldReturnProjectsMatchingBothFilters() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create an active project with district 1
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("ActiveDistrict1-" + uniqueSuffix);
    request1.setStatus(ProjectStatusDto.ACTIVE);
    request1.setDistrictIds(List.of(1));
    projectService.add(request1);

    // Create a suspended project with district 1
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("SuspendedDistrict1-" + uniqueSuffix);
    request2.setDistrictIds(List.of(1));
    request2.setStatus(ProjectStatusDto.SUSPENDED);
    projectService.add(request2);

    // Create an active project with district 2
    var request3 = ProjectFixtures.buildFakeProjectPutDto(null);
    request3.setName("ActiveDistrict2-" + uniqueSuffix);
    var projectDbo3 =
        projectRepository.findById(projectService.add(request3).getId()).orElseThrow();
    projectDbo3.setStatus("A");
    projectDbo3.setDistricts("-2---");
    projectRepository.save(projectDbo3);

    // Filter by status "A" AND district 1 - should return only first project
    var results =
        projectService.getAll(
            Pageable.ofSize(100), false, uniqueSuffix, List.of(1), List.of("A"), null);
    assertNotNull(results);
    assertEquals(
        1,
        results.getContent().size(),
        "Should return 1 project matching both status and district filters");
    assertTrue(
        results.getContent().stream().allMatch(p -> p.getName().contains("ActiveDistrict1")),
        "Should return project with active status and district 1");
  }

  @Test
  void whenGetAllProjectsWithEmptyStatusFilter_thenShouldReturnAllProjects() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create an active project
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setStatus(ProjectStatusDto.ACTIVE);
    request1.setName("ActiveProject-" + uniqueSuffix);
    projectService.add(request1);

    // Create a suspended project
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setStatus(ProjectStatusDto.SUSPENDED);
    request2.setName("SuspendedProject-" + uniqueSuffix);
    projectService.add(request2);

    // Query with null status list - should return both
    var results =
        projectService.getAll(Pageable.ofSize(100), false, uniqueSuffix, null, List.of(), null);
    assertNotNull(results);
    assertEquals(
        2, results.getContent().size(), "Should return all projects when status filter is null");
  }

  @Test
  void whenGetAllProjectsWithNullStatusFilter_thenShouldReturnAllProjects() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create an active project
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setStatus(ProjectStatusDto.ACTIVE);
    request1.setName("ActiveProject-" + uniqueSuffix);
    projectService.add(request1);

    // Create a suspended project
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setStatus(ProjectStatusDto.SUSPENDED);
    request2.setName("SuspendedProject-" + uniqueSuffix);
    projectService.add(request2);

    // Query with null status list - should return both
    var results =
        projectService.getAll(Pageable.ofSize(100), false, uniqueSuffix, null, null, null);
    assertNotNull(results);
    assertEquals(
        2, results.getContent().size(), "Should return all projects when status filter is null");
  }

  @Test
  void whenGetAllProjectsWithSuspendedStatusFilter_thenShouldReturnOnlySuspendedProjects() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create an active project
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("ActiveProject-" + uniqueSuffix);
    request1.setStatus(ProjectStatusDto.ACTIVE);
    projectService.add(request1);

    // Create a suspended project
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setStatus(ProjectStatusDto.SUSPENDED);
    request2.setName("SuspendedProject-" + uniqueSuffix);
    projectService.add(request2);

    // Filter by status "S" - should return only the suspended project
    var results =
        projectService.getAll(Pageable.ofSize(100), false, uniqueSuffix, null, List.of("S"), null);
    assertNotNull(results);
    assertEquals(1, results.getContent().size(), "Should return 1 project with suspended status");
    assertTrue(
        results.getContent().stream()
            .allMatch(p -> p.getStatus().equals(ProjectStatusDto.SUSPENDED)),
        "All results should have suspended status");
    assertTrue(
        results.getContent().stream().allMatch(p -> p.getName().contains("SuspendedProject")),
        "Should only return the suspended project");
  }

  @Test
  void whenGetAllProjectsWithWorkZoneTypeFilter_thenShouldReturnProjectsWithMatchingWorkZoneType() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create a project with a STATIC work zone type
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("StaticProject-" + uniqueSuffix);
    request1.getRoadEvent().setWorkZoneType(WorkZoneType.STATIC);
    projectService.add(request1);

    // Create a project with a MOVING work zone type
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("MovingProject-" + uniqueSuffix);
    request2.getRoadEvent().setWorkZoneType(WorkZoneType.MOVING);
    projectService.add(request2);

    // Filter by STATIC - should return only the first project
    var results =
        projectService.getAll(
            Pageable.ofSize(100), false, uniqueSuffix, null, List.of(), List.of("STATIC"));
    assertNotNull(results);
    assertEquals(
        1, results.getContent().size(), "Should return 1 project with STATIC work zone type");
    assertTrue(
        results.getContent().stream().allMatch(p -> p.getName().contains("StaticProject")),
        "Should only return the static project");
  }

  @Test
  void whenGetAllProjectsWithMultipleWorkZoneTypeFilters_thenShouldReturnMatchingProjects() {
    var uniqueSuffix = UUID.randomUUID().toString();

    // Create a project with a STATIC work zone type
    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("StaticProject-" + uniqueSuffix);
    request1.getRoadEvent().setWorkZoneType(WorkZoneType.STATIC);
    projectService.add(request1);

    // Create a project with a MOVING work zone type
    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("MovingProject-" + uniqueSuffix);
    request2.getRoadEvent().setWorkZoneType(WorkZoneType.MOVING);
    projectService.add(request2);

    // Create a project with a PLANNED_MOVING_AREA work zone type
    var request3 = ProjectFixtures.buildFakeProjectPutDto(null);
    request3.setName("PlannedProject-" + uniqueSuffix);
    request3.getRoadEvent().setWorkZoneType(WorkZoneType.PLANNED_MOVING_AREA);
    projectService.add(request3);

    // Filter by STATIC and MOVING - should return 2 projects
    var results =
        projectService.getAll(
            Pageable.ofSize(100),
            false,
            uniqueSuffix,
            null,
            List.of(),
            List.of("STATIC", "MOVING"));
    assertNotNull(results);
    assertEquals(
        2,
        results.getContent().size(),
        "Should return 2 projects with STATIC or MOVING work zone type");
  }

  @Test
  void whenGetAllProjectsWithNullWorkZoneTypeFilter_thenShouldReturnAllProjects() {
    var uniqueSuffix = UUID.randomUUID().toString();

    var request1 = ProjectFixtures.buildFakeProjectPutDto(null);
    request1.setName("Project1-" + uniqueSuffix);
    projectService.add(request1);

    var request2 = ProjectFixtures.buildFakeProjectPutDto(null);
    request2.setName("Project2-" + uniqueSuffix);
    projectService.add(request2);

    // Filter with null work zone types - should return all
    var results =
        projectService.getAll(Pageable.ofSize(100), false, uniqueSuffix, null, List.of(), null);
    assertNotNull(results);
    assertEquals(
        2,
        results.getContent().size(),
        "Should return all projects when work zone type filter is null");
  }
}
