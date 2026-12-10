package wyo.dot.conadmin.road_sub_event.layer.service;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.mapstruct.BeanMapping;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ValueMapping;
import wyo.dot.conadmin.mappers.TimestampMapper;
import wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.LayerType;
import wyo.dot.conadmin.road_sub_event.layer.repo.SpeedReductionLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.WorkerPresenceLayerDbo;
import wyo.dot.conadmin.road_sub_event.repo.LaneDbo;
import wyo.dot.conadmin.road_sub_event.repo.LaneStatus;
import wyo.dot.conadmin.road_sub_event.repo.LaneType;
import wyo.dot.conadmin.road_sub_event.repo.VehicleImpact;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceConfidence;
import wyo.dot.conadmin.road_sub_event.repo.WorkerPresenceMethod;
import wyo.dot.conadmin.road_sub_event.service.LaneGetDto;
import wyo.dot.conadmin.road_sub_event.service.LanePutDto;
import wyo.dot.protobuf.Lane;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.RoadSurfaceType;
import wyo.dot.protobuf.WorkerPresenceDefinition;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    collectionMappingStrategy = CollectionMappingStrategy.TARGET_IMMUTABLE,
    uses = {TimestampMapper.class})
public interface LayerMapper {

  BaseLayerGetDto toDto(BaseLayerDbo baseLayerDbo);

  @Mapping(target = "roadSurfaceType", source = "surfaceType")
  @Mapping(target = "roadSubEvent", ignore = true)
  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  BaseLayerDbo protoToEntity(RoadSubEvent.BaseLayer baseLayer);

  @Mapping(target = "surfaceType", source = "roadSurfaceType")
  @Mapping(target = "vehicleImpact", source = "vehicleImpact")
  @Mapping(target = "restrictions", ignore = true) // We have not identified a use case for this yet
  RoadSubEvent.BaseLayer entityToProto(BaseLayerDbo baseLayer);

  @Mapping(target = "roadSurfaceType", source = "surfaceType")
  BaseLayerPutDto protoToPutDto(RoadSubEvent.BaseLayer baseLayer);

  @Mapping(target = "roadSubEvent", ignore = true)
  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  BaseLayerDbo putDtoToEntity(BaseLayerPutDto putDto);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  BaseLayerDbo partialUpdate(BaseLayerDbo updated, @MappingTarget BaseLayerDbo existing);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "roadSubEvent", ignore = true)
  BaseLayerDbo partialUpdate(
      BaseLayerGetDto baseLayerGetDto, @MappingTarget BaseLayerDbo baseLayerDbo);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "roadSubEvent", ignore = true)
  WorkerPresenceLayerDbo partialUpdate(
      WorkerPresenceLayerDbo updated, @MappingTarget WorkerPresenceLayerDbo existing);

  WorkerPresenceLayerGetDto toDto(WorkerPresenceLayerDbo workerPresenceLayerDbo);

  @Mapping(target = "workerPresenceMethod", source = "workerPresence.method")
  @Mapping(target = "workerPresenceDefinition", source = "workerPresence.definition")
  @Mapping(target = "workerPresenceConfidence", source = "workerPresence.confidence")
  @Mapping(target = "areWorkersPresent", source = "workerPresence.areWorkersPresent")
  @Mapping(target = "lastConfirmedDate", source = "workerPresence.workerPresenceLastConfirmedDate")
  @Mapping(target = "roadSubEvent", ignore = true)
  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  WorkerPresenceLayerDbo protoToEntity(RoadSubEvent.WorkerPresenceLayer baseLayer);

  @Mapping(target = "workerPresence.areWorkersPresent", source = "areWorkersPresent")
  @Mapping(target = "workerPresence.confidence", source = "workerPresenceConfidence")
  @Mapping(target = "workerPresence.definition", source = "workerPresenceDefinition")
  @Mapping(target = "workerPresence.method", source = "workerPresenceMethod")
  RoadSubEvent.WorkerPresenceLayer entityToProto(WorkerPresenceLayerDbo baseLayer);

  @Mapping(target = "areWorkersPresent", source = "workerPresence.areWorkersPresent")
  @Mapping(target = "workerPresenceDefinition", source = "workerPresence.definition")
  @Mapping(target = "workerPresenceMethod", source = "workerPresence.method")
  @Mapping(target = "workerPresenceConfidence", source = "workerPresence.confidence")
  @Mapping(target = "lastConfirmedDate", source = "workerPresence.workerPresenceLastConfirmedDate")
  WorkerPresenceLayerPutDto protoToPutDto(RoadSubEvent.WorkerPresenceLayer baseLayer);

  @Mapping(target = "roadSubEvent", ignore = true)
  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  WorkerPresenceLayerDbo putDtoToEntity(WorkerPresenceLayerPutDto putDto);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "roadSubEvent", ignore = true)
  SpeedReductionLayerDbo partialUpdate(
      SpeedReductionLayerDbo updated, @MappingTarget SpeedReductionLayerDbo existing);

  SpeedReductionLayerGetDto toDto(SpeedReductionLayerDbo speedReductionLayerDbo);

  // TODO: ensure conversion of kph to mph
  @Mapping(
      target = "reducedSpeedLimitMph",
      source = "reducedSpeedLimitKph",
      qualifiedByName = "kphToMph")
  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "roadSubEvent", ignore = true)
  SpeedReductionLayerDbo protoToEntity(RoadSubEvent.SpeedReductionLayer baseLayer);

  // TODO: ensure mph-to-kph conversion
  @Mapping(
      target = "reducedSpeedLimitKph",
      source = "reducedSpeedLimitMph",
      qualifiedByName = "mphToKph")
  RoadSubEvent.SpeedReductionLayer entityToProto(SpeedReductionLayerDbo baseLayer);

  @Mapping(
      target = "reducedSpeedLimitMph",
      source = "reducedSpeedLimitKph",
      qualifiedByName = "kphToMph")
  SpeedReductionLayerPutDto protoToPutDto(RoadSubEvent.SpeedReductionLayer baseLayer);

  @Mapping(target = "roadSubEvent", ignore = true)
  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  SpeedReductionLayerDbo putDtoToEntity(SpeedReductionLayerPutDto speedReductionLayerPutDto);

  @Named("kphToMph")
  default Integer kphToMph(double kph) {
    if (Double.isNaN(kph)) {
      return null;
    }
    return (int) Math.round(kph * 0.621371);
  }

  @Named("mphToKph")
  default Double mphToKph(Integer mph) {
    if (mph == null) {
      return null;
    }
    return mph / 0.621371;
  }

  @ValueMapping(source = "BASE_LAYER", target = "BASE")
  @ValueMapping(source = "SPEED_REDUCTION_LAYER", target = "SPEED_REDUCTION")
  @ValueMapping(source = "WORKER_PRESENCE_LAYER", target = "WORKER_PRESENCE")
  @ValueMapping(target = MappingConstants.THROW_EXCEPTION, source = MappingConstants.ANY_REMAINING)
  LayerType protoToEntity(RoadSubEvent.LayerCase layerCase);

  @ValueMapping(target = "VEHICLE_IMPACT_UNKNOWN", source = "VEHICLE_IMPACT_UNKNOWN")
  @ValueMapping(
      target = "VEHICLE_IMPACT_ALL_LANES_CLOSED",
      source = "VEHICLE_IMPACT_ALL_LANES_CLOSED")
  @ValueMapping(
      target = "VEHICLE_IMPACT_SOME_LANES_CLOSED",
      source = "VEHICLE_IMPACT_SOME_LANES_CLOSED")
  @ValueMapping(target = "VEHICLE_IMPACT_ALL_LANES_OPEN", source = "VEHICLE_IMPACT_ALL_LANES_OPEN")
  @ValueMapping(
      target = "VEHICLE_IMPACT_ALTERNATING_ONE_WAY",
      source = "VEHICLE_IMPACT_ALTERNATING_ONE_WAY")
  @ValueMapping(
      target = "VEHICLE_IMPACT_SOME_LANES_CLOSED_MERGE_LEFT",
      source = "VEHICLE_IMPACT_SOME_LANES_CLOSED_MERGE_LEFT")
  @ValueMapping(
      target = "VEHICLE_IMPACT_SOME_LANES_CLOSED_MERGE_RIGHT",
      source = "VEHICLE_IMPACT_SOME_LANES_CLOSED_MERGE_RIGHT")
  @ValueMapping(
      target = "VEHICLE_IMPACT_ALL_LANES_OPEN_SHIFT_LEFT",
      source = "VEHICLE_IMPACT_ALL_LANES_OPEN_SHIFT_LEFT")
  @ValueMapping(
      target = "VEHICLE_IMPACT_ALL_LANES_OPEN_SHIFT_RIGHT",
      source = "VEHICLE_IMPACT_ALL_LANES_OPEN_SHIFT_RIGHT")
  @ValueMapping(
      target = "VEHICLE_IMPACT_SOME_LANES_CLOSED_SPLIT",
      source = "VEHICLE_IMPACT_SOME_LANES_CLOSED_SPLIT")
  @ValueMapping(target = "VEHICLE_IMPACT_FLAGGING", source = "VEHICLE_IMPACT_FLAGGING")
  @ValueMapping(
      target = "VEHICLE_IMPACT_TEMPORARY_TRAFFIC_SIGNAL",
      source = "VEHICLE_IMPACT_TEMPORARY_TRAFFIC_SIGNAL")
  @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "VEHICLE_IMPACT_UNKNOWN")
  VehicleImpact protoToDboImpact(wyo.dot.protobuf.VehicleImpact protoVehicleImpact);

  @InheritInverseConfiguration
  wyo.dot.protobuf.VehicleImpact dboToProto(VehicleImpact vehicleImpact);

  @Mapping(target = "laneType", source = "type")
  @Mapping(target = "laneStatus", source = "status")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "baseLayer", ignore = true)
  LaneDbo protoToLaneDbo(Lane laneProto);

  @Mapping(target = "type", source = "laneType")
  @Mapping(target = "status", source = "laneStatus")
  @Mapping(target = "laneOrder", ignore = true)
  @Mapping(target = "restrictions", ignore = true)
  Lane dboToProtoLane(LaneDbo laneDbo);

  Set<LaneDbo> getDtosToDbos(List<LaneGetDto> dtos);

  @Mapping(target = "baseLayer", ignore = true)
  LaneDbo getDtoToDbo(LaneGetDto dto);

  LaneGetDto dboToGetDto(LaneDbo laneProto);

  @Mapping(target = "baseLayer", ignore = true)
  LaneDbo putDtoToDbo(LanePutDto lanePutDto);

  @Mapping(target = "laneType", source = "type")
  @Mapping(target = "laneStatus", source = "status")
  @Mapping(target = "id", ignore = true)
  LanePutDto protoToPutDto(Lane laneProto);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "baseLayer", ignore = true)
  LaneDbo partialUpdate(LaneDbo incoming, @MappingTarget LaneDbo existing);

  default Set<LaneDbo> partialUpdate(Set<LaneDbo> incoming, @MappingTarget Set<LaneDbo> existing) {
    var updated = new LinkedHashSet<LaneDbo>();
    HashMap<Long, LaneDbo> existingById = new HashMap<>();
    for (LaneDbo ex : existing) {
      if (ex.getId() != null) {
        existingById.put(ex.getId(), ex);
      }
    }
    for (var incomingDbo : incoming) {
      if (incomingDbo.getId() == null) {
        updated.add(incomingDbo);
      } else {
        LaneDbo existingLane = existingById.get(incomingDbo.getId());
        updated.add(existingLane != null ? partialUpdate(incomingDbo, existingLane) : incomingDbo);
      }
    }
    return updated;
  }

  @ValueMapping(target = "LANE_TYPE_UNKNOWN", source = "LANE_TYPE_UNKNOWN")
  @ValueMapping(target = "LANE_TYPE_GENERAL", source = "LANE_TYPE_GENERAL")
  @ValueMapping(target = "LANE_TYPE_EXIT_LANE", source = "LANE_TYPE_EXIT_LANE")
  @ValueMapping(target = "LANE_TYPE_EXIT_RAMP", source = "LANE_TYPE_EXIT_RAMP")
  @ValueMapping(target = "LANE_TYPE_ENTRANCE_LANE", source = "LANE_TYPE_ENTRANCE_LANE")
  @ValueMapping(target = "LANE_TYPE_ENTRANCE_RAMP", source = "LANE_TYPE_ENTRANCE_RAMP")
  @ValueMapping(target = "LANE_TYPE_SIDEWALK", source = "LANE_TYPE_SIDEWALK")
  @ValueMapping(target = "LANE_TYPE_BIKE_LANE", source = "LANE_TYPE_BIKE_LANE")
  @ValueMapping(target = "LANE_TYPE_SHOULDER", source = "LANE_TYPE_SHOULDER")
  @ValueMapping(target = "LANE_TYPE_PARKING", source = "LANE_TYPE_PARKING")
  @ValueMapping(target = "LANE_TYPE_MEDIAN", source = "LANE_TYPE_MEDIAN")
  @ValueMapping(
      target = "LANE_TYPE_TWO_WAY_CENTER_TURN_LANE",
      source = "LANE_TYPE_TWO_WAY_CENTER_TURN_LANE")
  @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "LANE_TYPE_UNKNOWN")
  LaneType protoLaneTypeToDbo(wyo.dot.protobuf.LaneType protoLaneType);

  @InheritInverseConfiguration(name = "protoLaneTypeToDbo")
  wyo.dot.protobuf.LaneType dboLaneTypeToProto(LaneType laneType);

  @ValueMapping(target = "LANE_STATUS_UNKNOWN", source = "LANE_STATUS_UNKNOWN")
  @ValueMapping(target = "LANE_STATUS_OPEN", source = "LANE_STATUS_OPEN")
  @ValueMapping(target = "LANE_STATUS_CLOSED", source = "LANE_STATUS_CLOSED")
  @ValueMapping(target = "LANE_STATUS_SHIFT_LEFT", source = "LANE_STATUS_SHIFT_LEFT")
  @ValueMapping(target = "LANE_STATUS_SHIFT_RIGHT", source = "LANE_STATUS_SHIFT_RIGHT")
  @ValueMapping(target = "LANE_STATUS_MERGE_LEFT", source = "LANE_STATUS_MERGE_LEFT")
  @ValueMapping(target = "LANE_STATUS_MERGE_RIGHT", source = "LANE_STATUS_MERGE_RIGHT")
  @ValueMapping(target = "LANE_STATUS_ALTERNATING_FLOW", source = "LANE_STATUS_ALTERNATING_FLOW")
  @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "LANE_STATUS_UNKNOWN")
  LaneStatus protoLaneStatusToDbo(wyo.dot.protobuf.LaneStatus protoLaneStatus);

  @InheritInverseConfiguration(name = "protoLaneStatusToDbo")
  wyo.dot.protobuf.LaneStatus dboLaneStatusToProto(LaneStatus laneStatus);

  @ValueMapping(source = "WORKER_PRESENCE_DEFINITION_UNKNOWN", target = "UNKNOWN")
  @ValueMapping(
      source = "WORKER_PRESENCE_DEFINITION_WORKERS_IN_WORK_ZONE_WORKING",
      target = "WORKERS_IN_WORK_ZONE_WORKING")
  @ValueMapping(
      source = "WORKER_PRESENCE_DEFINITION_WORKERS_IN_WORK_ZONE_NOT_WORKING",
      target = "WORKERS_IN_WORK_ZONE_NOT_WORKING")
  @ValueMapping(
      source = "WORKER_PRESENCE_DEFINITION_MOBILE_EQUIPMENT_IN_WORK_ZONE_MOVING",
      target = "MOBILE_EQUIPMENT_IN_WORK_ZONE_MOVING")
  @ValueMapping(
      source = "WORKER_PRESENCE_DEFINITION_MOBILE_EQUIPMENT_IN_WORK_ZONE_NOT_MOVING",
      target = "MOBILE_EQUIPMENT_IN_WORK_ZONE_NOT_MOVING")
  @ValueMapping(
      source = "WORKER_PRESENCE_DEFINITION_FIXED_EQUIPMENT_IN_WORK_ZONE",
      target = "FIXED_EQUIPMENT_IN_WORK_ZONE")
  @ValueMapping(
      source = "WORKER_PRESENCE_DEFINITION_HUMANS_BEHIND_BARRIER",
      target = "HUMANS_BEHIND_BARRIER")
  @ValueMapping(
      source = "WORKER_PRESENCE_DEFINITION_HUMANS_IN_RIGHT_OF_WAY",
      target = "HUMANS_IN_RIGHT_OF_WAY")
  @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "UNKNOWN")
  WorkerPresence toWorkerPresence(WorkerPresenceDefinition proto);

  @InheritInverseConfiguration
  WorkerPresenceDefinition toWorkerPresenceDefinitionProto(WorkerPresence dbo);

  @ValueMapping(target = "UNKNOWN", source = "WORKER_PRESENCE_CONFIDENCE_UNKNOWN")
  @ValueMapping(target = "LOW", source = "WORKER_PRESENCE_CONFIDENCE_LOW")
  @ValueMapping(target = "MEDIUM", source = "WORKER_PRESENCE_CONFIDENCE_MEDIUM")
  @ValueMapping(target = "HIGH", source = "WORKER_PRESENCE_CONFIDENCE_HIGH")
  @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "UNKNOWN")
  WorkerPresenceConfidence toWorkerPresenceConfidence(
      wyo.dot.protobuf.WorkerPresenceConfidence proto);

  @InheritInverseConfiguration
  wyo.dot.protobuf.WorkerPresenceConfidence toWorkerPresenceConfidenceProto(
      WorkerPresenceConfidence dbo);

  @ValueMapping(source = "WORKER_PRESENCE_METHOD_UNKNOWN", target = "UNKNOWN")
  @ValueMapping(source = "WORKER_PRESENCE_METHOD_CAMERA_MONITORING", target = "CAMERA_MONITORING")
  @ValueMapping(source = "WORKER_PRESENCE_METHOD_CONES_PRESENT", target = "CONES_PRESENT")
  @ValueMapping(
      source = "WORKER_PRESENCE_METHOD_MAINTENANCE_VEHICLE_PRESENT",
      target = "MAINTENANCE_VEHICLE_PRESENT")
  @ValueMapping(source = "WORKER_PRESENCE_METHOD_WEARABLES_PRESENT", target = "WEARABLES_PRESENT")
  @ValueMapping(
      source = "WORKER_PRESENCE_METHOD_MOBILE_DEVICE_PRESENT",
      target = "MOBILE_DEVICE_PRESENT")
  @ValueMapping(source = "WORKER_PRESENCE_METHOD_CHECK_IN_APP", target = "CHECK_IN_APP")
  @ValueMapping(source = "WORKER_PRESENCE_METHOD_CHECK_IN_VERBAL", target = "CHECK_IN_VERBAL")
  @ValueMapping(source = "WORKER_PRESENCE_METHOD_SCHEDULED", target = "SCHEDULED")
  @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "UNKNOWN")
  WorkerPresenceMethod toWorkerPresenceMethod(
      wyo.dot.protobuf.WorkerPresenceMethod workerPresenceMethod);

  @InheritInverseConfiguration
  wyo.dot.protobuf.WorkerPresenceMethod toWorkerPresenceMethodProto(WorkerPresenceMethod dbo);

  @ValueMapping(source = "ROAD_SURFACE_TYPE_PAVED", target = "PAVED")
  @ValueMapping(source = "ROAD_SURFACE_TYPE_GRAVEL", target = "GRAVEL")
  @ValueMapping(source = "ROAD_SURFACE_TYPE_DIRT", target = "DIRT")
  @ValueMapping(source = "ROAD_SURFACE_TYPE_GROOVED", target = "GROOVED")
  @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "UNKNOWN")
  wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType surfaceTypeToDbo(
      RoadSurfaceType surfaceType);

  @InheritInverseConfiguration
  @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "ROAD_SURFACE_UNKNOWN")
  @ValueMapping(source = MappingConstants.NULL, target = "ROAD_SURFACE_UNKNOWN")
  RoadSurfaceType surfaceTypeToProto(
      wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType surfaceType);
}
