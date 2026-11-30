package wyo.dot.conadmin.ipd_project;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import net.datafaker.Faker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.web.reactive.server.WebTestClient;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.TestPageImpl;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class IpdProjectControllerTest extends BaseTestContainerTest {

  @Autowired private WebTestClient webTestClient;
  @Autowired private IpdProjectRepository repo;

  private static final String baseUrl = "/api/ipd-projects";
  private final Faker faker = new Faker();

  @Test
  @DisplayName("List Ipd Projects - Should return all projects")
  void givenIpdProjectsInDatabase_whenListIpdProjects_thenReturnIncludesTheIpdProjects() {
    String suffix = UUID.randomUUID().toString();
    String nameA = "Project A " + suffix;
    String nameB = "Project B " + suffix;

    IpdProjectDbo projectA = buildFakeIpdProjectDbo();
    projectA.setProjectName(nameA);
    IpdProjectDbo projectB = buildFakeIpdProjectDbo();
    projectB.setProjectName(nameB);

    repo.saveAll(List.of(projectA, projectB));

    TestPageImpl<IpdProjectDbo> page =
        webTestClient
            .get()
            .uri(uri -> uri.path(baseUrl).build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<TestPageImpl<IpdProjectDbo>>() {})
            .returnResult()
            .getResponseBody();

    assertNotNull(page, "Response page must not be null");
    List<IpdProjectDbo> content = page.getContent();
    List<String> returnedNames = content.stream().map(IpdProjectDbo::getProjectName).toList();

    assertTrue(returnedNames.contains(nameA), "Should include Project A");
    assertTrue(returnedNames.contains(nameB), "Should include Project B");
  }

  @Test
  @DisplayName("Search Ipd Projects by Project Name - Should return matching projects")
  void givenIpdProjectsInDatabase_whenSearchByProjectName_thenReturnMatchingProjects() {
    String suffix = UUID.randomUUID().toString();
    String searchName = "Search Project " + suffix;
    IpdProjectDbo project = buildFakeIpdProjectDbo();
    project.setProjectName(searchName);
    repo.save(project);

    // Make a GET request to search by project name
    TestPageImpl<IpdProjectDbo> page =
        webTestClient
            .get()
            .uri(uri -> uri.path(baseUrl).queryParam("name", searchName).build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<TestPageImpl<IpdProjectDbo>>() {})
            .returnResult()
            .getResponseBody();

    assertNotNull(page, "Response page must not be null");
    List<IpdProjectDbo> content = page.getContent();
    IpdProjectDbo foundProject =
        content.stream()
            .filter(p -> p.getProjectName().equals(searchName))
            .findFirst()
            .orElse(null);

    assertNotNull(foundProject, "The Project should be included in the response");
    assertEquals(foundProject, project, "Project should match the original record");
  }

  private IpdProjectDbo buildFakeIpdProjectDbo() {
    IpdProjectDbo project = new IpdProjectDbo();
    project.setProjectName(faker.company().name());
    project.setProjectNum(faker.number().digits(5));
    project.setContractorName(faker.company().name());
    project.setReName(faker.name().fullName());
    project.setReLead(faker.options().option("YES", "NO", null));
    project.setPDescription(faker.lorem().sentence());
    project.setContractorName(faker.company().name());
    project.setReName(faker.name().fullName());
    project.setReCity(faker.text().text(0, 20, true, true, true));
    project.setRePhone(faker.phoneNumber().phoneNumber());
    project.setEngEstAmt(BigDecimal.valueOf(faker.number().randomDouble(2, 1, 1000000)));
    project.setEstComplDat(LocalDate.now().atStartOfDay().atOffset(ZoneOffset.UTC));
    return project;
  }
}
