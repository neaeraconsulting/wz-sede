package wyo.dot.conadmin.project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.junit.jupiter.Testcontainers;
import wyo.dot.conadmin.contact.service.ContactService;
import wyo.dot.conadmin.contact_type.ContactTypeMapper;
import wyo.dot.conadmin.contact_type.ContactTypeService;
import wyo.dot.conadmin.mappers.DateTimeMapper;
import wyo.dot.conadmin.project.repo.ProjectRepository;
import wyo.dot.conadmin.project.service.ProjectGetDto;
import wyo.dot.conadmin.project.service.ProjectPutDto;
import wyo.dot.conadmin.project.service.ProjectStatusDto;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactRepository;
import wyo.dot.conadmin.util.*;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProjectControllerTest extends BaseTestContainerTest {

  @Autowired private WebTestClient webTestClient;
  @Autowired private ContactService contactService;
  @Autowired private ContactTypeService contactTypeService;
  @Autowired private ProjectRepository projectRepository;
  @Autowired private ProjectContactRepository projectContactRepository;
  @Autowired private ContactTypeMapper contactTypeMapper;
  @Autowired private DateTimeMapper dateTimeMapper;

  @MockitoBean private KafkaTemplate<String, byte[]> kafkaTemplate;
  final String baseUrl = "/api/projects";

  @Test
  void givenRunningService_whenRequestingProjectById_thenShouldReturn200() {
    // create a project first so we can look it up
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    ProjectGetDto response =
        webTestClient
            .post()
            .uri(baseUrl)
            .bodyValue(request)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(ProjectGetDto.class)
            .returnResult()
            .getResponseBody();
    assertNotNull(response);
    // get the project we just created
    var res = webTestClient.get().uri(baseUrl + "/%d".formatted(response.getId())).exchange();
    res.expectStatus().isOk();
    var getRes = res.expectBody(ProjectGetDto.class).returnResult().getResponseBody();
    assertNotNull(getRes);
    assertEquals(response.getId(), getRes.getId());
    // TODO: Account for delay Choices being included in the response
    //    assertEquals(response.getRoadSubEvents().size(), getRes.getRoadSubEvents().size());
  }

  @Test
  void givenInvalidProjectId_whenRequestingProjectById_thenShouldReturn404() {
    // Try with a non-existent project ID
    int nonExistentId = 99999;
    webTestClient
        .get()
        .uri(baseUrl + "/%d".formatted(nonExistentId))
        .exchange()
        .expectStatus()
        .isNotFound();
  }

  @Test
  void givenNegativeProjectId_whenRequestingProjectById_thenShouldReturn400() {
    // Try with an invalid negative ID
    int invalidId = -1;
    webTestClient
        .get()
        .uri(baseUrl + "/%d".formatted(invalidId))
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void givenRunningService_whenRequestingProjects_thenShouldReturn200() {
    webTestClient.get().uri(baseUrl).exchange().expectStatus().isOk();
  }

  @Test
  void givenRunningService_whenRequestingProjects_thenShouldReturnListOfProjects() {
    webTestClient.get().uri(baseUrl).exchange().expectBodyList(ProjectGetDto.class);
  }

  @Test
  void givenRunningService_whenCreatingProject_thenShouldReturn200() {
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    var response = webTestClient.post().uri(baseUrl).bodyValue(request).exchange();

    response.expectStatus().isOk();
    var responseBody = response.expectBody(ProjectGetDto.class).returnResult().getResponseBody();

    assertNotNull(responseBody);
    assertEquals(request.getName(), responseBody.getName());
    assertEquals(request.getNumber(), responseBody.getNumber());
    assertEquals(request.getDescription(), responseBody.getDescription());
    assertEquals(
        dateTimeMapper.localDateToString(request.getEndAt()),
        dateTimeMapper.localDateToString(responseBody.getEndAt()));
    assertEquals(request.getNotes(), responseBody.getNotes());
    assertEquals(
        dateTimeMapper.localDateToString(request.getStartAt()),
        dateTimeMapper.localDateToString(responseBody.getStartAt()));
    assertEquals(request.getStatus().getValue(), responseBody.getStatus().getValue());
    assertEquals(request.getHyperlink(), responseBody.getHyperlink());
  }

  @Test
  void givenRunningService_whenUpdatingAProject_thenShouldReturnUpdatedProject() {
    // create a project
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    ProjectGetDto response =
        webTestClient
            .post()
            .uri(baseUrl)
            .bodyValue(request)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(ProjectGetDto.class)
            .returnResult()
            .getResponseBody();
    assertNotNull(response);
    // map the response to ProjectUpdateDto
    var projectUpdate = ProjectFixtures.buildFakeProjectPutDtoFromExisting(response);

    var updateRes = webTestClient.put().uri(baseUrl).bodyValue(projectUpdate).exchange();
    updateRes.expectStatus().isOk();
    var updated = updateRes.expectBody(ProjectGetDto.class).returnResult().getResponseBody();
    assertNotNull(updated);
    assertEquals(projectUpdate.getName(), updated.getName());
    assertEquals(projectUpdate.getNumber(), updated.getNumber());
    assertEquals(projectUpdate.getDescription(), updated.getDescription());
    assertEquals(
        dateTimeMapper.localDateToString(projectUpdate.getEndAt()),
        dateTimeMapper.localDateToString(updated.getEndAt()));
    assertEquals(projectUpdate.getNotes(), updated.getNotes());
    assertEquals(
        dateTimeMapper.localDateToString(projectUpdate.getStartAt()),
        dateTimeMapper.localDateToString(updated.getStartAt()));
    assertEquals(projectUpdate.getStatus().getValue(), updated.getStatus().getValue());
    assertEquals(projectUpdate.getHyperlink(), updated.getHyperlink());
    assertEquals(response.getId(), updated.getId());
  }

  @Test
  void givenRunningService_whenUpdatingAProjectWithInvalidId_thenShouldReturn404() {
    // create a project
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    ProjectGetDto response =
        webTestClient
            .post()
            .uri(baseUrl)
            .bodyValue(request)
            .exchange()
            .expectBody(ProjectGetDto.class)
            .returnResult()
            .getResponseBody();
    assertNotNull(response);
    // map the response to ProjectUpdateDto
    var projectUpdate = ProjectFixtures.buildFakeProjectPutDto(Long.MAX_VALUE);

    var updateRes = webTestClient.put().uri(baseUrl).bodyValue(projectUpdate).exchange();
    updateRes.expectStatus().isNotFound();
  }

  @Test
  void givenProjectWithContacts_whenRequestingProjectById_thenShouldIncludeContactData() {
    // create a project
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    ProjectGetDto project =
        webTestClient
            .post()
            .uri(baseUrl)
            .bodyValue(request)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(ProjectGetDto.class)
            .returnResult()
            .getResponseBody();
    assertNotNull(project);

    // create a contact
    var contactRequest = ContactFixtures.buildFakeContactCreateDto();
    var contact = contactService.createContactChoice(contactRequest);
    assertNotNull(contact);

    // get the first available contact type
    var contactTypes = contactTypeService.getAllContactTypes();
    assertFalse(contactTypes.isEmpty());
    var contactType = contactTypes.getFirst();
    // convert to dbo
    var contactTypeDbo = contactTypeMapper.dtoToDbo(contactType);

    // get the actual project entity from the database
    var projectEntity = projectRepository.findById(project.getId()).orElseThrow();

    // create a project contact relationship directly
    var projectContact = new ProjectContactDbo();
    projectContact.setProject(projectEntity);
    projectContact.setContact(contact);
    projectContact.setContactType(contactTypeDbo);
    projectContactRepository.save(projectContact);

    // get the project and verify contacts are included
    var getRes =
        webTestClient
            .get()
            .uri(baseUrl + "/%d".formatted(project.getId()))
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(ProjectGetDto.class)
            .returnResult()
            .getResponseBody();

    assertNotNull(getRes);
    assertNotNull(getRes.getContacts());
    assertFalse(getRes.getContacts().isEmpty());
    assertEquals(1, getRes.getContacts().size());

    var returnedContact = getRes.getContacts().getFirst();
    assertNotNull(returnedContact.getContact());
    assertNotNull(returnedContact.getContactType());
    assertEquals(contact.getEmail(), returnedContact.getContact().getEmail());
    assertEquals(contactType.getId(), returnedContact.getContactType().getId());
  }

  @Test
  void givenProject_whenRequestingProjectById_thenShouldIncludeContactsField() {
    // create a project
    var request = ProjectFixtures.buildFakeProjectPutDto(null);
    ProjectGetDto project =
        webTestClient
            .post()
            .uri(baseUrl)
            .bodyValue(request)
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(ProjectGetDto.class)
            .returnResult()
            .getResponseBody();
    assertNotNull(project);

    // get the specific project by ID and verify the contact attribute exists
    var response =
        webTestClient
            .get()
            .uri(baseUrl + "/{id}", project.getId())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(ProjectGetDto.class)
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    assertNotNull(
        response.getContacts(), "Contacts field should not be null - it should be an empty list");
  }

  @Test
  void
      givenMultipleProjects_whenRequestingProjectsWithDefaultSort_thenShouldReturnSortedByNameAscending() {
    // Create multiple projects with unique names using repository directly
    var uniqueSuffix = UUID.randomUUID().toString();
    var now = OffsetDateTime.now();

    var projectA = ProjectFixtures.getProjectDbo(now, now.plusDays(30));
    projectA.setKey(null);
    projectA.setName("Alpha Project " + uniqueSuffix);
    projectA.setProjectNumber("ALPHA-" + uniqueSuffix);
    projectA.setDistricts("12345");
    projectA.setStatus("A");

    var projectB = ProjectFixtures.getProjectDbo(now, now.plusDays(30));
    projectB.setKey(null);
    projectB.setName("Charlie Project " + uniqueSuffix);
    projectB.setProjectNumber("CHARLIE-" + uniqueSuffix);
    projectB.setDistricts("12345");
    projectB.setStatus("A");

    var projectC = ProjectFixtures.getProjectDbo(now, now.plusDays(30));
    projectC.setKey(null);
    projectC.setName("Bravo Project " + uniqueSuffix);
    projectC.setProjectNumber("BRAVO-" + uniqueSuffix);
    projectC.setDistricts("12345");
    projectC.setStatus("A");

    // Save projects directly to repository
    projectRepository.saveAll(List.of(projectA, projectB, projectC));

    // Get projects with default sorting (should be sorted by name ASC) and search for our unique
    // projects
    var response =
        webTestClient
            .get()
            .uri(uriBuilder -> uriBuilder.path(baseUrl).queryParam("search", uniqueSuffix).build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(String.class)
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    // Verify that projects appear in alphabetical order
    int alphaIndex = response.indexOf("Alpha Project " + uniqueSuffix);
    int bravoIndex = response.indexOf("Bravo Project " + uniqueSuffix);
    int charlieIndex = response.indexOf("Charlie Project " + uniqueSuffix);

    // All projects should be found
    assertNotEquals(-1, alphaIndex, "Alpha Project not found in response");
    assertNotEquals(-1, bravoIndex, "Bravo Project not found in response");
    assertNotEquals(-1, charlieIndex, "Charlie Project not found in response");

    // They should appear in alphabetical order
    assertTrue(alphaIndex < bravoIndex, "Alpha should appear before Bravo");
    assertTrue(bravoIndex < charlieIndex, "Bravo should appear before Charlie");
  }

  @Test
  void
      givenMultipleProjects_whenRequestingProjectsSortedByLastUpdated_thenShouldReturnSortedByLastUpdatedDescending() {
    // Create multiple projects with different lastUpdated times
    var uniqueSuffix = UUID.randomUUID();
    var now = OffsetDateTime.now();

    var project1 = ProjectFixtures.getProjectDbo(now, now.plusDays(30));
    project1.setName("First Created Project " + uniqueSuffix);
    project1.setProjectNumber("FIRST-" + uniqueSuffix);
    project1.setDistricts("12345");
    project1.setStatus("A");
    project1.setKey(null);
    project1 = projectRepository.save(project1);

    var project2 = ProjectFixtures.getProjectDbo(now, now.plusDays(30));
    project2.setName("Second Created Project " + uniqueSuffix);
    project2.setProjectNumber("SECOND-" + uniqueSuffix);
    project2.setDistricts("12345");
    project2.setStatus("A");
    project2.setKey(null);
    project2 = projectRepository.save(project2);

    var project3 = ProjectFixtures.getProjectDbo(now, now.plusDays(30));
    project3.setName("Third Created Project " + uniqueSuffix);
    project3.setProjectNumber("THIRD-" + uniqueSuffix);
    project3.setDistricts("12345");
    project3.setStatus("A");
    project3.setKey(null);
    project3 = projectRepository.save(project3);

    // Get projects sorted by lastUpdated descending and search for our unique projects
    var response =
        webTestClient
            .get()
            .uri(
                uriBuilder ->
                    uriBuilder
                        .path(baseUrl)
                        .queryParam("search", String.valueOf(uniqueSuffix))
                        .queryParam("pageable[sort]", "lastUpdated,desc")
                        .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(String.class)
            .returnResult()
            .getResponseBody();

    assertNotNull(response);

    // Verify that projects appear in order of lastUpdated descending
    int thirdIndex = response.indexOf(project3.getName());
    int secondIndex = response.indexOf(project2.getName());
    int firstIndex = response.indexOf(project1.getName());

    // All projects should be found
    assertNotEquals(-1, thirdIndex, "Third project not found in response");
    assertNotEquals(-1, secondIndex, "Second project not found in response");
    assertNotEquals(-1, firstIndex, "First project not found in response");

    // They should appear in descending order of lastUpdated
    assertTrue(
        thirdIndex < secondIndex,
        "Most recently updated project (Third) should appear before Second");
    assertTrue(secondIndex < firstIndex, "Second project should appear before First (oldest)");
  }

  @Test
  void givenExistingProject_whenDeletingProject_thenShouldDeleteProject() {
    var projectPutDto = ProjectFixtures.buildFakeProjectPutDto(null);
    var saved =
        webTestClient
            .post()
            .uri(baseUrl)
            .bodyValue(projectPutDto)
            .exchange()
            .expectBody(ProjectGetDto.class)
            .returnResult()
            .getResponseBody();
    assertNotNull(saved);

    webTestClient
        .delete()
        .uri("%s/%d".formatted(baseUrl, saved.getId()))
        .exchange()
        .expectStatus()
        .isOk();
  }

  @Test
  void
      givenMultipleProjects_whenRequestingProjectsWithStatusFilter_thenShouldReturnMatchingStatus() {
    // Create projects with different statuses via API
    var uniqueSuffix = UUID.randomUUID().toString();
    var now = OffsetDateTime.now();

    var activeProjectRequest =
        createProjectPutDto(
            "ActiveProject-" + uniqueSuffix,
            "ACTIVE-" + uniqueSuffix,
            ProjectStatusDto.ACTIVE,
            now,
            now.plusDays(30));
    var suspendedProjectRequest =
        createProjectPutDto(
            "SuspendedProject-" + uniqueSuffix,
            "SUSPENDED-" + uniqueSuffix,
            ProjectStatusDto.SUSPENDED,
            now,
            now.plusDays(30));

    // Save projects via API
    webTestClient
        .post()
        .uri(baseUrl)
        .bodyValue(activeProjectRequest)
        .exchange()
        .expectStatus()
        .isOk();

    webTestClient
        .post()
        .uri(baseUrl)
        .bodyValue(suspendedProjectRequest)
        .exchange()
        .expectStatus()
        .isOk();

    // Get projects with status filter for "ACTIVE"
    var response =
        webTestClient
            .get()
            .uri(
                uriBuilder ->
                    uriBuilder
                        .path(baseUrl)
                        .queryParam("search", uniqueSuffix)
                        .queryParam("statuses", ProjectStatusDto.ACTIVE.getShortName())
                        .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<TestPageImpl<ProjectGetDto>>() {})
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    // Verify that only the active project appears in response
    assertTrue(
        response.getContent().stream()
            .anyMatch(p -> p.getName().equals("ActiveProject-" + uniqueSuffix)),
        "Active project should be in response");
    assertFalse(
        response.getContent().stream()
            .anyMatch(p -> p.getName().equals("SuspendedProject-" + uniqueSuffix)),
        "Suspended project should not be in response");
  }

  @Test
  void
      givenMultipleProjects_whenRequestingProjectsWithMultipleStatuses_thenShouldReturnBothStatuses() {
    // Create projects with different statuses via API
    var uniqueSuffix = UUID.randomUUID().toString();
    var now = OffsetDateTime.now();

    var activeProjectRequest =
        createProjectPutDto(
            "ActiveProject-" + uniqueSuffix,
            "ACTIVE-" + uniqueSuffix,
            ProjectStatusDto.ACTIVE,
            now,
            now.plusDays(30));
    var suspendedProjectRequest =
        createProjectPutDto(
            "SuspendedProject-" + uniqueSuffix,
            "SUSPENDED-" + uniqueSuffix,
            ProjectStatusDto.SUSPENDED,
            now,
            now.plusDays(30));

    // Save projects via API
    webTestClient
        .post()
        .uri(baseUrl)
        .bodyValue(activeProjectRequest)
        .exchange()
        .expectStatus()
        .isOk();

    webTestClient
        .post()
        .uri(baseUrl)
        .bodyValue(suspendedProjectRequest)
        .exchange()
        .expectStatus()
        .isOk();

    // Get projects with both statuses "ACTIVE" and "SUSPENDED"
    var response =
        webTestClient
            .get()
            .uri(
                uriBuilder ->
                    uriBuilder
                        .path(baseUrl)
                        .queryParam("search", uniqueSuffix)
                        .queryParam(
                            "statuses",
                            ProjectStatusDto.ACTIVE.getShortName(),
                            ProjectStatusDto.SUSPENDED.getShortName())
                        .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<TestPageImpl<ProjectGetDto>>() {})
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    // Verify that both projects appear in response
    assertTrue(
        response.getContent().stream()
            .anyMatch(p -> p.getName().equals("ActiveProject-" + uniqueSuffix)),
        "Active project should be in response");
    assertTrue(
        response.getContent().stream()
            .anyMatch(p -> p.getName().equals("SuspendedProject-" + uniqueSuffix)),
        "Suspended project should be in response");
  }

  @Test
  void givenProjects_whenRequestingProjectsWithSuspendedStatus_thenShouldReturnOnlySuspended() {
    // Create projects with different statuses via API
    var uniqueSuffix = UUID.randomUUID().toString();
    var now = OffsetDateTime.now();

    var activeProjectRequest =
        createProjectPutDto(
            "ActiveProject-" + uniqueSuffix,
            "ACTIVE-" + uniqueSuffix,
            ProjectStatusDto.ACTIVE,
            now,
            now.plusDays(30));
    var suspendedProjectRequest =
        createProjectPutDto(
            "SuspendedProject-" + uniqueSuffix,
            "SUSPENDED-" + uniqueSuffix,
            ProjectStatusDto.SUSPENDED,
            now,
            now.plusDays(30));

    // Save projects via API
    webTestClient
        .post()
        .uri(baseUrl)
        .bodyValue(activeProjectRequest)
        .exchange()
        .expectStatus()
        .isOk();

    webTestClient
        .post()
        .uri(baseUrl)
        .bodyValue(suspendedProjectRequest)
        .exchange()
        .expectStatus()
        .isOk();

    // Get projects with status filter for "S" (suspended)
    var response =
        webTestClient
            .get()
            .uri(
                uriBuilder ->
                    uriBuilder
                        .path(baseUrl)
                        .queryParam("search", uniqueSuffix)
                        .queryParam("statuses", ProjectStatusDto.SUSPENDED.getShortName())
                        .build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<TestPageImpl<ProjectGetDto>>() {})
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    // Verify that only the suspended project appears in response
    assertFalse(
        response.getContent().stream()
            .anyMatch(p -> p.getName().equals("ActiveProject-" + uniqueSuffix)),
        "Active project should not be in response");
    assertTrue(
        response.getContent().stream()
            .anyMatch(p -> p.getName().equals("SuspendedProject-" + uniqueSuffix)),
        "Suspended project should be in response");
  }

  @Test
  void givenProjects_whenRequestingProjectsWithoutStatusFilter_thenShouldReturnAllProjects() {
    // Create projects with different statuses via API
    var uniqueSuffix = UUID.randomUUID().toString();
    var now = OffsetDateTime.now();

    var activeProjectRequest =
        createProjectPutDto(
            "ActiveProject-" + uniqueSuffix,
            "ACTIVE-" + uniqueSuffix,
            ProjectStatusDto.ACTIVE,
            now,
            now.plusDays(30));
    var suspendedProjectRequest =
        createProjectPutDto(
            "SuspendedProject-" + uniqueSuffix,
            "SUSPENDED-" + uniqueSuffix,
            ProjectStatusDto.SUSPENDED,
            now,
            now.plusDays(30));

    // Save projects via API
    webTestClient
        .post()
        .uri(baseUrl)
        .bodyValue(activeProjectRequest)
        .exchange()
        .expectStatus()
        .isOk();

    webTestClient
        .post()
        .uri(baseUrl)
        .bodyValue(suspendedProjectRequest)
        .exchange()
        .expectStatus()
        .isOk();

    // Get projects without status filter
    var response =
        webTestClient
            .get()
            .uri(uriBuilder -> uriBuilder.path(baseUrl).queryParam("search", uniqueSuffix).build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<TestPageImpl<ProjectGetDto>>() {})
            .returnResult()
            .getResponseBody();

    assertNotNull(response);
    // Verify that both projects appear in response
    assertTrue(
        response.getContent().stream()
            .anyMatch(p -> p.getName().equals("ActiveProject-" + uniqueSuffix)),
        "Active project should be in response");
    assertTrue(
        response.getContent().stream()
            .anyMatch(p -> p.getName().equals("SuspendedProject-" + uniqueSuffix)),
        "Suspended project should be in response");
  }

  /**
   * Helper method to create a ProjectPutDto with the specified properties.
   */
  private ProjectPutDto createProjectPutDto(
      String name,
      String number,
      ProjectStatusDto status,
      OffsetDateTime startAt,
      OffsetDateTime endAt) {
    var projectRequest = new ProjectPutDto();
    projectRequest.setName(name);
    projectRequest.setNumber(number);
    projectRequest.setStatus(status);
    projectRequest.setStartAt(startAt.toLocalDate());
    projectRequest.setEndAt(endAt.toLocalDate());
    projectRequest.setDescription("Test project for filtering");
    projectRequest.setNotes("Test notes");
    projectRequest.setDistrictIds(List.of(12345));
    projectRequest.setContacts(new ArrayList<>());
    projectRequest.setRoadEvent(RoadEventFixtures.buildFakeRoadEventPutDto(null));
    return projectRequest;
  }
}
