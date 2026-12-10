import { useCallback, useMemo } from "react"
import type { Pageable } from "@client-api"
import { useDebounce } from "./useDebounce"
import { useRemoteData } from "./useRemoteData"
import { useApi } from "./useApi"

export type RoadEventSortOption =
  | "name"
  | "lastUpdated"
  | "startDate"
  | "endDate"
  | "status"

interface UseRoadEventsOptions {
  searchQuery?: string
  sortBy?: RoadEventSortOption
  page?: number
  size?: number
  debounceMs?: number
  enabled?: boolean
  statuses?: string[]
  workZoneTypes?: string[]
}

/**
 * Hook to fetch road events with search, sort, and pagination
 */
export function useRoadEvents(options: UseRoadEventsOptions = {}) {
  const { roadEventApi } = useApi()

  const {
    searchQuery,
    sortBy = "name",
    page = 0,
    size = 15,
    debounceMs = 300,
    enabled = true,
    statuses = [],
    workZoneTypes = [],
  } = options

  // Debounce the search query
  const [debouncedQuery] = useDebounce(searchQuery?.trim() || "", debounceMs)

  // Debounce the filters
  const [debouncedStatuses] = useDebounce(statuses, debounceMs)
  const [debouncedWorkZoneTypes] = useDebounce(workZoneTypes, debounceMs)

  // Create sort array based on sortBy option
  const sortArray = useMemo(() => {
    switch (sortBy) {
      case "name":
        return ["name"]
      case "lastUpdated":
        return ["lastUpdatedAt,desc"]
      case "startDate":
        return ["startDate"]
      case "endDate":
        return ["endDate"]
      case "status":
        return ["status"]
      default:
        return [""]
    }
  }, [sortBy])

  // Create pageable object
  const pageable = useMemo<Pageable>(
    () => ({
      page,
      size,
      sort: sortArray,
    }),
    [page, size, sortArray]
  )

  // Fetcher function
  const fetcher = useCallback(
    async (signal: AbortSignal) => {
      const response = await roadEventApi.listRoadEvents(
        {
          pageable,
          search: debouncedQuery || undefined,
          statuses:
            debouncedStatuses.length > 0 ? debouncedStatuses : undefined,
          workZoneTypes:
            debouncedWorkZoneTypes.length > 0
              ? debouncedWorkZoneTypes
              : undefined,
        },
        { signal }
      )

      return {
        roadEvents: response?.content ?? [],
        totalElements: response?.page?.totalElements ?? 0,
        totalPages: response?.page?.totalPages ?? 0,
        currentPage: response?.page?.number ?? 0,
        pageSize: response?.page?.size ?? size,
      }
    },
    [
      roadEventApi,
      pageable,
      debouncedQuery,
      size,
      debouncedStatuses,
      debouncedWorkZoneTypes,
    ]
  )

  const { data, loading, error, refetch } = useRemoteData(fetcher, {
    enabled,
  })

  const deleteRoadEvent = useCallback(
    async (id: number) => {
      await roadEventApi.deleteRoadEvent({ id })
      refetch()
    },
    [roadEventApi, refetch]
  )

  return {
    roadEvents: data?.roadEvents ?? [],
    totalElements: data?.totalElements ?? 0,
    totalPages: data?.totalPages ?? 0,
    currentPage: data?.currentPage ?? 0,
    pageSize: data?.pageSize ?? size,
    loading,
    error,
    refetch,
    deleteRoadEvent,
  }
}
