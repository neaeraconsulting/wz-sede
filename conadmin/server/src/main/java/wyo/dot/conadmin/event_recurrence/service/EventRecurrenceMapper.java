package wyo.dot.conadmin.event_recurrence.service;

import org.mapstruct.BeanMapping;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import wyo.dot.conadmin.event_recurrence.repo.EventRecurrenceDbo;
import wyo.dot.conadmin.mappers.TimestampMapper;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.protobuf.EventRecurrence;

@Mapper(uses = {TimestampMapper.class})
public interface EventRecurrenceMapper {
  @Mapping(
      target = "startDate",
      source = "startDate",
      nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
  @Mapping(
      target = "endDate",
      source = "endDate",
      nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
  @Mapping(
      target = "startTime",
      source = "startTime",
      nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
  @Mapping(
      target = "endTime",
      source = "endTime",
      nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  EventRecurrenceDbo protoToDbo(wyo.dot.protobuf.EventRecurrence eventRecurrence);

  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  EventRecurrenceDbo partialUpdate(
      EventRecurrenceDbo source, @MappingTarget EventRecurrenceDbo target);

  @InheritInverseConfiguration
  EventRecurrence dboToProto(EventRecurrenceDbo roadEventRecurrence);

  EventRecurrenceDbo toEntity(EventRecurrenceGetDto eventRecurrenceGetDto);

  EventRecurrenceGetDto toDto(EventRecurrenceDbo eventRecurrenceDbo);

  EventRecurrenceFeedGetDto toFeedDto(EventRecurrenceDbo eventRecurrenceDbo);

  @Mapping(target = "lastUpdatedAt", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  EventRecurrenceDbo putDtoToEntity(EventRecurrencePutDto putDto);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  EventRecurrenceDbo partialUpdate(
      EventRecurrenceGetDto eventRecurrenceGetDto,
      @MappingTarget EventRecurrenceDbo eventRecurrenceDbo);

  /**
   * Gets the event recurrence from the road sub event or its parent road event.
   * Falls back to road event recurrence if sub event doesn't have one.
   */
  @Named("getEventRecurrence")
  default EventRecurrenceFeedGetDto getEventRecurrence(RoadSubEventDbo roadSubEvent) {
    if (roadSubEvent == null) {
      return null;
    }

    // Check if road sub event has direct recurrence
    if (roadSubEvent.getEventRecurrence() != null) {
      return toFeedDto(roadSubEvent.getEventRecurrence());
    }

    // Fallback to road event recurrence
    if (roadSubEvent.getRoadEvent() != null
        && roadSubEvent.getRoadEvent().getRoadEventRecurrence() != null) {
      return toFeedDto(roadSubEvent.getRoadEvent().getRoadEventRecurrence());
    }

    return null;
  }
}
