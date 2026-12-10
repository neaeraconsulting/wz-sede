package wyo.dot.conadmin.road_sub_event.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import wyo.dot.conadmin.road_sub_event.layer.repo.LayerType;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;

/**
 * Groups 511 live-map layer rows by road event, route, and nearby milepost range. Ranges separated
 * by more than one mile form separate groups. Milepost endpoints are compared without direction.
 */
public final class RoadSubEventRouteGrouping {

  private RoadSubEventRouteGrouping() {}

  private static final BigDecimal MAX_MILEPOST_GAP = BigDecimal.ONE;

  /** Identifies a route within a road event. */
  public record RouteKey(Long roadEventId, String route) {}

  public static RouteKey keyOf(RoadSubEventDbo event) {
    return new RouteKey(
        event.getRoadEvent() != null ? event.getRoadEvent().getId() : null, event.getRoute());
  }

  /** Groups rows on the same route, splitting ranges separated by more than one mile. */
  public static List<List<RoadSubEventDbo>> groupByRoute(List<RoadSubEventDbo> events) {
    if (events == null || events.isEmpty()) {
      return List.of();
    }
    Map<RouteKey, List<RoadSubEventDbo>> grouped = new LinkedHashMap<>();
    for (var event : events) {
      grouped.computeIfAbsent(keyOf(event), key -> new ArrayList<>()).add(event);
    }

    List<List<RoadSubEventDbo>> result = new ArrayList<>();
    for (var group : grouped.values()) {
      result.addAll(splitByMilepostProximity(group));
    }
    return result;
  }

  private static List<List<RoadSubEventDbo>> splitByMilepostProximity(List<RoadSubEventDbo> group) {
    List<RoadSubEventDbo> sorted = new ArrayList<>(group);
    sorted.sort(
        Comparator.comparing(
            RoadSubEventRouteGrouping::lowMilepost,
            Comparator.nullsLast(Comparator.naturalOrder())));

    List<List<RoadSubEventDbo>> result = new ArrayList<>();
    BigDecimal clusterHighMilepost = null;
    for (var event : sorted) {
      BigDecimal low = lowMilepost(event);
      BigDecimal high = highMilepost(event);
      // Missing mileposts cannot be grouped safely.
      if (low == null || high == null) {
        result.add(new ArrayList<>(List.of(event)));
        clusterHighMilepost = null;
        continue;
      }
      if (clusterHighMilepost == null
          || low.subtract(clusterHighMilepost).compareTo(MAX_MILEPOST_GAP) > 0) {
        result.add(new ArrayList<>());
        clusterHighMilepost = high;
      } else {
        clusterHighMilepost = clusterHighMilepost.max(high);
      }
      result.get(result.size() - 1).add(event);
    }
    return result;
  }

  private static BigDecimal lowMilepost(RoadSubEventDbo event) {
    return event.getFromRm() != null && event.getToRm() != null
        ? event.getFromRm().min(event.getToRm())
        : null;
  }

  private static BigDecimal highMilepost(RoadSubEventDbo event) {
    return event.getFromRm() != null && event.getToRm() != null
        ? event.getFromRm().max(event.getToRm())
        : null;
  }

  /** Prefers the base layer as the group's representative. */
  public static RoadSubEventDbo representative(List<RoadSubEventDbo> group) {
    return group.stream()
        .filter(event -> event.getLayerType() == LayerType.BASE)
        .findFirst()
        .orElse(group.get(0));
  }

  /** Returns the first non-null value produced by the extractor across the group. */
  public static <T> T firstNonNull(
      List<RoadSubEventDbo> group, Function<RoadSubEventDbo, T> extractor) {
    for (var event : group) {
      T value = extractor.apply(event);
      if (value != null) {
        return value;
      }
    }
    return null;
  }
}
