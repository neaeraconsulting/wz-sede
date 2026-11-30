import React from "react"
import { FieldDeviceDtoTypeEnum as FieldDeviceType } from "@client-api/src"
import { getFieldDeviceIcon } from "../../utils/field-devices/iconMap"

interface FieldDeviceIconProps {
  type: FieldDeviceType
  size?: number
  color?: string
}

export const FieldDeviceIcon: React.FC<FieldDeviceIconProps> = ({
  type,
  size = 24,
  color = "currentColor",
}) => {
  const Icon = getFieldDeviceIcon(type)
  return <Icon size={size} color={color} />
}
