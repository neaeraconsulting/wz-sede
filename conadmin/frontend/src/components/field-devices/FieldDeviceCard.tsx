import React, { forwardRef } from "react"
import {
  FieldDeviceDto as Device,
  FieldDeviceDtoStatusEnum as DeviceStatus,
  FieldDeviceDtoTypeEnum as DeviceType,
  ListNotificationHistoryRecordTypeEnum as NotificationRecordType,
} from "@client-api"
import { FaMapLocation } from "react-icons/fa6"
import ExpandableCard from "../shared/ExpandableCard"
import { FieldDeviceIcon } from "./FieldDeviceIcons"
import FieldDeviceStatusCircle from "./FieldDeviceStatusCircle"
import { NotificationHistoryButton } from "../shared/NotificationHistory/NotificationHistoryButton"

interface FieldDeviceCardProps {
  device: Device
  actions?: React.ReactNode
  isExpanded?: boolean
  onToggle?: (isOpen: boolean) => void
}

const FieldDeviceCard = forwardRef<HTMLDivElement, FieldDeviceCardProps>(
  ({ device, actions, isExpanded, onToggle }, ref) => {
    const locationText = device.geoJSON
      ? `${device.geoJSON.coordinates[1].toFixed(4)}, ${device.geoJSON.coordinates[0].toFixed(4)}`
      : ""

    const summary = (
      <div className="flex items-center justify-between gap-3 p-2 text-5xl">
        <FieldDeviceStatusCircle status={device.status || DeviceStatus.Unknown}>
          <FieldDeviceIcon type={device.type || DeviceType.Unknown} size={24} />
        </FieldDeviceStatusCircle>
        <div className="flex flex-wrap items-center space-x-2">
          <span className="text-base font-semibold capitalize">
            {device.name}
          </span>
          {locationText && (
            <div className="location-text flex items-center space-x-1 text-sm">
              <FaMapLocation className="mb-0.5 text-sm" />
              <span>{locationText}</span>
            </div>
          )}
        </div>
      </div>
    )

    return (
      <div
        ref={ref}
        className={
          isExpanded
            ? "rounded-lg ring-2 ring-blue-500 ring-offset-2 dark:ring-offset-gray-900"
            : ""
        }>
        <ExpandableCard
          summary={summary}
          actions={actions}
          onToggle={onToggle}
          open={isExpanded}>
          <div className="space-y-2">
            <p className="text-sm">
              <strong>Firmware:</strong> {device.firmwareVersion ?? "N/A"}{" "}
              <strong>Model:</strong> {device.model ?? "N/A"}{" "}
              <strong>Serial:</strong> {device.serialNumber ?? "N/A"}
            </p>
            <div className="flex items-center justify-between gap-4">
              <div className="text-ink flex flex-col text-xs">
                <span>
                  Created:{" "}
                  {device.createdAt ? device.createdAt.toLocaleString() : "--"}
                </span>
                <span>
                  Updated:{" "}
                  {device.lastUpdatedAt
                    ? device.lastUpdatedAt.toLocaleString()
                    : "--"}
                </span>
              </div>
              <NotificationHistoryButton
                recordId={device.id!}
                recordName={device.name || "Device"}
                recordType={NotificationRecordType.Device}
              />
            </div>
          </div>
        </ExpandableCard>
      </div>
    )
  }
)

FieldDeviceCard.displayName = "FieldDeviceCard"
export default FieldDeviceCard
