package wyo.dot.conadmin.road_event.service;

import static wyo.dot.conadmin.mappers.EnumMapper.formatEnumWithPrefixStrip;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.NullValueCheckStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrenceMapper;
import wyo.dot.conadmin.geo.GeoJSONPoint;
import wyo.dot.conadmin.geo.Geometry;
import wyo.dot.conadmin.mappers.ContractorMapper;
import wyo.dot.conadmin.mappers.GeometryMapper;
import wyo.dot.conadmin.mappers.GeometryUtils;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.project_contacts.service.ProjectContactMapper;
import wyo.dot.conadmin.road_event.service.LiveMapEventsDTO.LiveMapFeatureDTO;
import wyo.dot.conadmin.road_event.service.LiveMapEventsDTO.LiveMapPropertiesDTO;
import wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.SpeedReductionLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.WorkerPresenceLayerDbo;
import wyo.dot.conadmin.road_sub_event.repo.LaneDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventV2CommonRouteName;
import wyo.dot.conadmin.road_sub_event.service.LaneGetHumanFriendlyDTO;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventMapper;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventRouteGrouping;
import wyo.dot.conadmin.town.repo.TownDbo;

/**
 * MapStruct mapper for transforming database entities into LiveMapEventDTO
 * for the TMC Live Map Construction GeoJSON API.
 */
@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = {
      GeometryMapper.class,
      EventRecurrenceMapper.class,
      ContractorMapper.class,
      ProjectContactMapper.class,
      RoadSubEventMapper.class
    },
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public abstract class LiveMapEventsMapper {

  @Autowired protected RoadSubEventMapper roadSubEventMapper;

  /**
   * Maps a list of RoadSubEventDbo entities to a LiveMapEventDTO FeatureCollection.
   *
   * <p>Related base, speed-reduction, and worker-presence rows are combined into one feature.
   */
  public LiveMapEventsDTO toDto(List<RoadSubEventDbo> roadSubEvents) {
    if (roadSubEvents == null || roadSubEvents.isEmpty()) {
      LiveMapEventsDTO dto = new LiveMapEventsDTO();
      dto.setFeatures(List.of());
      return dto;
    }

    List<LiveMapFeatureDTO> features =
        RoadSubEventRouteGrouping.groupByRoute(roadSubEvents).stream()
            .map(this::toFeatureFromGroup)
            .collect(Collectors.toList());

    LiveMapEventsDTO dto = new LiveMapEventsDTO();
    dto.setFeatures(features);
    return dto;
  }

  /**
   * Maps a single RoadSubEventDbo to a LiveMapFeatureDTO.
   */
  @Mapping(target = "type", constant = "Feature")
  @Mapping(target = "geometry", source = "roadSubEvent", qualifiedByName = "toPointGeometry")
  @Mapping(target = "properties", source = "roadSubEvent")
  public abstract LiveMapFeatureDTO toFeature(RoadSubEventDbo roadSubEvent);

  /** Maps one route group to a single feature. */
  public LiveMapFeatureDTO toFeatureFromGroup(List<RoadSubEventDbo> group) {
    RoadSubEventDbo representative = RoadSubEventRouteGrouping.representative(group);
    LiveMapFeatureDTO feature = new LiveMapFeatureDTO();
    feature.setType("Feature");
    feature.setGeometry(toPointGeometry(representative));
    feature.setProperties(toMergedProperties(group, representative));
    return feature;
  }

  /**
   * Uses the representative row for shared fields, the lowest speed limit, any reported worker
   * presence, and the newest update time in the group.
   */
  private LiveMapPropertiesDTO toMergedProperties(
      List<RoadSubEventDbo> group, RoadSubEventDbo representative) {
    LiveMapPropertiesDTO properties = toProperties(representative);
    properties.setReducedSpeedLimitMph(
        group.stream()
            .map(this::getReducedSpeedLimit)
            .filter(Objects::nonNull)
            .min(Integer::compareTo)
            .orElse(null));
    properties.setRoadSurfaceType(
        RoadSubEventRouteGrouping.firstNonNull(group, roadSubEventMapper::getRoadSurfaceType));
    properties.setVehicleImpact(
        RoadSubEventRouteGrouping.firstNonNull(group, this::getVehicleImpact));
    properties.setDelayCodeDescription(
        RoadSubEventRouteGrouping.firstNonNull(
            group,
            event -> event.getDelayCode() != null ? event.getDelayCode().getDescription() : null));
    List<LaneGetHumanFriendlyDTO> lanes =
        RoadSubEventRouteGrouping.firstNonNull(
            group,
            event ->
                event.getBaseLayer() != null ? getLanes(event.getBaseLayer().getLanes()) : null);
    if (lanes != null) {
      properties.setLanes(lanes);
    }
    boolean areWorkersPresent =
        group.stream().anyMatch(event -> Boolean.TRUE.equals(getAreWorkersPresent(event)));
    properties.setAreWorkersPresent(areWorkersPresent);
    Instant latestUpdate =
        group.stream()
            .map(roadSubEventMapper::getLastUpdated)
            .filter(Objects::nonNull)
            .max(Instant::compareTo)
            .orElse(null);
    properties.setLastUpdated(latestUpdate);
    return properties;
  }

  /**
   * Maps RoadSubEventDbo to LiveMapPropertiesDTO.
   */
  @Mapping(target = "roadSubEventKey", source = "id")
  @Mapping(target = "projectName", source = "roadSubEvent", qualifiedByName = "getProjectName")
  @Mapping(target = "projectNumber", source = "roadSubEvent", qualifiedByName = "getProjectNumber")
  @Mapping(target = "hyperlink", source = "roadSubEvent", qualifiedByName = "getHyperlink")
  @Mapping(target = "startDate", source = "roadSubEvent", qualifiedByName = "getStartDate")
  @Mapping(
      target = "completionDate",
      source = "roadSubEvent",
      qualifiedByName = "getCompletionDate")
  @Mapping(
      target = "workDescription",
      source = "roadSubEvent",
      qualifiedByName = "getWorkDescription")
  @Mapping(
      target = "contact",
      source = "roadSubEvent",
      qualifiedByName = "getContactFromSubEventDbo")
  @Mapping(
      target = "contractor",
      source = "roadSubEvent",
      qualifiedByName = "getContractorFromSubEventDbo")
  @Mapping(target = "fromRm", source = "fromRm")
  @Mapping(target = "toRm", source = "toRm")
  @Mapping(
      target = "reducedSpeedLimitMph",
      source = "roadSubEvent",
      qualifiedByName = "getReducedSpeedLimit")
  @Mapping(
      target = "roadSurfaceType",
      source = "roadSubEvent",
      qualifiedByName = "getRoadSurfaceType")
  @Mapping(target = "vehicleImpact", source = "roadSubEvent", qualifiedByName = "getVehicleImpact")
  @Mapping(target = "lanes", source = "roadSubEvent.baseLayer.lanes", qualifiedByName = "getLanes")
  @Mapping(
      target = "roadEventRecurrence",
      source = "roadSubEvent",
      qualifiedByName = "getEventRecurrence")
  @Mapping(
      target = "areWorkersPresent",
      source = "roadSubEvent",
      qualifiedByName = "getAreWorkersPresent")
  @Mapping(target = "roads", source = "commonRouteNames")
  @Mapping(target = "towns", source = "roadEvent.towns")
  @Mapping(target = "delayCodeDescription", source = "delayCode.description")
  @Mapping(target = "lastUpdated", source = "roadSubEvent", qualifiedByName = "getLastUpdated")
  public abstract LiveMapPropertiesDTO toProperties(RoadSubEventDbo roadSubEvent);

  /** Converts route geometry to the point geometry required by the live-map schema. */
  @Named("toPointGeometry")
  public Geometry toPointGeometry(RoadSubEventDbo roadSubEvent) {
    if (roadSubEvent == null || roadSubEvent.getGeojson() == null) {
      return null;
    }

    // These coordinates are calculated when the geometry is set.
    if (roadSubEvent.getLatitude() != null && roadSubEvent.getLongitude() != null) {
      var point = new GeoJSONPoint();
      point.setCoordinates(
          List.of(
              BigDecimal.valueOf(roadSubEvent.getLongitude().doubleValue()),
              BigDecimal.valueOf(roadSubEvent.getLatitude().doubleValue())));
      return point;
    }

    // Legacy rows may not have stored coordinates.
    var representativePoint = GeometryUtils.representativePoint(roadSubEvent.getGeojson());
    if (representativePoint != null) {
      var point = new GeoJSONPoint();
      point.setCoordinates(
          List.of(
              BigDecimal.valueOf(representativePoint.getX()),
              BigDecimal.valueOf(representativePoint.getY())));
      return point;
    }

    return new GeoJSONPoint();
  }

  /**
   * Gets the project name or road event name based on availability.
   */
  @Named("getProjectName")
  public String getProjectName(RoadSubEventDbo roadSubEvent) {
    ProjectDbo project = roadSubEvent.getRoadEvent().getProject();
    if (project != null && project.getName() != null) {
      return project.getName();
    }
    return roadSubEvent.getRoadEvent().getName();
  }

  /**
   * Gets the project number if available.
   */
  @Named("getProjectNumber")
  public String getProjectNumber(RoadSubEventDbo roadSubEvent) {
    ProjectDbo project = roadSubEvent.getRoadEvent().getProject();
    if (project != null) {
      return project.getProjectNumber();
    }
    return null;
  }

  /**
   * Gets the project hyperlink if available.
   */
  @Named("getHyperlink")
  public String getHyperlink(RoadSubEventDbo roadSubEvent) {
    ProjectDbo project = roadSubEvent.getRoadEvent().getProject();
    if (project != null) {
      return project.getHyperlink();
    }
    return null;
  }

  /**
   * Gets the completion date from project or road event end date.
   */
  @Named("getCompletionDate")
  public String getCompletionDate(RoadSubEventDbo roadSubEvent) {
    ProjectDbo project = roadSubEvent.getRoadEvent().getProject();
    if (project != null && project.getCompletionDate() != null) {
      // Project completion date is stored as yyyyMMdd string, convert to yyyy-MM-dd
      String completionDate = project.getCompletionDate();
      if (completionDate.length() == 8) {
        return completionDate.substring(0, 4)
            + "-"
            + completionDate.substring(4, 6)
            + "-"
            + completionDate.substring(6, 8);
      }
      return completionDate;
    }

    // Fallback to road event end date
    if (roadSubEvent.getRoadEvent().getEndDate() != null) {
      return roadSubEvent.getRoadEvent().getEndDate().toString().substring(0, 10);
    }
    return null;
  }

  /**
   * Gets the completion date from project or road event end date.
   */
  @Named("getStartDate")
  public String getStartDate(RoadSubEventDbo roadSubEvent) {
    ProjectDbo project = roadSubEvent.getRoadEvent().getProject();
    if (project != null && project.getStartDate() != null) {
      // Project start date is stored as yyyyMMdd string, convert to yyyy-MM-dd
      String startDate = project.getStartDate();
      if (startDate.length() == 8) {
        return startDate.substring(0, 4)
            + "-"
            + startDate.substring(4, 6)
            + "-"
            + startDate.substring(6, 8);
      }
      return startDate;
    }

    // Fallback to road event end date
    if (roadSubEvent.getRoadEvent().getStartDate() != null) {
      return roadSubEvent.getRoadEvent().getStartDate().toString().substring(0, 10);
    }
    return null;
  }

  /**
   * Gets the work description from project or road event.
   */
  @Named("getWorkDescription")
  public String getWorkDescription(RoadSubEventDbo roadSubEvent) {
    ProjectDbo project = roadSubEvent.getRoadEvent().getProject();
    if (project != null && project.getDescription() != null) {
      return project.getDescription();
    }
    return roadSubEvent.getRoadEvent().getDescription();
  }

  /**
   * Gets the reduced speed limit from speed reduction layer.
   */
  @Named("getReducedSpeedLimit")
  public Integer getReducedSpeedLimit(RoadSubEventDbo roadSubEvent) {
    SpeedReductionLayerDbo speedLayer = roadSubEvent.getSpeedReductionLayer();
    if (speedLayer != null) {
      return speedLayer.getReducedSpeedLimitMph();
    }
    return null;
  }

  /**
   * Gets the vehicle impact from base layer.
   */
  @Named("getVehicleImpact")
  public String getVehicleImpact(RoadSubEventDbo roadSubEvent) {
    BaseLayerDbo baseLayer = roadSubEvent.getBaseLayer();
    if (baseLayer != null && baseLayer.getVehicleImpact() != null) {
      return formatEnumWithPrefixStrip(baseLayer.getVehicleImpact().toString(), "VEHICLE_IMPACT_");
    }
    return null;
  }

  /**
   * Maps lanes from BaseLayerDbo to DTOs.
   */
  @Named("getLanes")
  public List<LaneGetHumanFriendlyDTO> getLanes(Set<LaneDbo> lanes) {
    if (lanes == null) {
      return null;
    }
    return lanes.stream()
        .map(
            lane -> {
              LaneGetHumanFriendlyDTO dto = new LaneGetHumanFriendlyDTO();
              dto.setLaneStatus(
                  formatEnumWithPrefixStrip(lane.getLaneStatus().toString(), "LANE_STATUS_"));
              dto.setLaneType(
                  formatEnumWithPrefixStrip(lane.getLaneType().toString(), "LANE_TYPE_"));
              return dto;
            })
        .collect(Collectors.toList());
  }

  /**
   * Gets whether workers are present from worker presence layer.
   */
  @Named("getAreWorkersPresent")
  public Boolean getAreWorkersPresent(RoadSubEventDbo roadSubEvent) {
    WorkerPresenceLayerDbo workerLayer = roadSubEvent.getWorkerPresenceLayer();
    if (workerLayer != null) {
      return workerLayer.isAreWorkersPresent();
    }
    return false; // Default to false as specified in schema
  }

  /**
   * Maps a TownDbo to its name string.
   */
  protected String mapTownDboToString(TownDbo town) {
    return town != null ? town.getName() : null;
  }

  /**
   * Maps a common route name entity to its string representation.
   */
  protected String mapCommonRouteNameToString(RoadSubEventV2CommonRouteName commonRouteName) {
    return commonRouteName != null && commonRouteName.getId() != null
        ? commonRouteName.getId().getCommonName()
        : null;
  }

  /**
   * Inverts a Boolean value, treating null as null.
   */
  @Named("invertBoolean")
  public Boolean invertBoolean(Boolean value) {
    if (value == null) {
      return null;
    }
    return !value;
  }
}
