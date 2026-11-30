package wyo.dot.conadmin.util;

import static wyo.dot.conadmin.util.CommonProtoFixtures.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.datafaker.Faker;
import wyo.dot.protobuf.CreateFieldDevice;
import wyo.dot.protobuf.FieldDevice;
import wyo.dot.protobuf.FieldDevice.ArrowBoard.ArrowBoardPattern;
import wyo.dot.protobuf.FieldDevice.ArrowBoard.ArrowBoardTransportPosition;
import wyo.dot.protobuf.FieldDevice.FieldWorker.OperationType;
import wyo.dot.protobuf.FieldDevice.FlashingBeacon.FlashingBeaconFunction;
import wyo.dot.protobuf.FieldDevice.HybridSign.HybridSignDynamicMessageFunction;
import wyo.dot.protobuf.FieldDevice.MobileVehicle.VehicleOperationType;
import wyo.dot.protobuf.FieldDevice.TrafficSignal.TrafficSignalMode;
import wyo.dot.protobuf.MarkedLocationType;
import wyo.dot.protobuf.RoadwayDirection;
import wyo.dot.protobuf.UpdateFieldDevice;

public class FieldDeviceProtoFixtures {
  private static final Faker faker = new Faker();

  public static CreateFieldDevice buildFakeCreateFieldDevice(
      FieldDevice.Builder fieldDeviceBuilder) {
    var builder = CreateFieldDevice.newBuilder();
    FieldDevice.FieldDeviceCoreDetails deviceCoreDetails =
        buildFakeCoreDetails(fieldDeviceBuilder).build();
    fieldDeviceBuilder.setCoreDetails(deviceCoreDetails);
    builder.setFieldDevice(fieldDeviceBuilder);
    return builder.build();
  }

  public static UpdateFieldDevice.Builder buildFakeUpdateFieldDevice(
      FieldDevice.Builder fieldDeviceBuilder) {
    var builder = UpdateFieldDevice.newBuilder();
    var deviceCoreDetails = buildFakeCoreDetails(fieldDeviceBuilder);
    fieldDeviceBuilder.setCoreDetails(deviceCoreDetails);
    builder.setFieldDevice(fieldDeviceBuilder);
    return builder;
  }

  public static FieldDevice.Builder buildFakeFieldDeviceBuilderWithRoadEventId(long roadEventId) {
    var fieldDeviceBuilder = fakeFieldDeviceBuilder();
    fieldDeviceBuilder.setRoadEventId(roadEventId);
    setDeviceCase(fieldDeviceBuilder, roadEventId);
    return fieldDeviceBuilder;
  }

  public static FieldDevice.Builder buildFakeFieldDeviceWithProjectId(long projectId) {
    var fieldDeviceBuilder = fakeFieldDeviceBuilder();
    fieldDeviceBuilder.setProjectId(projectId);
    setDeviceCase(fieldDeviceBuilder, faker.number().randomNumber());
    return fieldDeviceBuilder;
  }

  public static FieldDevice.Builder buildFakeFieldDeviceWithRoadEventAndProjectId(
      long roadEventId, long projectId) {
    var fieldDeviceBuilder = fakeFieldDeviceBuilder();
    fieldDeviceBuilder.setRoadEventId(roadEventId);
    fieldDeviceBuilder.setProjectId(projectId);
    setDeviceCase(fieldDeviceBuilder, roadEventId);
    return fieldDeviceBuilder;
  }

  public static FieldDevice.Builder buildFakeFieldDeviceNoRoadEventOrProjectId() {
    var fieldDeviceBuilder = fakeFieldDeviceBuilder();
    setDeviceCase(fieldDeviceBuilder, faker.number().randomNumber());
    return fieldDeviceBuilder;
  }

  private static FieldDevice.Builder fakeFieldDeviceBuilder() {
    var fieldDeviceBuilder = FieldDevice.newBuilder();
    fieldDeviceBuilder.setId(faker.internet().uuid());
    // omit optional project_id and road_event_id for greater test-specific control
    fieldDeviceBuilder.setLocationType(fakeProtoEnum(MarkedLocationType.values()));
    fieldDeviceBuilder.setGeometry(buildFakePointGeometry());
    fieldDeviceBuilder.setBbox(buildFakeBoundingBox());
    fieldDeviceBuilder.setCoreDetails(buildFakeCoreDetails(fieldDeviceBuilder));

    return fieldDeviceBuilder;
  }

  private static void setDeviceCase(FieldDevice.Builder fieldDeviceBuilder, long roadEventId) {
    var deviceCase = fakeProtoEnum(FieldDevice.DeviceCase.values());
    switch (deviceCase) {
      case ARROW_BOARD -> fieldDeviceBuilder.setArrowBoard(buildFakeArrowBoard());
      case CAMERA -> fieldDeviceBuilder.setCamera(buildFakeCamera());
      case DYNAMIC_MESSAGE_SIGN ->
          fieldDeviceBuilder.setDynamicMessageSign(buildFakeDynamicMessageSign());
      case FLASHING_BEACON -> fieldDeviceBuilder.setFlashingBeacon(buildFakeFlashingBeacon());
      case HYBRID_SIGN -> fieldDeviceBuilder.setHybridSign(buildFakeHybridSign());
      case LOCATION_MARKER -> fieldDeviceBuilder.setLocationMarker(buildFakeLocationMarker());
      case TRAFFIC_SENSOR ->
          fieldDeviceBuilder.setTrafficSensor(buildFakeTrafficSensor(roadEventId));
      case TRAFFIC_SIGNAL -> fieldDeviceBuilder.setTrafficSignal(buildFakeTrafficSignal());
      case MOBILE_VEHICLE -> fieldDeviceBuilder.setMobileVehicle(buildFakeMobileVehicle());
      case FIELD_WORKER -> fieldDeviceBuilder.setFieldWorker(buildFakeFieldWorker());
      case DEVICE_NOT_SET ->
          throw new IllegalStateException(deviceCase.name() + " is not a valid case.");
      default -> throw new IllegalStateException("Unexpected value: " + deviceCase);
    }
  }

  public static FieldDevice.FieldDeviceCoreDetails.Builder buildFakeCoreDetails(
      FieldDevice.Builder fieldDeviceBuilder) {
    var coreDetailsBuilder = fieldDeviceBuilder.getCoreDetailsBuilder();
    coreDetailsBuilder.setDeviceStatus(fakeProtoEnum(FieldDevice.FieldDeviceStatus.values()));
    coreDetailsBuilder.setName(faker.construction().heavyEquipment());
    coreDetailsBuilder.setHasAutomaticLocation(faker.bool().bool());
    coreDetailsBuilder.setRoadDirection(fakeProtoEnum(RoadwayDirection.values()));
    coreDetailsBuilder.setDescription(faker.lorem().paragraph());
    coreDetailsBuilder.setIsMoving(faker.bool().bool());
    if (coreDetailsBuilder.getIsMoving()) {
      coreDetailsBuilder.setVelocityKph(faker.number().numberBetween(1, 45));
    }
    coreDetailsBuilder.setSerialNumber(faker.code().imei());
    coreDetailsBuilder.setMake(faker.commerce().department());
    coreDetailsBuilder.setModel(faker.commerce().productName());
    coreDetailsBuilder.setFirmwareVersion(faker.app().version());
    return coreDetailsBuilder;
  }

  public static FieldDevice.ArrowBoard buildFakeArrowBoard() {
    var arrowBoard = FieldDevice.ArrowBoard.newBuilder();
    arrowBoard.setPattern(fakeProtoEnum(ArrowBoardPattern.values()));
    arrowBoard.setIsInTransportPosition(fakeProtoEnum(ArrowBoardTransportPosition.values()));
    return arrowBoard.build();
  }

  public static FieldDevice.Camera buildFakeCamera() {
    var camera = FieldDevice.Camera.newBuilder();
    camera.setImageUrl(faker.internet().url());
    if (faker.bool().bool()) {
      camera.setImageTimestamp(
          buildFakeTimestamp(faker.timeAndDate().past(1, TimeUnit.DAYS).getEpochSecond()));
    }
    return camera.build();
  }

  public static FieldDevice.DynamicMessageSign buildFakeDynamicMessageSign() {
    var dynamicMessageSign = FieldDevice.DynamicMessageSign.newBuilder();
    dynamicMessageSign.setMessageMultiString(
        faker.lorem().paragraph(faker.number().numberBetween(1, 3)));
    return dynamicMessageSign.build();
  }

  public static FieldDevice.FlashingBeacon buildFakeFlashingBeacon() {
    var flashingBeacon = FieldDevice.FlashingBeacon.newBuilder();
    flashingBeacon.setFunction(
        faker.options().option(fakeProtoEnum(FlashingBeaconFunction.values())));
    if (faker.bool().bool()) {
      flashingBeacon.setIsFlashing(faker.bool().bool());
    }
    if (faker.bool().bool()) {
      flashingBeacon.setSignText(faker.lorem().paragraph());
    }
    return flashingBeacon.build();
  }

  public static FieldDevice.HybridSign buildFakeHybridSign() {
    var hybridSign = FieldDevice.HybridSign.newBuilder();
    hybridSign.setDynamicMessageFunction(
        faker.options().option(fakeProtoEnum(HybridSignDynamicMessageFunction.values())));
    if (faker.bool().bool()) {
      hybridSign.setDynamicMessageText(faker.lorem().paragraph());
    }
    if (faker.bool().bool()) {
      hybridSign.setStaticSignText(faker.lorem().paragraph());
    }
    return hybridSign.build();
  }

  public static FieldDevice.LocationMarker buildFakeLocationMarker() {
    var locationMarker = FieldDevice.LocationMarker.newBuilder();
    return locationMarker.build();
  }

  public static FieldDevice.TrafficSensor buildFakeTrafficSensor(long roadEventId) {
    var trafficSensor = FieldDevice.TrafficSensor.newBuilder();
    trafficSensor.setCollectionIntervalStartDate(
        buildFakeTimestamp(faker.timeAndDate().past(1, TimeUnit.DAYS).getEpochSecond()));
    trafficSensor.setCollectionIntervalEndDate(
        buildFakeTimestamp(faker.timeAndDate().future(31, TimeUnit.DAYS).getEpochSecond()));

    if (faker.bool().bool()) {
      trafficSensor.setAverageSpeedKph(faker.number().randomDouble(1, 1, 100));
    }

    if (faker.bool().bool()) {
      trafficSensor.setVolumeKph(faker.number().randomDouble(1, 1, 100));
    }

    if (faker.bool().bool()) {
      trafficSensor.setOccupancyPercent(faker.number().randomDouble(1, 0, 100));
    }

    if (faker.bool().bool()) {
      List<FieldDevice.TrafficSensor.TrafficSensorLaneData> laneData = new ArrayList<>();
      for (int i = 0; i < faker.number().numberBetween(1, 10); i++) {
        laneData.add(buildFakeTrafficSensorLaneData(roadEventId));
      }
      trafficSensor.addAllLaneData(laneData);
    }

    return trafficSensor.build();
  }

  public static FieldDevice.TrafficSensor.TrafficSensorLaneData buildFakeTrafficSensorLaneData(
      long roadEventId) {
    var laneData = FieldDevice.TrafficSensor.TrafficSensorLaneData.newBuilder();
    laneData.setLaneOrder(faker.number().numberBetween(1, 10));
    laneData.setRoadEventId(roadEventId);
    laneData.setAverageSpeedKph(faker.number().randomDouble(1, 1, 100));
    laneData.setVolumeKph(faker.number().randomDouble(1, 1, 100));
    laneData.setOccupancyPercent(faker.number().randomDouble(1, 0, 100));
    return laneData.build();
  }

  public static FieldDevice.TrafficSignal buildFakeTrafficSignal() {
    var trafficSignal = FieldDevice.TrafficSignal.newBuilder();
    trafficSignal.setMode(faker.options().option(fakeProtoEnum(TrafficSignalMode.values())));
    return trafficSignal.build();
  }

  public static FieldDevice.MobileVehicle buildFakeMobileVehicle() {
    var mobileVehicle = FieldDevice.MobileVehicle.newBuilder();
    mobileVehicle.setOperationType(
        faker.options().option(fakeProtoEnum(VehicleOperationType.values())));
    mobileVehicle.setLicensePlate(faker.vehicle().licensePlate());
    mobileVehicle.setHeading(faker.number().numberBetween(0, 360));
    return mobileVehicle.build();
  }

  public static FieldDevice.FieldWorker buildFakeFieldWorker() {
    var fieldWorker = FieldDevice.FieldWorker.newBuilder();
    fieldWorker.setOperationType(fakeProtoEnum(OperationType.values()));
    return fieldWorker.build();
  }
}
