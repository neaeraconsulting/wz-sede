import { createCsrfMiddleware } from "../../utils/csrf"
import { describe, expect, it, vi } from "vitest"

describe("createCsrfMiddleware", () => {
  it("gets a token once and reuses it for unsafe requests", async () => {
    const getCsrfToken = vi.fn().mockResolvedValue({
      headerName: "X-CSRF-TOKEN",
      parameterName: "_csrf",
      token: "token-value",
    })
    const csrfMiddleware = createCsrfMiddleware(getCsrfToken)

    const firstResult = await csrfMiddleware.pre?.({
      url: "/api/projects",
      init: { method: "POST" },
      fetch,
    })
    const secondResult = await csrfMiddleware.pre?.({
      url: "/api/projects/1",
      init: { method: "PUT" },
      fetch,
    })

    expect(new Headers(firstResult?.init.headers).get("X-CSRF-TOKEN")).toBe(
      "token-value"
    )
    expect(new Headers(secondResult?.init.headers).get("X-CSRF-TOKEN")).toBe(
      "token-value"
    )
    expect(getCsrfToken).toHaveBeenCalledOnce()
  })

  it("shares one token request between concurrent unsafe requests", async () => {
    const getCsrfToken = vi.fn().mockResolvedValue({
      headerName: "X-CSRF-TOKEN",
      parameterName: "_csrf",
      token: "token-value",
    })
    const csrfMiddleware = createCsrfMiddleware(getCsrfToken)

    await Promise.all([
      csrfMiddleware.pre?.({
        url: "/api/projects",
        init: { method: "POST" },
        fetch,
      }),
      csrfMiddleware.pre?.({
        url: "/api/road-events",
        init: { method: "DELETE" },
        fetch,
      }),
    ])

    expect(getCsrfToken).toHaveBeenCalledOnce()
  })

  it("does not get or add a token to safe requests", async () => {
    const getCsrfToken = vi.fn()
    const csrfMiddleware = createCsrfMiddleware(getCsrfToken)

    const result = await csrfMiddleware.pre?.({
      url: "/api/projects",
      init: { method: "GET" },
      fetch,
    })

    expect(new Headers(result?.init.headers).has("X-XSRF-TOKEN")).toBe(false)
    expect(getCsrfToken).not.toHaveBeenCalled()
  })
})
