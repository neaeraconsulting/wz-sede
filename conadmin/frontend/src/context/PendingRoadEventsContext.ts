import { createContext, useContext } from "react"
import type {
  PendingRoadEventDto as PendingRoadEvent,
  RoadEventPutDto,
} from "@client-api"

export type PendingRoadEventsContextValue = {
  pendingRoadEvents: Array<PendingRoadEvent | null>
  isLoading: boolean
  error: string | null
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
  highlightedPendingRoadEventId: number | null
  setPage: (page: number) => void
  setHighlightedPendingRoadEventId: (id: number | null) => void
  reload: () => void
  rejectPendingRoadEvent: (
    pendingRequestId: string
  ) => Promise<{ success: boolean; error?: string }>
  approvePendingRoadEvent: (
    pendingRequestId: string,
    roadEventPutDto: RoadEventPutDto
  ) => Promise<{ success: boolean; error?: string }>
}

export const PendingRoadEventsContext = createContext<
  PendingRoadEventsContextValue | undefined
>(undefined)

export function usePendingRoadEventsContext(): PendingRoadEventsContextValue {
  const ctx = useContext(PendingRoadEventsContext)
  if (!ctx) {
    throw new Error(
      "usePendingRoadEventsContext must be used within a <PendingRoadEventsProvider>"
    )
  }
  return ctx
}
