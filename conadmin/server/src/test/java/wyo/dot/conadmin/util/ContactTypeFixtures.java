package wyo.dot.conadmin.util;

import net.datafaker.Faker;
import wyo.dot.conadmin.contact_type.ContactTypeDbo;

public class ContactTypeFixtures {
  private static final Faker faker = new Faker();

  public static ContactTypeDbo buildFakeContactTypeDbo() {
    ContactTypeDbo contactType = new ContactTypeDbo();
    contactType.setCode(String.valueOf(faker.options().option('R', 'P', 'M', 'C', 'S', 'A')));
    contactType.setName(faker.job().title());
    return contactType;
  }
}
