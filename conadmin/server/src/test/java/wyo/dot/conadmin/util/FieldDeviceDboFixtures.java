package wyo.dot.conadmin.util;

import net.datafaker.Faker;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;

public class FieldDeviceDboFixtures {
  private static final Faker faker = new Faker();

  public static FieldDeviceDbo buildFakeFieldDevice() {
    FieldDeviceDbo fieldDeviceDbo = new FieldDeviceDbo();
    fieldDeviceDbo.setId(faker.internet().uuid());
    fieldDeviceDbo.setMake(faker.device().manufacturer());
    fieldDeviceDbo.setModel(faker.device().modelName());
    fieldDeviceDbo.setSerialNumber(faker.device().serial());
    fieldDeviceDbo.setFirmwareVersion(faker.app().version());
    fieldDeviceDbo.setGeoJSON(GeoFixtures.buildFakeJTSPoint());
    fieldDeviceDbo.setName(faker.device().modelName());
    fieldDeviceDbo.setStatus(
        CommonProtoFixtures.fakeProtoEnum(FieldDeviceDbo.FieldDeviceStatus.values()));
    fieldDeviceDbo.setType(
        CommonProtoFixtures.fakeProtoEnum(FieldDeviceDbo.FieldDeviceType.values()));
    return fieldDeviceDbo;
  }
}
