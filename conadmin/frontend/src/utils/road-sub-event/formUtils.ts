import {
  RoadSubEventPutDto as RoadSubEventFormData,
  RoadSubEventGetDto as RoadSubEvent,
  RoadSubEventGetDtoLayerTypeEnum as RoadSubEventLayerTypeEnum,
  RoadSubEventPutDtoEndLocationTypeEnum as RoadSubEventLocationTypeEnum,
} from "@client-api"
import { SubEventFormStatus } from "./types"
import { RoadSubEventFormValues } from "../../components/road-sub-events/shared/formTypes"

export const TEMP_SUB_EVENT_ID_PREFIX = "rse-temp-id-"

/**
 * Returns a stable identifier for use in the form.
 * - Existing DB entities use their real `id`.
 * - Newly added pending sub-events get a generated temporary ID.
 *
 * This ensures components can track each sub-event across edits,
 * before a real ID exists.
 */
export const getSubEventFormId = (
  subEvent: RoadSubEventFormData | RoadSubEvent | RoadSubEventFormValues,
  index: number
) => (subEvent.id ? String(subEvent.id) : `${TEMP_SUB_EVENT_ID_PREFIX}${index}`)

/**
 * Detects whether an ID represents a temporary client-side sub-event.
 * Used for delete logic (only temporary events can be removed entirely).
 */
export const isTemporarySubEventFormId = (id: string) =>
  id.startsWith(TEMP_SUB_EVENT_ID_PREFIX)

/**
 * Prepares RoadSubEvents to be sent to the API.
 * Responsibilities:
 * - Removes items marked as deleted.
 * - Forces only one layer type to remain valid on the payload.
 */
export const prepareRoadSubEventsForSubmission = (
  allSubEvents: RoadSubEventFormData[],
  subEventStatuses: Map<string, SubEventFormStatus>
): RoadSubEventFormData[] => {
  const subEvents = allSubEvents.filter(
    (subEvent, index) =>
      subEventStatuses.get(getSubEventFormId(subEvent, index)) !==
      SubEventFormStatus.deleted
  )

  subEvents.forEach((se) => {
    enforceSingleLayerType(se)
    // If using temp ids, remove them before submission
    if (se.id && isTemporarySubEventFormId(String(se.id))) {
      delete se.id
    }
  })

  return subEvents
}

/**
 * Ensures the payload contains layer data consistent with its `layerType`.
 */
function enforceSingleLayerType(subEvents: RoadSubEventFormData) {
  switch (subEvents.layerType) {
    case RoadSubEventLayerTypeEnum.Base:
      subEvents.speedReductionLayer = undefined
      subEvents.workerPresenceLayer = undefined
      break
    case RoadSubEventLayerTypeEnum.SpeedReduction:
      subEvents.baseLayer = undefined
      subEvents.workerPresenceLayer = undefined
      break
    case RoadSubEventLayerTypeEnum.WorkerPresence:
      subEvents.speedReductionLayer = undefined
      subEvents.baseLayer = undefined
      break
  }
}

export type RouteDefaults = {
  route: string
  commonRouteNames: string[]
  milePostStart?: number
  milePostEnd?: number
}

/**
 * Creates a new road sub event draft for use in forms.
 * Mileposts and geojson are undefined until a route is selected.
 */
export function createNewSubEventDraft(
  routeDefaults?: RouteDefaults
): RoadSubEventFormValues {
  return {
    id: undefined,
    startLocationType: RoadSubEventLocationTypeEnum.Unknown,
    endLocationType: RoadSubEventLocationTypeEnum.Unknown,
    geojson: undefined,
    layerType: RoadSubEventLayerTypeEnum.Base,
    milePostStart: routeDefaults?.milePostStart,
    milePostEnd: routeDefaults?.milePostEnd,
    route: routeDefaults?.route ?? "",
    commonRouteNames: routeDefaults?.commonRouteNames ?? [],
  }
}
