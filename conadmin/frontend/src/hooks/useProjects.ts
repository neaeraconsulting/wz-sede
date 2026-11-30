import { useCallback, useMemo } from "react"
import type { Pageable } from "@client-api"
import { useDebounce } from "./useDebounce"
import { useRemoteData } from "./useRemoteData"
import { useApi } from "./useApi"

export type ProjectSortOption =
  | "name"
  | "lastUpdated"
  | "startDate"
  | "completionDate"

interface UseProjectsOptions {
  searchQuery?: string
  sortBy?: ProjectSortOption
  page?: number
  size?: number
  debounceMs?: number
  enabled?: boolean
  withoutRoadEvent?: boolean
  districtIds?: number[]
  statuses?: string[]
  workZoneTypes?: string[]
}

/**
 * Hook to fetch projects with search, sort, and pagination
 */
export function useProjects(options: UseProjectsOptions = {}) {
  const { projectApi } = useApi()

  // Memoize options extraction to prevent unnecessary re-renders
  const {
    searchQuery,
    sortBy,
    page,
    size,
    debounceMs,
    enabled,
    withoutRoadEvent,
    districtIds,
    statuses,
    workZoneTypes,
  } = useMemo(
    () => ({
      searchQuery: options.searchQuery ?? "",
      sortBy: options.sortBy ?? ("name" as ProjectSortOption),
      page: options.page ?? 0,
      size: options.size ?? 15,
      debounceMs: options.debounceMs ?? 300,
      enabled: options.enabled ?? true,
      withoutRoadEvent: options.withoutRoadEvent,
      districtIds: options.districtIds ?? [],
      statuses: options.statuses ?? [],
      workZoneTypes: options.workZoneTypes ?? [],
    }),
    [
      options.searchQuery,
      options.sortBy,
      options.page,
      options.size,
      options.debounceMs,
      options.enabled,
      options.withoutRoadEvent,
      options.districtIds,
      options.statuses,
      options.workZoneTypes,
    ]
  )

  // Debounce the search query
  const [debouncedQuery] = useDebounce(searchQuery?.trim() || "", debounceMs)

  // Debounce the filters
  const [debouncedDistrictIds] = useDebounce(districtIds, debounceMs)
  // Map full status names to abbreviations for API
  const mappedStatuses = useMemo(() => {
    return statuses.map((status) => {
      switch (status) {
        case "ACTIVE":
          return "A"
        case "SUSPENDED":
          return "S"
        default:
          return status
      }
    })
  }, [statuses])

  const [debouncedStatuses] = useDebounce(mappedStatuses, debounceMs)
  const [debouncedWorkZoneTypes] = useDebounce(workZoneTypes, debounceMs)

  // Create sort array based on sortBy option
  const sortArray = useMemo(() => {
    switch (sortBy) {
      case "name":
        return ["name"]
      case "lastUpdated":
        return ["lastUpdated,desc"]
      case "startDate":
        return ["startDate"]
      case "completionDate":
        return ["completionDate"]
      default:
        return ["name"]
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
      const response = await projectApi.listProjects(
        {
          pageable,
          search: debouncedQuery || undefined,
          withoutRoadEvent,
          districtIds:
            debouncedDistrictIds.length > 0 ? debouncedDistrictIds : undefined,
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
        projects: response?.content ?? [],
        totalElements: response?.page?.totalElements ?? 0,
        totalPages: response?.page?.totalPages ?? 0,
        currentPage: response?.page?.number ?? 0,
        pageSize: response?.page?.size ?? size,
      }
    },
    [
      projectApi,
      pageable,
      debouncedQuery,
      size,
      withoutRoadEvent,
      debouncedDistrictIds,
      debouncedStatuses,
      debouncedWorkZoneTypes,
    ]
  )

  const { data, loading, error, refetch } = useRemoteData(fetcher, {
    enabled,
  })

  const deleteProject = useCallback(
    async (id: number) => {
      await projectApi.deleteProject({ id })
      refetch()
    },
    [projectApi, refetch]
  )

  return {
    projects: data?.projects ?? [],
    totalElements: data?.totalElements ?? 0,
    totalPages: data?.totalPages ?? 0,
    currentPage: data?.currentPage ?? 0,
    pageSize: data?.pageSize ?? size,
    loading,
    error,
    refetch,
    deleteProject,
  }
}
