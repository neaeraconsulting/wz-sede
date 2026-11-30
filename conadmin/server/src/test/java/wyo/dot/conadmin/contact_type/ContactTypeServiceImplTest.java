package wyo.dot.conadmin.contact_type;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.ContactTypeFixtures;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ContactTypeServiceImplTest extends BaseTestContainerTest {

  @Autowired private ContactTypeService contactTypeService;
  @Autowired private ContactTypeRepository contactTypeRepository;

  @Test
  @DisplayName("Get All Contact Types - Should return all contact types from database")
  void givenContactTypesInDatabase_whenGettingAllContactTypes_thenReturnIncludesTheContactTypes() {
    ContactTypeDbo contactType1 = ContactTypeFixtures.buildFakeContactTypeDbo();
    ContactTypeDbo contactType2 = ContactTypeFixtures.buildFakeContactTypeDbo();

    contactTypeRepository.saveAll(List.of(contactType1, contactType2));

    List<ContactTypeDto> actualContactTypes = contactTypeService.getAllContactTypes();

    assertNotNull(actualContactTypes);
    List<String> returnedNames = actualContactTypes.stream().map(ContactTypeDto::getName).toList();

    assertTrue(returnedNames.contains(contactType1.getName()), "Should include contact type A");
    assertTrue(returnedNames.contains(contactType2.getName()), "Should include contact type B");
  }
}
