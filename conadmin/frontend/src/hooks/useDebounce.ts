import { useState, useEffect } from "react"

export function useDebounce<T>(value: T, delay = 300): [T, boolean] {
  const [debounced, setDebounced] = useState(value)
  const [isDebouncing, setIsDebouncing] = useState(false)

  useEffect(() => {
    setIsDebouncing(true)
    const handle = setTimeout(() => {
      setDebounced(value)
      setIsDebouncing(false)
    }, delay)

    return () => {
      clearTimeout(handle)
    }
  }, [value, delay])

  return [debounced, isDebouncing]
}
