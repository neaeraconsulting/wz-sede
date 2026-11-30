import { renderHook, waitFor } from "@testing-library/react"
import { afterEach, describe, expect, it, vi } from "vitest"
import { useHealthCheck } from "../../hooks/useHealthCheck"

const response = (status: number, body: unknown) =>
  ({
    ok: status >= 200 && status < 300,
    status,
    json: vi.fn().mockResolvedValue(body),
  }) as unknown as Response

describe("useHealthCheck", () => {
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it("preserves component health returned with HTTP 503", async () => {
    const fetchMock = vi
      .fn<typeof window.fetch>()
      .mockResolvedValueOnce(
        response(200, {
          _links: {
            health: { href: "/actuator/health" },
          },
        })
      )
      .mockResolvedValueOnce(
        response(503, {
          status: "DOWN",
          components: {
            mail: { status: "DOWN" },
          },
        })
      )
    vi.stubGlobal("fetch", fetchMock)

    const { result } = renderHook(() => useHealthCheck())

    await waitFor(() => expect(result.current.loading).toBe(false))
    expect(result.current.error).toBeNull()
    expect(result.current.health).toEqual({
      status: "DOWN",
      components: {
        mail: { status: "DOWN" },
      },
    })
    expect(fetchMock).toHaveBeenNthCalledWith(1, "/actuator")
    expect(fetchMock).toHaveBeenNthCalledWith(2, "/actuator/health")
  })

  it("still treats other health errors as unreachable", async () => {
    const fetchMock = vi
      .fn<typeof window.fetch>()
      .mockResolvedValueOnce(
        response(200, {
          _links: {
            health: { href: "/actuator/health" },
          },
        })
      )
      .mockResolvedValueOnce(response(500, { status: "DOWN" }))
    vi.stubGlobal("fetch", fetchMock)

    const { result } = renderHook(() => useHealthCheck())

    await waitFor(() => expect(result.current.loading).toBe(false))
    expect(result.current.health).toBeNull()
    expect(result.current.error?.message).toBe("Actuator health unreachable")
  })
})
