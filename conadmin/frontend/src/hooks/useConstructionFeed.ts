import { useCallback } from "react"
import { useApi } from "./useApi"
import { useRemoteData } from "./useRemoteData"

export const useConstructionFeed = () => {
  const { roadEventApi } = useApi()

  const fetcher = useCallback(
    (signal: AbortSignal) =>
      roadEventApi.listRoadEventsForConstructionFeed({ signal }),
    [roadEventApi]
  )

  const { data, loading, error, refetch } = useRemoteData(fetcher)

  return {
    items: data?.construction ?? [],
    delayCodes: data?.delayCodes ?? {},
    surfaceCodeDescriptions: data?.surfaceCodeDescriptions ?? {},
    loading,
    error,
    refresh: refetch,
  }
}
