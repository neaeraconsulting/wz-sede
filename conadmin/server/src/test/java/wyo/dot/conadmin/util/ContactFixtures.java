package wyo.dot.conadmin.util;

import java.util.Set;
import net.datafaker.Faker;
import wyo.dot.conadmin.contact.service.ContactCreateDto;
import wyo.dot.conadmin.contact.service.ContactUpdateDto;
import wyo.dot.conadmin.contact_type.ContactTypeDbo;

public class ContactFixtures {
  private static final Faker faker = new Faker();

  public static ContactCreateDto buildFakeContactCreateDto() {
    ContactCreateDto contact = new ContactCreateDto();
    contact.setPhone(faker.phoneNumber().phoneNumber());
    contact.setEmail(faker.internet().emailAddress());
    contact.setFirstName(faker.name().firstName());
    contact.setLastName(faker.name().lastName());
    return contact;
  }

  public static ContactUpdateDto buildFakeContactUpdate(Integer id) {
    ContactUpdateDto contact = new ContactUpdateDto();
    contact.setId(id);
    contact.setPhone(faker.phoneNumber().phoneNumber());
    contact.setEmail(faker.internet().emailAddress());
    contact.setFirstName(faker.name().firstName());
    contact.setLastName(faker.name().lastName());
    return contact;
  }

  public static ContactCreateDto buildFakeContactCreateDtoWithTypes(Set<ContactTypeDbo> types) {
    ContactCreateDto contact = buildFakeContactCreateDto();
    return contact;
  }

  public static ContactUpdateDto buildFakeContactUpdateWithTypes(
      Integer id, Set<ContactTypeDbo> types) {
    ContactUpdateDto contact = buildFakeContactUpdate(id);
    return contact;
  }
}
