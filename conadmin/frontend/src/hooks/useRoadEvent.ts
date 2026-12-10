import { useCallback } from "react"
import type { RoadEventPutDto } from "@client-api"
import { useRemoteData } from "./useRemoteData"
import { useApi } from "./useApi"

interface UseRoadEventOptions {
  roadEventId?: number
  enabled?: boolean
}

/**
 * Hook to fetch a single road event by ID with its associated road sub-events
 */
export function useRoadEvent(options: UseRoadEventOptions = {}) {
  const { roadEventApi } = useApi()

  const { roadEventId, enabled = true } = options

  // Fetcher function
  const fetcher = useCallback(
    async (signal: AbortSignal) => {
      if (!roadEventId) {
        throw new Error("Road event ID is required")
      }

      return await roadEventApi.getRoadEventById(
        { id: roadEventId },
        { signal }
      )
    },
    [roadEventApi, roadEventId]
  )

  const { data, loading, error, refetch } = useRemoteData(fetcher, {
    enabled: enabled && !!roadEventId,
  })

  const updateRoadEvent = useCallback(
    async (roadEventPutDto: RoadEventPutDto) => {
      const result = await roadEventApi.updateRoadEvent({ roadEventPutDto })
      return result
    },
    [roadEventApi]
  )

  const assignToProject = useCallback(
    async (roadEventId: number, projectId: number) => {
      await roadEventApi.assignToProject({ roadEventId, projectId })
    },
    [roadEventApi]
  )

  const unassignFromProject = useCallback(
    async (roadEventId: number) => {
      await roadEventApi.unassignFromProject({ roadEventId })
    },
    [roadEventApi]
  )

  return {
    roadEvent: data,
    loading,
    error,
    refetch,
    updateRoadEvent,
    assignToProject,
    unassignFromProject,
  }
}
