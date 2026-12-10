import { useCallback, useEffect, useRef, useState } from "react"
import { useRoadSubEventContext } from "../context/RoadSubEventContext"
import type { RoadEventPutDto as RoadEventFormData } from "@client-api"

interface UseRoadEventFormOptions {
  roadEvent?: RoadEventFormData
  onSuccess?: () => void
}

export const useRoadEventForm = (options?: UseRoadEventFormOptions) => {
  const roadEvent = options?.roadEvent
  const { getFormState, clearEvents, setInitialEvents } =
    useRoadSubEventContext()

  // Clear contexts when roadEvent changes and on unmount
  useEffect(() => {
    clearEvents()
    return () => {
      clearEvents()
    }
  }, [roadEvent?.id, clearEvents])

  // Initialize road sub events from roadSubEventAssignments
  useEffect(() => {
    // Always set initial events, even if empty
    if (!roadEvent) return
    const roadSubEvents = roadEvent.roadSubEvents ?? []
    setInitialEvents(roadSubEvents)
  }, [roadEvent, setInitialEvents])

  const buildUpdateFormData = useCallback(
    (base: RoadEventFormData): RoadEventFormData => {
      const rse = getFormState()

      return { ...base, roadSubEvents: rse }
    },
    [getFormState]
  )

  const [submitError, setSubmitError] = useState<Error | null>(null)
  const [isSubmitting, setIsSubmitting] = useState(false)

  // Guard to prevent duplicate submits
  const inFlight = useRef(false)

  const handleSubmit = useCallback(
    async (data: RoadEventFormData) => {
      if (inFlight.current) return
      inFlight.current = true
      setIsSubmitting(true)
      setSubmitError(null)

      try {
        const payload = buildUpdateFormData(data)
        console.log("Submitting road event with road sub events:", payload)

        // TODO: Replace with actual API call when backend is ready
        // await api.updateRoadEvent({ roadEventUpdateDto: payload })

        options?.onSuccess?.()
      } catch (e) {
        if (e instanceof Error) {
          setSubmitError(e)
        } else {
          setSubmitError(new Error("Unknown error"))
        }
      } finally {
        inFlight.current = false
        setIsSubmitting(false)
      }
    },
    [buildUpdateFormData, options]
  )

  return {
    submitError,
    isSubmitting,
    handleSubmit,
  }
}
