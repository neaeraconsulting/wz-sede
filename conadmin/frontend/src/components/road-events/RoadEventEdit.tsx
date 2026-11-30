import React, { useCallback, useEffect, useState } from "react"
import { useParams, Link, useNavigate } from "react-router-dom"
import { RoadEventForm } from "./form/RoadEventForm"
import { useRoadEvent } from "../../hooks/useRoadEvent"
import Loader from "../shared/Loader"
import StateMessage from "../shared/StateMessage"
import { Alert } from "../shared/Alert"
import { FaRobot } from "react-icons/fa6"
import { BiChevronLeft } from "react-icons/bi"
import { roadEventGetDtoToPutDto } from "../../utils/mappers"
import { SubEventFormStatus } from "../../utils/road-sub-event/types"
import RoadSubEventsList from "../road-sub-events/RoadSubEventsList"
import {
  RoadSubEventPutDto as RoadSubEventFormData,
  RoadEventPutDto as RoadEventFormData,
  FieldDeviceDto,
  ProjectGetDto,
} from "@client-api"
import {
  getSubEventFormId,
  isTemporarySubEventFormId,
  prepareRoadSubEventsForSubmission,
  createNewSubEventDraft,
  type RouteDefaults,
} from "../../utils/road-sub-event/formUtils"
import { useRoadEventsContext } from "../../context/RoadEventsContext"
import { ConfirmationDialog } from "../shared/ConfirmationDialog"
import { IoWarning } from "react-icons/io5"
import { useProject } from "../../hooks/useProject"
import { useRoadSubEventValidation } from "../../hooks/useRoadSubEventValidation"
import { useApi } from "../../hooks/useApi"
import { AssignDeviceToRoadEventDialog } from "../field-devices/AssignDeviceToRoadEventDialog"
import { DevicesFormSection } from "../field-devices/DevicesFormSection"
import FieldDevicesLayers from "../mapping/FieldDevicesLayers"

const RoadEventEditPage: React.FC = () => {
  const { id } = useParams<{ id: string }>()
  const roadEventId = id ? Number(id) : undefined
  const [submitError, setSubmitError] = useState<string | null>(null)
  const [roadEventFormData, setRoadEventFormData] = useState<
    RoadEventFormData | undefined
  >(undefined)
  const [roadSubEventsData, setRoadSubEventsData] = useState<
    RoadSubEventFormData[]
  >([])
  const [subEventStatuses, setSubEventStatuses] = useState<
    Map<string, SubEventFormStatus>
  >(new Map())
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false)
  const [isDeleting, setIsDeleting] = useState(false)
  const [deleteError, setDeleteError] = useState<string | null>(null)
  // Track selected project separately from the form (project assignment is handled via separate API)
  const [selectedProjectId, setSelectedProjectId] = useState<
    number | undefined
  >(undefined)
  const [devices, setDevices] = useState<FieldDeviceDto[]>([])
  const [isAssignDeviceDialogOpen, setIsAssignDeviceDialogOpen] =
    useState(false)
  const [isRemoveDeviceDialogOpen, setIsRemoveDeviceDialogOpen] =
    useState(false)
  const [deviceToRemove, setDeviceToRemove] = useState<string | undefined>(
    undefined
  )
  const [isRemovingDevice, setIsRemovingDevice] = useState(false)
  const [removeDeviceError, setRemoveDeviceError] = useState<string | null>(
    null
  )
  const navigate = useNavigate()
  const { reload, deleteRoadEvent } = useRoadEventsContext()
  const { fieldDeviceApi } = useApi()

  const {
    roadEvent,
    loading,
    error,
    updateRoadEvent,
    assignToProject,
    unassignFromProject,
  } = useRoadEvent({
    roadEventId,
    enabled: !!roadEventId,
  })

  const { projectData: currentProject, isLoading: projectLoading } = useProject(
    {
      projectId: roadEvent?.projectId,
    }
  )

  const {
    validationError,
    setValidationError,
    invalidSubEventKeys,
    validateSubEvents,
  } = useRoadSubEventValidation(roadSubEventsData, subEventStatuses)

  // Sync devices
  useEffect(() => {
    if (roadEvent?.devices) {
      setDevices(roadEvent.devices)
    }
  }, [roadEvent?.devices])

  // Initialize form data and sub-event statuses only when road event is loaded from server
  useEffect(() => {
    if (!roadEvent) {
      setRoadEventFormData(undefined)
      setRoadSubEventsData([])
      setSelectedProjectId(undefined)
      return
    }

    const formData = roadEventGetDtoToPutDto(roadEvent)
    setRoadEventFormData(formData)
    setRoadSubEventsData(formData.roadSubEvents)
    setSelectedProjectId(roadEvent.projectId)

    // Initialize sub-event statuses only on initial load
    const initialStatuses = new Map<string, SubEventFormStatus>()
    formData.roadSubEvents.forEach((subEvent, idx) => {
      initialStatuses.set(
        getSubEventFormId(subEvent, idx),
        SubEventFormStatus.unchanged
      )
    })

    setSubEventStatuses(initialStatuses)
  }, [roadEvent])

  const handleRoadSubEventUpdate = (
    updatedSubEvent: RoadSubEventFormData,
    subEventKey: string
  ) => {
    setRoadSubEventsData((prev) =>
      prev.map((se, idx) =>
        getSubEventFormId(se, idx) === subEventKey ? updatedSubEvent : se
      )
    )
  }

  const handleSubEventChange = (
    subEventKey: string,
    status: SubEventFormStatus,
    updatedData?: RoadSubEventFormData
  ) => {
    // Update status map
    setSubEventStatuses((prev) => new Map(prev).set(subEventKey, status))

    if (
      status === SubEventFormStatus.deleted &&
      isTemporarySubEventFormId(subEventKey)
    ) {
      setRoadSubEventsData((prev) =>
        prev.filter((se, idx) => getSubEventFormId(se, idx) !== subEventKey)
      )
      // Remove status entry for deleted temporary sub-event
      setSubEventStatuses((prevStatuses) => {
        const newStatuses = new Map(prevStatuses)
        newStatuses.delete(subEventKey)
        return newStatuses
      })
      return
    }

    if (updatedData) {
      handleRoadSubEventUpdate(updatedData, subEventKey)
    }
  }

  const handleAddNewSubEvent = (routeDefaults?: RouteDefaults) => {
    const newSubEvent = createNewSubEventDraft(routeDefaults)
    const newSubEventKey = getSubEventFormId(
      newSubEvent,
      roadSubEventsData.length
    )
    // Assign temporary string ID for tracking during form editing
    newSubEvent.id = newSubEventKey

    // Cast to RoadSubEventFormData for state - the string ID will be stripped
    // before API submission in prepareRoadSubEventsForSubmission
    setRoadSubEventsData((prev) => [
      ...prev,
      newSubEvent as RoadSubEventFormData,
    ])
  }

  const handleDeviceAssigned = useCallback((device: FieldDeviceDto) => {
    setDevices((prev) => [...prev, device])
  }, [])

  const handleDeviceRemoveClick = (deviceId: string | undefined) => {
    setDeviceToRemove(deviceId)
    setIsRemoveDeviceDialogOpen(true)
    setRemoveDeviceError(null)
  }

  const handleRemoveDevice = () => {
    if (!deviceToRemove || !roadEventId) return

    setIsRemovingDevice(true)
    setRemoveDeviceError(null)
    fieldDeviceApi
      .unassignDeviceFromRoadEvent({ deviceId: deviceToRemove, roadEventId })
      .then(() => {
        setDevices((prev) => prev.filter((d) => d.id !== deviceToRemove))
      })
      .catch((err) => {
        console.error("Error removing device:", err)
        setRemoveDeviceError("Failed to remove device. Please try again.")
      })
      .finally(() => {
        setIsRemoveDeviceDialogOpen(false)
        setDeviceToRemove(undefined)
        setIsRemovingDevice(false)
      })
  }

  // Handle project selection changes from the form
  const handleProjectChange = useCallback((project: ProjectGetDto | null) => {
    setSelectedProjectId(project?.id)
  }, [])

  const handleSubmit = async (data: RoadEventFormData) => {
    setSubmitError(null)

    // Use roadSubEventsData directly since the form doesn't register this field
    const filteredSubEvents = prepareRoadSubEventsForSubmission(
      roadSubEventsData,
      subEventStatuses
    )

    const originalProjectId = roadEvent?.projectId

    try {
      await updateRoadEvent({
        ...data,
        roadSubEvents: filteredSubEvents,
      })

      // Handle project assignment changes after successful road event update
      if (roadEventId && selectedProjectId !== originalProjectId) {
        if (selectedProjectId) {
          // Assign to new project
          await assignToProject(roadEventId, selectedProjectId)
        } else if (originalProjectId) {
          // Unassign from project (was assigned, now cleared)
          await unassignFromProject(roadEventId)
        }
      }

      navigate("/road-events")
    } catch {
      // TODO: Improve error handling
      setSubmitError("Something went wrong. Please try again.")
    }
  }

  const handleDelete = useCallback(async () => {
    if (!roadEventId) return

    setIsDeleting(true)
    setDeleteError(null)
    deleteRoadEvent(roadEventId)
      .then(() => {
        setIsDeleteDialogOpen(false)
        reload()
        navigate("/road-events")
      })
      .catch((error) => {
        console.error("Error deleting road event:", error)
        setDeleteError("Failed to delete road event. Please try again.")
      })
      .finally(() => setIsDeleting(false))
  }, [roadEventId, deleteRoadEvent, reload, navigate])

  return (
    <div className="page w-full">
      <div className="bg-surface sticky top-0 mt-1 p-2 pb-0">
        <Link to="/road-events" className="group/link mb-4 flex items-center">
          <BiChevronLeft className="text-sm transition duration-300 group-hover/link:-translate-x-1" />
          Back to Road Events List
        </Link>
        <h1>Edit Road Event</h1>
      </div>

      <div className="flex-1 overflow-y-auto p-4 pb-0">
        <Loader isLoading={loading} />

        {error && (
          <StateMessage
            icon={FaRobot}
            variant="error"
            title="Error loading road event"
            message="Oops, something went wrong while loading the road event."
            className="mx-2 mt-4"
          />
        )}

        {!error && !loading && roadEventFormData && (
          <>
            {submitError && <Alert variant="error" message={submitError} />}
            {validationError && (
              <Alert variant="error" message={validationError} />
            )}

            {removeDeviceError && (
              <Alert variant="error" message={removeDeviceError} />
            )}
            <RoadEventForm
              initialValues={roadEventFormData}
              initialTowns={roadEvent?.towns}
              currentProject={currentProject}
              projectLoading={projectLoading}
              onProjectChange={handleProjectChange}
              onSubmit={handleSubmit}
              isSubmitting={false}
              onDelete={() => setIsDeleteDialogOpen(true)}
              validateRoadSubEvents={validateSubEvents}
              onValidationError={setValidationError}
              devicesSection={
                <DevicesFormSection
                  devices={devices}
                  onDeviceAdd={() => setIsAssignDeviceDialogOpen(true)}
                  onDeviceRemove={handleDeviceRemoveClick}
                />
              }
            />

            <RoadSubEventsList
              subEvents={roadSubEventsData}
              onChange={handleSubEventChange}
              subEventStatuses={subEventStatuses}
              onAddNew={handleAddNewSubEvent}
              invalidSubEventKeys={invalidSubEventKeys}
            />
          </>
        )}
      </div>

      <FieldDevicesLayers
        devices={devices}
        highlightedDeviceId={null}
        setHighlightedDeviceId={() => {}}
      />

      {roadEventId && (
        <AssignDeviceToRoadEventDialog
          open={isAssignDeviceDialogOpen}
          onOpenChange={setIsAssignDeviceDialogOpen}
          roadEventId={roadEventId}
          onAssignSuccess={handleDeviceAssigned}
        />
      )}

      <ConfirmationDialog
        open={isRemoveDeviceDialogOpen}
        onOpenChange={setIsRemoveDeviceDialogOpen}
        title="Remove Device"
        description="Are you sure you want to remove this device from the road event?"
        confirmLabel="Remove"
        cancelLabel="Cancel"
        variant="danger"
        onConfirm={handleRemoveDevice}
        onCancel={() => {
          setRemoveDeviceError(null)
          setDeviceToRemove(undefined)
        }}
        isLoading={isRemovingDevice}
      />

      <ConfirmationDialog
        open={isDeleteDialogOpen}
        onOpenChange={setIsDeleteDialogOpen}
        title="Delete Road Event"
        description={
          <>
            <p>
              Are you sure you want to delete &quot;{roadEvent?.name}&quot;?
              This action cannot be undone.
            </p>
            {deleteError && (
              <p className="mt-3 flex items-center text-center text-red-600 dark:text-red-400">
                <IoWarning className="me-1" />
                {deleteError}
              </p>
            )}
          </>
        }
        confirmLabel="Delete"
        cancelLabel="Cancel"
        variant="danger"
        onConfirm={handleDelete}
        isLoading={isDeleting}
      />
    </div>
  )
}

export default RoadEventEditPage
