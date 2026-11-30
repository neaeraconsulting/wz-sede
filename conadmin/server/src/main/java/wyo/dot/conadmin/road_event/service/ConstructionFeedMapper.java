package wyo.dot.conadmin.road_event.service;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import wyo.dot.conadmin.geo.GeoJSONPoint;
import wyo.dot.conadmin.geo.Geometry;
import wyo.dot.conadmin.mappers.DateTimeMapper;
import wyo.dot.conadmin.mappers.GeometryMapper;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.LayerType;
import wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType;
import wyo.dot.conadmin.road_sub_event.repo.DelayChoicesV2;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventV2CommonRouteName;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventRouteGrouping;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = {DateTimeMapper.class, GeometryMapper.class})
public abstract class ConstructionFeedMapper {

  @Autowired protected GeometryMapper geometryMapper;

  private static final ZoneId MOUNTAIN_ZONE = ZoneId.of("America/Denver");

  public ConstructionFeedDTO toFeedDto(
      List<RoadSubEventDbo> roadSubEvents,
      List<DelayChoicesV2> delayChoices,
      Map<String, String> surfaceCodeDescriptions) {
    ConstructionFeedDTO dto = new ConstructionFeedDTO();
    dto.setConstruction(
        RoadSubEventRouteGrouping.groupByRoute(roadSubEvents).stream()
            .map(this::toItemFromGroup)
            .collect(Collectors.toList()));
    dto.setConstructionCount(dto.getConstruction().size());
    dto.setTruckParking(Collections.emptyList());
    dto.setRestareas(Collections.emptyList());
    dto.setDelayCodes(
        delayChoices.stream()
            .filter(DelayChoicesV2::getEnabled)
            .collect(
                Collectors.toMap(
                    dc -> dc.getId().toString(),
                    dc -> {
                      ConstructionFeedDTO.DelayCodeDTO codeDto =
                          new ConstructionFeedDTO.DelayCodeDTO();
                      codeDto.setShortDesc(dc.getShortDesc());
                      codeDto.setDescription(dc.getDescription());
                      return codeDto;
                    })));
    dto.setSurfaceCodeDescriptions(surfaceCodeDescriptions);
    return dto;
  }

  @Mapping(target = "id", source = "roadSubEvent.id", qualifiedByName = "mapIdToString")
  @Mapping(target = "latitude", source = "roadSubEvent.latitude")
  @Mapping(target = "longitude", source = "roadSubEvent.longitude")
  @Mapping(target = "fromMilepost", source = "fromRm", qualifiedByName = "mapBigDecimalToFloat")
  @Mapping(target = "toMilepost", source = "toRm", qualifiedByName = "mapBigDecimalToFloat")
  @Mapping(
      target = "highways",
      source = "commonRouteNames",
      qualifiedByName = "mapCommonRouteNames")
  @Mapping(target = "delays", source = "roadSubEvent", qualifiedByName = "mapDelays")
  @Mapping(target = "geometry", source = "geojson", qualifiedByName = "toGeometry")
  @Mapping(target = "description", source = "roadEvent.description")
  @Mapping(target = "startDate", source = "roadSubEvent", qualifiedByName = "getStartDate")
  @Mapping(
      target = "completionDate",
      source = "roadSubEvent",
      qualifiedByName = "getCompletionDate")
  @Mapping(target = "name", source = "roadEvent.name")
  @Mapping(target = "status", source = "roadEvent.status")
  @Mapping(target = "surface", source = "roadSubEvent", qualifiedByName = "mapSurface")
  @Mapping(target = "include", source = "disabled", qualifiedByName = "invertAndMapInclude")
  // sectionDisabled is always false in the feed since we only include enabled
  // events
  @Mapping(target = "sectionDisabled", constant = "false")
  @Mapping(target = "midPoint", source = "roadSubEvent", qualifiedByName = "toPointGeometry")
  @Mapping(target = "hfef", constant = "true")
  @Mapping(target = "map", constant = "true")
  public abstract ConstructionFeedDTO.ConstructionItemDTO toItemDto(RoadSubEventDbo roadSubEvent);

  /**
   * Combines one route group into a single item. Uses the representative row for shared fields,
   * including mileposts and geometry, and collects every delay code and highway in the group.
   */
  public ConstructionFeedDTO.ConstructionItemDTO toItemFromGroup(List<RoadSubEventDbo> group) {
    RoadSubEventDbo representative = RoadSubEventRouteGrouping.representative(group);
    ConstructionFeedDTO.ConstructionItemDTO item = toItemDto(representative);
    if (group.size() == 1) {
      return item;
    }

    item.setDelays(group.stream().flatMap(event -> mapDelays(event).stream()).distinct().toList());
    item.setHighways(
        group.stream()
            .flatMap(event -> mapCommonRouteNames(event.getCommonRouteNames()).stream())
            .distinct()
            .toList());

    return item;
  }

  @Named("mapIdToString")
  public String mapIdToString(Long id) {
    return id != null ? id.toString() : null;
  }

  @Named("toGeometry")
  public Geometry toGeometry(org.locationtech.jts.geom.Geometry geometry) {
    return geometryMapper.geometryToGeoJsonPojo(geometry);
  }

  @Named("mapBigDecimalToFloat")
  public float mapBigDecimalToFloat(BigDecimal value) {
    return value != null ? value.floatValue() : 0.0f;
  }

  @Named("mapCommonRouteNames")
  public List<String> mapCommonRouteNames(
      java.util.Collection<RoadSubEventV2CommonRouteName> commonRouteNames) {
    if (commonRouteNames == null) return Collections.emptyList();
    return commonRouteNames.stream()
        .map(cr -> cr.getId().getCommonName())
        .collect(Collectors.toList());
  }

  @Named("mapDelays")
  public List<Integer> mapDelays(RoadSubEventDbo roadSubEvent) {
    if (roadSubEvent.getDelayCode() != null) {
      return List.of(roadSubEvent.getDelayCode().getId().intValue());
    }
    return Collections.emptyList();
  }

  @Named("getStartDate")
  public String getStartDate(RoadSubEventDbo roadSubEvent) {
    RoadEventDbo roadEvent = roadSubEvent.getRoadEvent();
    ProjectDbo project = roadEvent.getProject();
    if (project != null && project.getStartDate() != null) {
      return formatProjectDate(project.getStartDate());
    }
    if (roadEvent.getStartDate() != null) {
      return roadEvent
          .getStartDate()
          .truncatedTo(ChronoUnit.SECONDS)
          .atZone(MOUNTAIN_ZONE)
          .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }
    return null;
  }

  @Named("getCompletionDate")
  public String getCompletionDate(RoadSubEventDbo roadSubEvent) {
    RoadEventDbo roadEvent = roadSubEvent.getRoadEvent();
    ProjectDbo project = roadEvent.getProject();
    if (project != null && project.getCompletionDate() != null) {
      return formatProjectDate(project.getCompletionDate());
    }
    if (roadEvent.getEndDate() != null) {
      return roadEvent
          .getEndDate()
          .truncatedTo(ChronoUnit.SECONDS)
          .atZone(MOUNTAIN_ZONE)
          .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }
    return null;
  }

  private String formatProjectDate(String yyyyMMdd) {
    if (yyyyMMdd == null || yyyyMMdd.length() != 8) return yyyyMMdd;
    try {
      int year = Integer.parseInt(yyyyMMdd.substring(0, 4));
      int month = Integer.parseInt(yyyyMMdd.substring(4, 6));
      int day = Integer.parseInt(yyyyMMdd.substring(6, 8));
      return ZonedDateTime.of(year, month, day, 0, 0, 0, 0, MOUNTAIN_ZONE)
          .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    } catch (Exception e) {
      return yyyyMMdd;
    }
  }

  @Named("mapSurface")
  public List<String> mapSurface(RoadSubEventDbo rse) {
    RoadSubEventDbo baseRse = rse;
    // If the current sub-event is not a base layer, attempt to find the base layer sub-event to get
    // the surface type.
    // This supports the legacy feed logic where the road sub event held the surface type, delays,
    // etc.
    // However, in the new domain model, this information is associated with the base layer
    // sub-event, so we need to find it if we're not already on it.
    if (rse.getLayerType() != LayerType.BASE) {
      baseRse =
          rse.getRoadEvent().getRoadSubEvents().stream()
              .filter(s -> s.getLayerType() == LayerType.BASE)
              .findFirst()
              .orElse(null);
    }

    if (baseRse == null || baseRse.getBaseLayer() == null) {
      return null;
    }

    return mapSurfaceTypeToCode(baseRse.getBaseLayer().getRoadSurfaceType());
  }

  private List<String> mapSurfaceTypeToCode(RoadSurfaceType type) {
    var typeCode =
        switch (type) {
          case PAVED -> "P";
          case GRAVEL -> "G";
          case DIRT -> "D";
          case GROOVED -> "M";
          default -> "";
        };
    return typeCode.isEmpty() ? List.of() : List.of(typeCode);
  }

  @Named("invertAndMapInclude")
  public Boolean invertAndMapInclude(Boolean disabled) {
    return disabled == null || !disabled;
  }

  @Named("toPointGeometry")
  public Geometry toPointGeometry(RoadSubEventDbo roadSubEvent) {
    if (roadSubEvent == null) return null;
    if (roadSubEvent.getLatitude() != null && roadSubEvent.getLongitude() != null) {
      var point = new GeoJSONPoint();
      point.setCoordinates(
          List.of(
              BigDecimal.valueOf(roadSubEvent.getLongitude().doubleValue()),
              BigDecimal.valueOf(roadSubEvent.getLatitude().doubleValue())));
      return point;
    }
    return null;
  }
}
