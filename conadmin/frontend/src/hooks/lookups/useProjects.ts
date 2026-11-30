import { useCallback, useMemo } from "react"
import type { Pageable, ProjectGetDto } from "@client-api"
import { useDebounce } from "../useDebounce"
import { useRemoteData } from "../useRemoteData"
import { useApi } from "../useApi"
import type { ComboBoxOption } from "../../components/shared/forms/combo-box/types"

interface UseProjectsLookupOptions {
  term?: string
  size?: number
  debounceMs?: number
  enabled?: boolean
}

/**
 * Hook to search projects from the API and return them as ComboBox options.
 * Designed for use in lookup comboboxes.
 */
export function useProjects(options: UseProjectsLookupOptions = {}) {
  const { projectApi } = useApi()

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
    async (signal: AbortSignal): Promise<ProjectGetDto[]> => {
      const response = await projectApi.listProjects(
        {
          pageable,
          search: debouncedTerm || undefined,
        },
        { signal }
      )

      return response?.content ?? []
    },
    [projectApi, pageable, debouncedTerm]
  )

  const { data, loading, error, refetch } = useRemoteData(fetcher, { enabled })

  const options_: ComboBoxOption<number>[] = useMemo(() => {
    if (!data) return []

    return data
      .filter(
        (project): project is ProjectGetDto & { id: number } =>
          project.id != null
      )
      .map((project) => ({
        value: project.id,
        label: project.name ?? "Unnamed Project",
        subLabels: [
          ...(project.number ? [{ key: "Number", value: project.number }] : []),
          ...(project.status ? [{ key: "Status", value: project.status }] : []),
        ],
      }))
  }, [data])

  return {
    options: options_,
    projects: data ?? [],
    loading: loading || isDebouncing,
    error,
    refetch,
  }
}
