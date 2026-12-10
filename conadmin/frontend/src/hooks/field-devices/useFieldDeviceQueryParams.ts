import { useMemo } from "react"
import { useSearchParams } from "react-router-dom"
import {
  getStringParam,
  getStringArrayParam,
  QueryParamValue,
  updateParams,
} from "../../utils/searchParams"

export type FieldDeviceSortOption =
  | "name"
  | "lastUpdated"
  | "createdAt"
  | "type"
  | "status"

export type FieldDeviceQueryParams = {
  sort: FieldDeviceSortOption
  search: string
  models: string[]
  types: string[]
  statuses: string[]
}

const DEFAULTS: FieldDeviceQueryParams = {
  sort: "lastUpdated",
  search: "",
  models: [],
  types: [],
  statuses: [],
}

/**
 * Hook for managing field device query parameters in the URL.
 * Includes sorting, filtering, and search (client-side, no pagination).
 *
 * @returns Current query params, update function, and reset function
 */
export function useFieldDeviceQueryParams() {
  const [sp, setSp] = useSearchParams()

  const params = useMemo<FieldDeviceQueryParams>(() => {
    return {
      sort: (getStringParam(sp, "sort", DEFAULTS.sort) ||
        DEFAULTS.sort) as FieldDeviceSortOption,
      search: getStringParam(sp, "search", DEFAULTS.search),
      models: getStringArrayParam(sp, "models", DEFAULTS.models),
      types: getStringArrayParam(sp, "types", DEFAULTS.types),
      statuses: getStringArrayParam(sp, "statuses", DEFAULTS.statuses),
    }
  }, [sp])

  const update = (
    updates: Partial<FieldDeviceQueryParams>,
    opts?: { replace?: boolean }
  ) => {
    const next = updateParams(sp, updates as Record<string, QueryParamValue>)
    setSp(next, { replace: opts?.replace ?? true })
  }

  const reset = () => {
    setSp(new URLSearchParams(), { replace: true })
  }

  return { params, update, reset }
}
