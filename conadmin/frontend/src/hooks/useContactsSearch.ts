import { useCallback, useMemo } from "react"
import type { ContactGetDto, Pageable } from "@client-api"
import { useDebounce } from "./useDebounce"
import { useRemoteData } from "./useRemoteData"
import { useApi } from "./useApi"

interface UseContactsSearchOptions {
  query?: string
  size?: number
  debounceMs?: number
}

/**
 * Hook to search contacts from the API
 */
export function useContactsSearch(options: UseContactsSearchOptions = {}) {
  const { contactApi } = useApi()

  const { size = 50, debounceMs = 300, query } = options

  // Debounce the search query
  const [debouncedQuery] = useDebounce(query?.trim() || "", debounceMs)

  // Create pageable object
  const pageable = useMemo<Pageable>(
    () => ({
      page: 0,
      size,
      sort: ["lastName", "firstName"],
    }),
    [size]
  )

  // fetcher function using server-side search
  const fetcher = useCallback(async (): Promise<ContactGetDto[]> => {
    const response = await contactApi.listContacts({
      pageable,
      term: debouncedQuery,
    })

    return response?.content ?? []
  }, [contactApi, pageable, debouncedQuery])
  const { data, loading, error, refetch } =
    useRemoteData<ContactGetDto[]>(fetcher)

  return {
    contacts: data ?? [],
    loading,
    error,
    refetch,
  }
}
