package wyo.dot.conadmin.util;

import net.datafaker.Faker;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.field_device.FieldDeviceUpdateDto;

public class FieldDeviceDtoFixtures {
  private static final Faker faker = new Faker();

  public static FieldDeviceUpdateDto buildFakeUpdateDto() {
    return new FieldDeviceUpdateDto(
        faker.device().serial(),
        faker.device().manufacturer(),
        faker.device().modelName(),
        faker.app().version(),
        GeoFixtures.buildFakePoint(),
        faker.commerce().productName(),
        faker.options().option(FieldDeviceDbo.FieldDeviceStatus.values()),
        faker.options().option(FieldDeviceDbo.FieldDeviceType.values()));
  }
}
