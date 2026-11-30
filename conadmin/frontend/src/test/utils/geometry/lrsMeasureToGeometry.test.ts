import { afterEach, beforeEach, describe, expect, it, vi } from "vitest"
import { locateRouteGeometry } from "../../../utils/geometry/lrsMeasureToGeometry"

const jsonResponse = (body: unknown, ok = true) =>
  ({ ok, json: vi.fn(async () => body) }) as unknown as Response

const paths = [
  [
    [1, 2, 0, 10],
    [3, 4, 0, 20],
  ],
  [
    [3, 4, 0, 20],
    [5, 6, 0, 30],
  ],
]

describe("lrsMeasureToGeometry", () => {
  beforeEach(() => {
    vi.stubEnv("VITE_GIS_MEASURE_TO_GEOMETRY_URL", "")
    vi.stubEnv("VITE_GIS_ROUTE_FIELDS", "")
  })

  afterEach(() => {
    vi.restoreAllMocks()
    vi.unstubAllEnvs()
  })

  it("skips network requests when no service is configured", async () => {
    const fetchSpy = vi.spyOn(globalThis, "fetch")
    await expect(locateRouteGeometry("route-a", 10, 30)).resolves.toBeNull()
    expect(fetchSpy).not.toHaveBeenCalled()
  })

  it("uses the configured endpoint and passes the route ID unchanged", async () => {
    vi.stubEnv(
      "VITE_GIS_MEASURE_TO_GEOMETRY_URL",
      "https://gis.example.org/locate"
    )
    const fetchSpy = vi.spyOn(globalThis, "fetch").mockResolvedValue(
      jsonResponse({
        spatialReference: { wkid: 4326 },
        locations: [
          { geometry: { hasM: true, hasZ: true, paths: [paths[1], paths[0]] } },
        ],
      })
    )
    const controller = new AbortController()

    const geometry = await locateRouteGeometry(
      "route-a",
      10,
      30,
      controller.signal
    )

    expect(geometry?.paths).toEqual(paths)
    expect(fetchSpy).toHaveBeenCalledTimes(1)
    const url = new URL(fetchSpy.mock.calls[0][0] as string)
    expect(url.origin + url.pathname).toBe("https://gis.example.org/locate")
    expect(url.searchParams.get("locations")).toBe(
      JSON.stringify([{ routeId: "route-a", fromMeasure: 10, toMeasure: 30 }])
    )
    expect(url.searchParams.get("outSR")).toBe("4326")
    expect(url.searchParams.get("f")).toBe("json")
    expect(fetchSpy.mock.calls[0][1]?.signal).toBe(controller.signal)
  })

  it("preserves plain two-dimensional geometry without inventing extra dimensions", async () => {
    vi.stubEnv("VITE_GIS_MEASURE_TO_GEOMETRY_URL", "/gis/locate")
    const plainPaths = [
      [
        [3, 4],
        [1, 2],
      ],
      [
        [1, 2],
        [5, 6],
      ],
    ]
    vi.spyOn(globalThis, "fetch").mockResolvedValue(
      jsonResponse({
        locations: [{ geometry: { paths: plainPaths } }],
      })
    )
    const geometry = await locateRouteGeometry("route-a", 10, 30)
    expect(geometry?.paths).toEqual(plainPaths)
    expect(geometry?.hasM).toBe(false)
    expect(geometry?.hasZ).toBe(false)
  })

  it("supports a same-origin proxy endpoint", async () => {
    vi.stubEnv("VITE_GIS_MEASURE_TO_GEOMETRY_URL", "/gis/locate")
    const fetchSpy = vi
      .spyOn(globalThis, "fetch")
      .mockResolvedValue(jsonResponse({ locations: [] }))
    await locateRouteGeometry("route-b", 0, 1)
    const url = new URL(fetchSpy.mock.calls[0][0] as string)
    expect(url.origin).toBe(window.location.origin)
    expect(url.pathname).toBe("/gis/locate")
  })

  it("returns null without trying other routes or layers when no geometry is found", async () => {
    vi.stubEnv("VITE_GIS_MEASURE_TO_GEOMETRY_URL", "/gis/locate")
    const fetchSpy = vi.spyOn(globalThis, "fetch").mockResolvedValue(
      jsonResponse({
        locations: [
          { status: "esriLocatingCannotFindRoute" },
          { geometry: { paths: [[]] } },
        ],
      })
    )
    await expect(locateRouteGeometry("route-a", 10, 30)).resolves.toBeNull()
    expect(fetchSpy).toHaveBeenCalledTimes(1)
  })

  it("handles an unavailable service", async () => {
    vi.stubEnv("VITE_GIS_MEASURE_TO_GEOMETRY_URL", "/gis/locate")
    vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse({}, false))
    await expect(locateRouteGeometry("route-a", 10, 30)).resolves.toBeNull()
  })

  it("handles network failure", async () => {
    vi.stubEnv("VITE_GIS_MEASURE_TO_GEOMETRY_URL", "/gis/locate")
    vi.spyOn(globalThis, "fetch").mockRejectedValue(
      new TypeError("Network unavailable")
    )
    await expect(locateRouteGeometry("route-a", 10, 30)).resolves.toBeNull()
  })
})
