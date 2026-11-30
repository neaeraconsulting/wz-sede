import { useCallback, useMemo } from "react"
import type { Pageable, RoadEventPutDto } from "@client-api"
import { useRemoteData } from "./useRemoteData"
import { useApi } from "./useApi"

interface UsePendingRoadEventsOptions {
  page?: number
  size?: number
  enabled?: boolean
}

/**
 * Hook to fetch pending road events with pagination
 */
export function usePendingRoadEvents(
  options: UsePendingRoadEventsOptions = {}
) {
  const { roadEventApi } = useApi()

  const { page = 0, size = 15, enabled = true } = options

  // Create pageable object
  const pageable = useMemo<Pageable>(
    () => ({
      page,
      size,
      sort: [],
    }),
    [page, size]
  )

  // Fetcher function
  const fetcher = useCallback(
    async (signal: AbortSignal) => {
      const response = await roadEventApi.getPendingRoadEvents(
        {
          pageable,
        },
        { signal }
      )

      return {
        pendingRoadEvents: response?.content ?? [],
        totalElements: response?.page?.totalElements ?? 0,
        totalPages: response?.page?.totalPages ?? 0,
        currentPage: response?.page?.number ?? 0,
        pageSize: response?.page?.size ?? size,
      }
    },
    [roadEventApi, pageable, size]
  )

  const { data, loading, error, refetch } = useRemoteData(fetcher, {
    enabled,
  })

  // Reject a pending road event
  const rejectPendingRoadEvent = useCallback(
    async (pendingRequestId: string) => {
      try {
        await roadEventApi.rejectPendingRoadEvent({ pendingRequestId })
        refetch()
        return { success: true }
      } catch (error) {
        return {
          success: false,
          error: error instanceof Error ? error.message : "Failed to reject",
        }
      }
    },
    [roadEventApi, refetch]
  )

  // Approve a pending road event
  const approvePendingRoadEvent = useCallback(
    async (pendingRequestId: string, roadEventPutDto: RoadEventPutDto) => {
      try {
        await roadEventApi.approvePendingRoadEvent({
          pendingRequestId,
          roadEventPutDto,
        })
        return { success: true }
      } catch (error) {
        return {
          success: false,
          error: error instanceof Error ? error.message : "Failed to approve",
        }
      }
    },
    [roadEventApi]
  )

  return {
    pendingRoadEvents: data?.pendingRoadEvents ?? [],
    totalElements: data?.totalElements ?? 0,
    totalPages: data?.totalPages ?? 0,
    currentPage: data?.currentPage ?? 0,
    pageSize: data?.pageSize ?? size,
    loading,
    error,
    refetch,
    rejectPendingRoadEvent,
    approvePendingRoadEvent,
  }
}
