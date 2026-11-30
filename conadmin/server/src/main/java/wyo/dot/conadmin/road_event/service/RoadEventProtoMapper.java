package wyo.dot.conadmin.road_event.service;

import java.util.List;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ValueMapping;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrenceMapper;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.field_device.FieldDeviceRoadEventAssignmentDbo;
import wyo.dot.conadmin.mappers.BBoxMapper;
import wyo.dot.conadmin.mappers.GeometryMapper;
import wyo.dot.conadmin.mappers.TimestampMapper;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEvent;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventStatus;
import wyo.dot.conadmin.road_event.repo.RoadEventWorkTypeDbo;
import wyo.dot.conadmin.road_event.repo.WorkType;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;
import wyo.dot.conadmin.road_event.service.update_source.DataHubUpdateSourceMapper;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventMapper;
import wyo.dot.protobuf.DataHubUpdateSource;
import wyo.dot.protobuf.FieldDevice;
import wyo.dot.protobuf.RoadEvent;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.TypeOfWork;
import wyo.dot.protobuf.UpdateFieldDevice;
import wyo.dot.protobuf.UpdateRoadEvent;
import wyo.dot.protobuf.WorkTypeName;
import wyo.dot.protobuf.conadmin.RoadEventCreated;
import wyo.dot.protobuf.conadmin.RoadEventUpdateApproved;
import wyo.dot.protobuf.conadmin.RoadEventUpdated;

@Mapper(
    uses = {
      GeometryMapper.class,
      TimestampMapper.class,
      EventRecurrenceMapper.class,
      BBoxMapper.class,
      RoadSubEventMapper.class,
      DataHubUpdateSourceMapper.class,
    },
    imports = {RoadEventStatus.class},
    componentModel = MappingConstants.ComponentModel.SPRING,
    collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public abstract class RoadEventProtoMapper {

  @ValueMapping(target = "ACTIVE", source = "ROAD_EVENT_ACTIVE_STATUS_ACTIVE")
  @ValueMapping(target = "INACTIVE", source = "ROAD_EVENT_ACTIVE_STATUS_INACTIVE")
  @ValueMapping(target = "UNKNOWN", source = "ROAD_EVENT_ACTIVE_STATUS_UNKNOWN")
  @ValueMapping(target = "UNKNOWN", source = "UNRECOGNIZED")
  public abstract RoadEventStatus protoStatusToDboStatus(RoadEvent.RoadEventActiveStatus status);

  @InheritInverseConfiguration
  public abstract RoadEvent.RoadEventActiveStatus dboToProtoActiveStatus(RoadEventStatus status);

  public wyo.dot.protobuf.WorkZoneType dboToProtoWzType(WorkZoneType workZoneType) {
    if (workZoneType == null) {
      return wyo.dot.protobuf.WorkZoneType.UNRECOGNIZED;
    }
    return switch (workZoneType) {
      case STATIC -> wyo.dot.protobuf.WorkZoneType.WORK_ZONE_TYPE_STATIC;
      case MOVING -> wyo.dot.protobuf.WorkZoneType.WORK_ZONE_TYPE_MOVING;
      case PLANNED_MOVING_AREA -> wyo.dot.protobuf.WorkZoneType.WORK_ZONE_TYPE_PLANNED_MOVING_AREA;
      default -> wyo.dot.protobuf.WorkZoneType.WORK_ZONE_TYPE_UNKNOWN;
    };
  }

  public WorkZoneType wzTypeProtoToDbo(wyo.dot.protobuf.WorkZoneType workZoneType) {
    switch (workZoneType) {
      case WORK_ZONE_TYPE_STATIC -> {
        return WorkZoneType.STATIC;
      }
      case WORK_ZONE_TYPE_MOVING -> {
        return WorkZoneType.MOVING;
      }
      case WORK_ZONE_TYPE_PLANNED_MOVING_AREA -> {
        return WorkZoneType.PLANNED_MOVING_AREA;
      }
      default -> {
        return WorkZoneType.UNKNOWN;
      }
    }
  }

  @Mapping(target = "workTypes", source = "roadEvent.typesOfWork")
  @Mapping(target = "project", source = "roadEvent.projectId", qualifiedByName = "mapProjectId")
  @Mapping(target = "workZoneType", source = "roadEvent.areaType")
  @Mapping(target = "roadEventRecurrence", source = "roadEvent.defaultSchedule")
  @Mapping(target = "externalId", source = "roadEvent.id")
  @Mapping(target = "geojson", source = "roadEvent")
  @Mapping(target = "bbox", source = "roadEvent.bbox", qualifiedByName = "protoBboxToJts")
  @Mapping(target = "status", source = "roadEvent.status")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", source = "pendingRoadEvent.createdAt")
  @Mapping(target = "lastUpdatedAt", source = "pendingRoadEvent.lastUpdatedAt")
  @Mapping(
      target = "updateSources",
      ignore = true) // handled by dataHubUpdateSourceMapper.mapUpdateSources
  @Mapping(
      target = "roadSubEvents",
      ignore = true) // handled by roadSubEventMapper.mapRoadSubEvents
  public abstract RoadEventDbo roadEventProtoToDbo(
      RoadEvent roadEvent,
      List<RoadSubEvent> roadSubEvents,
      DataHubUpdateSource source,
      long requestId,
      PendingRoadEvent pendingRoadEvent);

  @Named("mapProjectId")
  public ProjectDbo mapProjectId(Long projectId) {
    if (projectId == null) {
      return null;
    }

    ProjectDbo project = new ProjectDbo();
    project.setKey(projectId);

    return project;
  }

  @ValueMapping(
      target = "MINOR_ROAD_DEFECT_REPAIR",
      source = "WORK_TYPE_NAME_MINOR_ROAD_DEFECT_REPAIR")
  @ValueMapping(target = "MAINTENANCE", source = "WORK_TYPE_NAME_MAINTENANCE")
  @ValueMapping(target = "ROADSIDE_WORK", source = "WORK_TYPE_NAME_ROADSIDE_WORK")
  @ValueMapping(target = "OVERHEAD_WORK", source = "WORK_TYPE_NAME_OVERHEAD_WORK")
  @ValueMapping(target = "BELOW_ROAD_WORK", source = "WORK_TYPE_NAME_BELOW_ROAD_WORK")
  @ValueMapping(target = "BARRIER_WORK", source = "WORK_TYPE_NAME_BARRIER_WORK")
  @ValueMapping(target = "SURFACE_WORK", source = "WORK_TYPE_NAME_SURFACE_WORK")
  @ValueMapping(target = "PAINTING", source = "WORK_TYPE_NAME_PAINTING")
  @ValueMapping(target = "ROADWAY_RELOCATION", source = "WORK_TYPE_NAME_ROADWAY_RELOCATION")
  @ValueMapping(target = "ROADWAY_CREATION", source = "WORK_TYPE_NAME_ROADWAY_CREATION")
  @ValueMapping(target = "UNKNOWN", source = MappingConstants.ANY_UNMAPPED)
  public abstract WorkType protoToEnum(WorkTypeName typeOfWork);

  @InheritInverseConfiguration
  @ValueMapping(target = "WORK_TYPE_NAME_UNKNOWN", source = MappingConstants.ANY_UNMAPPED)
  public abstract WorkTypeName enumToProto(WorkType workType);

  @Mapping(target = "isArchitecturalChange", source = "dbo.architecturalChange")
  @Mapping(target = "typeName", source = "dbo.roadEventWorkTypeId.code")
  public abstract TypeOfWork dboToProto(RoadEventWorkTypeDbo dbo);

  @Mapping(target = "roadEvent", source = "roadEvent")
  @Mapping(target = "roadSubEvents", source = "roadEvent.roadSubEvents")
  @Mapping(target = "originalRequestId", source = "originalRequestId")
  public abstract RoadEventUpdateApproved toApprovedProto(
      RoadEventDbo roadEvent, long originalRequestId);

  @Mapping(target = "roadEvent", source = "roadEvent")
  @Mapping(target = "roadSubEvents", source = "roadEvent.roadSubEvents")
  public abstract RoadEventUpdated toUpdateProto(RoadEventDbo roadEvent);

  public String mapToFieldDeviceId(FieldDeviceRoadEventAssignmentDbo assignment) {
    return assignment == null ? null : assignment.getFieldDevice().getId();
  }

  public UpdateFieldDevice toUpdateProto(FieldDeviceDbo device, RoadEventDbo roadEvent) {
    return UpdateFieldDevice.newBuilder()
        .setFieldDevice(
            FieldDevice.newBuilder()
                .setId(device.getId())
                .setRoadEventId(roadEvent.getExternalId())
                .build())
        .build();
  }

  public UpdateFieldDevice toUpdateProto(String deviceId) {
    return UpdateFieldDevice.newBuilder()
        .setFieldDevice(FieldDevice.newBuilder().setId(deviceId).build())
        .build();
  }

  @Mapping(target = "id", source = "externalId")
  @Mapping(target = "areaType", source = "workZoneType")
  @Mapping(target = "defaultSchedule", source = "roadEventRecurrence")
  @Mapping(target = "typesOfWork", source = "workTypes")
  @Mapping(target = "projectId", source = "project.key")
  @Mapping(target = "linkedFieldDeviceIds", source = "fieldDevices")
  @Mapping(target = "lineString", ignore = true)
  @Mapping(target = "polygon", ignore = true)
  @Mapping(target = "point", ignore = true)
  public abstract RoadEvent dboToProto(RoadEventDbo dbo);

  @Mapping(target = "roadEvent", source = "roadEvent")
  @Mapping(target = "roadSubEvents", source = "roadEvent.roadSubEvents")
  public abstract RoadEventCreated toCreateProto(RoadEventDbo roadEvent);

  @Mapping(target = "project", source = "projectId", qualifiedByName = "mapProjectId")
  @Mapping(target = "workTypes", source = "roadEvent.typesOfWork")
  @Mapping(target = "workZoneType", source = "areaType")
  @Mapping(target = "roadEventRecurrence", source = "defaultSchedule")
  @Mapping(target = "externalId", source = "id")
  @Mapping(target = "geojson", source = "roadEvent")
  @Mapping(target = "bbox", source = "bbox", qualifiedByName = "protoBboxToJts")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "status", source = "status")
  // TODO: revisit this decision
  @Mapping(target = "roadSubEvents", ignore = true)
  @Mapping(
      target = "updateSources",
      ignore = true) // these come from the Update/CreateRoadEvent protos
  public abstract RoadEventDbo createProtoToDbo(RoadEvent roadEvent);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "externalId", source = "updated.roadEvent.id")
  @Mapping(target = "name", source = "updated.roadEvent.name")
  @Mapping(target = "description", source = "updated.roadEvent.description")
  @Mapping(target = "startDate", source = "updated.roadEvent.startDate")
  @Mapping(target = "endDate", source = "updated.roadEvent.endDate")
  @Mapping(target = "status", source = "updated.roadEvent.status")
  @Mapping(target = "workZoneType", source = "updated.roadEvent.areaType")
  @Mapping(target = "geojson", source = "updated.roadEvent")
  @Mapping(target = "roadEventRecurrence", source = "updated.roadEvent.defaultSchedule")
  @Mapping(target = "workTypes", source = "updated.roadEvent.typesOfWork")
  @Mapping(target = "roadSubEvents", source = "updated.roadSubEvents")
  @Mapping(target = "roadEventRecurrence.id", ignore = true)
  public abstract RoadEventPutDto toRoadEventPutDto(UpdateRoadEvent updated);

  @Mapping(source = "typeName", target = "code")
  @Mapping(source = "isArchitecturalChange", target = "architecturalChange")
  public abstract WorkTypeDto typeOfWorkToWorkTypeDto(TypeOfWork typeOfWork);

  @Mapping(source = "typeName", target = "roadEventWorkTypeId.code")
  @Mapping(source = "isArchitecturalChange", target = "architecturalChange")
  public abstract RoadEventWorkTypeDbo typeOfWorkToRoadEventWorkTypeDbo(TypeOfWork typeOfWork);
}
