package wyo.dot.conadmin.road_sub_event.layer.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.within;

import java.time.Instant;
import net.datafaker.Faker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import wyo.dot.conadmin.mappers.TimestampMapperImpl;
import wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.LayerType;
import wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType;
import wyo.dot.conadmin.road_sub_event.layer.repo.SpeedReductionLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.WorkerPresenceLayerDbo;
import wyo.dot.conadmin.road_sub_event.repo.LaneDbo;
import wyo.dot.conadmin.road_sub_event.repo.LaneStatus;
import wyo.dot.conadmin.road_sub_event.repo.LaneType;
import wyo.dot.conadmin.road_sub_event.repo.VehicleImpact;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceConfidence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceMethod;
import wyo.dot.protobuf.Lane;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.WorkerPresenceDefinition;

@ExtendWith(SpringExtension.class)
@Import(value = {LayerMapperImpl.class, TimestampMapperImpl.class})
class LayerMapperTest {

  @Autowired private LayerMapper mapper;
  private final Faker faker = new Faker();

  // BaseLayer Tests
  @Test
  void toDto_shouldMapBaseLayerEntityToDto() {
    // Given
    BaseLayerDbo entity = new BaseLayerDbo();
    entity.setId(faker.number().randomNumber());
    entity.setVehicleImpact(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED);
    entity.setRoadSurfaceType(RoadSurfaceType.GRAVEL);
    entity.setCreatedAt(Instant.now());
    entity.setLastUpdatedAt(Instant.now());

    // When
    BaseLayerGetDto result = mapper.toDto(entity);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getId()).isEqualTo(entity.getId());
    assertThat(result.getVehicleImpact()).isEqualTo(entity.getVehicleImpact());
    assertThat(result.getRoadSurfaceType()).isEqualTo(entity.getRoadSurfaceType());
  }

  @Test
  void protoToEntity_shouldMapBaseLayerProtoToEntity() {
    // Given
    RoadSubEvent.BaseLayer proto =
        RoadSubEvent.BaseLayer.newBuilder()
            .setVehicleImpact(wyo.dot.protobuf.VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN)
            .build();

    // When
    BaseLayerDbo result = mapper.protoToEntity(proto);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getVehicleImpact()).isEqualTo(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN);
  }

  @Test
  void entityToProto_shouldMapBaseLayerEntityToProto() {
    // Given
    BaseLayerDbo entity = new BaseLayerDbo();
    entity.setVehicleImpact(VehicleImpact.VEHICLE_IMPACT_FLAGGING);

    // When
    RoadSubEvent.BaseLayer result = mapper.entityToProto(entity);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getVehicleImpact())
        .isEqualTo(wyo.dot.protobuf.VehicleImpact.VEHICLE_IMPACT_FLAGGING);
  }

  // WorkerPresenceLayer Tests
  @Test
  void toDto_shouldMapWorkerPresenceLayerEntityToDto() {
    // Given
    WorkerPresenceLayerDbo entity = new WorkerPresenceLayerDbo();
    entity.setId(faker.number().randomNumber());
    entity.setAreWorkersPresent(false);
    entity.setWorkerPresenceDefinition(WorkerPresence.MOBILE_EQUIPMENT_IN_WORK_ZONE_MOVING);
    entity.setWorkerPresenceMethod(WorkerPresenceMethod.SCHEDULED);
    entity.setWorkerPresenceConfidence(WorkerPresenceConfidence.MEDIUM);

    // When
    WorkerPresenceLayerGetDto result = mapper.toDto(entity);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getId()).isEqualTo(entity.getId());
    assertThat(result.isAreWorkersPresent()).isEqualTo(entity.isAreWorkersPresent());
    assertThat(result.getWorkerPresenceDefinition())
        .isEqualTo(entity.getWorkerPresenceDefinition());
    assertThat(result.getWorkerPresenceMethod()).isEqualTo(entity.getWorkerPresenceMethod());
    assertThat(result.getWorkerPresenceConfidence())
        .isEqualTo(entity.getWorkerPresenceConfidence());
  }

  // SpeedReductionLayer Tests
  @Test
  void toDto_shouldMapSpeedReductionLayerEntityToDto() {
    // Given
    SpeedReductionLayerDbo entity = new SpeedReductionLayerDbo();
    entity.setId(faker.number().randomNumber());
    entity.setReducedSpeedLimitMph(faker.number().numberBetween(25, 65));

    // When
    SpeedReductionLayerGetDto result = mapper.toDto(entity);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getId()).isEqualTo(entity.getId());
    assertThat(result.getReducedSpeedLimitMph()).isEqualTo(entity.getReducedSpeedLimitMph());
  }

  @Test
  void mphToKph_shouldConvertValidMphToKph() {
    // Test typical highway speeds
    assertThat(mapper.mphToKph(60)).isCloseTo(96.56, within(0.01)); // 60 MPH ≈ 96.56 KPH
    assertThat(mapper.mphToKph(50)).isCloseTo(80.47, within(0.01)); // 50 MPH ≈ 80.47 KPH
    assertThat(mapper.mphToKph(35)).isCloseTo(56.33, within(0.01)); // 35 MPH ≈ 56.33 KPH
  }

  @Test
  void mphToKph_shouldHandleNullInput() {
    assertThat(mapper.mphToKph(null)).isNull();
  }

  @Test
  void mphToKph_shouldHandleZeroAndLowValues() {
    assertThat(mapper.mphToKph(0)).isEqualTo(0.0);
    assertThat(mapper.mphToKph(1)).isCloseTo(1.61, within(0.01));
  }

  @Test
  void kphToMph_shouldConvertValidKphToMph() {
    // Test typical highway speeds
    assertThat(mapper.kphToMph(100.0)).isEqualTo(62); // 100 KPH ≈ 62 MPH
    assertThat(mapper.kphToMph(80.0)).isEqualTo(50); // 80 KPH ≈ 50 MPH
    assertThat(mapper.kphToMph(60.0)).isEqualTo(37); // 60 KPH ≈ 37 MPH
  }

  @Test
  void kphToMph_shouldHandleZeroAndLowValues() {
    assertThat(mapper.kphToMph(0.0)).isEqualTo(0);
    assertThat(mapper.kphToMph(1.6)).isEqualTo(1); // Should round to 1
  }

  @Test
  void kphToMph_shouldHandleNaNInput() {
    assertThat(mapper.kphToMph(Double.NaN)).isNull();
  }

  @Test
  void kphToMph_shouldRoundCorrectly() {
    // Test rounding behavior
    assertThat(mapper.kphToMph(80.47)).isEqualTo(50); // Should round down
    assertThat(mapper.kphToMph(81.2)).isEqualTo(50); // Should round up to 50
  }

  @Test
  void speedConversion_shouldMaintainReasonableAccuracyInRoundTrip() {
    // Test that converting KPH -> MPH -> KPH gives reasonable results
    double originalKph = 100.0;
    Integer mph = mapper.kphToMph(originalKph);
    Double convertedBackKph = mapper.mphToKph(mph);

    // Due to rounding in the MPH conversion, we expect some loss of precision
    assertThat(convertedBackKph).isCloseTo(originalKph, within(2.0)); // Within 2 KPH
  }

  @Test
  void speedConversion_shouldHandleCommonSpeedLimits() {
    // Test common speed limits for accuracy
    assertThat(mapper.kphToMph(50.0)).isEqualTo(31); // 50 KPH city limit
    assertThat(mapper.kphToMph(100.0)).isEqualTo(62); // 100 KPH highway
    assertThat(mapper.kphToMph(110.0)).isEqualTo(68); // 110 KPH highway
  }

  // LayerType Enum Mapping Tests
  @Test
  void protoToEntity_shouldMapBaseLayerCase() {
    // When
    LayerType result = mapper.protoToEntity(RoadSubEvent.LayerCase.BASE_LAYER);

    // Then
    assertThat(result).isEqualTo(LayerType.BASE);
  }

  @Test
  void protoToEntity_shouldMapSpeedReductionLayerCase() {
    // When
    LayerType result = mapper.protoToEntity(RoadSubEvent.LayerCase.SPEED_REDUCTION_LAYER);

    // Then
    assertThat(result).isEqualTo(LayerType.SPEED_REDUCTION);
  }

  @Test
  void protoToEntity_shouldMapWorkerPresenceLayerCase() {
    // When
    LayerType result = mapper.protoToEntity(RoadSubEvent.LayerCase.WORKER_PRESENCE_LAYER);

    // Then
    assertThat(result).isEqualTo(LayerType.WORKER_PRESENCE);
  }

  @Test
  void protoToEntity_shouldThrowExceptionForUnknownLayerCase() {
    // When/Then
    assertThatThrownBy(() -> mapper.protoToEntity(RoadSubEvent.LayerCase.LAYER_NOT_SET))
        .isInstanceOf(IllegalArgumentException.class);
  }

  // VehicleImpact Enum Mapping Tests
  @Test
  void protoToDboImpact_shouldMapAllVehicleImpactValues() {
    // Test all enum values
    assertThat(mapper.protoToDboImpact(wyo.dot.protobuf.VehicleImpact.VEHICLE_IMPACT_UNKNOWN))
        .isEqualTo(VehicleImpact.VEHICLE_IMPACT_UNKNOWN);

    assertThat(
            mapper.protoToDboImpact(wyo.dot.protobuf.VehicleImpact.VEHICLE_IMPACT_ALL_LANES_CLOSED))
        .isEqualTo(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_CLOSED);

    assertThat(
            mapper.protoToDboImpact(
                wyo.dot.protobuf.VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED))
        .isEqualTo(VehicleImpact.VEHICLE_IMPACT_SOME_LANES_CLOSED);

    assertThat(mapper.protoToDboImpact(wyo.dot.protobuf.VehicleImpact.VEHICLE_IMPACT_FLAGGING))
        .isEqualTo(VehicleImpact.VEHICLE_IMPACT_FLAGGING);
  }

  @Test
  void protoToDboImpact_shouldMapUnrecognizedToUnknown() {
    // When
    VehicleImpact result = mapper.protoToDboImpact(wyo.dot.protobuf.VehicleImpact.UNRECOGNIZED);

    // Then
    assertThat(result).isEqualTo(VehicleImpact.VEHICLE_IMPACT_UNKNOWN);
  }

  @Test
  void dboToProto_shouldMapVehicleImpactToDboCorrectly() {
    // When
    wyo.dot.protobuf.VehicleImpact result =
        mapper.dboToProto(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN);

    // Then
    assertThat(result).isEqualTo(wyo.dot.protobuf.VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN);
  }

  // Lane Mapping Tests
  @Test
  void protoToLaneDbo_shouldMapLaneProtoToEntity() {
    // Given
    Lane laneProto =
        Lane.newBuilder()
            .setType(wyo.dot.protobuf.LaneType.LANE_TYPE_GENERAL)
            .setStatus(wyo.dot.protobuf.LaneStatus.LANE_STATUS_OPEN)
            .setLaneOrder(faker.number().numberBetween(1, 5))
            .build();

    // When
    LaneDbo result = mapper.protoToLaneDbo(laneProto);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getLaneType()).isEqualTo(LaneType.LANE_TYPE_GENERAL);
    assertThat(result.getLaneStatus()).isEqualTo(LaneStatus.LANE_STATUS_OPEN);
    assertThat(result.getId()).isNull(); // Should be ignored
  }

  // LaneType Enum Mapping Tests
  @Test
  void protoLaneTypeToDbo_shouldMapAllLaneTypeValues() {
    assertThat(mapper.protoLaneTypeToDbo(wyo.dot.protobuf.LaneType.LANE_TYPE_GENERAL))
        .isEqualTo(LaneType.LANE_TYPE_GENERAL);

    assertThat(mapper.protoLaneTypeToDbo(wyo.dot.protobuf.LaneType.LANE_TYPE_EXIT_LANE))
        .isEqualTo(LaneType.LANE_TYPE_EXIT_LANE);

    assertThat(mapper.protoLaneTypeToDbo(wyo.dot.protobuf.LaneType.LANE_TYPE_SHOULDER))
        .isEqualTo(LaneType.LANE_TYPE_SHOULDER);
  }

  @Test
  void protoLaneTypeToDbo_shouldMapUnrecognizedToUnknown() {
    // When
    LaneType result = mapper.protoLaneTypeToDbo(wyo.dot.protobuf.LaneType.UNRECOGNIZED);

    // Then
    assertThat(result).isEqualTo(LaneType.LANE_TYPE_UNKNOWN);
  }

  // LaneStatus Enum Mapping Tests
  @Test
  void protoLaneStatusToDbo_shouldMapAllLaneStatusValues() {
    assertThat(mapper.protoLaneStatusToDbo(wyo.dot.protobuf.LaneStatus.LANE_STATUS_OPEN))
        .isEqualTo(LaneStatus.LANE_STATUS_OPEN);

    assertThat(mapper.protoLaneStatusToDbo(wyo.dot.protobuf.LaneStatus.LANE_STATUS_CLOSED))
        .isEqualTo(LaneStatus.LANE_STATUS_CLOSED);

    assertThat(mapper.protoLaneStatusToDbo(wyo.dot.protobuf.LaneStatus.LANE_STATUS_MERGE_LEFT))
        .isEqualTo(LaneStatus.LANE_STATUS_MERGE_LEFT);
  }

  @Test
  void protoLaneStatusToDbo_shouldMapUnrecognizedToUnknown() {
    // When
    LaneStatus result = mapper.protoLaneStatusToDbo(wyo.dot.protobuf.LaneStatus.UNRECOGNIZED);

    // Then
    assertThat(result).isEqualTo(LaneStatus.LANE_STATUS_UNKNOWN);
  }

  // WorkerPresence Enum Mapping Tests
  @Test
  void toWorkerPresence_shouldMapAllWorkerPresenceValues() {
    assertThat(
            mapper.toWorkerPresence(
                WorkerPresenceDefinition.WORKER_PRESENCE_DEFINITION_WORKERS_IN_WORK_ZONE_WORKING))
        .isEqualTo(WorkerPresence.WORKERS_IN_WORK_ZONE_WORKING);

    assertThat(
            mapper.toWorkerPresence(
                WorkerPresenceDefinition
                    .WORKER_PRESENCE_DEFINITION_MOBILE_EQUIPMENT_IN_WORK_ZONE_MOVING))
        .isEqualTo(WorkerPresence.MOBILE_EQUIPMENT_IN_WORK_ZONE_MOVING);

    assertThat(
            mapper.toWorkerPresence(
                WorkerPresenceDefinition.WORKER_PRESENCE_DEFINITION_HUMANS_BEHIND_BARRIER))
        .isEqualTo(WorkerPresence.HUMANS_BEHIND_BARRIER);
  }

  @Test
  void toWorkerPresence_shouldMapUnrecognizedToUnknown() {
    // When
    WorkerPresence result = mapper.toWorkerPresence(WorkerPresenceDefinition.UNRECOGNIZED);

    // Then
    assertThat(result).isEqualTo(WorkerPresence.UNKNOWN);
  }

  // WorkerPresenceConfidence Enum Mapping Tests
  @Test
  void toWorkerPresenceConfidence_shouldMapAllConfidenceValues() {
    assertThat(
            mapper.toWorkerPresenceConfidence(
                wyo.dot.protobuf.WorkerPresenceConfidence.WORKER_PRESENCE_CONFIDENCE_LOW))
        .isEqualTo(WorkerPresenceConfidence.LOW);

    assertThat(
            mapper.toWorkerPresenceConfidence(
                wyo.dot.protobuf.WorkerPresenceConfidence.WORKER_PRESENCE_CONFIDENCE_HIGH))
        .isEqualTo(WorkerPresenceConfidence.HIGH);
  }

  @Test
  void toWorkerPresenceConfidence_shouldMapUnrecognizedToUnknown() {
    // When
    WorkerPresenceConfidence result =
        mapper.toWorkerPresenceConfidence(wyo.dot.protobuf.WorkerPresenceConfidence.UNRECOGNIZED);

    // Then
    assertThat(result).isEqualTo(WorkerPresenceConfidence.UNKNOWN);
  }

  // WorkerPresenceMethod Enum Mapping Tests
  @Test
  void toWorkerPresenceMethod_shouldMapAllMethodValues() {
    assertThat(
            mapper.toWorkerPresenceMethod(
                wyo.dot.protobuf.WorkerPresenceMethod.WORKER_PRESENCE_METHOD_CAMERA_MONITORING))
        .isEqualTo(WorkerPresenceMethod.CAMERA_MONITORING);

    assertThat(
            mapper.toWorkerPresenceMethod(
                wyo.dot.protobuf.WorkerPresenceMethod.WORKER_PRESENCE_METHOD_SCHEDULED))
        .isEqualTo(WorkerPresenceMethod.SCHEDULED);
  }

  @Test
  void toWorkerPresenceMethod_shouldMapUnmappedToUnknown() {
    // When - Using a value that would trigger ANY_REMAINING mapping
    WorkerPresenceMethod result =
        mapper.toWorkerPresenceMethod(wyo.dot.protobuf.WorkerPresenceMethod.UNRECOGNIZED);

    // Then
    assertThat(result).isEqualTo(WorkerPresenceMethod.UNKNOWN);
  }

  // SurfaceType Enum Mapping Tests
  @Test
  void surfaceTypeToDbo_shouldMapAllSurfaceTypeValues() {
    assertThat(mapper.surfaceTypeToDbo(wyo.dot.protobuf.RoadSurfaceType.ROAD_SURFACE_TYPE_PAVED))
        .isEqualTo(RoadSurfaceType.PAVED);

    assertThat(mapper.surfaceTypeToDbo(wyo.dot.protobuf.RoadSurfaceType.ROAD_SURFACE_TYPE_GRAVEL))
        .isEqualTo(RoadSurfaceType.GRAVEL);

    assertThat(mapper.surfaceTypeToDbo(wyo.dot.protobuf.RoadSurfaceType.ROAD_SURFACE_TYPE_GROOVED))
        .isEqualTo(RoadSurfaceType.GROOVED);
  }

  @Test
  void surfaceTypeToDbo_shouldMapUnrecognizedToUnknown() {
    // When
    var result = mapper.surfaceTypeToDbo(wyo.dot.protobuf.RoadSurfaceType.UNRECOGNIZED);

    // Then
    assertThat(result).isEqualTo(RoadSurfaceType.UNKNOWN);
  }

  @Test
  void surfaceTypeToProto_shouldMapSurfaceTypeToDboCorrectly() {
    // When
    var result = mapper.surfaceTypeToProto(RoadSurfaceType.DIRT);

    // Then
    assertThat(result).isEqualTo(wyo.dot.protobuf.RoadSurfaceType.ROAD_SURFACE_TYPE_DIRT);
  }

  @Test
  void surfaceTypeToProto_shouldMapNullToUnknown() {
    // When
    var result = mapper.surfaceTypeToProto(null);

    // Then
    assertThat(result).isEqualTo(wyo.dot.protobuf.RoadSurfaceType.ROAD_SURFACE_UNKNOWN);
  }

  // Partial Update Tests
  @Test
  void partialUpdate_shouldUpdateOnlyNonNullFields() {
    // Given
    BaseLayerDbo existing = new BaseLayerDbo();
    existing.setId(1L);
    existing.setVehicleImpact(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_OPEN);
    existing.setRoadSurfaceType(RoadSurfaceType.PAVED);

    BaseLayerDbo updated = new BaseLayerDbo();
    updated.setVehicleImpact(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_CLOSED);
    // roadSurfaceType is null, should not be updated

    // When
    BaseLayerDbo result = mapper.partialUpdate(updated, existing);

    // Then
    assertThat(result.getId()).isEqualTo(1L);
    assertThat(result.getVehicleImpact()).isEqualTo(VehicleImpact.VEHICLE_IMPACT_ALL_LANES_CLOSED);
    assertThat(result.getRoadSurfaceType())
        .isEqualTo(RoadSurfaceType.PAVED); // Should remain unchanged
  }

  // Null Handling Tests
  @Test
  void toDto_shouldHandleNullInputs() {
    // When/Then
    assertThat(mapper.toDto((BaseLayerDbo) null)).isNull();
    assertThat(mapper.toDto((WorkerPresenceLayerDbo) null)).isNull();
    assertThat(mapper.toDto((SpeedReductionLayerDbo) null)).isNull();
  }
}
