import { useMemo, useCallback } from "react"
import { useSearchParams } from "react-router-dom"
import {
  getStringParam,
  getStringArrayParam,
  QueryParamValue,
  updateParams,
} from "../../utils/searchParams"

export type PendingRoadEventSortOption =
  | "name"
  | "lastUpdated"
  | "startDate"
  | "endDate"

export type PendingRoadEventQueryParams = {
  sort: PendingRoadEventSortOption
  search: string
  statuses: string[]
  workZoneTypes: string[]
  workTypes: string[]
  updateSourceTypes: string[]
}

const DEFAULTS: PendingRoadEventQueryParams = {
  sort: "lastUpdated",
  search: "",
  statuses: [],
  workZoneTypes: [],
  workTypes: [],
  updateSourceTypes: [],
}

/**
 * Hook for managing pending road event query parameters in the URL.
 * Includes sorting and search (client-side).
 *
 * @returns Current query params, update function, and reset function
 */
export function usePendingRoadEventQueryParams() {
  const [sp, setSp] = useSearchParams()

  const params = useMemo<PendingRoadEventQueryParams>(() => {
    return {
      sort: (getStringParam(sp, "sort", DEFAULTS.sort) ||
        DEFAULTS.sort) as PendingRoadEventSortOption,
      search: getStringParam(sp, "search", DEFAULTS.search),
      statuses: getStringArrayParam(sp, "statuses", DEFAULTS.statuses),
      workZoneTypes: getStringArrayParam(
        sp,
        "workZoneTypes",
        DEFAULTS.workZoneTypes
      ),
      workTypes: getStringArrayParam(sp, "workTypes", DEFAULTS.workTypes),
      updateSourceTypes: getStringArrayParam(
        sp,
        "updateSourceTypes",
        DEFAULTS.updateSourceTypes
      ),
    }
  }, [sp])

  const update = useCallback(
    (
      updates: Partial<PendingRoadEventQueryParams>,
      opts?: { replace?: boolean }
    ) => {
      const next = updateParams(sp, updates as Record<string, QueryParamValue>)
      setSp(next, { replace: opts?.replace ?? true })
    },
    [sp, setSp]
  )

  const reset = useCallback(() => {
    setSp(new URLSearchParams(), { replace: true })
  }, [setSp])

  return { params, update, reset }
}
