import {
  FieldDeviceDtoStatusEnum as FieldDeviceStatus,
  FieldDeviceDtoTypeEnum as FieldDeviceType,
  RoadSubEventGetDtoLayerTypeEnum as RoadSubEventLayerTypeEnum,
} from "@client-api"
import { LegendSection } from "../../context/MapContext"
import {
  Colors,
  colorToRgbaCssString,
  getColorShade,
  getDeviceStatusColor,
} from "./Colors"
import { getFieldDeviceIcon } from "../field-devices/iconMap"
import { getLayerTypeIcon } from "../road-sub-event/iconMap"
import { enumToTitleCase } from "../textFormatting"

const LAYER_TYPE_LABEL_OVERRIDES: Partial<
  Record<RoadSubEventLayerTypeEnum, string>
> = {
  [RoadSubEventLayerTypeEnum.Base]: "Vehicle Impact",
}

export const ROAD_EVENT_LEGEND: LegendSection = {
  title: "Road Events",
  items: Object.values(RoadSubEventLayerTypeEnum).map((layerType) => ({
    label: LAYER_TYPE_LABEL_OVERRIDES[layerType] ?? enumToTitleCase(layerType),
    color: colorToRgbaCssString(Colors.blue),
    Icon: getLayerTypeIcon(layerType),
    swatch: "line" as const,
  })),
}

export const DEVICE_STATUS_LEGEND: LegendSection = {
  title: "Device Status",
  items: Object.values(FieldDeviceStatus).map((status) => {
    const primary = getDeviceStatusColor(status)
    return {
      label: enumToTitleCase(status),
      color: colorToRgbaCssString(getColorShade(primary, 110)),
      borderColor: colorToRgbaCssString(primary),
    }
  }),
}

export const DEVICE_TYPE_LEGEND: LegendSection = {
  title: "Device Types",
  grid: true,
  items: Object.values(FieldDeviceType).map((type) => ({
    label: enumToTitleCase(type),
    Icon: getFieldDeviceIcon(type),
  })),
}
