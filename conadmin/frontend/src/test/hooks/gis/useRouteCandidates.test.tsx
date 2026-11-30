import { renderHook, waitFor } from "@testing-library/react"
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest"
import {
  fetchCommonRouteNamesByRoute,
  useRouteCandidates,
} from "../../../hooks/gis/useRouteCandidates"

const { queryFeatures, createLayer } = vi.hoisted(() => ({
  queryFeatures: vi.fn(),
  createLayer: vi.fn(),
}))
vi.mock("@arcgis/core/layers/FeatureLayer", () => ({
  default: class {
    constructor(options: unknown) {
      createLayer(options)
    }
    queryFeatures = queryFeatures
  },
}))

const fields = {
  objectId: "feature_id",
  routeId: "route_code",
  fullName: "display_name",
  startMilepost: "start_measure",
  endMilepost: "end_measure",
  cityCounty: "region",
}

describe("useRouteCandidates", () => {
  beforeEach(() => {
    vi.clearAllMocks()
    vi.stubEnv("VITE_GIS_ROUTE_LAYER_URL", "")
    vi.stubEnv("VITE_GIS_ROUTE_FIELDS", "")
    queryFeatures.mockResolvedValue({ features: [] })
  })
  afterEach(() => vi.unstubAllEnvs())

  it("does not initialize or query a service when unconfigured", async () => {
    const { result } = renderHook(() =>
      useRouteCandidates({ roadName: "Main" })
    )
    await waitFor(() => expect(result.current.isLoading).toBe(false))
    expect(result.current.candidates).toEqual([])
    expect(result.current.error).toBeNull()
    expect(createLayer).not.toHaveBeenCalled()
    expect(queryFeatures).not.toHaveBeenCalled()
    await expect(fetchCommonRouteNamesByRoute(["route-a"])).resolves.toEqual({})
    expect(createLayer).not.toHaveBeenCalled()
  })

  it("maps configured fields in both search queries and returned candidates", async () => {
    vi.stubEnv("VITE_GIS_ROUTE_LAYER_URL", "/gis/routes")
    vi.stubEnv("VITE_GIS_ROUTE_FIELDS", JSON.stringify(fields))
    const geometry = {
      type: "polyline",
      paths: [
        [
          [0, 0],
          [1, 1],
        ],
      ],
    }
    queryFeatures.mockResolvedValue({
      features: [
        {
          geometry,
          attributes: {
            feature_id: 7,
            route_code: "route-a",
            display_name: "Main Street",
            start_measure: 10,
            end_measure: 20,
            region: "Central",
          },
        },
      ],
    })

    const { result } = renderHook(() =>
      useRouteCandidates({ roadName: "Main" })
    )
    await waitFor(() => expect(result.current.isLoading).toBe(false))
    expect(createLayer).toHaveBeenCalledWith({ url: "/gis/routes" })
    expect(queryFeatures).toHaveBeenCalledWith(
      expect.objectContaining({
        where: expect.stringContaining("UPPER(display_name) LIKE '%MAIN%'"),
        outFields: Object.values(fields),
        orderByFields: ["(end_measure - start_measure) DESC"],
      })
    )
    expect(result.current.candidates).toEqual([
      {
        id: 7,
        objectId: 7,
        routeId: "route-a",
        fullName: "Main Street",
        startMilepost: 10,
        endMilepost: 20,
        cityCounty: "Central",
        roadwayNameType: undefined,
        geometry,
      },
    ])
  })

  it("uses configured fields for name lookup and escapes route IDs", async () => {
    vi.stubEnv("VITE_GIS_ROUTE_LAYER_URL", "/gis/routes")
    vi.stubEnv("VITE_GIS_ROUTE_FIELDS", JSON.stringify(fields))
    queryFeatures.mockResolvedValue({
      features: [
        { attributes: { route_code: "route'a", display_name: "Main" } },
        { attributes: { route_code: "route'a", display_name: "Main" } },
      ],
    })
    await expect(fetchCommonRouteNamesByRoute(["route'a"])).resolves.toEqual({
      "route'a": ["Main"],
    })
    expect(queryFeatures).toHaveBeenCalledWith(
      expect.objectContaining({
        where: "route_code IN ('route''a')",
        outFields: ["route_code", "display_name"],
      })
    )
  })

  it("uses generic defaults for spatial queries", async () => {
    vi.stubEnv("VITE_GIS_ROUTE_LAYER_URL", "/gis/routes")
    const geometry = { type: "extent" } as __esri.Geometry
    const { result } = renderHook(() =>
      useRouteCandidates({ roadName: "", geometry })
    )
    await waitFor(() => expect(result.current.isLoading).toBe(false))
    expect(queryFeatures).toHaveBeenCalledWith(
      expect.objectContaining({
        where: "1=1",
        geometry,
        spatialRelationship: "intersects",
        outFields: [
          "objectId",
          "routeId",
          "fullName",
          "startMilepost",
          "endMilepost",
        ],
      })
    )
  })
})
