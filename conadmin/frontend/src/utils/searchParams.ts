/**
 * Utility functions for type-safe URLSearchParams access
 */

export type QueryParamValue =
  | string
  | number
  | string[]
  | number[]
  | null
  | undefined

/**
 * Get a string parameter from URLSearchParams
 */
export const getStringParam = (
  params: URLSearchParams,
  key: string,
  fallback: string = ""
) => {
  return params.get(key) || fallback
}

/**
 * Get a number parameter from URLSearchParams
 */
export const getNumberParam = (
  params: URLSearchParams,
  key: string,
  fallback: number = 0
) => {
  const value = params.get(key)
  if (!value) return fallback
  const parsed = Number(value)
  return isNaN(parsed) ? fallback : parsed
}

/**
 * Get a string array parameter from URLSearchParams (comma-separated)
 */
export const getStringArrayParam = (
  params: URLSearchParams,
  key: string,
  fallback: string[] = []
) => {
  const value = params.get(key)
  if (!value) return fallback
  return value.split(",").filter(Boolean)
}

/**
 * Get a number array parameter from URLSearchParams (comma-separated)
 */
export const getNumberArrayParam = (
  params: URLSearchParams,
  key: string,
  fallback: number[] = []
) => {
  const value = params.get(key)
  if (!value) return fallback
  return value
    .split(",")
    .map(Number)
    .filter((n) => !isNaN(n))
}

/**
 * Update multiple parameters at once
 */
export function updateParams(
  currentParams: URLSearchParams,
  updates: Record<string, QueryParamValue>
): URLSearchParams {
  const newParams = new URLSearchParams(currentParams)
  Object.entries(updates).forEach(([key, value]) => {
    setParam(newParams, key, value)
  })
  return newParams
}

const setParam = (
  params: URLSearchParams,
  key: string,
  value: QueryParamValue
) => {
  // Remove if empty/null/undefined
  if (
    value === null ||
    value === undefined ||
    value === "" ||
    value === 0 ||
    (Array.isArray(value) && value.length === 0)
  ) {
    params.delete(key)
    return
  }

  // Set as string
  if (Array.isArray(value)) {
    params.set(key, value.join(","))
  } else {
    params.set(key, String(value))
  }
}
