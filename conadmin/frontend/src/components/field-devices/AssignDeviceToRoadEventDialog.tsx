import { useState } from "react"
import * as Dialog from "@radix-ui/react-dialog"
import { FieldDeviceDto as Device } from "@client-api"
import { useFieldDevices } from "../../hooks/lookups/useFieldDevices"
import { useApi } from "../../hooks/useApi"
import { Button } from "../shared/Button"
import { ComboBox } from "../shared/forms/combo-box/ComboBox"
import { Alert } from "../shared/Alert"

export interface AssignDeviceToRoadEventDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  roadEventId: number
  onAssignSuccess?: (device: Device) => void
}

export const AssignDeviceToRoadEventDialog = ({
  open,
  onOpenChange,
  roadEventId,
  onAssignSuccess,
}: AssignDeviceToRoadEventDialogProps) => {
  const [searchQuery, setSearchQuery] = useState("")
  const [selectedDevice, setSelectedDevice] = useState<Device | null>(null)
  const [isAssigning, setIsAssigning] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const { fieldDeviceApi } = useApi()

  const { options, fieldDevices, loading } = useFieldDevices({
    term: searchQuery,
    enabled: open && !selectedDevice,
  })

  const resetForm = () => {
    setSearchQuery("")
    setSelectedDevice(null)
    setError(null)
  }

  const handleSelectDevice = (deviceId: string) => {
    const device = fieldDevices.find((d) => d.id === deviceId)
    if (!device) return

    setSelectedDevice(device)
    setSearchQuery("")
  }

  const handleAssign = async () => {
    if (!selectedDevice?.id) return

    setIsAssigning(true)
    setError(null)
    try {
      await fieldDeviceApi.assignDeviceToRoadEvent({
        deviceId: selectedDevice.id,
        roadEventId,
      })
      onAssignSuccess?.(selectedDevice)
      resetForm()
      onOpenChange(false)
    } catch (err) {
      console.error("Failed to assign device:", err)
      setError("Failed to assign device to road event.")
    } finally {
      setIsAssigning(false)
    }
  }

  const handleCancel = () => {
    resetForm()
    onOpenChange(false)
  }

  const handleOpenChange = (open: boolean) => {
    if (!open) resetForm()
    onOpenChange(open)
  }

  return (
    <Dialog.Root open={open} onOpenChange={handleOpenChange}>
      <Dialog.Portal>
        <Dialog.Overlay className="fixed inset-0 z-50 bg-black/50" />
        <Dialog.Content className="bg-surface fixed top-1/3 left-1/2 z-50 w-full max-w-lg -translate-x-1/2 -translate-y-1/2 rounded-lg p-6 shadow-lg focus:outline-none">
          <div className="flex flex-col gap-4">
            <div className="flex flex-col gap-2">
              <Dialog.Title className="text-ink text-lg font-semibold">
                Assign Device to Road Event
              </Dialog.Title>
              <Dialog.Description asChild>
                <div className="text-muted-ink text-sm">
                  Select an unassigned device to add to this road event
                </div>
              </Dialog.Description>
            </div>

            {error && <Alert variant="error" message={error} />}

            {!selectedDevice && (
              <ComboBox<string>
                id="device-combo"
                labelText="Search Devices"
                inputValue={searchQuery}
                onInputValueChange={setSearchQuery}
                value={null}
                onSelect={handleSelectDevice}
                options={options}
                placeholder="Search by name, serial, or model..."
                isLoading={loading}
                loadingText="Searching devices..."
                noResultsText="No unassigned devices found"
              />
            )}

            {selectedDevice && (
              <div className="bg-page border-divider-color rounded border p-3">
                <div className="mb-1 flex items-center justify-between">
                  <span className="text-muted-ink text-sm font-medium">
                    Selected Device
                  </span>
                  <Button variant="outline" size="sm" onClick={resetForm}>
                    Change
                  </Button>
                </div>
                <div className="text-ink text-base font-semibold">
                  {selectedDevice.name ?? "Unnamed Device"}
                </div>
                {selectedDevice.serialNumber && (
                  <div className="text-muted-ink text-sm">
                    {selectedDevice.serialNumber}
                  </div>
                )}
              </div>
            )}

            <div className="flex justify-end gap-2">
              <Button
                variant="outline"
                onClick={handleCancel}
                disabled={isAssigning}>
                Cancel
              </Button>
              <Button
                variant="primary"
                onClick={handleAssign}
                disabled={isAssigning || !selectedDevice}>
                {isAssigning ? "Assigning..." : "Assign Device"}
              </Button>
            </div>
          </div>
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  )
}
