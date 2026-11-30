package wyo.dot.conadmin.contact;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import wyo.dot.conadmin.contact.repo.ContactChoiceRepository;
import wyo.dot.conadmin.contact.service.ContactService;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.ContactFixtures;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ContactServiceImplTest extends BaseTestContainerTest {

  @Autowired private ContactService contactService;
  @Autowired private ContactChoiceRepository contactChoiceRepository;

  @Test
  void whenCreatingContact_thenShouldReturnContact() {
    var createContact = ContactFixtures.buildFakeContactCreateDto();
    var created = contactService.createContactChoice(createContact);
    assertNotNull(created);
    assertNotNull(created.getId());
    var byId = contactChoiceRepository.findById(created.getId());
    assertTrue(byId.isPresent());
    assertEquals(createContact.getEmail(), byId.get().getEmail(), "Email should match");
    assertEquals(createContact.getPhone(), byId.get().getPhone(), "Phone should match");
    assertEquals(
        createContact.getFirstName(), byId.get().getFirstName(), "First Name should match");
    assertEquals(createContact.getLastName(), byId.get().getLastName(), "First Name should match");
  }

  @Test
  void whenRequestingContacts_thenShouldReturnContacts() {
    seedData(20);
    var allContactChoices = contactService.searchActiveContactChoices(null, Pageable.ofSize(20));
    assertNotNull(allContactChoices);
    assertTrue(allContactChoices.getTotalElements() >= 20, "Should be at least 20 contacts");
    assertEquals(20, allContactChoices.getContent().size(), "Page size should be 20");
  }

  @Test
  void whenRequestingContactById_thenShouldReturnContact() {
    var contact = ContactFixtures.buildFakeContactCreateDto();
    var created = contactService.createContactChoice(contact);
    assertNotNull(created);
    assertNotNull(created.getId());
    var byId = contactService.getContactChoiceById(created.getId());
    assertNotNull(byId);
    assertEquals(created.getId(), byId.getId());
    assertEquals(contact.getEmail(), byId.getEmail(), "Email should match");
    assertEquals(contact.getPhone(), byId.getPhone(), "Phone should match");
    assertEquals(contact.getFirstName(), byId.getFirstName(), "First Name should match");
  }

  @Test
  void whenRequestingContactByIdWithInvalidId_thenShouldThrowEntityNotFoundException() {
    assertThrows(
        EntityNotFoundException.class,
        () -> contactService.getContactChoiceById(Integer.MAX_VALUE),
        "Should throw EntityNotFoundException");
  }

  @Test
  void whenUpdatingContact_thenShouldReturnUpdatedContact() {
    var createContact = ContactFixtures.buildFakeContactCreateDto();
    var created = contactService.createContactChoice(createContact);
    assertNotNull(created);
    assertNotNull(created.getId());
    var updateContact = ContactFixtures.buildFakeContactUpdate(created.getId());
    var updated = contactService.updateContactChoice(updateContact);
    assertNotNull(updated);
    assertEquals(created.getId(), updated.getId());
    assertEquals(updateContact.getEmail(), updated.getEmail(), "Email should match");
    assertEquals(updateContact.getFirstName(), updated.getFirstName(), "First Name should match");
    assertEquals(updateContact.getLastName(), updated.getLastName(), "First Name should match");
    assertEquals(updateContact.getPhone(), updated.getPhone(), "Phone should match");
  }

  @Test
  void whenUpdatingContactWithInvalidId_thenShouldThrowEntityNotFoundException() {
    var updateContact = ContactFixtures.buildFakeContactUpdate(Integer.MAX_VALUE);
    assertThrows(
        ObjectOptimisticLockingFailureException.class,
        () -> contactService.updateContactChoice(updateContact),
        "Should throw ObjectOptimisticLockingFailureException");
  }

  private void seedData(int i) {
    for (int j = 0; j < i; j++) {
      var contact = ContactFixtures.buildFakeContactCreateDto();
      contactService.createContactChoice(contact);
    }
  }
}
