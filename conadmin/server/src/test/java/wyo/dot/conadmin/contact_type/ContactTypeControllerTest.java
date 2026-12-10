package wyo.dot.conadmin.contact_type;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.web.reactive.server.WebTestClient;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.ContactTypeFixtures;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ContactTypeControllerTest extends BaseTestContainerTest {

  @Autowired private WebTestClient webTestClient;
  @Autowired private ContactTypeRepository contactTypeRepository;

  private static final String baseUrl = "/api/contacts/types";

  @Test
  @DisplayName("Get All Contact Types - Should return all contact types")
  void givenContactTypesInDatabase_whenGetAllContactTypes_thenReturnIncludesTheContactTypes() {
    ContactTypeDbo contactType1 = ContactTypeFixtures.buildFakeContactTypeDbo();
    contactType1.setName("Contact Type A");
    ContactTypeDbo contactType2 = ContactTypeFixtures.buildFakeContactTypeDbo();
    contactType2.setName("Contact Type B");

    contactTypeRepository.saveAll(List.of(contactType1, contactType2));

    List<ContactTypeDto> response =
        webTestClient
            .get()
            .uri(uri -> uri.path(baseUrl).build())
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(new ParameterizedTypeReference<List<ContactTypeDto>>() {})
            .returnResult()
            .getResponseBody();

    assertNotNull(response, "Response must not be null");
    List<String> returnedNames = response.stream().map(ContactTypeDto::getName).toList();

    assertTrue(returnedNames.contains(contactType1.getName()), "Should include contact type A");
    assertTrue(returnedNames.contains(contactType2.getName()), "Should include contact type B");
  }
}
