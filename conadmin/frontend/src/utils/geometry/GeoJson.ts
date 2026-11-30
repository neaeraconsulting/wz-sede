import {
  FieldDeviceDto as FieldDevice,
  FieldDeviceDtoStatusEnum as FieldDeviceStatus,
  FieldDeviceDtoTypeEnum as FieldDeviceType,
  GeoJSONLineString,
  GeoJSONLineStringTypeEnum,
  GeoJSONPointTypeEnum,
  ProjectGetDto as Project,
  RoadSubEventGetDto as RoadSubEvent,
  RoadSubEventPutDto as NewRoadSubEvent,
  RoadEventGetDto as RoadEvent,
  RoadEventPutDto as RoadEventFormData,
} from "@client-api"
import {
  Feature as GeoJsonFeature,
  isGeoJSONLineString,
  isGeoJSONMultiLineString,
  isGeoJSONPoint,
  isGeoJSONPolygon,
} from "./types"

import Point from "@arcgis/core/geometry/Point"
import Polyline from "@arcgis/core/geometry/Polyline"
import Polygon from "@arcgis/core/geometry/Polygon"
import Graphic from "@arcgis/core/Graphic"
import * as projectOperator from "@arcgis/core/geometry/operators/projectOperator.js"

import SpatialReference from "@arcgis/core/geometry/SpatialReference"

type FieldProperties = __esri.FieldProperties
type ArcGISGraphic = __esri.Graphic

// Take a GeoJSONLineString and return the start and end points as a Feature[]
export function splitLineStringToPoints(
  lineString: GeoJSONLineString,
  properties?: {
    startPoint?: GeoJsonFeature["properties"]
    endPoint?: GeoJsonFeature["properties"]
    shared: GeoJsonFeature["properties"]
  }
): GeoJsonFeature[] {
  const coordinates = lineString.coordinates
  if (coordinates.length < 2) {
    throw new Error("LineString must have at least two points")
  }

  const startPoint: GeoJsonFeature = {
    type: "Feature",
    properties: {
      ...properties?.startPoint,
      ...properties?.shared,
    },
    geometry: {
      type: "Point",
      coordinates: coordinates[0],
    },
  }

  const endPoint: GeoJsonFeature = {
    type: "Feature",
    properties: {
      ...properties?.endPoint,
      ...properties?.shared,
    },
    geometry: {
      type: "Point",
      coordinates: coordinates[coordinates.length - 1],
    },
  }

  return [startPoint, endPoint]
}
export interface GeoJsonBuckets {
  active: GeoJsonFeature[] | null
  inactive: GeoJsonFeature[] | null
  milePosts: GeoJsonFeature[] | null
}

export interface FieldDeviceGeoJsonBuckets {
  ok: GeoJsonFeature[] | null
  warning: GeoJsonFeature[] | null
  error: GeoJsonFeature[] | null
  unknown: GeoJsonFeature[] | null
}

export function toFeatureAndMilePosts(
  event: RoadSubEvent | NewRoadSubEvent,
  properties: GeoJsonFeature["properties"]
): { feature: GeoJsonFeature; milePosts: GeoJsonFeature[] } | null {
  const g = event.geojson
  if (g?.type !== GeoJSONLineStringTypeEnum.LineString) return null

  const feature: GeoJsonFeature = {
    type: "Feature",
    properties,
    geometry: g as GeoJSONLineString,
  }

  const milePosts = splitLineStringToPoints(g as GeoJSONLineString, {
    startPoint: { milePost: event.milePostStart },
    endPoint: { milePost: event.milePostEnd },
    shared: properties,
  })

  return { feature, milePosts }
}

// Helper function to process road sub events into GeoJSON features and mileposts
export function buildLayerDataFromSubEvents(
  subEvents: RoadSubEvent[] | NewRoadSubEvent[],
  properties: GeoJsonFeature["properties"]
) {
  const events: GeoJsonFeature[] = []
  const milePosts: GeoJsonFeature[] = []

  for (let i = 0; i < subEvents.length; i++) {
    const event = subEvents[i]
    const eventProperties = {
      ...properties,
      layerType: event.layerType,
      subEventId: event.id,
      subEventIndex: i,
    }
    const converted = toFeatureAndMilePosts(event, eventProperties)
    if (!converted) continue

    const { feature, milePosts: mp } = converted
    milePosts.push(...mp)
    events.push(feature)
  }

  return { events, milePosts }
}

// Parse projects into GeoJSON feature objects for events and mileposts.
export function buildProjectLayerData(projects: Project[]) {
  const events: GeoJsonFeature[] = []
  const milePosts: GeoJsonFeature[] = []

  for (const { id: projectId, status, roadEvent } of projects) {
    if (!roadEvent) continue
    const roadSubEvents = roadEvent.roadSubEvents || []
    const baseProps = {
      projectId,
      status,
    }

    const { events: subEvents, milePosts: subMilePosts } =
      buildLayerDataFromSubEvents(roadSubEvents, baseProps)
    events.push(...subEvents)
    milePosts.push(...subMilePosts)
  }

  return {
    events: events.length ? events : null,
    milePosts: milePosts.length ? milePosts : null,
  }
}

// Parse road events into GeoJSON feature objects for events and mileposts.
export function buildRoadEventLayerData(
  roadEvents: RoadEvent[] | RoadEventFormData[]
) {
  const events: GeoJsonFeature[] = []
  const milePosts: GeoJsonFeature[] = []

  for (const { id: roadEventId, status, roadSubEvents } of roadEvents) {
    if (!roadSubEvents) continue
    const baseProps = {
      roadEventId,
      status,
    }

    const { events: subEvents, milePosts: subMilePosts } =
      buildLayerDataFromSubEvents(roadSubEvents, baseProps)
    events.push(...subEvents)
    milePosts.push(...subMilePosts)
  }

  return {
    events: events.length ? events : null,
    milePosts: milePosts.length ? milePosts : null,
  }
}

// This function is used to build GeoJSON buckets for field devices.
export function buildFieldDeviceGeoJsonBuckets(
  fieldDevices: FieldDevice[]
): FieldDeviceGeoJsonBuckets {
  const ok: GeoJsonFeature[] = []
  const warning: GeoJsonFeature[] = []
  const error: GeoJsonFeature[] = []
  const unknown: GeoJsonFeature[] = []

  for (const device of fieldDevices) {
    const { id, geoJSON, status } = device
    if (!geoJSON || geoJSON.type !== GeoJSONPointTypeEnum.Point) {
      console.warn(`Field device ${id} has invalid or missing geoJSON`)
      continue
    }

    if (!id || !status) {
      console.warn(`Field device ${id} is missing id or status`)
      continue
    }

    const feature: GeoJsonFeature = {
      type: "Feature",
      properties: {
        id,
        status,
        fieldDeviceType: device.type || FieldDeviceType.Unknown,
      },
      geometry: geoJSON,
    }

    if (status === FieldDeviceStatus.Ok) ok.push(feature)
    else if (status === FieldDeviceStatus.Warning) warning.push(feature)
    else if (status === FieldDeviceStatus.Error) error.push(feature)
    else unknown.push(feature)
  }

  return {
    ok: ok.length ? ok : null,
    warning: warning.length ? warning : null,
    error: error.length ? error : null,
    unknown: unknown.length ? unknown : null,
  }
}

export function buildFieldDeviceFeatures(
  fieldDevices: FieldDevice[]
): GeoJsonFeature[] {
  const features: GeoJsonFeature[] = []
  for (const device of fieldDevices) {
    const { id, geoJSON, status } = device
    if (!geoJSON || geoJSON.type !== GeoJSONPointTypeEnum.Point) continue
    if (!id || !status) continue
    features.push({
      type: "Feature",
      properties: {
        id,
        status,
        fieldDeviceType: device.type || FieldDeviceType.Unknown,
      },
      geometry: geoJSON,
    })
  }
  return features
}

export const toArcGISGeometry = (
  geom: GeoJsonFeature["geometry"]
): Point | Polyline | Polygon => {
  const sr = { wkid: 4326 } as const // GeoJSON is lon/lat in WGS84

  if (isGeoJSONPoint(geom)) {
    const [x, y] = geom.coordinates
    return new Point({ x, y, spatialReference: sr })
  }

  if (isGeoJSONLineString(geom)) {
    return new Polyline({ paths: [geom.coordinates], spatialReference: sr })
  }

  if (isGeoJSONMultiLineString(geom)) {
    return new Polyline({ paths: geom.coordinates, spatialReference: sr })
  }

  if (isGeoJSONPolygon(geom)) {
    return new Polygon({ rings: geom.coordinates, spatialReference: sr })
  }
  // Fallback: zero-length polyline; avoids 'unknown' casts and keeps type-safety
  return new Polyline({ paths: [], spatialReference: sr })
}

// Small utility to get the layer type for esri FeatureLayers
export const inferGeometryTypeFromFeatures = (
  features: GeoJsonFeature[]
): "point" | "polyline" | "polygon" | null => {
  const feature = features.find((f) => f.geometry)
  if (!feature) return null

  const { type } = feature.geometry
  if (type === "Point") return "point"
  if (type === "LineString" || type === "MultiLineString") return "polyline"
  if (type === "Polygon" || type === "MultiPolygon") return "polygon"
  return null
}

// Infer fields from properties of GeoJSON features for esri FeatureLayer fields
const toFieldType = (value: unknown): FieldProperties["type"] => {
  if (typeof value === "number") {
    return Number.isInteger(value) ? "integer" : "double"
  }
  if (value instanceof Date) return "date"
  if (typeof value === "boolean") return "small-integer"
  return "string"
}

// Infer fields from properties of GeoJSON features for esri FeatureLayer fields
export const inferFieldsFromFeatures = (
  features: GeoJsonFeature[]
): FieldProperties[] => {
  const fieldMap = new Map<string, FieldProperties>()
  const pendingTypeUpgrade = new Map<string, FieldProperties["type"]>()

  for (const feature of features) {
    const properties = feature.properties as Record<string, unknown> | undefined
    if (!properties) continue

    for (const [key, value] of Object.entries(properties)) {
      if (key === "OBJECTID") continue
      const inferredType = toFieldType(value)

      const existing = fieldMap.get(key)
      if (!existing) {
        fieldMap.set(key, {
          name: key,
          alias: key,
          type: inferredType,
          nullable: true,
        })
        continue
      }

      // Upgrade integer to double if a later value is double
      if (existing.type === "integer" && inferredType === "double") {
        pendingTypeUpgrade.set(key, "double")
      }
    }
  }

  for (const [key, type] of pendingTypeUpgrade) {
    const field = fieldMap.get(key)
    if (field) field.type = type
  }

  return Array.from(fieldMap.values())
}

// Convert GeoJSON features to ArcGIS Graphics and assign OBJECTID
export const graphicsFromFeatures = (
  features: GeoJsonFeature[]
): ArcGISGraphic[] => {
  return features.map((feature, idx) => {
    const geometry = toArcGISGeometry(feature.geometry)
    const attributes = {
      OBJECTID: idx + 1,
      ...(feature.properties as Record<string, unknown>),
    }
    return new Graphic({ geometry, attributes })
  })
}

const attributesEqual = (
  a: Record<string, unknown>,
  b: Record<string, unknown>
): boolean => {
  const keys = new Set([...Object.keys(a), ...Object.keys(b)])
  for (const key of keys) {
    if (key === "OBJECTID") continue
    if (a[key] !== b[key]) return false
  }
  return true
}

// Diff two sets of ArcGIS Graphics by OBJECTID; return lists of graphics to add, update, delete
export const diffGraphicsByObjectId = (
  current: ArcGISGraphic[],
  desired: ArcGISGraphic[]
): {
  addFeatures: ArcGISGraphic[]
  updateFeatures: ArcGISGraphic[]
  deleteFeatures: ArcGISGraphic[]
} => {
  const existingByOid = new Map<number, ArcGISGraphic>()
  current.forEach((graphic) => {
    existingByOid.set(Number(graphic.attributes.OBJECTID), graphic)
  })

  const desiredByOid = new Map<number, ArcGISGraphic>()
  desired.forEach((graphic) => {
    desiredByOid.set(Number(graphic.attributes.OBJECTID), graphic)
  })

  const addFeatures: ArcGISGraphic[] = []
  const updateFeatures: ArcGISGraphic[] = []
  const deleteFeatures: ArcGISGraphic[] = []

  for (const [oid, desiredGraphic] of desiredByOid) {
    const existingGraphic = existingByOid.get(oid)
    if (!existingGraphic) {
      addFeatures.push(desiredGraphic)
      continue
    }

    const desiredGeometry = desiredGraphic.geometry
    const existingGeometry = existingGraphic.geometry
    const geometryChanged =
      JSON.stringify(existingGeometry?.toJSON?.()) !==
      JSON.stringify(desiredGeometry?.toJSON?.())

    const attributesChanged = !attributesEqual(
      existingGraphic.attributes as Record<string, unknown>,
      desiredGraphic.attributes as Record<string, unknown>
    )

    if (geometryChanged || attributesChanged) {
      updateFeatures.push(desiredGraphic)
    }
  }

  for (const [oid, existingGraphic] of existingByOid) {
    if (!desiredByOid.has(oid)) {
      deleteFeatures.push(existingGraphic)
    }
  }

  return { addFeatures, updateFeatures, deleteFeatures }
}

/**
 * Convert an ArcGIS Polyline to GeoJSON LineString.
 * Projects to WGS84 if needed, strips M/Z values, and flattens multipart
 * polylines so generated road sub-events keep the existing LineString shape.
 */
export const polylineToGeoJSON = async (
  polyline: __esri.Polyline
): Promise<GeoJSONLineString> => {
  // Project to WGS84 if the polyline is in a different spatial reference (which wydots is)
  let projectedPolyline = polyline
  if (
    polyline.spatialReference &&
    !polyline.spatialReference.equals(SpatialReference.WGS84)
  ) {
    if (!projectOperator.isLoaded()) {
      await projectOperator.load()
    }
    const projected = projectOperator.execute(polyline, SpatialReference.WGS84)
    if (projected && !Array.isArray(projected)) {
      projectedPolyline = projected as Polyline
    }
  }

  return {
    type: GeoJSONLineStringTypeEnum.LineString,
    coordinates: flattenPolylinePaths(projectedPolyline.paths),
  }
}

function flattenPolylinePaths(paths: number[][][]): number[][] {
  const coordinates: number[][] = []

  for (const path of paths) {
    for (const coord of path) {
      const point = [coord[0], coord[1]]
      const lastPoint = coordinates[coordinates.length - 1]
      if (
        !lastPoint ||
        lastPoint[0] !== point[0] ||
        lastPoint[1] !== point[1]
      ) {
        coordinates.push(point)
      }
    }
  }

  return coordinates
}
