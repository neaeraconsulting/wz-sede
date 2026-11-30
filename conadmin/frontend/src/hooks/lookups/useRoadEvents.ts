import { useCallback, useMemo } from "react"
import type { Pageable, RoadEventGetDto } from "@client-api"
import { useDebounce } from "../useDebounce"
import { useRemoteData } from "../useRemoteData"
import { useApi } from "../useApi"
import type { ComboBoxOption } from "../../components/shared/forms/combo-box/types"

interface UseRoadEventsOptions {
  term?: string
  size?: number
  debounceMs?: number
  enabled?: boolean
}

/**
 * Hook to search road events from the API and return them as ComboBox options.
 * Designed for use in lookup comboboxes.
 */
export function useRoadEvents(options: UseRoadEventsOptions = {}) {
  const { roadEventApi } = useApi()

  const { term = "", size = 20, debounceMs = 300, enabled = true } = options

  const [debouncedTerm, isDebouncing] = useDebounce(term.trim(), debounceMs)

  const pageable = useMemo<Pageable>(
    () => ({
      page: 0,
      size,
      sort: ["name"],
    }),
    [size]
  )

  const fetcher = useCallback(
    async (signal: AbortSignal): Promise<RoadEventGetDto[]> => {
      const response = await roadEventApi.listRoadEvents(
        {
          pageable,
          search: debouncedTerm || undefined,
        },
        { signal }
      )

      return response?.content ?? []
    },
    [roadEventApi, pageable, debouncedTerm]
  )

  const { data, loading, error, refetch } = useRemoteData(fetcher, { enabled })

  const options_: ComboBoxOption<number>[] = useMemo(() => {
    if (!data) return []

    return data
      .filter(
        (event): event is RoadEventGetDto & { id: number } => event.id != null
      )
      .map((event) => ({
        value: event.id,
        label: event.name ?? "Unnamed Road Event",
        subLabels: [
          ...(event.status ? [{ key: "Status", value: event.status }] : []),
          ...(event.startDate
            ? [{ key: "Start", value: event.startDate.toLocaleDateString() }]
            : []),
        ],
      }))
  }, [data])

  return {
    options: options_,
    roadEvents: data ?? [],
    loading: loading || isDebouncing,
    error,
    refetch,
  }
}
