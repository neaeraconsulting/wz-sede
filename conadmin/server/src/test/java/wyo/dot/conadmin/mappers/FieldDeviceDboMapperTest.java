package wyo.dot.conadmin.mappers;

import static org.junit.jupiter.api.Assertions.*;
import static wyo.dot.conadmin.util.FieldDeviceProtoFixtures.buildFakeFieldDeviceNoRoadEventOrProjectId;
import static wyo.dot.conadmin.util.FieldDeviceProtoFixtures.buildFakeFieldDeviceWithRoadEventAndProjectId;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.datafaker.Faker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.protobuf.FieldDevice;

@SpringBootTest(
    classes = {
      FieldDeviceDboMapperImpl.class,
      TimestampMapperImpl.class,
      LatLngMapperImpl.class,
      BBoxMapperImpl.class,
      GeometryMapperImpl.class,
      ObjectMapper.class
    })
class FieldDeviceDboMapperTest {
  final Faker faker = new Faker();

  @Qualifier("fieldDeviceDboMapperImpl") @Autowired
  private FieldDeviceDboMapper mapper;

  @Test
  void givenValidFieldDevice_whenToEntityFromProto_thenReturnsMappedEntity() {
    FieldDevice fieldDevice =
        buildFakeFieldDeviceWithRoadEventAndProjectId(
                faker.number().randomNumber(), faker.number().randomNumber())
            .build();

    FieldDeviceDbo dbo = mapper.toEntityFromProto(fieldDevice);

    assertNotNull(dbo, "Mapped entity should not be null.");
    assertEquals(
        fieldDevice.getCoreDetails().getSerialNumber(),
        dbo.getSerialNumber(),
        "Serial number should match.");
    assertEquals(fieldDevice.getCoreDetails().getModel(), dbo.getModel(), "Model should match.");
    assertEquals(fieldDevice.getCoreDetails().getMake(), dbo.getMake(), "Make should match.");
    assertEquals(
        fieldDevice.getCoreDetails().getFirmwareVersion(),
        dbo.getFirmwareVersion(),
        "Firmware version should match.");
    assertEquals(fieldDevice.getCoreDetails().getName(), dbo.getName(), "Name should match.");
    assertEquals(
        fieldDevice.getCoreDetails().getDeviceStatus(),
        mapper.toProtoFromEntity(dbo.getStatus()),
        "Status should be mapped correctly.");
  }

  @Test
  void givenFieldDeviceWithNullFields_whenToEntityFromProto_thenHandlesGracefully() {
    FieldDevice fieldDevice =
        buildFakeFieldDeviceNoRoadEventOrProjectId().clearCoreDetails().build();
    FieldDeviceDbo dbo = mapper.toEntityFromProto(fieldDevice);

    assertNotNull(dbo, "Mapped entity should not be null with null fields.");
    assertNull(dbo.getSerialNumber(), "Serial number should be null.");
    assertNull(dbo.getModel(), "Model should be null.");
    assertNull(dbo.getMake(), "Make should be null.");
    assertNull(dbo.getFirmwareVersion(), "Firmware version should be null.");
    assertNull(dbo.getName(), "Name should be null.");
  }

  @Test
  void givenInvalidDeviceType_whenToEntityFromProto_thenThrowsException() {
    FieldDevice fieldDevice = FieldDevice.newBuilder().build(); // No device type set.

    Exception exception =
        org.junit.jupiter.api.Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> mapper.toEntityFromProto(fieldDevice),
            "Expected an exception when device type is not set.");

    assertEquals(
        "Unexpected enum constant: DEVICE_NOT_SET",
        exception.getMessage(),
        "Exception message should match.");
  }

  @Test
  void givenFieldDeviceStatuses_whenToEntityFromProto_thenMapsStatusesCorrectly() {
    assertEquals(
        FieldDeviceDbo.FieldDeviceStatus.OK,
        mapper.toEntityFromProto(FieldDevice.FieldDeviceStatus.FIELD_DEVICE_STATUS_OK),
        "Status FIELD_DEVICE_STATUS_OK should map to OK.");
    assertEquals(
        FieldDeviceDbo.FieldDeviceStatus.ERROR,
        mapper.toEntityFromProto(FieldDevice.FieldDeviceStatus.FIELD_DEVICE_STATUS_ERROR),
        "Status FIELD_DEVICE_STATUS_ERROR should map to ERROR.");
    assertEquals(
        FieldDeviceDbo.FieldDeviceStatus.WARNING,
        mapper.toEntityFromProto(FieldDevice.FieldDeviceStatus.FIELD_DEVICE_STATUS_WARNING),
        "Status FIELD_DEVICE_STATUS_WARNING should map to WARNING.");
    assertEquals(
        FieldDeviceDbo.FieldDeviceStatus.UNKNOWN,
        mapper.toEntityFromProto(FieldDevice.FieldDeviceStatus.FIELD_DEVICE_STATUS_UNKNOWN),
        "Status FIELD_DEVICE_STATUS_UNKNOWN should map to UNKNOWN.");
  }
}
