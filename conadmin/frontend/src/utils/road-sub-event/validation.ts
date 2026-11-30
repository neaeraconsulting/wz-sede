import type { Resolver } from "react-hook-form"
import {
  RoadSubEventPutDto,
  RoadSubEventPutDtoLayerTypeEnum as LayerType,
  GeoJSONLineStringTypeEnum as GeoJSON,
  LanePutDto,
} from "@client-api"
import { RoadSubEventFormValues } from "../../components/road-sub-events/shared/formTypes"
import { isPresent, isPositive, areEqual } from "../formValidation"

export const DELAY_CODES_BY_LAYER_TYPE: Partial<Record<LayerType, number[]>> = {
  /* eslint-disable prettier/prettier */
  [LayerType.Base]: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 14, 15, 16, 17, 40, 41, 42, -1],
  [LayerType.SpeedReduction]: [11, 12, 13, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31],
  [LayerType.WorkerPresence]: [1, 14],
  /* eslint-enable prettier/prettier */
}

export interface RoadSubEventValidationError {
  field: string
  message: string
}

const addError = (
  errors: RoadSubEventValidationError[],
  field: RoadSubEventValidationError["field"],
  message: RoadSubEventValidationError["message"]
) => {
  errors.push({ field, message })
}

/**
 * Validates a single road sub event for all required fields and business rules.
 * Validation should live here to be shared between all of the parent forms and
 * the actual sub event validation for now.
 * Returns an array of validation errors (empty if valid).
 */
export function validateRoadSubEvent(
  subEvent: RoadSubEventFormValues | RoadSubEventPutDto
): RoadSubEventValidationError[] {
  const errors: RoadSubEventValidationError[] = []

  // Geometry validation
  if (!subEvent.geojson || subEvent.geojson.type !== GeoJSON.LineString) {
    addError(errors, "geojson", "Route geometry is required")
  }

  // Required field validations
  if (!isPresent(subEvent.route)) {
    addError(errors, "route", "Road event route is required")
  }

  if (!isPresent(subEvent.cardinalDirection)) {
    addError(errors, "cardinalDirection", "Road event direction is required")
  }

  if (!isPresent(subEvent.layerType)) {
    addError(errors, "layerType", "Road event type is required")
  }

  if (!subEvent.commonRouteNames || subEvent.commonRouteNames.length === 0) {
    addError(
      errors,
      "route",
      "Route is missing route name, please reselect the route to continue"
    )
  }

  if (subEvent.delayCode == null) {
    addError(errors, "delayCode", "Delay code is required")
  }

  // Layer-specific validations
  if (subEvent.layerType === LayerType.Base) {
    if (!isPresent(subEvent.baseLayer?.vehicleImpact)) {
      addError(errors, "baseLayer.vehicleImpact", "Vehicle impact is required")
    }
    if (!isPresent(subEvent.baseLayer?.roadSurfaceType)) {
      addError(
        errors,
        "baseLayer.roadSurfaceType",
        "Road surface type is required"
      )
    }
    const lanes = subEvent.baseLayer?.lanes as LanePutDto[] | undefined
    if (!lanes || lanes.length === 0) {
      addError(errors, "baseLayer.lanes.root", "At least one lane is required")
    } else {
      lanes.forEach((lane, i) => {
        if (!isPresent(lane.laneType)) {
          addError(
            errors,
            `baseLayer.lanes.${i}.laneType`,
            "Lane type is required"
          )
        }
        if (!isPresent(lane.laneStatus)) {
          addError(
            errors,
            `baseLayer.lanes.${i}.laneStatus`,
            "Lane status is required"
          )
        }
      })
    }
  }

  if (subEvent.layerType === LayerType.SpeedReduction) {
    const speed = subEvent.speedReductionLayer?.reducedSpeedLimitMph
    if (!isPresent(speed) || isNaN(Number(speed))) {
      addError(
        errors,
        "speedReductionLayer.reducedSpeedLimitMph",
        "Speed limit is required"
      )
    } else if (Number(speed) < 1) {
      addError(
        errors,
        "speedReductionLayer.reducedSpeedLimitMph",
        "Must be at least 1 mph"
      )
    } else if (Number(speed) > 100) {
      addError(
        errors,
        "speedReductionLayer.reducedSpeedLimitMph",
        "Must be 100 mph or less"
      )
    }
  }

  if (subEvent.layerType === LayerType.WorkerPresence) {
    if (!isPresent(subEvent.workerPresenceLayer?.lastConfirmedDate)) {
      addError(
        errors,
        "workerPresenceLayer.lastConfirmedDate",
        "Last confirmed date is required"
      )
    }
  }

  // Milepost validations
  if (!isPresent(subEvent.milePostStart)) {
    addError(errors, "milePostStart", "Start milepost is required")
  } else if (
    !isPositive(subEvent.milePostStart) &&
    subEvent.milePostStart !== 0
  ) {
    addError(
      errors,
      "milePostStart",
      "Start milepost must be greater than or equal to zero"
    )
  }

  if (!isPresent(subEvent.milePostEnd)) {
    addError(errors, "milePostEnd", "End milepost is required")
  } else if (!isPositive(subEvent.milePostEnd) && subEvent.milePostEnd !== 0) {
    addError(
      errors,
      "milePostEnd",
      "End milepost must be greater than or equal to zero"
    )
  }

  // Start and end cannot be equal
  if (
    isPresent(subEvent.milePostStart) &&
    isPresent(subEvent.milePostEnd) &&
    areEqual(subEvent.milePostStart, subEvent.milePostEnd)
  ) {
    addError(
      errors,
      "milePostEnd",
      "Start and end mileposts cannot be the same"
    )
  }

  return errors
}

// Converts the flat array of validation errors with dot notation fields into a nested error object that react-hook-form expects
function toNestedErrors(
  validationErrors: RoadSubEventValidationError[]
): Record<string, unknown> {
  const result: Record<string, unknown> = {}
  for (const { field, message } of validationErrors) {
    const parts = field.split(".")
    let obj = result
    for (let i = 0; i < parts.length - 1; i++) {
      if (!obj[parts[i]]) obj[parts[i]] = {}
      obj = obj[parts[i]] as Record<string, unknown>
    }
    obj[parts[parts.length - 1]] = { type: "validate", message }
  }
  return result
}

/**
 * Creates a react-hook-form resolver function that uses the shared validateRoadSubEvent function to validate form values and return errors in the format react-hook-form expects.
 */
export function roadSubEventResolver(): Resolver<RoadSubEventFormValues> {
  return (values) => {
    const validationErrors = validateRoadSubEvent(values)
    if (validationErrors.length === 0) return { values, errors: {} }
    return { values: {}, errors: toNestedErrors(validationErrors) }
  }
}
