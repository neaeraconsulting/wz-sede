import { useCallback, useMemo } from "react"
import type { Pageable, TownGetDto } from "@client-api"
import { useDebounce } from "../useDebounce"
import { useRemoteData } from "../useRemoteData"
import { useApi } from "../useApi"
import type { ComboBoxOption } from "../../components/shared/forms/combo-box/types"

interface UseTownsOptions {
  term?: string
  size?: number
  debounceMs?: number
  enabled?: boolean
}

/**
 * Hook to search towns from the API and return them as ComboBox options.
 * Designed for use in lookup comboboxes.
 */
export function useTowns(options: UseTownsOptions = {}) {
  const { townApi } = useApi()

  const { term = "", size = 50, debounceMs = 300, enabled = true } = options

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
    async (signal: AbortSignal): Promise<TownGetDto[]> => {
      const response = await townApi.listTowns(
        {
          pageable,
          term: debouncedTerm || undefined,
        },
        { signal }
      )

      return response?.content ?? []
    },
    [townApi, pageable, debouncedTerm]
  )

  const { data, loading, error, refetch } = useRemoteData(fetcher, { enabled })

  const options_: ComboBoxOption<number>[] = useMemo(() => {
    if (!data) return []

    return data
      .filter((town): town is TownGetDto & { id: number } => town.id != null)
      .map((town) => ({
        value: town.id,
        label: town.name ?? "Unknown",
      }))
  }, [data])

  return {
    options: options_,
    towns: data ?? [],
    loading: loading || isDebouncing,
    error,
    refetch,
  }
}
