import { useCallback, useMemo } from "react"
import { type FieldDeviceDto } from "@client-api"
import { useApi } from "../useApi"
import { useRemoteData } from "../useRemoteData"
import { FieldDeviceSortOption } from "./useFieldDeviceQueryParams"

interface UseFieldDevicesQueryOptions {
  searchQuery?: string
  sortBy?: FieldDeviceSortOption
  models?: string[]
  types?: string[]
  statuses?: string[]
  enabled?: boolean
}

/**
 * Query hook for fetching field devices with client-side filtering and sorting.
 *
 * @param options - Filter, sort, and query options
 * @returns Field device data with loading/error state
 */
export function useFieldDevicesQuery(
  options: UseFieldDevicesQueryOptions = {}
) {
  const {
    searchQuery = "",
    sortBy = "name",
    models = [],
    types = [],
    statuses = [],
    enabled = true,
  } = options

  const { fieldDeviceApi } = useApi()

  // Fetch all unassigned field devices (server doesn't support pagination with filters)
  const fetcher = useCallback(
    async (signal: AbortSignal): Promise<FieldDeviceDto[]> => {
      const response = await fieldDeviceApi.listUnassignedFieldDevices(
        { pageable: { page: 0, size: 1000 } },
        { signal }
      )
      return response.content || []
    },
    [fieldDeviceApi]
  )

  const {
    data: allDevices,
    loading,
    error,
    refetch,
  } = useRemoteData(fetcher, {
    enabled,
  })

  // Client-side filtering and sorting
  const filteredAndSortedDevices = useMemo(() => {
    if (!allDevices) return []

    let devices = [...allDevices]

    if (searchQuery.trim()) {
      const query = searchQuery.toLowerCase().trim()
      devices = devices.filter(
        (device) =>
          device.name?.toLowerCase().includes(query) ||
          device.model?.toLowerCase().includes(query) ||
          device.serialNumber?.toLowerCase().includes(query)
      )
    }

    if (models.length > 0) {
      devices = devices.filter(
        (device) => device.model && models.includes(device.model)
      )
    }

    if (types.length > 0) {
      devices = devices.filter(
        (device) => device.type && types.includes(device.type)
      )
    }

    if (statuses.length > 0) {
      devices = devices.filter(
        (device) => device.status && statuses.includes(device.status)
      )
    }

    devices.sort((a, b) => {
      let compareResult = 0

      switch (sortBy) {
        case "name":
          compareResult = (a.name || "").localeCompare(b.name || "")
          break
        case "lastUpdated":
          compareResult =
            (a.lastUpdatedAt?.getTime() || 0) -
            (b.lastUpdatedAt?.getTime() || 0)
          break
        case "createdAt":
          compareResult =
            (a.createdAt?.getTime() || 0) - (b.createdAt?.getTime() || 0)
          break
        case "type":
          compareResult = (a.type || "").localeCompare(b.type || "")
          break
        case "status":
          compareResult = (a.status || "").localeCompare(b.status || "")
          break
      }

      return compareResult
    })

    return devices
  }, [allDevices, searchQuery, models, types, statuses, sortBy])

  // Get unique models from all devices for filter options
  const availableModels = useMemo(() => {
    if (!allDevices) return []
    const uniqueModels = new Set<string>()
    allDevices.forEach((device) => {
      if (device.model && device.model.trim()) {
        uniqueModels.add(device.model)
      }
    })
    return Array.from(uniqueModels)
  }, [allDevices])

  return {
    devices: filteredAndSortedDevices,
    totalCount: filteredAndSortedDevices.length,
    availableModels,
    loading,
    error,
    refetch,
  }
}
