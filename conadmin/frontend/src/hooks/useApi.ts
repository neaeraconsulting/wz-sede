import { useContext } from "react"
import { ApiContext } from "../context/ApiContext"
import type { ApiClients } from "../context/ApiContext"

/**
 * Hook to access API clients from ApiProvider context.
 *
 * @throws Error if used outside of ApiProvider
 *
 * @example
 * const { projectApi } = useApi()
 * const projects = await projectApi.listProjects({ pageable })
 */
export function useApi(): ApiClients {
  const context = useContext(ApiContext)

  if (!context) throw new Error("useApi must be used within an <ApiProvider>")

  return context
}
