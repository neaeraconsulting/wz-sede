import { createContext, useContext } from "react"
import type { RoadEventGetDto as RoadEvent } from "@client-api"
import type { RoadEventSortOption } from "../hooks/useRoadEvents"

export type RoadEventsContextValue = {
  roadEvents: RoadEvent[]
  isLoading: boolean
  error: string | null
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
  searchQuery: string
  sortBy: RoadEventSortOption
  highlightedRoadEventId: number | null
  statuses: string[]
  workZoneTypes: string[]
  setSearchQuery: (query: string) => void
  setSortBy: (sort: RoadEventSortOption) => void
  setPage: (page: number) => void
  setPageSize: (size: number) => void
  setHighlightedRoadEventId: (id: number | null) => void
  setStatuses: (statuses: string[]) => void
  setWorkZoneTypes: (workZoneTypes: string[]) => void
  reload: () => void
  deleteRoadEvent: (id: number) => Promise<void>
}

export const RoadEventsContext = createContext<
  RoadEventsContextValue | undefined
>(undefined)

export function useRoadEventsContext(): RoadEventsContextValue {
  const ctx = useContext(RoadEventsContext)
  if (!ctx) {
    throw new Error(
      "useRoadEventsContext must be used within a <RoadEventsProvider>"
    )
  }
  return ctx
}
