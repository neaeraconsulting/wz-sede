import { useCallback, useMemo } from "react"
import type { ContractorGetDto, Pageable } from "@client-api"
import { useDebounce } from "./useDebounce"
import { useRemoteData } from "./useRemoteData"
import { useApi } from "./useApi"

interface UseContractorsSearchOptions {
  query?: string
  size?: number
  debounceMs?: number
}

/**
 * Hook to search contractors from the API
 */
export function useContractorsSearch(
  options: UseContractorsSearchOptions = {}
) {
  const { contractorApi } = useApi()

  const { size = 50, debounceMs = 300, query } = options

  // Debounce the search query
  const [debouncedQuery] = useDebounce(query?.trim() || "", debounceMs)

  // Create pageable object
  const pageable = useMemo<Pageable>(
    () => ({
      page: 0,
      size,
      sort: ["name"],
    }),
    [size]
  )

  // fetcher function using server-side search
  const fetcher = useCallback(async (): Promise<ContractorGetDto[]> => {
    const response = await contractorApi.listContractors({
      pageable,
      name: debouncedQuery,
    })

    return response?.content ?? []
  }, [contractorApi, pageable, debouncedQuery])

  const { data, loading, error, refetch } =
    useRemoteData<ContractorGetDto[]>(fetcher)

  return {
    contractors: data ?? [],
    loading,
    error,
    refetch,
  }
}
