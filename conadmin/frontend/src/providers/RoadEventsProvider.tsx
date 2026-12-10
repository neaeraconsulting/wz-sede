import { useState, ReactNode } from "react"
import {
  RoadEventsContext,
  RoadEventsContextValue,
} from "../context/RoadEventsContext"
import { useRoadEvents, type RoadEventSortOption } from "../hooks/useRoadEvents"

interface Props {
  children: ReactNode
}

export const RoadEventsProvider = ({ children }: Props) => {
  const [searchQuery, setSearchQuery] = useState("")
  const [sortBy, setSortBy] = useState<RoadEventSortOption>("lastUpdated")
  const [page, setPage] = useState(0)
  const [pageSize, setPageSize] = useState(10)
  const [highlightedRoadEventId, setHighlightedRoadEventId] = useState<
    number | null
  >(null)
  const [statuses, setStatuses] = useState<string[]>([])
  const [workZoneTypes, setWorkZoneTypes] = useState<string[]>([])

  const {
    roadEvents,
    totalElements,
    totalPages,
    currentPage,
    pageSize: currentPageSize,
    loading,
    error,
    refetch,
    deleteRoadEvent,
  } = useRoadEvents({
    searchQuery,
    sortBy,
    page,
    size: pageSize,
    statuses,
    workZoneTypes,
  })

  const handlePageSizeChange = (size: number) => {
    setPageSize(size)
    setPage(0)
  }

  const value: RoadEventsContextValue = {
    roadEvents,
    isLoading: loading,
    error: error?.message || null,
    totalElements,
    totalPages,
    currentPage,
    pageSize: currentPageSize,
    searchQuery,
    sortBy,
    highlightedRoadEventId,
    statuses,
    workZoneTypes,
    setSearchQuery,
    setSortBy,
    setPage,
    setPageSize: handlePageSizeChange,
    setHighlightedRoadEventId,
    setStatuses,
    setWorkZoneTypes,
    reload: refetch,
    deleteRoadEvent,
  }

  return (
    <RoadEventsContext.Provider value={value}>
      {children}
    </RoadEventsContext.Provider>
  )
}
