import { useCallback } from "react"
import { useApi } from "./useApi"
import { useRemoteData } from "./useRemoteData"

export const useLiveMapFeed = () => {
  const { roadEventApi } = useApi()

  const fetcher = useCallback(
    (signal: AbortSignal) =>
      roadEventApi.listRoadEventsFor511LiveMap({}, { signal }),
    [roadEventApi]
  )

  const { data, loading, error, refetch } = useRemoteData(fetcher)

  return {
    features: data?.features ?? [],
    loading,
    error,
    refresh: refetch,
  }
}
