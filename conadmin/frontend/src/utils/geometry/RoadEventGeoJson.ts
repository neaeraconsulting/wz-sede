import {
  RoadEventGetDto as RoadEvent,
  RoadEventGetDtoStatusEnum as RoadEventStatus,
  RoadSubEventGetDto as RoadSubEvent,
} from "@client-api"
import { Feature as GeoJsonFeature } from "./types"
import { GeoJsonBuckets, toFeatureAndMilePosts } from "./GeoJson"

/**
 * Parse smart road events into GeoJSON feature buckets for active, inactive, and mileposts.
 * Extracts roadSubEvents from roadSubEventAssignments.
 */
export function buildRoadEventGeoJsonBuckets(
  roadEvents: RoadEvent[]
): GeoJsonBuckets {
  const active: GeoJsonFeature[] = []
  const inactive: GeoJsonFeature[] = []
  const milePosts: GeoJsonFeature[] = []

  for (const roadEvent of roadEvents) {
    const { id: roadEventId, status } = roadEvent
    const baseProps: GeoJsonFeature["properties"] = {
      status: status || "unknown",
      ...(roadEventId != null ? { projectId: roadEventId } : {}),
    }

    const roadSubEvents: RoadSubEvent[] = roadEvent.roadSubEvents || []

    for (const event of roadSubEvents) {
      const converted = toFeatureAndMilePosts(event, baseProps)
      if (!converted) continue

      const { feature, milePosts: mp } = converted
      milePosts.push(...mp)

      if (status === RoadEventStatus.Active) active.push(feature)
      else inactive.push(feature)
    }
  }

  return {
    active: active.length ? active : null,
    inactive: inactive.length ? inactive : null,
    milePosts: milePosts.length ? milePosts : null,
  }
}
