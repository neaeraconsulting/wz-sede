package wyo.dot.conadmin.road_event.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_sub_event.repo.DelayChoicesV2;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.protobuf.DataHubRoadEventUpdate;
import wyo.dot.protobuf.RoadEvent;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.UpdateRoadEvent;
import wyo.dot.protobuf.WorkZoneType;

class MovingWorkZoneDelayCodeGuardTest {

  @Test
  @DisplayName(
      "pass when all proto sub-events map to existing sub-events with non-null delay codes")
  void check_allMatchedWithDelayCodes_returnsPass() {
    var existing = buildExistingRoadEvent(subEvent(100L, delay("A")), subEvent(200L, delay("B")));
    var update = buildUpdate(existing.getExternalId(), 100L, 200L);

    var result = MovingWorkZoneDelayCodeGuard.check(update, existing);

    assertThat(result.valid()).isTrue();
    assertThat(result.invalidSubEventExternalIds()).isEmpty();
  }

  @Test
  @DisplayName("invalid when a proto sub-event has no matching existing sub-event")
  void check_unmatchedProtoSubEvent_returnsInvalid() {
    var existing = buildExistingRoadEvent(subEvent(100L, delay("A")));
    var update = buildUpdate(existing.getExternalId(), 100L, 999L);

    var result = MovingWorkZoneDelayCodeGuard.check(update, existing);

    assertThat(result.valid()).isFalse();
    assertThat(result.invalidSubEventExternalIds()).containsExactly(999L);
    assertThat(result.reason()).contains("999").contains("matching");
  }

  @Test
  @DisplayName("invalid when matched existing sub-event has a null delay code")
  void check_matchedSubEventWithNullDelayCode_returnsInvalid() {
    var existing = buildExistingRoadEvent(subEvent(100L, delay("A")), subEvent(200L, null));
    var update = buildUpdate(existing.getExternalId(), 100L, 200L);

    var result = MovingWorkZoneDelayCodeGuard.check(update, existing);

    assertThat(result.valid()).isFalse();
    assertThat(result.invalidSubEventExternalIds()).containsExactly(200L);
    assertThat(result.reason()).contains("200").contains("delay code");
  }

  @Test
  @DisplayName("invalid when proto sub-event list is empty")
  void check_emptyProtoSubEvents_returnsInvalid() {
    var existing = buildExistingRoadEvent(subEvent(100L, delay("A")));
    var update =
        DataHubRoadEventUpdate.newBuilder()
            .setUpdated(
                UpdateRoadEvent.newBuilder()
                    .setRoadEvent(
                        RoadEvent.newBuilder()
                            .setId(existing.getExternalId())
                            .setAreaType(WorkZoneType.WORK_ZONE_TYPE_MOVING)
                            .build())
                    .build())
            .setRequestId(1L)
            .build();

    var result = MovingWorkZoneDelayCodeGuard.check(update, existing);

    assertThat(result.valid()).isFalse();
    assertThat(result.reason()).containsIgnoringCase("no road sub-events");
  }

  @Test
  @DisplayName("invalid with a distinct message when the update has no type set")
  void check_typeNotSet_returnsInvalidWithDistinctReason() {
    var existing = buildExistingRoadEvent(subEvent(100L, delay("A")));
    var update = DataHubRoadEventUpdate.newBuilder().setRequestId(1L).build();

    var result = MovingWorkZoneDelayCodeGuard.check(update, existing);

    assertThat(result.valid()).isFalse();
    assertThat(result.reason()).containsIgnoringCase("no type set");
  }

  @Test
  @DisplayName(
      "throws NPE when existing road event is null (programmer error, not a business failure)")
  void check_nullExistingRoadEvent_throws() {
    var update = buildUpdate(42L, 100L);

    assertThatNullPointerException()
        .isThrownBy(() -> MovingWorkZoneDelayCodeGuard.check(update, null))
        .withMessageContaining("existingRoadEvent");
  }

  @Test
  @DisplayName("throws NPE when update is null")
  void check_nullUpdate_throws() {
    var existing = buildExistingRoadEvent(subEvent(100L, delay("A")));

    assertThatNullPointerException()
        .isThrownBy(() -> MovingWorkZoneDelayCodeGuard.check(null, existing))
        .withMessageContaining("update");
  }

  @Test
  @DisplayName("invalid with aggregated failures across multiple sub-events")
  void check_mixedFailures_aggregatesInvalidIds() {
    var existing =
        buildExistingRoadEvent(
            subEvent(100L, delay("A")), subEvent(200L, null), subEvent(300L, delay("C")));
    var update = buildUpdate(existing.getExternalId(), 100L, 200L, 999L);

    var result = MovingWorkZoneDelayCodeGuard.check(update, existing);

    assertThat(result.valid()).isFalse();
    assertThat(result.invalidSubEventExternalIds()).containsExactlyInAnyOrder(200L, 999L);
  }

  private static DataHubRoadEventUpdate buildUpdate(long externalId, long... subEventIds) {
    var update =
        UpdateRoadEvent.newBuilder()
            .setRoadEvent(
                RoadEvent.newBuilder()
                    .setId(externalId)
                    .setAreaType(WorkZoneType.WORK_ZONE_TYPE_MOVING)
                    .build());
    for (long id : subEventIds) {
      update.addRoadSubEvents(RoadSubEvent.newBuilder().setId(id).build());
    }
    return DataHubRoadEventUpdate.newBuilder().setUpdated(update.build()).setRequestId(1L).build();
  }

  private static RoadEventDbo buildExistingRoadEvent(RoadSubEventDbo... subEvents) {
    var re = new RoadEventDbo();
    re.setExternalId(42L);
    var set = new java.util.LinkedHashSet<>(List.of(subEvents));
    re.setRoadSubEvents(set);
    return re;
  }

  private static RoadSubEventDbo subEvent(Long externalId, DelayChoicesV2 delay) {
    var dbo = new RoadSubEventDbo();
    dbo.setExternalId(externalId);
    dbo.setDelayCode(delay);
    return dbo;
  }

  private static DelayChoicesV2 delay(String shortDesc) {
    var d = new DelayChoicesV2();
    d.setId(BigDecimal.valueOf(shortDesc.hashCode()));
    d.setShortDesc(shortDesc);
    return d;
  }
}
