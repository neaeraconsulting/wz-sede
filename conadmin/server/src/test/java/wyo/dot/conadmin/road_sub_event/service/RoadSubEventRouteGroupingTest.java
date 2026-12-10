package wyo.dot.conadmin.road_sub_event.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.SpeedReductionLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.WorkerPresenceLayerDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;

class RoadSubEventRouteGroupingTest {

  @Test
  void groupByRoute_sameRoadEventAndRoute_combinesIntoOneGroup() {
    var roadEvent = roadEvent(1L);
    var base = baseLayerSubEvent(roadEvent, "I80", 10, 12);
    var workerPresence = workerPresenceSubEvent(roadEvent, "I80", 10, 12);

    var groups = RoadSubEventRouteGrouping.groupByRoute(List.of(base, workerPresence));

    assertThat(groups).hasSize(1);
    assertThat(groups.get(0)).containsExactlyInAnyOrder(base, workerPresence);
  }

  @Test
  void groupByRoute_differentRoadEvents_staysSeparate() {
    var base = baseLayerSubEvent(roadEvent(1L), "I80", 10, 12);
    var otherBase = baseLayerSubEvent(roadEvent(2L), "I80", 10, 12);

    var groups = RoadSubEventRouteGrouping.groupByRoute(List.of(base, otherBase));

    assertThat(groups).hasSize(2);
  }

  @Test
  void groupByRoute_differentRoutes_staysSeparate() {
    var roadEvent = roadEvent(1L);
    var onI80 = baseLayerSubEvent(roadEvent, "I80", 10, 12);
    var onUs30 = baseLayerSubEvent(roadEvent, "US30", 10, 12);

    var groups = RoadSubEventRouteGrouping.groupByRoute(List.of(onI80, onUs30));

    assertThat(groups).hasSize(2);
  }

  @Test
  void groupByRoute_milepostGapOverOneMile_splitsIntoSeparateGroups() {
    var roadEvent = roadEvent(1L);
    var nearMile10 = baseLayerSubEvent(roadEvent, "I80", 10, 12);
    var nearMile45 = baseLayerSubEvent(roadEvent, "I80", 45, 47);

    var groups = RoadSubEventRouteGrouping.groupByRoute(List.of(nearMile10, nearMile45));

    assertThat(groups).hasSize(2);
  }

  @Test
  void groupByRoute_milepostGapOfExactlyOneMile_combinesIntoOneGroup() {
    var roadEvent = roadEvent(1L);
    var first = baseLayerSubEvent(roadEvent, "I80", 10, 12);
    var second = baseLayerSubEvent(roadEvent, "I80", 13, 15);

    var groups = RoadSubEventRouteGrouping.groupByRoute(List.of(first, second));

    assertThat(groups).hasSize(1);
  }

  @Test
  void groupByRoute_overlappingOrNestedRanges_combinesIntoOneGroup() {
    var roadEvent = roadEvent(1L);
    var wideRange = baseLayerSubEvent(roadEvent, "I80", 10, 45);
    var nestedRange = baseLayerSubEvent(roadEvent, "I80", 14, 16);

    var groups = RoadSubEventRouteGrouping.groupByRoute(List.of(wideRange, nestedRange));

    assertThat(groups).hasSize(1);
  }

  @Test
  void groupByRoute_reversedMilepostsForOppositeDirection_stillCombines() {
    var roadEvent = roadEvent(1L);
    var northbound = baseLayerSubEvent(roadEvent, "I80", 10, 20);
    var southbound = workerPresenceSubEvent(roadEvent, "I80", 16, 14);

    var groups = RoadSubEventRouteGrouping.groupByRoute(List.of(northbound, southbound));

    assertThat(groups).hasSize(1);
  }

  @Test
  void groupByRoute_missingMilepost_keepsRowSeparate() {
    var roadEvent = roadEvent(1L);
    var complete = baseLayerSubEvent(roadEvent, "I80", 10, 12);
    var incomplete = workerPresenceSubEvent(roadEvent, "I80", 10, 12);
    incomplete.setToRm(null);

    var groups = RoadSubEventRouteGrouping.groupByRoute(List.of(complete, incomplete));

    assertThat(groups).containsExactly(List.of(complete), List.of(incomplete));
  }

  @Test
  void representative_prefersBaseLayer() {
    var roadEvent = roadEvent(1L);
    var workerPresence = workerPresenceSubEvent(roadEvent, "I80", 10, 12);
    var speedReduction = speedReductionSubEvent(roadEvent, "I80", 10, 12);
    var base = baseLayerSubEvent(roadEvent, "I80", 10, 12);

    var representative =
        RoadSubEventRouteGrouping.representative(List.of(workerPresence, speedReduction, base));

    assertThat(representative).isSameAs(base);
  }

  @Test
  void representative_noBaseLayer_returnsFirstRow() {
    var roadEvent = roadEvent(1L);
    var speedReduction = speedReductionSubEvent(roadEvent, "I80", 10, 12);
    var workerPresence = workerPresenceSubEvent(roadEvent, "I80", 10, 12);

    var representative =
        RoadSubEventRouteGrouping.representative(List.of(speedReduction, workerPresence));

    assertThat(representative).isSameAs(speedReduction);
  }

  @Test
  void firstNonNull_returnsFirstNonNullValue() {
    var roadEvent = roadEvent(1L);
    var withoutSpeedLimit = baseLayerSubEvent(roadEvent, "I80", 10, 12);
    var withSpeedLimit = speedReductionSubEvent(roadEvent, "I80", 10, 12);
    withSpeedLimit.getSpeedReductionLayer().setReducedSpeedLimitMph(35);

    var group = List.of(withoutSpeedLimit, withSpeedLimit);

    Integer reducedSpeedLimit =
        RoadSubEventRouteGrouping.firstNonNull(
            group,
            event ->
                event.getSpeedReductionLayer() != null
                    ? event.getSpeedReductionLayer().getReducedSpeedLimitMph()
                    : null);

    assertThat(reducedSpeedLimit).isEqualTo(35);
  }

  @Test
  void firstNonNull_allNull_returnsNull() {
    var roadEvent = roadEvent(1L);
    var group = List.of(baseLayerSubEvent(roadEvent, "I80", 10, 12));

    Integer reducedSpeedLimit =
        RoadSubEventRouteGrouping.firstNonNull(
            group,
            event ->
                event.getSpeedReductionLayer() != null
                    ? event.getSpeedReductionLayer().getReducedSpeedLimitMph()
                    : null);

    assertThat(reducedSpeedLimit).isNull();
  }

  private static RoadEventDbo roadEvent(Long id) {
    var roadEvent = new RoadEventDbo();
    roadEvent.setId(id);
    return roadEvent;
  }

  private static RoadSubEventDbo baseLayerSubEvent(
      RoadEventDbo roadEvent, String route, double fromRm, double toRm) {
    var subEvent = subEvent(roadEvent, route, fromRm, toRm);
    subEvent.setBaseLayer(new BaseLayerDbo());
    return subEvent;
  }

  private static RoadSubEventDbo speedReductionSubEvent(
      RoadEventDbo roadEvent, String route, double fromRm, double toRm) {
    var subEvent = subEvent(roadEvent, route, fromRm, toRm);
    subEvent.setSpeedReductionLayer(new SpeedReductionLayerDbo());
    return subEvent;
  }

  private static RoadSubEventDbo workerPresenceSubEvent(
      RoadEventDbo roadEvent, String route, double fromRm, double toRm) {
    var subEvent = subEvent(roadEvent, route, fromRm, toRm);
    subEvent.setWorkerPresenceLayer(new WorkerPresenceLayerDbo());
    return subEvent;
  }

  private static RoadSubEventDbo subEvent(
      RoadEventDbo roadEvent, String route, double fromRm, double toRm) {
    var subEvent = new RoadSubEventDbo();
    subEvent.setRoadEvent(roadEvent);
    subEvent.setRoute(route);
    subEvent.setFromRm(BigDecimal.valueOf(fromRm));
    subEvent.setToRm(BigDecimal.valueOf(toRm));
    return subEvent;
  }
}
