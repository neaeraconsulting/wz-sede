package wyo.dot.conadmin.road_sub_event.service;

import static wyo.dot.conadmin.mappers.EnumMapper.formatEnumWithPrefixStrip;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ValueMapping;
import org.springframework.beans.factory.annotation.Autowired;
import wyo.dot.conadmin.delay.DelayMapper;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrenceMapper;
import wyo.dot.conadmin.mappers.DateTimeMapper;
import wyo.dot.conadmin.mappers.GeometryMapper;
import wyo.dot.conadmin.mappers.TimestampMapper;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.SpeedReductionLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.WorkerPresenceLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.service.LayerMapper;
import wyo.dot.conadmin.road_sub_event.repo.CardinalDirection;
import wyo.dot.conadmin.road_sub_event.repo.MarkedLocationType;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventV2CommonRouteName;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventV2CommonRouteNameId;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.RoadwayDirection;

@Mapper(
    componentModel = "spring",
    uses = {
      DateTimeMapper.class,
      GeometryMapper.class,
      TimestampMapper.class,
      EventRecurrenceMapper.class,
      LayerMapper.class,
      DelayMapper.class
    },
    collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public abstract class RoadSubEventMapper {

  @Autowired protected GeometryMapper geometryMapper;

  @Mapping(target = "fromRm", source = "milePostStart")
  @Mapping(target = "toRm", source = "milePostEnd")
  @Mapping(source = "geojson", target = "geojson", qualifiedByName = "geoJsonPojoToGeometry")
  @Mapping(target = "startLongitude", source = "geojson", qualifiedByName = "getGeoJsonStartLon")
  @Mapping(target = "startLatitude", source = "geojson", qualifiedByName = "getGeoJsonStartLat")
  @Mapping(target = "endLongitude", source = "geojson", qualifiedByName = "getGeoJsonEndLon")
  @Mapping(target = "endLatitude", source = "geojson", qualifiedByName = "getGeoJsonEndLat")
  @Mapping(target = "baseLayer", source = "baseLayer")
  @Mapping(
      target = "cardinalDirection",
      source = "cardinalDirection",
      qualifiedByName = "directionDtoToDbo")
  @Mapping(target = "eventType", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "disabledAt", ignore = true)
  @Mapping(target = "roadEvent", ignore = true)
  @Mapping(target = "commonRouteNames", source = "dto", qualifiedByName = "commonRouteNamesToDbos")
  public abstract RoadSubEventDbo putDtoToUpdateEntity(RoadSubEventPutDto dto);

  @Mapping(source = "fromRm", target = "milePostStart")
  @Mapping(source = "toRm", target = "milePostEnd")
  @Mapping(source = "geojson", target = "geojson", qualifiedByName = "geometryToGeoJsonPojo")
  @Mapping(
      source = "commonRouteNames",
      target = "commonRouteNames",
      qualifiedByName = "commonRouteNamesToStrings")
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(
      target = "cardinalDirection",
      source = "cardinalDirection",
      qualifiedByName = "directionDboToDto")
  public abstract RoadSubEventGetDto dboToDto(RoadSubEventDbo dbo);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "commonRouteNames", ignore = true) // handled by afterMapping
  @Mapping(target = "eventType", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "disabledAt", ignore = true)
  @Mapping(
      target = "roadEvent",
      ignore =
          true) // this association is handled more effectively in the RoadEventDbo setRoadSubEvents
  public abstract RoadSubEventDbo partialUpdate(
      RoadSubEventDbo updateRse, @MappingTarget RoadSubEventDbo existingRse);

  @AfterMapping
  protected void partialUpdateCommonRouteNames(
      RoadSubEventDbo updateRse, @MappingTarget RoadSubEventDbo existingRse) {
    if (updateRse.getCommonRouteNames() != null && !updateRse.getCommonRouteNames().isEmpty()) {
      existingRse.getCommonRouteNames().clear();
      existingRse.getCommonRouteNames().addAll(updateRse.getCommonRouteNames());
      existingRse.getCommonRouteNames().forEach(crn -> crn.setRoadSubEvent(existingRse));
    }
  }

  @Named("commonRouteNamesToDbos")
  protected Set<RoadSubEventV2CommonRouteName> commonRouteNamesToDbos(RoadSubEventPutDto dto) {
    List<String> commonRouteNames = dto.getCommonRouteNames();
    if (commonRouteNames == null) {
      return new HashSet<>();
    }
    return commonRouteNames.stream()
        .map(
            name -> {
              RoadSubEventV2CommonRouteName commonNameDbo = new RoadSubEventV2CommonRouteName();
              var roadSubEvent = new RoadSubEventDbo();
              roadSubEvent.setId(dto.getId());
              commonNameDbo.setRoadSubEvent(roadSubEvent);
              var id = new RoadSubEventV2CommonRouteNameId();
              id.setRoadSubEventId(dto.getId());
              id.setCommonName(name);
              commonNameDbo.setId(id);
              return commonNameDbo;
            })
        .collect(Collectors.toCollection(HashSet::new));
  }

  @Named("commonRouteNamesToStrings")
  protected List<String> commonRouteNamesToStrings(
      Set<RoadSubEventV2CommonRouteName> commonRouteNames) {
    if (commonRouteNames == null) {
      return Collections.emptyList();
    }
    return commonRouteNames.stream()
        .map(entity -> entity.getId().getCommonName())
        .collect(Collectors.toList());
  }

  @AfterMapping
  protected void linkCommonRouteNames(@MappingTarget RoadSubEventDbo roadSubEventDbo) {
    if (roadSubEventDbo.getCommonRouteNames() != null) {
      roadSubEventDbo.getCommonRouteNames().forEach(crn -> crn.setRoadSubEvent(roadSubEventDbo));
    }
  }

  @Named("directionDtoToDbo")
  public CardinalDirection directionDtoToDbo(CardinalDirectionDto directionDto) {
    if (directionDto == null) {
      return null;
    }
    return CardinalDirection.fromValue(directionDto.getShortName());
  }

  @Named("directionDboToDto")
  public CardinalDirectionDto directionDboToDto(CardinalDirection directionDbo) {
    if (directionDbo == null) {
      return null;
    }
    return CardinalDirectionDto.fromValue(directionDbo.toString());
  }

  @ValueMapping(source = "MARKED_LOCATION_TYPE_UNKNOWN", target = "UNKNOWN")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_GENERIC", target = "GENERIC")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_FLAGGER", target = "FLAGGER")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_LANE_CLOSURE_START", target = "LANE_CLOSURE_START")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_LANE_CLOSURE_END", target = "LANE_CLOSURE_END")
  @ValueMapping(
      source = "MARKED_LOCATION_TYPE_WORKER_PRESENCE_START",
      target = "WORKER_PRESENCE_START")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_WORKER_PRESENCE_END", target = "WORKER_PRESENCE_END")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_WORKER_POSITION", target = "WORKER_POSITION")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_ROAD_CLOSURE_START", target = "ROAD_CLOSURE_START")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_ROAD_CLOSURE_END", target = "ROAD_CLOSURE_END")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_ROAD_EVENT_START", target = "ROAD_EVENT_START")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_ROAD_EVENT_END", target = "ROAD_EVENT_END")
  @ValueMapping(
      source = "MARKED_LOCATION_TYPE_SPEED_REDUCTION_START",
      target = "SPEED_REDUCTION_START")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_SPEED_REDUCTION_END", target = "SPEED_REDUCTION_END")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_INCIDENT_START", target = "INCIDENT_START")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_INCIDENT_END", target = "INCIDENT_END")
  @ValueMapping(source = "MARKED_LOCATION_TYPE_APPROACH_REGION", target = "APPROACH_REGION")
  @ValueMapping(source = "UNRECOGNIZED", target = "UNKNOWN")
  //  @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "UNKNOWN")
  //  @ValueMapping(source = MappingConstants.NULL, target = "UNKNOWN")
  @Named("toMarkedLocationType")
  public abstract MarkedLocationType toMarkedLocationType(
      wyo.dot.protobuf.MarkedLocationType proto);

  @InheritInverseConfiguration
  @Named("toMarkedLocationTypeProto")
  public abstract wyo.dot.protobuf.MarkedLocationType toMarkedLocationTypeProto(
      MarkedLocationType dbo);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "externalId", source = "proto.id")
  @Mapping(target = "route", source = "proto.routeId")
  @Mapping(target = "milePostStart", source = "proto.beginningMilepost")
  @Mapping(target = "milePostEnd", source = "proto.endingMilepost")
  @Mapping(target = "geojson", source = "proto", qualifiedByName = "protoToGeoJsonPojo")
  @Mapping(
      target = "cardinalDirection",
      source = "proto.direction",
      qualifiedByName = "protoToCardinalDirectionDto")
  @Mapping(target = "eventRecurrence", source = "proto.schedule")
  @Mapping(
      target = "startLocationType",
      source = "proto.startLocationType",
      qualifiedByName = "toMarkedLocationType")
  @Mapping(
      target = "endLocationType",
      source = "proto.endLocationType",
      qualifiedByName = "toMarkedLocationType")
  @Mapping(target = "baseLayer", source = "proto.baseLayer")
  @Mapping(target = "speedReductionLayer", source = "proto.speedReductionLayer")
  @Mapping(target = "workerPresenceLayer", source = "proto.workerPresenceLayer")
  @Mapping(target = "delayCode", ignore = true)
  @Mapping(target = "eventType", ignore = true)
  @Mapping(target = "disabled", ignore = true)
  @Mapping(target = "disabledAt", ignore = true)
  public abstract RoadSubEventPutDto protoToPutDto(RoadSubEvent proto);

  @Named("protoToGeoJsonPojo")
  public wyo.dot.conadmin.geo.Geometry protoToGeoJsonPojo(RoadSubEvent proto) {
    if (proto == null) return null;
    return geometryMapper.geometryToGeoJsonPojo(
        geometryMapper.roadEventGeometryToJTSGeometry(proto));
  }

  @Named("protoToCardinalDirectionDto")
  public CardinalDirectionDto protoToCardinalDirectionDto(RoadwayDirection proto) {
    return directionDboToDto(mapDirection(proto));
  }

  @ValueMapping(source = "ROADWAY_DIRECTION_NORTHBOUND", target = "NORTH")
  @ValueMapping(source = "ROADWAY_DIRECTION_SOUTHBOUND", target = "SOUTH")
  @ValueMapping(source = "ROADWAY_DIRECTION_EASTBOUND", target = "EAST")
  @ValueMapping(source = "ROADWAY_DIRECTION_WESTBOUND", target = "WEST")
  @ValueMapping(source = "ROADWAY_DIRECTION_INNER_LOOP", target = "INNER_LOOP")
  @ValueMapping(source = "ROADWAY_DIRECTION_OUTER_LOOP", target = "OUTER_LOOP")
  @ValueMapping(source = "ROADWAY_DIRECTION_UNDEFINED", target = "UNKNOWN")
  @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = "UNKNOWN")
  @ValueMapping(source = MappingConstants.NULL, target = "UNKNOWN")
  public abstract CardinalDirection mapDirection(RoadwayDirection direction);

  @InheritInverseConfiguration
  // TODO: define a better mapping than this. BOTH doesn't really make
  //    much sense, so maybe we should update our directions to be a list since there could be more
  // than one?
  //    OR, we should have separate road sub events for each direction
  @ValueMapping(source = "BOTH", target = "ROADWAY_DIRECTION_UNDEFINED")
  @ValueMapping(source = MappingConstants.NULL, target = "ROADWAY_DIRECTION_UNDEFINED")
  public abstract RoadwayDirection mapDirection(CardinalDirection direction);

  @Mapping(target = "eventRecurrence", source = "roadSubEvent.schedule")
  @Mapping(target = "cardinalDirection", source = "roadSubEvent.direction")
  @Mapping(target = "fromRm", source = "roadSubEvent.beginningMilepost")
  @Mapping(target = "toRm", source = "roadSubEvent.endingMilepost")
  @Mapping(target = "geojson", source = "roadSubEvent")
  @Mapping(target = "route", source = "roadSubEvent.routeId")
  @Mapping(
      target = "endLongitude",
      source = "roadSubEvent",
      qualifiedByName = "roadSubEventToEndLong")
  @Mapping(
      target = "endLatitude",
      source = "roadSubEvent",
      qualifiedByName = "roadSubEventToEndLat")
  @Mapping(
      target = "startLongitude",
      source = "roadSubEvent",
      qualifiedByName = "roadSubEventToStartLong")
  @Mapping(
      target = "startLatitude",
      source = "roadSubEvent",
      qualifiedByName = "roadSubEventToStartLat")
  @Mapping(target = "externalId", source = "roadSubEvent.id")
  @Mapping(target = "eventType", ignore = true)
  @Mapping(target = "disabledAt", ignore = true)
  @Mapping(target = "disabled", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "delayCode", ignore = true)
  @Mapping(target = "startLocationType", ignore = true) // handled by aftermapping
  @Mapping(target = "endLocationType", ignore = true) // handled by afterMapping
  @Mapping(target = "commonRouteNames", ignore = true)
  public abstract RoadSubEventDbo protoToEntity(RoadSubEvent roadSubEvent, RoadEventDbo roadEvent);

  /**
   * Manual implementation to ensure each RoadSubEvent is properly mapped with the RoadEventDbo
   * parameter. Otherwise, mapstruct doesn't know what to do
   */
  public ArrayList<RoadSubEventDbo> protosToDbos(
      List<RoadSubEvent> roadSubEventProtos, RoadEventDbo roadEvent) {
    if (roadSubEventProtos == null) {
      return null;
    }

    ArrayList<RoadSubEventDbo> result = new ArrayList<>(roadSubEventProtos.size());
    for (RoadSubEvent roadSubEvent : roadSubEventProtos) {
      result.add(protoToEntity(roadSubEvent, roadEvent));
    }
    return result;
  }

  @AfterMapping
  public void mapRoadSubEvents(
      @MappingTarget RoadEventDbo roadEventDbo, List<RoadSubEvent> roadSubEvents) {
    roadEventDbo.setRoadSubEvents(new HashSet<>(protosToDbos(roadSubEvents, roadEventDbo)));
  }

  @Mapping(target = "id", source = "externalId")
  @Mapping(target = "roadEventId", source = "roadEvent.externalId")
  @Mapping(target = "projectId", source = "roadEvent.project.key")
  @Mapping(target = "direction", source = "cardinalDirection")
  @Mapping(target = "routeId", source = "route")
  @Mapping(target = "beginningMilepost", source = "fromRm")
  @Mapping(target = "endingMilepost", source = "toRm")
  @Mapping(target = "schedule", source = "eventRecurrence")
  @Mapping(
      target = "startLocationType",
      source = "startLocationType",
      qualifiedByName = "toMarkedLocationTypeProto")
  @Mapping(
      target = "endLocationType",
      source = "endLocationType",
      qualifiedByName = "toMarkedLocationTypeProto")
  @Mapping(target = "baseLayer", source = "baseLayer")
  @Mapping(target = "speedReductionLayer", source = "speedReductionLayer")
  @Mapping(target = "workerPresenceLayer", source = "workerPresenceLayer")
  // These are for the oneof
  @Mapping(target = "point", ignore = true)
  @Mapping(target = "lineString", ignore = true)
  @Mapping(target = "polygon", ignore = true)
  public abstract RoadSubEvent dboToProto(RoadSubEventDbo roadSubEvent);

  /**
   * Gets the road surface type from base layer.
   */
  @Named("getRoadSurfaceType")
  public String getRoadSurfaceType(RoadSubEventDbo roadSubEvent) {
    BaseLayerDbo baseLayer = roadSubEvent.getBaseLayer();
    if (baseLayer != null && baseLayer.getRoadSurfaceType() != null) {
      return formatEnumWithPrefixStrip(baseLayer.getRoadSurfaceType().toString(), "");
    }
    return null;
  }

  /**
   * Gets the most recent update timestamp from the road sub event or its related entities.
   */
  @Named("getLastUpdated")
  public Instant getLastUpdated(RoadSubEventDbo roadSubEvent) {
    Instant latest = roadSubEvent.getCreatedAt();

    Instant roadEventUpdated = roadSubEvent.getRoadEvent().getLastUpdatedAt();
    if (roadEventUpdated != null && (latest == null || roadEventUpdated.isAfter(latest))) {
      latest = roadEventUpdated;
    }

    // Check project last updated time
    ProjectDbo project = roadSubEvent.getRoadEvent().getProject();
    if (project != null
        && project.getLastUpdated() != null
        && (latest == null || project.getLastUpdated().isAfter(latest))) {
      latest = project.getLastUpdated();
    }

    return latest != null ? latest.truncatedTo(ChronoUnit.SECONDS) : null;
  }

  @AfterMapping
  protected void setGeometryOnDboToProto(
      RoadSubEventDbo dbo, @MappingTarget RoadSubEvent.Builder builder) {
    Geometry geom = dbo.getGeojson();
    switch (geom) {
      case null -> {
        return;
      }
      case Point point -> builder.setPoint(geometryMapper.jtsToProto(point));
      case LineString lineString -> builder.setLineString(geometryMapper.jtsToProto(lineString));
      case Polygon polygon -> builder.setPolygon(geometryMapper.jtsToProto(polygon));
      default -> {}
    }
  }

  @AfterMapping
  public void linkBaseLayer(@MappingTarget RoadSubEventDbo roadSubEventDbo) {
    BaseLayerDbo baseLayer = roadSubEventDbo.getBaseLayer();
    if (baseLayer != null) {
      baseLayer.setRoadSubEvent(roadSubEventDbo);
    }
  }

  @AfterMapping
  public void linkSpeedReductionLayer(@MappingTarget RoadSubEventDbo roadSubEventDbo) {
    SpeedReductionLayerDbo speedReductionLayer = roadSubEventDbo.getSpeedReductionLayer();
    if (speedReductionLayer != null) {
      speedReductionLayer.setRoadSubEvent(roadSubEventDbo);
    }
  }

  @AfterMapping
  public void linkWorkerPresenceLayer(@MappingTarget RoadSubEventDbo roadSubEventDbo) {
    WorkerPresenceLayerDbo workerPresenceLayer = roadSubEventDbo.getWorkerPresenceLayer();
    if (workerPresenceLayer != null) {
      workerPresenceLayer.setRoadSubEvent(roadSubEventDbo);
    }
  }

  /**
   * Ensures that the location types in the RoadSubEventDbo object are set. If a location type is
   * null, it will be assigned the default value of MarkedLocationType.UNKNOWN.
   *
   * @param roadSubEventDbo the target RoadSubEventDbo object whose location types are being
   *     validated and updated
   */
  @AfterMapping
  public void mapLocationTypes(@MappingTarget RoadSubEventDbo roadSubEventDbo, RoadSubEvent proto) {
    roadSubEventDbo.setStartLocationType(toMarkedLocationType(proto.getStartLocationType()));
    roadSubEventDbo.setEndLocationType(toMarkedLocationType(proto.getEndLocationType()));
  }

  /**
   * Partially updates the RoadSubEvents contained in the target with data from the RoadSubEvents contained
   * in the incomingROadEventState. This is used to map the RoadSubEvents in the Approve Pending Road Events flow and
   * is designed to handle the scenarios we encounter in that flow. Specifically, it's used to map the approved
   * RoadEventSubEvents to their related RoadSubEvents in the protobuf data stored in the PendingRoadEvent being
   * approved.
   * If matching sub-events are found (by external ID), their states are merged. If no match is found, the incoming sub-event
   * is treated as a new addition.
   *
   * @param source the state of the incoming road event containing the sub-events to be applied
   * @param target the existing road event state that will be updated based on the incoming details
   * @return the updated road event state after applying the incoming sub-events
   */
  @AfterMapping
  public RoadEventDbo partialUpdateRoadSubEvents(
      RoadEventDbo source, @MappingTarget RoadEventDbo target) {
    var proposedRses = target.getRoadSubEvents();
    var approvedRses = source.getRoadSubEvents();

    if (approvedRses == null) {
      return target;
    }

    // If the RSE is unpersisted we will not have an ID. If the RSE comes from datahub, we will have
    // an externalId
    // so we will either have a null ID and externalId, populated ID and externalId, or a null ID
    // and a populated
    // externalId. This means the most reliable way to relate two RSEs in this method is the
    // externalId, not the ID.
    Map<Long, RoadSubEventDbo> proposedRsesByExternalId =
        proposedRses.stream()
            .filter(rse -> rse.getExternalId() != null)
            .collect(Collectors.toMap(RoadSubEventDbo::getExternalId, Function.identity()));

    Set<RoadSubEventDbo> finalSubEvents = new HashSet<>();

    for (RoadSubEventDbo incomingSubEvent : approvedRses) {
      RoadSubEventDbo existingSubEvent =
          proposedRsesByExternalId.get(incomingSubEvent.getExternalId());
      if (existingSubEvent != null) {
        // There is an RSE, so merge their states.
        partialUpdate(incomingSubEvent, existingSubEvent);
        finalSubEvents.add(existingSubEvent);
      } else {
        // This is an approved/edited RSE with an ID that doesn't exist in the proposed set,
        // treat as a new addition.
        incomingSubEvent.setRoadEvent(target);
        finalSubEvents.add(incomingSubEvent);
      }
    }

    // first, remove any from the set that are not in the incoming state
    target.getRoadSubEvents().retainAll(finalSubEvents);
    // second, add any to the set that need to be added
    target.getRoadSubEvents().addAll(finalSubEvents);

    return target;
  }
}
