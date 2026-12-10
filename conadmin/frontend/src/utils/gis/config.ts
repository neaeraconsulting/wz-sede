/** Public, build-time settings for optional GIS services. */
export type RouteFieldMap = {
  objectId: string
  routeId: string
  fullName: string
  startMilepost: string
  endMilepost: string
  cityCounty?: string
  roadwayNameType?: string
}

const defaultRouteFields: RouteFieldMap = {
  objectId: "objectId",
  routeId: "routeId",
  fullName: "fullName",
  startMilepost: "startMilepost",
  endMilepost: "endMilepost",
}

function getRouteFields(): RouteFieldMap {
  const raw = import.meta.env.VITE_GIS_ROUTE_FIELDS?.trim()
  if (!raw) return defaultRouteFields

  const overrides: unknown = JSON.parse(raw)
  if (!overrides || typeof overrides !== "object" || Array.isArray(overrides)) {
    throw new Error("VITE_GIS_ROUTE_FIELDS must be a JSON object")
  }

  const allowed = [
    ...Object.keys(defaultRouteFields),
    "cityCounty",
    "roadwayNameType",
  ]
  for (const [key, value] of Object.entries(overrides)) {
    if (
      !allowed.includes(key) ||
      typeof value !== "string" ||
      !/^[A-Za-z_][A-Za-z0-9_]*$/.test(value)
    ) {
      throw new Error(`Invalid GIS route field mapping: ${key}`)
    }
  }
  return { ...defaultRouteFields, ...overrides }
}

export function getGisConfig() {
  return {
    routeLayerUrl: import.meta.env.VITE_GIS_ROUTE_LAYER_URL?.trim() || null,
    measureToGeometryUrl:
      import.meta.env.VITE_GIS_MEASURE_TO_GEOMETRY_URL?.trim() || null,
    routeFields: getRouteFields(),
  }
}
