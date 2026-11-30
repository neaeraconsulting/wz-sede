import React, { ReactNode } from "react"
import { FieldDeviceDtoStatusEnum as FieldDeviceDtoStatus } from "@client-api"

type FieldDeviceStatus =
  (typeof FieldDeviceDtoStatus)[keyof typeof FieldDeviceDtoStatus]

interface FieldDeviceStatusCircleProps {
  status: FieldDeviceStatus
  children?: ReactNode
}

const getStatusClasses = (status: FieldDeviceStatus) => {
  switch (status) {
    case FieldDeviceDtoStatus.Ok:
      return [
        "bg-green-100",
        "border",
        "border-green-200",
        "text-green-800",
        "dark:bg-green-700",
        "dark:border-green-600",
        "dark:text-green-100",
      ].join(" ")
    case FieldDeviceDtoStatus.Warning:
      return [
        "bg-yellow-100",
        "border",
        "border-yellow-200",
        "text-yellow-800",
        "dark:bg-yellow-700",
        "dark:border-yellow-600",
        "dark:text-yellow-100",
      ].join(" ")
    case FieldDeviceDtoStatus.Error:
      return [
        "bg-red-100",
        "border",
        "border-red-200",
        "text-red-800",
        "dark:bg-red-700",
        "dark:border-red-600",
        "dark:text-red-100",
      ].join(" ")
    default:
      return [
        "bg-gray-100",
        "border",
        "border-gray-200",
        "text-gray-800",
        "dark:bg-gray-700",
        "dark:border-gray-600",
        "dark:text-gray-100",
      ].join(" ")
  }
}

const FieldDeviceStatusCircle: React.FC<FieldDeviceStatusCircleProps> = ({
  status,
  children,
}) => {
  const classes = getStatusClasses(status)
  return (
    <span
      className={`inline-flex aspect-square min-h-5 min-w-5 items-center justify-center rounded-full p-3 ${classes}`}>
      {children}
    </span>
  )
}

export default FieldDeviceStatusCircle
