package wyo.dot.conadmin.contact;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.web.reactive.server.WebTestClient;
import wyo.dot.conadmin.contact.service.ContactGetDto;
import wyo.dot.conadmin.contact.service.ContactService;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.ContactFixtures;
import wyo.dot.conadmin.util.TestPageImpl;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ContactControllerTest extends BaseTestContainerTest {

  @Autowired private WebTestClient webTestClient;
  @Autowired private ContactService contactService;
  private final String baseUrl = "/api/contacts";

  @Test
  void whenRequestingContactById_thenShouldReturn200() {
    var create = ContactFixtures.buildFakeContactCreateDto();
    var created = contactService.createContactChoice(create);

    webTestClient
        .get()
        .uri(uriBuilder -> uriBuilder.path(baseUrl).pathSegment(created.getId().toString()).build())
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(ContactGetDto.class)
        .value(
            contact -> {
              assertNotNull(contact);
              assertEquals(created.getId(), contact.getId(), "ID should match");
              assertEquals(create.getEmail(), contact.getEmail(), "Email should match");
              assertEquals(
                  create.getFirstName(), contact.getFirstName(), "First Name should match");
              assertEquals(create.getLastName(), contact.getLastName(), "First Name should match");
              assertEquals(create.getPhone(), contact.getPhone(), "Phone should match");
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
  void whenRequestingContacts_thenShouldReturn200() {
    for (int i = 0; i < 25; i++) {
      var create = ContactFixtures.buildFakeContactCreateDto();
      contactService.createContactChoice(create);
    }
    webTestClient
        .get()
        .uri(baseUrl)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(new ParameterizedTypeReference<TestPageImpl<ContactGetDto>>() {})
        .value(
            page -> {
              assertNotNull(page);
              assertEquals(20, page.getContent().size(), "Page size should be 20");
            });
  }
}
