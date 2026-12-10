import { useState, ReactNode } from "react"
import { usePendingRoadEvents } from "../hooks/usePendingRoadEvents"
import {
  PendingRoadEventsContext,
  PendingRoadEventsContextValue,
} from "../context/PendingRoadEventsContext"

interface Props {
  children: ReactNode
}

export const PendingRoadEventsProvider = ({ children }: Props) => {
  const [page, setPage] = useState(0)
  const [highlightedPendingRoadEventId, setHighlightedPendingRoadEventId] =
    useState<number | null>(null)

  const {
    pendingRoadEvents,
    totalElements,
    totalPages,
    currentPage,
    pageSize,
    loading,
    error,
    refetch,
    rejectPendingRoadEvent,
    approvePendingRoadEvent,
  } = usePendingRoadEvents({
    page,
    size: 10,
  })

  const value: PendingRoadEventsContextValue = {
    pendingRoadEvents,
    isLoading: loading,
    error: error?.message || null,
    totalElements,
    totalPages,
    currentPage,
    pageSize,
    highlightedPendingRoadEventId,
    setPage,
    setHighlightedPendingRoadEventId,
    reload: refetch,
    rejectPendingRoadEvent,
    approvePendingRoadEvent,
  }

  return (
    <PendingRoadEventsContext.Provider value={value}>
      {children}
    </PendingRoadEventsContext.Provider>
  )
}
