import {
  GeoJSONLineString,
  GeoJSONLineStringTypeEnum,
  GeoJSONMultiLineString,
  GeoJSONMultiLineStringTypeEnum,
  GeoJSONMultiPoint,
  GeoJSONMultiPointTypeEnum,
  GeoJSONMultiPolygon,
  GeoJSONMultiPolygonTypeEnum,
  GeoJSONPoint,
  GeoJSONPointTypeEnum,
  GeoJSONPolygon,
  GeoJSONPolygonTypeEnum,
  Geometry,
} from "@client-api"

import Polyline from "@arcgis/core/geometry/Polyline"

export type Feature = {
  type: "Feature"
  geometry: Geometry
  properties?: Record<string, string | number | boolean | undefined>
}

export type FeatureCollection = {
  type: "FeatureCollection"
  features: Feature[]
  properties?: Record<string, string | number | boolean | undefined>
}

const typeIs = (v: unknown, expected: string): boolean =>
  typeof v === "object" &&
  v !== null &&
  (v as { type?: unknown }).type === expected

export function isFeatureCollection(
  input: unknown
): input is FeatureCollection {
  if (!typeIs(input, "FeatureCollection")) return false
  const features = (input as { features?: unknown }).features
  return Array.isArray(features)
}

export const isGeoJSONPoint = (v: unknown): v is GeoJSONPoint =>
  typeIs(v, GeoJSONPointTypeEnum.Point)

export const isGeoJSONLineString = (v: unknown): v is GeoJSONLineString =>
  typeIs(v, GeoJSONLineStringTypeEnum.LineString)

export const isGeoJSONPolygon = (v: unknown): v is GeoJSONPolygon =>
  typeIs(v, GeoJSONPolygonTypeEnum.Polygon)

export const isGeoJSONMultiPoint = (v: unknown): v is GeoJSONMultiPoint =>
  typeIs(v, GeoJSONMultiPointTypeEnum.MultiPoint)

export const isGeoJSONMultiLineString = (
  v: unknown
): v is GeoJSONMultiLineString =>
  typeIs(v, GeoJSONMultiLineStringTypeEnum.MultiLineString)

export const isGeoJSONMultiPolygon = (v: unknown): v is GeoJSONMultiPolygon =>
  typeIs(v, GeoJSONMultiPolygonTypeEnum.MultiPolygon)

export function isFiniteNumber(v: unknown): v is number {
  return typeof v === "number" && Number.isFinite(v)
}

export type RouteCandidate = {
  id: number
  objectId: number
  routeId: string
  fullName: string
  startMilepost: number
  endMilepost: number
  geometry: Polyline
  cityCounty?: string
  roadwayNameType?: string
}

export type UseRouteCandidatesState = {
  isLoading: boolean
  error: string | null
  candidates: RouteCandidate[]
}

export type UseRouteCandidatesArgs = {
  roadName: string
  enabled?: boolean
  /** When provided, performs a spatial query to find routes intersecting this geometry */
  geometry?: __esri.Geometry | null
}
