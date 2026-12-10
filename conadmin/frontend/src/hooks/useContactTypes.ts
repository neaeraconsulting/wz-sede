import { useCallback } from "react"
import type { ContactTypeDto } from "@client-api"
import { useRemoteData } from "./useRemoteData"
import { useApi } from "./useApi"

/**
 * Hook to fetch available contact types from the API
 */
export function useContactTypes() {
  const { contactApi } = useApi()

  // Stable fetcher function
  const fetcher = useCallback(
    async (signal: AbortSignal): Promise<ContactTypeDto[]> => {
      const response = await contactApi.listContactTypes({ signal })
      return response
    },
    [contactApi]
  )

  // Use the remote data hook to fetch contact types
  const { data, loading, error, refetch } =
    useRemoteData<ContactTypeDto[]>(fetcher)

  return {
    contactTypes: data ?? [],
    loading,
    error,
    refetch,
  }
}
