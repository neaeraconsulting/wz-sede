import { useCallback, useEffect, useState } from "react"
import type { RoadSubEventPutDto as RoadSubEventFormData } from "@client-api"
import {
  getSubEventFormId,
  isTemporarySubEventFormId,
  prepareRoadSubEventsForSubmission,
  createNewSubEventDraft,
  type RouteDefaults,
} from "../utils/road-sub-event/formUtils"
import {
  SubEventFormStatus,
  SubEventDecision,
} from "../utils/road-sub-event/types"

export interface UseRoadSubEventsOptions {
  initialSubEvents?: RoadSubEventFormData[]
  enableDecisionTracking?: boolean
  onChange?: (subEvents: RoadSubEventFormData[]) => void
}

export interface UseRoadSubEventsReturn {
  /** Current array of road sub events */
  roadSubEvents: RoadSubEventFormData[]
  /** Map tracking form status (unchanged, edited, deleted, new) */
  subEventStatuses: Map<string, SubEventFormStatus>
  /** Map tracking decisions (Accepted, Rejected, None) - only if enableDecisionTracking is true */
  subEventDecisions: Map<string, SubEventDecision> | null
  /** Add a new sub event */
  handleAdd: (routeDefaults?: RouteDefaults) => void
  /** Update a specific sub event by key */
  handleUpdate: (
    subEventKey: string,
    updatedSubEvent: RoadSubEventFormData
  ) => void
  /** Change status of a sub event (for form tracking) */
  handleStatusChange: (
    subEventKey: string,
    status: SubEventFormStatus,
    updatedData?: RoadSubEventFormData
  ) => void
  /** Change decision of a sub event (for approval tracking) - only if enableDecisionTracking is true */
  handleDecision:
    | ((
        subEventKey: string,
        decision: SubEventDecision,
        updatedData?: RoadSubEventFormData
      ) => void)
    | null
  /** Prepare sub events for API submission (filters deleted, enforces single layer type, etc.) */
  prepareForSubmission: () => RoadSubEventFormData[]
  /** Validate that all sub events have decisions - only if enableDecisionTracking is true */
  validateDecisions: (() => string | true) | null
}

/**
 * Unified hook for managing road sub events across all contexts:
 * - Road Events editing
 * - Project road event sections
 * - Pending road events approval workflow
 *
 * Handles:
 * - State management for sub events and their statuses
 * - Map context integration for preview
 * - CRUD operations (add, update, delete)
 * - Status tracking (unchanged, edited, deleted, new)
 * - Optional decision tracking (Accepted, Rejected, None) for approval workflows
 * - Data preparation for API submission
 */
export function useRoadSubEvents(
  options: UseRoadSubEventsOptions = {}
): UseRoadSubEventsReturn {
  const { initialSubEvents, enableDecisionTracking = false, onChange } = options

  // Core state
  const [roadSubEvents, setRoadSubEvents] = useState<RoadSubEventFormData[]>([])
  const [subEventStatuses, setSubEventStatuses] = useState<
    Map<string, SubEventFormStatus>
  >(new Map())
  const [subEventDecisions, setSubEventDecisions] = useState<
    Map<string, SubEventDecision>
  >(new Map())

  // Initialize from initial values
  useEffect(() => {
    if (initialSubEvents) {
      setRoadSubEvents(initialSubEvents)

      // Initialize statuses as unchanged
      const initialStatuses = new Map<string, SubEventFormStatus>()
      initialSubEvents.forEach((subEvent, idx) => {
        initialStatuses.set(
          getSubEventFormId(subEvent, idx),
          SubEventFormStatus.unchanged
        )
      })
      setSubEventStatuses(initialStatuses)

      // Initialize decisions as None if decision tracking is enabled
      if (enableDecisionTracking) {
        const initialDecisions = new Map<string, SubEventDecision>()
        initialSubEvents.forEach((subEvent, idx) => {
          initialDecisions.set(
            getSubEventFormId(subEvent, idx),
            SubEventDecision.None
          )
        })
        setSubEventDecisions(initialDecisions)
      }
    }
  }, [initialSubEvents, enableDecisionTracking])

  // Notify parent of changes
  useEffect(() => {
    if (onChange) {
      onChange(roadSubEvents)
    }
  }, [roadSubEvents, onChange])

  // Update a specific sub event by key
  const handleUpdate = useCallback(
    (subEventKey: string, updatedSubEvent: RoadSubEventFormData) => {
      setRoadSubEvents((prev) =>
        prev.map((se, idx) =>
          getSubEventFormId(se, idx) === subEventKey ? updatedSubEvent : se
        )
      )
    },
    []
  )

  // Handle status change (for form tracking: unchanged, edited, deleted)
  const handleStatusChange = useCallback(
    (
      subEventKey: string,
      status: SubEventFormStatus,
      updatedData?: RoadSubEventFormData
    ) => {
      // Update status map
      setSubEventStatuses((prev) => new Map(prev).set(subEventKey, status))

      // If deleting a temporary sub-event, remove it completely
      if (
        status === SubEventFormStatus.deleted &&
        isTemporarySubEventFormId(subEventKey)
      ) {
        setRoadSubEvents((prev) => {
          const filteredSubEvents = prev.filter(
            (se, idx) => getSubEventFormId(se, idx) !== subEventKey
          )
          // Remove status entry for deleted temporary sub-event
          setSubEventStatuses((prevStatuses) => {
            const newStatuses = new Map(prevStatuses)
            newStatuses.delete(subEventKey)
            return newStatuses
          })
          return filteredSubEvents
        })
        return
      }

      // If data provided, update it
      if (updatedData) {
        handleUpdate(subEventKey, updatedData)
      }
    },
    [handleUpdate]
  )

  // Handle decision change (for approval tracking: Accepted, Rejected)
  const handleDecision = useCallback(
    (
      subEventKey: string,
      decision: SubEventDecision,
      updatedData?: RoadSubEventFormData
    ) => {
      if (!enableDecisionTracking) {
        console.warn("Decision tracking is not enabled")
        return
      }

      // Update decision map
      setSubEventDecisions((prev) => new Map(prev).set(subEventKey, decision))

      // If data provided, update it
      if (updatedData) {
        handleUpdate(subEventKey, updatedData)
      }
    },
    [enableDecisionTracking, handleUpdate]
  )

  // Add a new sub event
  const handleAdd = useCallback(
    (routeDefaults?: RouteDefaults) => {
      const newSubEvent = createNewSubEventDraft(routeDefaults)
      const newSubEventKey = getSubEventFormId(
        newSubEvent,
        roadSubEvents.length
      )
      // Assign temporary string ID for tracking during form editing
      newSubEvent.id = newSubEventKey

      // Cast to RoadSubEventFormData for state - the string ID will be stripped
      // before API submission in prepareRoadSubEventsForSubmission
      setRoadSubEvents((prev) => [...prev, newSubEvent as RoadSubEventFormData])

      // Set initial status as new
      setSubEventStatuses((prev) =>
        new Map(prev).set(newSubEventKey, SubEventFormStatus.unchanged)
      )

      // Set initial decision as None if decision tracking is enabled
      if (enableDecisionTracking) {
        setSubEventDecisions((prev) =>
          new Map(prev).set(newSubEventKey, SubEventDecision.None)
        )
      }
    },
    [roadSubEvents.length, enableDecisionTracking]
  )

  // Prepare sub events for API submission
  const prepareForSubmission = useCallback(() => {
    return prepareRoadSubEventsForSubmission(roadSubEvents, subEventStatuses)
  }, [roadSubEvents, subEventStatuses])

  // Validate that all sub events have decisions (for approval workflow)
  const validateDecisions = useCallback((): string | true => {
    if (!enableDecisionTracking) {
      return true
    }

    const totalSubEvents = roadSubEvents.length

    if (totalSubEvents === 0) {
      return true
    }

    const decidedSubEvents = roadSubEvents.filter((subEvent, index) => {
      const key = getSubEventFormId(subEvent, index)
      const decision = subEventDecisions.get(key)
      return (
        decision === SubEventDecision.Accepted ||
        decision === SubEventDecision.Rejected
      )
    }).length

    if (decidedSubEvents === totalSubEvents) {
      return true
    }

    return `Please review all ${totalSubEvents} road sub event${totalSubEvents > 1 ? "s" : ""} and mark each as accepted or rejected (${decidedSubEvents}/${totalSubEvents} reviewed)`
  }, [enableDecisionTracking, roadSubEvents, subEventDecisions])

  return {
    roadSubEvents,
    subEventStatuses,
    subEventDecisions: enableDecisionTracking ? subEventDecisions : null,
    handleAdd,
    handleUpdate,
    handleStatusChange,
    handleDecision: enableDecisionTracking ? handleDecision : null,
    prepareForSubmission,
    validateDecisions: enableDecisionTracking ? validateDecisions : null,
  }
}
