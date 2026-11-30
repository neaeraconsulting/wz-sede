package wyo.dot.conadmin.util;

import net.datafaker.Faker;
import wyo.dot.conadmin.town.repo.TownDbo;

public class TownFixtures {
  private static final Faker faker = new Faker();

  public static TownDbo buildFakeTownDbo() {
    var town = new TownDbo();
    town.setId(faker.number().randomNumber());
    town.setName(faker.address().city());
    return town;
  }

  public static TownDbo buildFakeTownDbo(String name) {
    var town = new TownDbo();
    town.setId(faker.number().randomNumber());
    town.setName(name);
    return town;
  }
}
