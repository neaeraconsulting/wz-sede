import { useCallback, useMemo } from "react"
import type { FieldDeviceDto } from "@client-api"
import { useDebounce } from "../useDebounce"
import { useRemoteData } from "../useRemoteData"
import { useApi } from "../useApi"
import type { ComboBoxOption } from "../../components/shared/forms/combo-box/types"
import { enumToTitleCase } from "../../utils/textFormatting"

interface UseFieldDevicesOptions {
  term?: string
  size?: number
  debounceMs?: number
  enabled?: boolean
}

/**
 * Hook to search unassigned field devices from the API and return them as ComboBox options.
 * Designed for use in lookup comboboxes.
 */
export function useFieldDevices(options: UseFieldDevicesOptions = {}) {
  const { fieldDeviceApi } = useApi()

  const { term = "", size = 20, debounceMs = 300, enabled = true } = options

  const [debouncedTerm, isDebouncing] = useDebounce(term.trim(), debounceMs)

  const pageable = useMemo(() => ({ page: 0, size, sort: ["name"] }), [size])

  const fetcher = useCallback(
    async (signal: AbortSignal): Promise<FieldDeviceDto[]> => {
      const response = await fieldDeviceApi.listUnassignedFieldDevices(
        { pageable },
        { signal }
      )
      return response?.content ?? []
    },
    [fieldDeviceApi, pageable]
  )

  const { data, loading, error, refetch } = useRemoteData(fetcher, { enabled })

  const filteredDevices = useMemo(() => {
    if (!data) return []
    if (!debouncedTerm) return data

    const query = debouncedTerm.toLowerCase()
    return data.filter(
      (d) =>
        d.name?.toLowerCase().includes(query) ||
        d.serialNumber?.toLowerCase().includes(query) ||
        d.model?.toLowerCase().includes(query)
    )
  }, [data, debouncedTerm])

  const options_: ComboBoxOption<string>[] = useMemo(
    () =>
      filteredDevices
        .filter((d): d is FieldDeviceDto & { id: string } => d.id != null)
        .map((d) => ({
          value: d.id,
          label: d.name ?? "Unnamed Device",
          subLabels: [
            ...(d.type
              ? [{ key: "Type", value: enumToTitleCase(d.type) }]
              : []),
            ...(d.serialNumber
              ? [{ key: "Serial", value: d.serialNumber }]
              : []),
          ],
        })),
    [filteredDevices]
  )

  return {
    options: options_,
    fieldDevices: data ?? [],
    loading: loading || isDebouncing,
    error,
    refetch,
  }
}
