import { FieldDeviceDto as Device } from "@client-api"
import { IoWarning } from "react-icons/io5"
import { Button } from "../shared/Button"
import FieldDeviceCard from "./FieldDeviceCard"

interface DevicesFormSectionProps {
  devices: Device[]
  onDeviceAdd?: () => void
  onDeviceRemove?: (deviceId: Device["id"]) => void
}

export const DevicesFormSection = ({
  devices,
  onDeviceAdd,
  onDeviceRemove,
}: DevicesFormSectionProps) => {
  return (
    <fieldset>
      <div className="mb-3 flex items-center justify-between">
        <legend className="text-sm font-medium">Devices</legend>
        {onDeviceAdd && (
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={onDeviceAdd}>
            + Add Device
          </Button>
        )}
      </div>
      <ul className="mb-5 space-y-2">
        {devices.length > 0 ? (
          devices.map((device) => (
            <FieldDeviceCard
              key={device.id}
              device={device}
              actions={
                onDeviceRemove && (
                  <Button
                    type="button"
                    variant="danger"
                    onClick={() => onDeviceRemove(device.id)}>
                    Remove
                  </Button>
                )
              }
            />
          ))
        ) : (
          <p className="text-muted-foreground ms-3 flex items-center gap-2 text-sm">
            <IoWarning className="inline text-lg" />
            No devices assigned.
          </p>
        )}
      </ul>
    </fieldset>
  )
}
