import { useCallback, useMemo } from "react"
import type { PendingRoadEventDto } from "@client-api"
import { useApi } from "../useApi"
import { useRemoteData } from "../useRemoteData"
import { PendingRoadEventSortOption } from "./usePendingRoadEventQueryParams"

export type PendingRoadEventListItem = PendingRoadEventDto | null

interface UsePendingRoadEventsQueryOptions {
  searchQuery?: string
  sortBy?: PendingRoadEventSortOption
  statuses?: string[]
  workZoneTypes?: string[]
  workTypes?: string[]
  updateSourceTypes?: string[]
  enabled?: boolean
}

/**
 * Query hook for fetching pending road events with client-side filtering and sorting.
 *
 * @param options - Filter, sort, and query options
 * @returns Pending road event data with loading/error state
 */
export function usePendingRoadEventsQuery(
  options: UsePendingRoadEventsQueryOptions = {}
) {
  const {
    searchQuery = "",
    sortBy = "name",
    statuses = [],
    workZoneTypes = [],
    workTypes = [],
    updateSourceTypes = [],
    enabled = true,
  } = options

  const { roadEventApi } = useApi()

  const fetcher = useCallback(
    async (signal: AbortSignal): Promise<PendingRoadEventListItem[]> => {
      const response = await roadEventApi.getPendingRoadEvents(
        { pageable: { page: 0, size: 1000 } },
        { signal }
      )
      return response.content || []
    },
    [roadEventApi]
  )

  const {
    data: allEvents,
    loading,
    error,
    refetch,
  } = useRemoteData(fetcher, {
    enabled,
  })

  const filteredAndSortedEvents = useMemo(() => {
    if (!allEvents) return []

    let events = [...allEvents]

    if (searchQuery.trim()) {
      const query = searchQuery.toLowerCase().trim()
      events = events.filter((event) => {
        const pending = event?.pending
        if (!pending) return false
        return (
          pending.name?.toLowerCase().includes(query) ||
          pending.description?.toLowerCase().includes(query)
        )
      })
    }

    if (statuses.length > 0) {
      events = events.filter((event) => {
        const pending = event?.pending
        if (!pending) return false
        return pending.status && statuses.includes(pending.status)
      })
    }

    if (workZoneTypes.length > 0) {
      events = events.filter((event) => {
        const pending = event?.pending
        if (!pending) return false
        return (
          pending.workZoneType && workZoneTypes.includes(pending.workZoneType)
        )
      })
    }

    if (workTypes.length > 0) {
      events = events.filter((event) => {
        const pending = event?.pending
        if (!pending?.workTypes) return false
        return pending.workTypes.some(
          (wt) => wt.code && workTypes.includes(wt.code)
        )
      })
    }

    if (updateSourceTypes.length > 0) {
      events = events.filter((event) => {
        const source = event?.source
        if (!source) return false
        return (
          source.sourceType && updateSourceTypes.includes(source.sourceType)
        )
      })
    }

    events.sort((a, b) => {
      const pendingA = a?.pending
      const pendingB = b?.pending
      if (!pendingA || !pendingB) return 0

      let compareResult = 0

      switch (sortBy) {
        case "name":
          compareResult = (pendingA.name || "").localeCompare(
            pendingB.name || ""
          )
          break
        case "lastUpdated":
          compareResult =
            (pendingA.lastUpdatedAt?.getTime() || 0) -
            (pendingB.lastUpdatedAt?.getTime() || 0)
          break
        case "startDate":
          compareResult =
            (pendingA.startDate?.getTime() || 0) -
            (pendingB.startDate?.getTime() || 0)
          break
        case "endDate":
          compareResult =
            (pendingA.endDate?.getTime() || 0) -
            (pendingB.endDate?.getTime() || 0)
          break
      }

      return compareResult
    })

    return events
  }, [
    allEvents,
    searchQuery,
    statuses,
    workZoneTypes,
    workTypes,
    updateSourceTypes,
    sortBy,
  ])

  return {
    pendingRoadEvents: filteredAndSortedEvents,
    totalCount: filteredAndSortedEvents.length,
    loading,
    error,
    refetch,
  }
}
