import { IconType } from "react-icons"
import {
  FaLocationCrosshairs,
  FaCarOn,
  FaTrafficLight,
  FaTruck,
} from "react-icons/fa6"
import { GiSplitArrows, GiCctvCamera, GiDirectionSigns } from "react-icons/gi"
import { GrBeacon, GrUserWorker } from "react-icons/gr"
import { IoAlertCircleOutline } from "react-icons/io5"
import { MdConnectedTv } from "react-icons/md"
import { FieldDeviceDtoTypeEnum as FieldDeviceType } from "@client-api"

const fieldDeviceIconMap: Record<FieldDeviceType, IconType> = {
  UNKNOWN: IoAlertCircleOutline,
  ARROW_BOARD: GiSplitArrows,
  CAMERA: GiCctvCamera,
  DYNAMIC_MESSAGE_SIGN: MdConnectedTv,
  FLASHING_BEACON: GrBeacon,
  HYBRID_SIGN: GiDirectionSigns,
  LOCATION_MARKER: FaLocationCrosshairs,
  TRAFFIC_SENSOR: FaCarOn,
  TRAFFIC_SIGNAL: FaTrafficLight,
  MOBILE_VEHICLE: FaTruck,
  FIELD_WORKER: GrUserWorker,
}

/**
 * Get the raw IconType for a field‐device.
 * Falls back to IoAlertCircleOutline if the type is missing.
 */
export function getFieldDeviceIcon(type: FieldDeviceType): IconType {
  return fieldDeviceIconMap[type] ?? IoAlertCircleOutline
}
