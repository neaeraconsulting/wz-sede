import type { CsrfTokenResponse, Middleware } from "@client-api"

// TODO: Address drift risk with filters in SecurityConfiguration.java
const SAFE_METHODS = new Set(["GET"])

export function createCsrfMiddleware(
  getCsrfToken: () => Promise<CsrfTokenResponse>
): Middleware {
  let csrfTokenPromise: Promise<CsrfTokenResponse> | undefined

  const getCachedCsrfToken = () => {
    csrfTokenPromise ??= getCsrfToken().catch((error: unknown) => {
      csrfTokenPromise = undefined
      throw error
    })
    return csrfTokenPromise
  }

  return {
    pre: async ({ url, init }) => {
      if (SAFE_METHODS.has((init.method ?? "GET").toUpperCase())) {
        return { url, init }
      }

      const csrfToken = await getCachedCsrfToken()
      const headers = new Headers(init.headers)
      headers.set(csrfToken.headerName, csrfToken.token)
      return { url, init: { ...init, headers } }
    },
  }
}
