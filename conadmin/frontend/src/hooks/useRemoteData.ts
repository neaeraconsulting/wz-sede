import { useCallback, useEffect, useRef, useState } from "react"

type RemoteOptions = {
  enabled?: boolean
}

/**
 * Small helper for async data loading in React.
 * Tracks loading/error/data state, cancels stale requests,
 * and only applies results from the latest call.
 */
export function useRemoteData<T>(
  fetcher: (signal: AbortSignal) => Promise<T>,
  { enabled = true }: RemoteOptions = {}
) {
  // The last fetched value (or the initial value if provided)
  const [data, setData] = useState<T | undefined>(undefined)
  // True while a request is in flight
  const [loading, setLoading] = useState(true)
  // Any error caught from the fetcher
  const [error, setError] = useState<Error | null>(null)

  // Holds the active AbortController so we can cancel in-flight requests
  const controllerRef = useRef<AbortController | null>(null)
  // Incremented for every request; used to ignore late responses
  const reqIdRef = useRef(0)

  // Reset state and cancel whatever is running
  const reset = useCallback(() => {
    controllerRef.current?.abort()
    setData(undefined)
    setError(null)
    setLoading(false)
  }, [])

  // Run the fetcher and update state when it resolves
  const refetch = useCallback(async () => {
    if (!enabled) {
      reset()
      return
    }
    const id = ++reqIdRef.current

    // Kill any previous request before starting a new one
    controllerRef.current?.abort()
    const controller = new AbortController()
    controllerRef.current = controller

    setLoading(true)
    setError(null)

    try {
      const result = await fetcher(controller.signal)
      // If another request started since this one, ignore it
      if (id !== reqIdRef.current) return
      setData(result)
    } catch (e: unknown) {
      // Ignore stale responses
      if (id !== reqIdRef.current) return
      // Abort is expected — don't treat it as an error
      if (e instanceof DOMException && e.name === "AbortError") return
      setError(e instanceof Error ? e : new Error("Unknown error"))
      setData(undefined)
    } finally {
      // Only clear loading if we're still the latest request
      if (id === reqIdRef.current) setLoading(false)
    }
  }, [enabled, fetcher, reset])

  useEffect(() => {
    // Kick off an initial fetch when mounted or when deps change
    refetch()

    // Abort the request that was active when this effect ran
    const controllerAtEffect = controllerRef.current
    return () => {
      controllerAtEffect?.abort()
    }
  }, [refetch])

  return { data, loading, error, refetch, reset }
}
