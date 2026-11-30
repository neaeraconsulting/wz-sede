package wyo.dot.conadmin.util;

import net.datafaker.Faker;
import wyo.dot.conadmin.contractor.ContractorCreateDto;
import wyo.dot.conadmin.contractor.ContractorPutDto;
import wyo.dot.conadmin.contractor.ContractorUpdateDto;

public class ContractorFixtures {

  private static final Faker faker = new Faker();

  public static ContractorCreateDto buildFakeContractorCreateDto() {
    var contractorCreateDto = new ContractorCreateDto();
    contractorCreateDto.setName(faker.name().fullName());
    contractorCreateDto.setAddr1(faker.address().streetAddress());
    if (faker.bool().bool()) {
      // since line two is always optional, we shouldn't always set it
      contractorCreateDto.setAddr2(faker.address().secondaryAddress());
    }
    contractorCreateDto.setCity(faker.address().city());
    contractorCreateDto.setState(faker.address().state());
    contractorCreateDto.setZip(faker.address().zipCode());
    contractorCreateDto.setPhone(faker.phoneNumber().cellPhone());
    return contractorCreateDto;
  }

  public static ContractorUpdateDto buildFakeContractorUpdateDto(Integer id) {
    var contractorUpdateDto = new ContractorUpdateDto();
    contractorUpdateDto.setId(id);
    contractorUpdateDto.setName(faker.name().fullName());
    contractorUpdateDto.setAddr1(faker.address().streetAddress());
    if (faker.bool().bool()) {
      // since line two is always optional, we shouldn't always set it
      contractorUpdateDto.setAddr2(faker.address().secondaryAddress());
    }
    contractorUpdateDto.setCity(faker.address().city());
    contractorUpdateDto.setState(faker.address().state());
    contractorUpdateDto.setZip(faker.address().zipCode());
    contractorUpdateDto.setPhone(faker.phoneNumber().cellPhone());
    return contractorUpdateDto;
  }

  public static ContractorPutDto buildFakeContractorPutDto() {
    var contractorPutDto = new ContractorPutDto();
    contractorPutDto.setId(null);
    contractorPutDto.setActive(faker.bool().bool());
    contractorPutDto.setName(faker.name().fullName());
    contractorPutDto.setAddr1(faker.address().streetAddress());
    if (faker.bool().bool()) {
      contractorPutDto.setAddr2(faker.address().secondaryAddress());
    }
    contractorPutDto.setCity(faker.address().city());
    contractorPutDto.setState(faker.address().state());
    contractorPutDto.setZip(faker.address().zipCode());
    contractorPutDto.setPhone(faker.phoneNumber().cellPhone());
    return contractorPutDto;
  }

  public static ContractorPutDto buildFakeContractorPutDto(Integer id) {
    var contractorPutDto = buildFakeContractorPutDto();
    contractorPutDto.setId(id);
    return contractorPutDto;
  }
}
