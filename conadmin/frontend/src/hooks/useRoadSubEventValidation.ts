import { useEffect, useState } from "react"
import { RoadSubEventPutDto } from "@client-api"
import { validateRoadSubEvent } from "../utils/road-sub-event/validation"
import { getSubEventFormId } from "../utils/road-sub-event/formUtils"
import { SubEventFormStatus } from "../utils/road-sub-event/types"

//  Hook for validating road sub events for submission
export function useRoadSubEventValidation(
  roadSubEvents: RoadSubEventPutDto[],
  subEventStatuses: Map<string, SubEventFormStatus>
) {
  const [validationError, setValidationError] = useState<string | null>(null)
  const [invalidSubEventKeys, setInvalidSubEventKeys] = useState<Set<string>>(
    new Set()
  )
  const [hasAttemptedValidation, setHasAttemptedValidation] = useState(false)

  /**
   * Validates all non-deleted road sub events
   * Returns true if all are valid, false otherwise
   */
  const validateSubEvents = (): boolean => {
    setHasAttemptedValidation(true)
    setValidationError(null)

    // Count non-deleted road sub events
    const nonDeletedCount = roadSubEvents.filter((subEvent, index) => {
      const subEventKey = getSubEventFormId(subEvent, index)
      const status = subEventStatuses.get(subEventKey)
      return status !== SubEventFormStatus.deleted
    }).length

    // Validate roadSubEvents count
    if (nonDeletedCount === 0) {
      setValidationError("At least one Road Event is required.")
      setInvalidSubEventKeys(new Set())
      return false
    }

    // Validate each road sub event using centralized validator
    const invalidKeys = new Set<string>()

    roadSubEvents.forEach((subEvent, index) => {
      const subEventKey = getSubEventFormId(subEvent, index)
      const status = subEventStatuses.get(subEventKey)

      // Skip validation for deleted sub events
      if (status === SubEventFormStatus.deleted) {
        return
      }

      const errors = validateRoadSubEvent(subEvent)

      if (errors.length > 0) {
        invalidKeys.add(subEventKey)
      }
    })

    setInvalidSubEventKeys(invalidKeys)

    if (invalidKeys.size > 0) {
      const eventWord = invalidKeys.size === 1 ? "event" : "events"
      setValidationError(
        `Please review Road Events: ${invalidKeys.size} invalid ${eventWord} found.`
      )
      return false
    }

    return true
  }

  // Re-validate road sub events whenever they change (but only after first validation attempt)
  useEffect(() => {
    if (!hasAttemptedValidation) return

    const invalidKeys = new Set<string>()

    roadSubEvents.forEach((subEvent, index) => {
      const subEventKey = getSubEventFormId(subEvent, index)
      const status = subEventStatuses.get(subEventKey)

      // Skip validation for deleted sub events
      if (status === SubEventFormStatus.deleted) {
        return
      }

      const errors = validateRoadSubEvent(subEvent)
      if (errors.length > 0) {
        invalidKeys.add(subEventKey)
      }
    })

    setInvalidSubEventKeys(invalidKeys)
  }, [roadSubEvents, subEventStatuses, hasAttemptedValidation])

  return {
    validationError,
    setValidationError,
    invalidSubEventKeys,
    validateSubEvents,
  }
}
