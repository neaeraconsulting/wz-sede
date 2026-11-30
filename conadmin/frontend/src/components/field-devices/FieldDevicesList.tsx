import { useState, useRef, useEffect, JSX } from "react"
import Loader from "../shared/Loader"
import StateMessage from "../shared/StateMessage"
import FieldDeviceCard from "./FieldDeviceCard"
import { PiSealCheckDuotone, PiWarningFill } from "react-icons/pi"
import { GiSadCrab } from "react-icons/gi"
import TabNavigation from "../shared/TabNavigation"
import { AssignDeviceToProjectDialog } from "./AssignDeviceToProjectDialog"
import { Button } from "../shared/Button"
import SearchBox from "../shared/SearchBox"
import { useFieldDevicesQuery } from "../../hooks/field-devices/useFieldDevicesQuery"
import {
  FieldDeviceQueryParams,
  FieldDeviceSortOption,
  useFieldDeviceQueryParams,
} from "../../hooks/field-devices/useFieldDeviceQueryParams"
import { FaEraser } from "react-icons/fa6"
import { FieldDeviceFilterPopover } from "./FieldDeviceFilterPopover"
import FieldDevicesLayers from "../mapping/FieldDevicesLayers"
import { SortSelect } from "../shared/SortSelect"
import { useUser } from "../../hooks/useUser"

const FieldDeviceList = (): JSX.Element => {
  const { canEdit } = useUser()
  const { params, update, reset } = useFieldDeviceQueryParams()
  const [dialogOpen, setDialogOpen] = useState(false)
  const [selectedDevice, setSelectedDevice] = useState<{
    id: string
    name: string
  } | null>(null)
  const [highlightedDeviceId, setHighlightedDeviceId] = useState<string | null>(
    null
  )
  const cardRefs = useRef<Map<string, HTMLDivElement>>(new Map())

  useEffect(() => {
    if (highlightedDeviceId) {
      cardRefs.current
        .get(highlightedDeviceId)
        ?.scrollIntoView({ behavior: "smooth", block: "center" })
    }
  }, [highlightedDeviceId])

  const { devices, availableModels, loading, error, refetch } =
    useFieldDevicesQuery({
      searchQuery: params.search,
      sortBy: params.sort,
      models: params.models,
      types: params.types,
      statuses: params.statuses,
    })

  const hasFiltersOrSearch =
    params.search ||
    params.models.length > 0 ||
    params.types.length > 0 ||
    params.statuses.length > 0

  const handleSearchChange = (updates: Partial<FieldDeviceQueryParams>) => {
    setHighlightedDeviceId(null)
    update(updates)
  }

  const onSearchChange = (v: string) => handleSearchChange({ search: v })
  // Call update directly for sort changes since we don't need to reset highlighted device
  const onSortChange = (v: FieldDeviceSortOption) => update({ sort: v })
  const onFiltersChange = (f: {
    models: string[]
    types: string[]
    statuses: string[]
  }) =>
    handleSearchChange({
      models: f.models,
      types: f.types,
      statuses: f.statuses,
    })

  const handleOpenDialog = (deviceId: string, deviceName: string) => {
    setSelectedDevice({ id: deviceId, name: deviceName })
    setDialogOpen(true)
  }

  const handleCardToggle = (deviceId: string) => (isOpen: boolean) => {
    if (isOpen) {
      setHighlightedDeviceId(deviceId)
    } else if (highlightedDeviceId === deviceId) {
      setHighlightedDeviceId(null)
    }
  }

  return (
    <div className="page w-full">
      <FieldDevicesLayers
        devices={devices}
        highlightedDeviceId={highlightedDeviceId}
        setHighlightedDeviceId={setHighlightedDeviceId}
      />
      <div className="p-4">
        <div className="mb-2 flex items-center justify-between">
          <h1>Unassigned Devices</h1>
        </div>
        <div className="mt-2 flex items-center">
          <SearchBox
            placeholder="Search devices..."
            value={params.search}
            onChange={onSearchChange}
            className="shadow"
          />
          <div className="ms-4">
            <FieldDeviceFilterPopover
              models={params.models}
              types={params.types}
              statuses={params.statuses}
              availableModels={availableModels}
              onFiltersChange={onFiltersChange}
            />
          </div>
          <SortSelect<FieldDeviceSortOption>
            value={params.sort}
            onChange={onSortChange}
            options={[
              { value: "lastUpdated", label: "Recently Updated" },
              { value: "name", label: "Name" },
              { value: "type", label: "Type" },
              { value: "status", label: "Status" },
              { value: "createdAt", label: "Date Created" },
            ]}
          />
        </div>
        <TabNavigation />
      </div>
      <div className="h-full flex-1 overflow-auto p-4 pt-1">
        <Loader isLoading={loading} />
        {error && (
          <StateMessage
            variant="error"
            icon={PiWarningFill}
            title="Something Went Wrong!"
            message="This is awkward... Please try again later."
          />
        )}
        {!error &&
          !loading &&
          devices.length === 0 &&
          (hasFiltersOrSearch ? (
            <StateMessage
              icon={GiSadCrab}
              variant="info"
              title="No Devices Match Your Search!"
              message="Try adjusting your filters or search and try again.">
              <Button icon={<FaEraser />} onClick={reset} className="mt-4">
                Clear Filters & Search
              </Button>
            </StateMessage>
          ) : (
            <StateMessage
              icon={PiSealCheckDuotone}
              variant="info"
              title="No Unassigned Devices"
              message="You are all caught up! Check back later."
            />
          ))}

        <ul className="space-y-2">
          {!loading &&
            devices.map((device) => (
              <FieldDeviceCard
                key={device.id}
                ref={(card) => {
                  if (card && device.id) cardRefs.current.set(device.id, card)
                }}
                device={device}
                isExpanded={highlightedDeviceId === device.id}
                onToggle={handleCardToggle(device.id!)}
                actions={
                  canEdit ? (
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() =>
                        handleOpenDialog(device.id!, device.name || "Device")
                      }>
                      + Assign to Project
                    </Button>
                  ) : undefined
                }
              />
            ))}
        </ul>

        {canEdit && selectedDevice && (
          <AssignDeviceToProjectDialog
            open={dialogOpen}
            onOpenChange={setDialogOpen}
            device={selectedDevice}
            onAssignSuccess={refetch}
          />
        )}
      </div>
    </div>
  )
}

export default FieldDeviceList
