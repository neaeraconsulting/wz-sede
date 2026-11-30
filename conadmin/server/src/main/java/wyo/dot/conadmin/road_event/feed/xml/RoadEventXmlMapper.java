package wyo.dot.conadmin.road_event.feed.xml;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import wyo.dot.conadmin.road_event.service.LiveMapEventsMapper;
import wyo.dot.conadmin.road_sub_event.layer.repo.LayerType;
import wyo.dot.conadmin.road_sub_event.layer.repo.RoadSurfaceType;
import wyo.dot.conadmin.road_sub_event.repo.CardinalDirection;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventMapper;

/**
 * Mapper interface for converting domain objects of road event data to XML format DTOs.
 * The mappings are implemented using MapStruct and rely on specified component models
 * and custom mapping methods to handle complex transformation logic.
 *
 * The logic in this mapper is designed to replicate the legacy XML construction feed format
 * while adhering to the new domain model and service layer structure of the application.
 */
@Mapper(
    componentModel = "spring",
    uses = {LiveMapEventsMapper.class, RoadSubEventMapper.class})
public interface RoadEventXmlMapper {

  default RoadEventsXmlFeedDto toFeedDto(
      List<RoadSubEventDbo> events,
      @Context RoadSubEventMapper roadSubEventMapper,
      @Context LiveMapEventsMapper liveMapEventsMapper) {
    RoadEventsXmlFeedDto feed = new RoadEventsXmlFeedDto();
    feed.setEvents(toEventXmlDtoList(events, roadSubEventMapper, liveMapEventsMapper));
    return feed;
  }

  List<RoadEventXmlDto> toEventXmlDtoList(
      List<RoadSubEventDbo> events,
      @Context RoadSubEventMapper roadSubEventMapper,
      @Context LiveMapEventsMapper liveMapEventsMapper);

  @Mapping(target = "timestamp", source = "rse", qualifiedByName = "mapTimestamp")
  @Mapping(target = "construction", source = "rse")
  @Mapping(target = "location", source = "rse")
  RoadEventXmlDto toEventXmlDto(
      RoadSubEventDbo rse,
      @Context RoadSubEventMapper roadSubEventMapper,
      @Context LiveMapEventsMapper liveMapEventsMapper);

  @Mapping(target = "surfaceCode", source = "rse", qualifiedByName = "mapSurfaceTypeFromRoadEvent")
  @Mapping(target = "delayCode", source = "delayCode.id")
  @Mapping(target = "length", qualifiedByName = "mapLength", source = "rse")
  @Mapping(target = "completion", source = "rse", qualifiedByName = "mapCompletion")
  @Mapping(target = "value", constant = "")
  RoadEventXmlDto.Construction toConstruction(
      RoadSubEventDbo rse, @Context LiveMapEventsMapper liveMapEventsMapper);

  @Mapping(target = "lrsLine", source = "rse")
  RoadEventXmlDto.Location toLocation(RoadSubEventDbo rse);

  @Mapping(target = "route", source = "rse", qualifiedByName = "mapXmlRoute")
  @Mapping(target = "fromMilepost", source = "fromRm")
  @Mapping(target = "toMilepost", source = "toRm")
  RoadEventXmlDto.LrsLine toLrsLine(RoadSubEventDbo rse);

  @Named("mapXmlRoute")
  default String mapXmlRoute(RoadSubEventDbo rse) {
    String route = rse.getRoute();
    if (route != null
        && route.endsWith("I")
        && rse.getCardinalDirection() == CardinalDirection.BOTH) {
      return route.substring(0, route.length() - 1) + "B";
    }
    return route;
  }

  @Named("mapSurfaceTypeFromRoadEvent")
  default Integer mapSurfaceTypeFromRoadEvent(RoadSubEventDbo rse) {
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
      return 0;
    }

    return mapSurfaceType(baseRse.getBaseLayer().getRoadSurfaceType());
  }

  @Named("mapTimestamp")
  default String mapTimestamp(RoadSubEventDbo rse, @Context RoadSubEventMapper roadSubEventMapper) {
    var lastUpdated = roadSubEventMapper.getLastUpdated(rse);
    if (lastUpdated == null) {
      return null;
    }
    // Convert to Mountain Time (America/Denver) to correctly handle DST
    return lastUpdated
        .truncatedTo(ChronoUnit.SECONDS)
        .atZone(ZoneId.of("America/Denver"))
        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
  }

  @Named("mapCompletion")
  default String mapCompletion(
      RoadSubEventDbo rse, @Context LiveMapEventsMapper liveMapEventsMapper) {
    var completionStr = liveMapEventsMapper.getCompletionDate(rse);
    if (completionStr == null) {
      return null;
    }
    // Convert yyyy-MM-dd to ISO_OFFSET_DATE_TIME at midnight in Mountain Time (DST-aware)
    if (completionStr.length() == 10) {
      return LocalDate.parse(completionStr)
          .atStartOfDay(ZoneId.of("America/Denver"))
          .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }
    return completionStr;
  }

  @Named("mapLength")
  default Float mapLength(RoadSubEventDbo rse) {
    return rse.getToRm().subtract(rse.getFromRm()).abs().floatValue();
  }

  @Named("mapSurfaceType")
  default Integer mapSurfaceType(RoadSurfaceType type) {
    if (type == null) {
      return null;
    }
    return switch (type) {
      case PAVED -> 1;
      case GRAVEL -> 2;
      case DIRT -> 3;
      case GROOVED -> 4;
      default -> 0;
    };
  }
}
