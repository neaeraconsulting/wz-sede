import { buildCIMLineSymbol } from "./CIMLineSymbolBuilder"
import {
  getBackgroundColor,
  getColorShade,
  getDeviceStatusColor,
  Colors,
  adjustAlpha,
} from "./Colors"
import LabelClass from "@arcgis/core/layers/support/LabelClass.js"
import {
  FieldDeviceDtoStatusEnum as FieldDeviceStatus,
  FieldDeviceDtoTypeEnum as FieldDeviceType,
  RoadSubEventGetDtoLayerTypeEnum as RoadSubEventLayerTypeEnum,
} from "@client-api"
import { buildCIMPointSymbol } from "./CIMPointSymbolBuilder"
import { getFieldDeviceIcon } from "../field-devices/iconMap"
import { getLayerTypeIcon } from "../road-sub-event/iconMap"
import Color from "@arcgis/core/Color"
import CIMSymbol from "@arcgis/core/symbols/CIMSymbol"
import SimpleLineSymbol from "@arcgis/core/symbols/SimpleLineSymbol"

/**
 * Get a CIMSymbol for a field device based on its type and status.
 * This function uses the getFieldDeviceIcon utility to retrieve the icon
 * and applies appropriate colors based on the device's status.
 */
export function getFieldDeviceSymbol(
  type: FieldDeviceType,
  status: FieldDeviceStatus = FieldDeviceStatus.Ok,
  options: { faded?: boolean } = {}
): CIMSymbol {
  // Pick the icon and the primary status color
  const icon = getFieldDeviceIcon(type)
  const { faded = false } = options
  const primaryColor = getDeviceStatusColor(status)

  // Compute a lighter/bg variant for the circle fill
  const fillColor = getColorShade(primaryColor, 110)
  const borderColor = primaryColor
  const iconColor = getColorShade(primaryColor, 40)

  if (faded) {
    return buildCIMPointSymbol({
      icon,
      iconColor: adjustAlpha(iconColor, 0.5),
      backgroundColor: adjustAlpha(fillColor, 0.5),
      backgroundSize: 16,
      iconSize: 10,
      borderColor: adjustAlpha(borderColor, 0.5),
      borderSize: 1,
    })
  }

  return buildCIMPointSymbol({
    icon,
    iconColor,
    backgroundColor: fillColor,
    backgroundSize: 32,
    iconSize: 16,
    borderColor,
    borderSize: 2,
  })
}

/**
 * Get a CIMSymbol for a road sub event based on its layer type.
 * This function uses the getLayerTypeIcon utility to retrieve the icon
 * and applies consistent styling for road sub events.
 */
export function getRoadSubEventSymbol(
  layerType: RoadSubEventLayerTypeEnum,
  options: { faded?: boolean } = {}
): CIMSymbol {
  const icon = getLayerTypeIcon(layerType)
  const { faded = false } = options

  if (faded) {
    return buildCIMLineSymbol(icon, {
      strokeColor: adjustAlpha(Colors.blue, 0.5),
      strokeWidth: 4,
      backgroundColor: adjustAlpha(Colors.blue, 0.5),
      backgroundSize: 16,
      iconColor: adjustAlpha(Colors.black, 0.5),
      iconSize: 12,
    })
  }

  return buildCIMLineSymbol(icon, {
    strokeColor: Colors.blue,
    strokeWidth: 4,
    backgroundColor: Colors.blue,
    backgroundSize: 32,
    iconSize: 20,
  })
}

export const mileMarkerLabel = new LabelClass({
  labelExpressionInfo: {
    expression: "$feature.milePost",
    title: "Mile Posts",
  },
  symbol: {
    type: "text",
    color: Colors.black.toHex(),
    borderLineColor: Colors.blue.toHex(),
    borderLineSize: 2,
    backgroundColor: getBackgroundColor(Colors.blue).toHex(),
  },
})

export const fadedMileMarkerLabel = new LabelClass({
  labelExpressionInfo: {
    expression: "$feature.milePost",
    title: "Mile Posts",
  },
  symbol: {
    type: "text",
    color: adjustAlpha(Colors.black, 0.65),
    borderLineColor: adjustAlpha(Colors.blue, 0.65),
    borderLineSize: 2,
    backgroundColor: adjustAlpha(getBackgroundColor(Colors.blue), 0.25),
  },
})

export type RouteSearchStatus = "base" | "hovered" | "selected"

export function getRouteSearchSymbol(
  status: RouteSearchStatus
): SimpleLineSymbol {
  const config: Record<RouteSearchStatus, { color: Color; width: number }> = {
    base: { color: Colors.gray, width: 3 },
    hovered: { color: Colors.blue, width: 5 },
    selected: { color: Colors.orange, width: 6 },
  }
  const { color, width } = config[status]
  return new SimpleLineSymbol({ color, width })
}
