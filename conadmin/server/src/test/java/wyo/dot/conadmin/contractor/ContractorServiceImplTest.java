package wyo.dot.conadmin.contractor;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Pageable;
import wyo.dot.conadmin.util.BaseTestContainerTest;
import wyo.dot.conadmin.util.ContractorFixtures;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ContractorServiceImplTest extends BaseTestContainerTest {

  @Autowired private ContractorService contractorService;

  @Test
  void whenCreatingContractor_thenShouldReturnCreatedContractor() {
    var create = ContractorFixtures.buildFakeContractorCreateDto();
    var contractorChoice = contractorService.add(create);
    assertNotNull(contractorChoice);
    assertNotNull(contractorChoice.getId());
    assertEquals(create.getName(), contractorChoice.getName(), "Contractor names should match");
    assertEquals(
        create.getAddr1(), contractorChoice.getAddr1(), "Contractor addresses should match");
    assertEquals(
        create.getAddr2(), contractorChoice.getAddr2(), "Contractor addresses should match");
    assertEquals(create.getCity(), contractorChoice.getCity(), "Contractor cities should match");
    assertEquals(create.getState(), contractorChoice.getState(), "Contractor states should match");
    assertEquals(create.getZip(), contractorChoice.getZip(), "Contractor zips should match");
    assertEquals(create.getPhone(), contractorChoice.getPhone(), "Contractor phones should match");
  }

  @Test
  void whenUpdatingContractor_thenShouldReturnUpdatedContractor() {
    var create = ContractorFixtures.buildFakeContractorCreateDto();
    var contractorChoice = contractorService.add(create);
    assertNotNull(contractorChoice);

    ContractorUpdateDto update =
        ContractorFixtures.buildFakeContractorUpdateDto(contractorChoice.getId());
    var updatedContractorChoice = contractorService.update(update);
    assertNotNull(updatedContractorChoice);
    assertEquals(
        contractorChoice.getId(), updatedContractorChoice.getId(), "Contractor IDs should match");
    assertEquals(
        update.getName(), updatedContractorChoice.getName(), "Contractor names should match");
    assertEquals(
        update.getAddr1(), updatedContractorChoice.getAddr1(), "Contractor addresses should match");
    assertEquals(
        update.getAddr2(), updatedContractorChoice.getAddr2(), "Contractor addresses should match");
    assertEquals(
        update.getCity(), updatedContractorChoice.getCity(), "Contractor cities should match");
    assertEquals(
        update.getState(), updatedContractorChoice.getState(), "Contractor states should match");
    assertEquals(update.getZip(), updatedContractorChoice.getZip(), "Contractor zips should match");
    assertEquals(
        update.getPhone(), updatedContractorChoice.getPhone(), "Contractor phones should match");
  }

  @Test
  void whenUpdatingContractorWithInvalidId_thenShouldThrowEntityNotFoundException() {
    assertThrows(
        EntityNotFoundException.class,
        () ->
            contractorService.update(
                ContractorFixtures.buildFakeContractorUpdateDto(Integer.MAX_VALUE)),
        "Should throw EntityNotFoundException when updating a non-existent contractor");
  }

  @Test
  void whenRetrievingContractorById_thenShouldReturnContractor() {
    var create = ContractorFixtures.buildFakeContractorCreateDto();
    var contractorChoice = contractorService.add(create);
    assertNotNull(contractorChoice);

    var retrievedContractorChoice =
        contractorService.getContractorChoiceById(contractorChoice.getId());
    assertNotNull(retrievedContractorChoice);
    assertEquals(
        contractorChoice.getId(), retrievedContractorChoice.getId(), "Contractor IDs should match");
    assertEquals(
        contractorChoice.getName(),
        retrievedContractorChoice.getName(),
        "Contractor names should match");
    assertEquals(
        contractorChoice.getAddr1(),
        retrievedContractorChoice.getAddr1(),
        "Contractor addresses should match");
    assertEquals(
        contractorChoice.getAddr2(),
        retrievedContractorChoice.getAddr2(),
        "Contractor addresses should match");
    assertEquals(
        contractorChoice.getCity(),
        retrievedContractorChoice.getCity(),
        "Contractor cities should match");
    assertEquals(
        contractorChoice.getState(),
        retrievedContractorChoice.getState(),
        "Contractor states should match");
    assertEquals(
        contractorChoice.getZip(),
        retrievedContractorChoice.getZip(),
        "Contractor zips should match");
    assertEquals(
        contractorChoice.getPhone(),
        retrievedContractorChoice.getPhone(),
        "Contractor phones should match");
  }

  @Test
  void whenRetrievingContractorByInvalidId_thenShouldThrowEntityNotFoundException() {
    assertThrows(
        EntityNotFoundException.class,
        () -> contractorService.getContractorChoiceById(Integer.MAX_VALUE),
        "Should throw EntityNotFoundException when retrieving a non-existent contractor");
  }

  @Test
  void whenRetrievingAllContractors_thenShouldReturnContractors() {
    for (int i = 0; i < 15; i++) {
      var create = ContractorFixtures.buildFakeContractorCreateDto();
      contractorService.add(create);
    }
    var contractors = contractorService.getAllActiveContractorChoices(Pageable.ofSize(10));
    assertNotNull(contractors);
    assertTrue(
        contractors.getTotalElements() >= 15,
        "Number of available contractors should match or exceed number of contractors created in this test");
    assertEquals(
        10,
        contractors.getContent().size(),
        "Number of contractors returned in the page should match");
  }
}
