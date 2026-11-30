import { createContext, useContext } from "react"
import type { RoadSubEventPutDto as RoadSubEvent } from "@client-api"

export interface TrackedEvent {
  event: RoadSubEvent
  isEdited: boolean
  tempId?: string
}

export interface RoadSubEventState {
  events: Map<string | number, TrackedEvent>
  deletedEvents: Map<string | number, TrackedEvent>
}

export interface RoadSubEventActions {
  addEvent: (eventData: Partial<RoadSubEvent>) => string
  updateEvent: (
    eventId: string | number,
    updates: Partial<RoadSubEvent>
  ) => void
  deleteEvent: (eventId: string | number) => void
  undoDeleteEvent: (eventId: string | number) => void
  getAllEvents: () => RoadSubEvent[]
  getFormState: () => RoadSubEvent[]
  clearEvents: () => void
  setInitialEvents: (events: RoadSubEvent[]) => void
}

export interface RoadSubEventContextValue
  extends RoadSubEventState,
    RoadSubEventActions {}

export const RoadSubEventContext = createContext<
  RoadSubEventContextValue | undefined
>(undefined)

export function useRoadSubEventContext(): RoadSubEventContextValue {
  const ctx = useContext(RoadSubEventContext)
  if (!ctx) {
    throw new Error(
      "useRoadSubEventContext must be used within a <RoadSubEventProvider>"
    )
  }
  return ctx
}
