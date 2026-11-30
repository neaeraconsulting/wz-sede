package wyo.dot.conadmin.road_event.pending.service;

import jakarta.annotation.Nullable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEvent;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventAction;
import wyo.dot.conadmin.road_event.pending.repo.PendingRoadEventHistory;
import wyo.dot.protobuf.DataHubRoadEventUpdate;

@Mapper(
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    componentModel = MappingConstants.ComponentModel.SPRING)
public interface PendingRoadEventMapper {

  @Mapping(
      target = "externalId",
      source = "dataHubRoadEventUpdate",
      qualifiedByName = "updateProtoToExternalId")
  @Mapping(
      target = "protobufData",
      source = "dataHubRoadEventUpdate",
      qualifiedByName = "toByteArray")
  PendingRoadEvent toPendingRoadEvent(DataHubRoadEventUpdate dataHubRoadEventUpdate);

  @Named("updateProtoToExternalId")
  default long updateProtoToExternalId(DataHubRoadEventUpdate dataHubRoadEventUpdate) {
    if (dataHubRoadEventUpdate.hasCreated()) {
      return dataHubRoadEventUpdate.getCreated().getRoadEvent().getId();
    } else if (dataHubRoadEventUpdate.hasUpdated()) {
      return dataHubRoadEventUpdate.getUpdated().getRoadEvent().getId();
    } else {
      throw new IllegalArgumentException("Invalid dataHubRoadEventUpdate");
    }
  }

  @Named("toByteArray")
  default byte[] toByteArray(DataHubRoadEventUpdate dataHubRoadEventUpdate) {
    return dataHubRoadEventUpdate.toByteArray();
  }

  @Mapping(target = "pendingRoadEventId", source = "pending.id")
  @Mapping(target = "action", source = "action")
  @Mapping(target = "relatedRoadEventId", source = "relatedRoadEventId")
  @Mapping(target = "id", ignore = true)
  PendingRoadEventHistory toPendingRoadEventHistory(
      PendingRoadEvent pending, PendingRoadEventAction action, @Nullable Long relatedRoadEventId);
}
