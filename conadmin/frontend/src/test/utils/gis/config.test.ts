import { afterEach, beforeEach, describe, expect, it, vi } from "vitest"
import { getGisConfig } from "../../../utils/gis/config"

describe("GIS configuration", () => {
  beforeEach(() => {
    vi.stubEnv("VITE_GIS_ROUTE_LAYER_URL", "")
    vi.stubEnv("VITE_GIS_MEASURE_TO_GEOMETRY_URL", "")
    vi.stubEnv("VITE_GIS_ROUTE_FIELDS", "")
  })
  afterEach(() => vi.unstubAllEnvs())

  it("disables service lookups by default and uses generic field names", () => {
    const config = getGisConfig()
    expect(config.routeLayerUrl).toBeNull()
    expect(config.measureToGeometryUrl).toBeNull()
    expect(config.routeFields).toEqual({
      objectId: "objectId",
      routeId: "routeId",
      fullName: "fullName",
      startMilepost: "startMilepost",
      endMilepost: "endMilepost",
    })
  })

  it("overrides individual fields and supports optional display fields", () => {
    vi.stubEnv(
      "VITE_GIS_ROUTE_FIELDS",
      JSON.stringify({ fullName: "display_name", cityCounty: "region" })
    )
    expect(getGisConfig().routeFields).toMatchObject({
      fullName: "display_name",
      cityCounty: "region",
      routeId: "routeId",
    })
  })

  it.each([
    "[]",
    "null",
    '{"unknown":"name"}',
    '{"routeId":"id; DROP TABLE routes"}',
    '{"objectId":null}',
  ])("rejects invalid mapping %s", (mapping) => {
    vi.stubEnv("VITE_GIS_ROUTE_FIELDS", mapping)
    expect(() => getGisConfig()).toThrow()
  })
})
