import SimpleRenderer from "@arcgis/core/renderers/SimpleRenderer"
import UniqueValueRenderer from "@arcgis/core/renderers/UniqueValueRenderer"
import {
  getFieldDeviceSymbol,
  getRoadSubEventSymbol,
  getRouteSearchSymbol,
  RouteSearchStatus,
} from "./Symbols"
import {
  FieldDeviceDtoStatusEnum as FieldDeviceStatus,
  FieldDeviceDtoTypeEnum as FieldDeviceType,
  RoadSubEventGetDtoLayerTypeEnum as RoadSubEventLayerTypeEnum,
} from "@client-api"

const FIELD_DELIMITER = ", "

export const blankRenderer = new SimpleRenderer({
  symbol: {
    type: "simple-marker",
    size: 1,
    color: [0, 0, 0, 0],
    outline: {
      color: [0, 0, 0, 0],
      width: 0,
    },
  },
})

/**
 * Build a UniqueValueRenderer that maps each device‑type
 * to the right CIM symbol for a given status.
 */
export function fieldDeviceTypeRenderer(
  status: FieldDeviceStatus,
  options: { faded?: boolean } = {}
): UniqueValueRenderer {
  const uniqueValueInfos = Object.values(FieldDeviceType).map((type) => ({
    value: type,
    symbol: getFieldDeviceSymbol(type, status, options),
  }))

  return new UniqueValueRenderer({
    field: "fieldDeviceType",
    uniqueValueInfos,
    defaultSymbol: getFieldDeviceSymbol(
      FieldDeviceType.Unknown,
      status,
      options
    ),
  })
}

/**
 * Build a compound UniqueValueRenderer that maps every (type × status)
 * combination to the right CIM symbol in a single layer.
 */
export function fieldDeviceIndexRenderer(
  options: { faded?: boolean } = {}
): UniqueValueRenderer {
  const uniqueValueInfos = Object.values(FieldDeviceType).flatMap((type) =>
    Object.values(FieldDeviceStatus).map((status) => ({
      value: `${type}${FIELD_DELIMITER}${status}`,
      symbol: getFieldDeviceSymbol(type, status, options),
    }))
  )

  return new UniqueValueRenderer({
    field: "fieldDeviceType",
    field2: "status",
    fieldDelimiter: FIELD_DELIMITER,
    uniqueValueInfos,
    defaultSymbol: getFieldDeviceSymbol(
      FieldDeviceType.Unknown,
      FieldDeviceStatus.Unknown,
      options
    ),
  })
}

/**
 * Build a UniqueValueRenderer that maps each road sub event layer type
 * to the right CIM symbol.
 */
export function roadSubEventLayerTypeRenderer(
  options: { faded?: boolean } = {}
): UniqueValueRenderer {
  const uniqueValueInfos = Object.values(RoadSubEventLayerTypeEnum).map(
    (layerType) => ({
      value: layerType,
      symbol: getRoadSubEventSymbol(layerType, options),
    })
  )

  return new UniqueValueRenderer({
    field: "layerType",
    uniqueValueInfos,
    defaultSymbol: getRoadSubEventSymbol(
      RoadSubEventLayerTypeEnum.Base,
      options
    ),
  })
}

/**
 * Build a UniqueValueRenderer for route search results based on status.
 */
export function routeSearchResultRenderer(): UniqueValueRenderer {
  const statuses: RouteSearchStatus[] = ["base", "hovered", "selected"]
  const uniqueValueInfos = statuses.map((status) => ({
    value: status,
    symbol: getRouteSearchSymbol(status),
  }))

  return new UniqueValueRenderer({
    field: "status",
    uniqueValueInfos,
    defaultSymbol: getRouteSearchSymbol("base"),
  })
}
