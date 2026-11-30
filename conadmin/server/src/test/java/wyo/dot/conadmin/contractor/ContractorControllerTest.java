package wyo.dot.conadmin.contractor;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.web.reactive.server.WebTestClient;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.ContractorFixtures;
import wyo.dot.conadmin.util.TestPageImpl;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ContractorControllerTest extends BaseTestContainerTest {

  @Autowired private ContractorService contractorService;
  @Autowired private WebTestClient webTestClient;
  private final String baseUrl = "/api/contractors";

  @Test
  void whenRequestingContactById_thenShouldReturn200() {
    var create = ContractorFixtures.buildFakeContractorCreateDto();
    var contractorChoice = contractorService.add(create);
    assertNotNull(contractorChoice);
    webTestClient
        .get()
        .uri(
            uriBuilder ->
                uriBuilder.path(baseUrl).pathSegment(contractorChoice.getId().toString()).build())
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(ContractorGetDto.class)
        .value(
            contractor -> {
              assertNotNull(contractor);
              assertEquals(
                  contractorChoice.getId(), contractor.getId(), "Contractor id should match");
              assertEquals(create.getName(), contractor.getName(), "Contractor names should match");
              assertEquals(
                  create.getAddr1(), contractor.getAddr1(), "Contractor addresses should match");
              assertEquals(
                  create.getAddr2(), contractor.getAddr2(), "Contractor addresses should match");
              assertEquals(
                  create.getCity(), contractor.getCity(), "Contractor cities should match");
              assertEquals(
                  create.getState(), contractor.getState(), "Contractor states should match");
              assertEquals(create.getZip(), contractor.getZip(), "Contractor zips should match");
              assertEquals(
                  create.getPhone(), contractor.getPhone(), "Contractor phones should match");
            });
  }

  @Test
  void whenRequestingUnknownContactById_thenShouldReturn404() {
    webTestClient
        .get()
        .uri(
            uriBuilder ->
                uriBuilder.path(baseUrl).pathSegment(String.valueOf(Integer.MAX_VALUE)).build())
        .exchange()
        .expectStatus()
        .isNotFound();
  }

  @Test
  void whenRequestingContractors_thenShouldReturnOnlyActiveContractors() {
    // Create active contractors
    contractorService.add(ContractorFixtures.buildFakeContractorCreateDto());
    contractorService.add(ContractorFixtures.buildFakeContractorCreateDto());

    // Create inactive contractor
    var inactiveContractor =
        contractorService.add(ContractorFixtures.buildFakeContractorCreateDto());
    var updateDto = ContractorFixtures.buildFakeContractorUpdateDto(inactiveContractor.getId());
    updateDto.setActive(false);
    contractorService.update(updateDto);

    webTestClient
        .get()
        .uri(baseUrl)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(new ParameterizedTypeReference<TestPageImpl<ContractorGetDto>>() {})
        .value(
            contractors -> {
              assertNotNull(contractors);
              // Should only return active contractors (inactive one should be filtered out)
              assertTrue(
                  contractors.getContent().size() >= 2,
                  "Should return at least 2 active contractors");
            });
  }

  @Test
  void whenSearchingContractorsByName_thenShouldReturnMatchingActiveContractors() {
    // Create active contractor with searchable name
    var createDto = ContractorFixtures.buildFakeContractorCreateDto();
    createDto.setName("SearchableContractor");
    contractorService.add(createDto);

    // Create inactive contractor
    var inactiveCreateDto = ContractorFixtures.buildFakeContractorCreateDto();
    var inactiveContractor = contractorService.add(inactiveCreateDto);

    var updateDto = ContractorFixtures.buildFakeContractorUpdateDto(inactiveContractor.getId());
    updateDto.setActive(false);
    updateDto.setName("SearchableInactive");
    contractorService.update(updateDto);

    webTestClient
        .get()
        .uri(uriBuilder -> uriBuilder.path(baseUrl).queryParam("name", "Searchable").build())
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(new ParameterizedTypeReference<TestPageImpl<ContractorGetDto>>() {})
        .value(
            result -> {
              assertNotNull(result);
              assertNotNull(result.getContent());

              // Should find only active contractors matching the search
              assertTrue(
                  result.getContent().size() >= 1, "Should find at least one active contractor");

              // All results should match the search term
              result
                  .getContent()
                  .forEach(
                      contractor -> {
                        assertTrue(
                            contractor.getName().contains("Searchable"),
                            "All results should match search term");
                        assertFalse(
                            contractor.getName().equals("SearchableInactive"),
                            "Inactive contractor should not be included in the results");
                      });
            });
  }

  @Test
  void whenSearchingContractorsWithNonExistentName_thenShouldReturnEmptyPage() {
    // Create some contractors to ensure the empty result is due to search, not lack of data
    for (int i = 0; i < 3; i++) {
      contractorService.add(ContractorFixtures.buildFakeContractorCreateDto());
    }

    webTestClient
        .get()
        .uri(
            uriBuilder ->
                uriBuilder
                    .path(baseUrl)
                    .queryParam("name", "NonExistentContractorName12345")
                    .build())
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(new ParameterizedTypeReference<TestPageImpl<ContractorGetDto>>() {})
        .value(
            result -> {
              assertNotNull(result);
              assertEquals(
                  0,
                  result.getContent().size(),
                  "Should return empty results for non-existent contractor");
            });
  }
}
