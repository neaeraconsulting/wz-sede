import Polyline from "@arcgis/core/geometry/Polyline"
import SpatialReference from "@arcgis/core/geometry/SpatialReference"
import { getGisConfig } from "../gis/config"

interface MeasureToGeometryResponse {
  spatialReference?: __esri.SpatialReferenceProperties
  locations?: Array<{
    status?: string
    routeId?: string
    geometry?: {
      hasM?: boolean
      hasZ?: boolean
      paths?: number[][][]
    }
  }>
}

const routeLocation = (
  routeId: string,
  fromMeasure: number,
  toMeasure: number
) => ({
  routeId,
  fromMeasure,
  toMeasure,
})

/** Locate route measures through an optional ArcGIS-compatible endpoint. */
export async function locateRouteGeometry(
  routeId: string,
  fromMeasure: number,
  toMeasure: number,
  signal?: AbortSignal
): Promise<Polyline | null> {
  const endpoint = getGisConfig().measureToGeometryUrl
  if (!endpoint) return null

  const url = new URL(endpoint, window.location.origin)
  url.searchParams.set(
    "locations",
    JSON.stringify([routeLocation(routeId, fromMeasure, toMeasure)])
  )
  url.searchParams.set("outSR", "4326")
  url.searchParams.set("f", "json")

  try {
    const res = await fetch(url.toString(), { signal })
    if (!res.ok) return null

    const data: MeasureToGeometryResponse = await res.json()
    const geometries = (data.locations ?? []).flatMap((location) =>
      location.geometry ? [location.geometry] : []
    )
    const paths = geometries
      .flatMap((geometry) => geometry.paths ?? [])
      .filter((path) => path.length >= 2)
    const { hasM = false, hasZ = false } =
      geometries.find((geometry) =>
        geometry.paths?.some((path) => path.length >= 2)
      ) ?? {}
    if (hasM)
      paths.sort((a, b) => getPathStartMeasure(a) - getPathStartMeasure(b))

    if (!paths.length) return null

    return new Polyline({
      spatialReference: new SpatialReference(
        data.spatialReference ?? { wkid: 4326 }
      ),
      hasM,
      hasZ,
      paths,
    })
  } catch {
    return null
  }
}

function getPathStartMeasure(path: number[][]) {
  const firstPoint = path[0]
  return firstPoint ? firstPoint[firstPoint.length - 1] : 0
}
