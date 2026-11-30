package wyo.dot.conadmin.road_event.service;

import jakarta.annotation.Nullable;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.springframework.data.domain.Page;
import wyo.dot.conadmin.delay.DelayMapper;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrenceMapper;
import wyo.dot.conadmin.mappers.BBoxMapper;
import wyo.dot.conadmin.mappers.FieldDeviceDboMapper;
import wyo.dot.conadmin.mappers.GeometryMapper;
import wyo.dot.conadmin.mappers.TimestampMapper;
import wyo.dot.conadmin.road_event.repo.*;
import wyo.dot.conadmin.road_event.service.update_source.DataHubUpdateSourceMapper;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventMapper;
import wyo.dot.conadmin.town.service.TownMapper;

@Mapper(
    uses = {
      GeometryMapper.class,
      TimestampMapper.class,
      EventRecurrenceMapper.class,
      BBoxMapper.class,
      RoadSubEventMapper.class,
      RoadEventProtoMapper.class,
      DataHubUpdateSourceMapper.class,
      TownMapper.class,
      DelayMapper.class,
      FieldDeviceDboMapper.class,
      WorkTypeMapper.class,
    },
    imports = {RoadEventStatus.class},
    componentModel = MappingConstants.ComponentModel.SPRING,
    collectionMappingStrategy = CollectionMappingStrategy.TARGET_IMMUTABLE,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public abstract class RoadEventMapper {

  @Mapping(source = "geojson", target = "geojson", qualifiedByName = "geometryToGeoJsonPojo")
  @Mapping(source = "bbox", target = "bbox", qualifiedByName = "geometryToGeoJSONPolygon")
  @Mapping(source = "roadEventDbo.workTypes", target = "workTypes")
  @Mapping(target = "projectId", source = "roadEventDbo.project.key")
  @Mapping(target = "devices", source = "roadEventDbo.fieldDevices")
  public abstract RoadEventGetDto toDto(RoadEventDbo roadEventDbo);

  Page<RoadEventGetDto> toDto(Page<RoadEventDbo> page) {
    return page.map(this::toDto);
  }

  @Mapping(source = "roadSubEvents", target = "roadSubEvents")
  @Mapping(source = "geojson", target = "geojson", qualifiedByName = "geoJsonPojoToGeometry")
  @Mapping(target = "bbox", ignore = true) // TODO: we should calculate this
  @Mapping(target = "project", ignore = true) // TODO: revisit
  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "externalId", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updateSources", ignore = true) // should not be editable once created
  @Mapping(source = "townIds", target = "towns")
  public abstract RoadEventDbo putToDbo(RoadEventPutDto roadEventDto);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "externalId", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(
      target = "roadSubEvents",
      ignore = true) // to maintain MANAGED status, we need to map this after
  @Mapping(target = "project", ignore = true) // this relationship is managed in the projectMapper
  @Mapping(target = "updateSources", ignore = true) // should not be editable once created
  public abstract RoadEventDbo partialUpdate(
      RoadEventDbo incomingRoadEventState, @MappingTarget RoadEventDbo existingRoadEvent);

  public abstract PendingRoadEventDto toPendingDto(
      RoadEventDbo pending, @Nullable RoadEventDbo current, RoadEventUpdateSourceDbo source);

  public abstract RoadEventPutDto getDtoToPutDto(RoadEventGetDto getDto);
}
