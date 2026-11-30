package wyo.dot.conadmin.road_event.validation;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.protobuf.DataHubRoadEventUpdate;
import wyo.dot.protobuf.RoadSubEvent;

/**
 * Guards moving work zone auto-approval by requiring every road sub-event on an incoming {@link
 * DataHubRoadEventUpdate} to map to an existing persisted sub-event whose delay code is set.
 *
 * <p>The external datahub source cannot supply delay codes; they live only on persisted
 * sub-events. A failing guard routes the update to manual review.
 */
public final class MovingWorkZoneDelayCodeGuard {

  private MovingWorkZoneDelayCodeGuard() {}

  private record Failure(long externalId, String reason) {}

  public static ValidationResult check(
      DataHubRoadEventUpdate update, RoadEventDbo existingRoadEvent) {
    Objects.requireNonNull(update, "update");
    Objects.requireNonNull(existingRoadEvent, "existingRoadEvent");

    if (update.getTypeCase() == DataHubRoadEventUpdate.TypeCase.TYPE_NOT_SET) {
      return ValidationResult.invalid(
          List.of(), "Update has no type set; expected CREATED or UPDATED");
    }

    List<RoadSubEvent> protoSubEvents = extractProtoSubEvents(update);
    if (protoSubEvents.isEmpty()) {
      return ValidationResult.invalid(List.of(), "No road sub-events present on the update");
    }

    Map<Long, RoadSubEventDbo> existingByExternalId =
        existingRoadEvent.getRoadSubEvents().stream()
            .filter(dbo -> dbo.getExternalId() != null)
            .collect(Collectors.toMap(RoadSubEventDbo::getExternalId, Function.identity()));

    List<Failure> failures =
        protoSubEvents.stream()
            .map(proto -> inspect(proto, existingByExternalId))
            .flatMap(Optional::stream)
            .toList();

    if (failures.isEmpty()) {
      return ValidationResult.pass();
    }

    List<Long> invalidIds = failures.stream().map(Failure::externalId).toList();
    String reason = failures.stream().map(Failure::reason).collect(Collectors.joining("; "));
    return ValidationResult.invalid(invalidIds, reason);
  }

  private static Optional<Failure> inspect(
      RoadSubEvent proto, Map<Long, RoadSubEventDbo> existingByExternalId) {
    long externalId = proto.getId();
    RoadSubEventDbo existing = existingByExternalId.get(externalId);
    if (existing == null) {
      return Optional.of(
          new Failure(externalId, "no matching existing sub-event for externalId=" + externalId));
    }
    if (existing.getDelayCode() == null) {
      return Optional.of(
          new Failure(externalId, "missing delay code on sub-event externalId=" + externalId));
    }
    return Optional.empty();
  }

  private static List<RoadSubEvent> extractProtoSubEvents(DataHubRoadEventUpdate update) {
    return switch (update.getTypeCase()) {
      case UPDATED -> update.getUpdated().getRoadSubEventsList();
      case CREATED -> update.getCreated().getRoadSubEventsList();
      case TYPE_NOT_SET -> List.of();
    };
  }
}
