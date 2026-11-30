import { JSX, useState, useEffect } from "react"
import { Link, useNavigate, useParams } from "react-router-dom"
import Loader from "../shared/Loader"
import StateMessage from "../shared/StateMessage"
import { FaRobot } from "react-icons/fa6"
import { BiChevronLeft } from "react-icons/bi"
import { ProjectForm } from "./form/ProjectForm"
import { useProjectsContext } from "../../context/ProjectsContext"
import { useProjectContext } from "../../context/ProjectContext"
import { Alert } from "../shared/Alert"
import type { FieldDeviceDto, ProjectPutDto } from "@client-api"
import { useProject } from "../../hooks/useProject"
import { ConfirmationDialog } from "../shared/ConfirmationDialog"
import { AssignDeviceToRoadEventDialog } from "../field-devices/AssignDeviceToRoadEventDialog"
import FieldDevicesLayers from "../mapping/FieldDevicesLayers"
import { NotificationHistoryButton } from "../shared/NotificationHistory/NotificationHistoryButton"
import { ListNotificationHistoryRecordTypeEnum as NotificationRecordType } from "@client-api"

const ProjectEdit = (): JSX.Element => {
  const { reload, deleteProject } = useProjectsContext()
  const { removeDevice } = useProjectContext()
  const { projectId } = useParams<"projectId">()
  const navigate = useNavigate()
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false)
  const [isDeleting, setIsDeleting] = useState(false)
  const [deleteError, setDeleteError] = useState<string | null>(null)
  const [isRemoveDeviceDialogOpen, setIsRemoveDeviceDialogOpen] =
    useState(false)
  const [deviceToRemove, setDeviceToRemove] = useState<string | undefined>(
    undefined
  )
  const [isRemovingDevice, setIsRemovingDevice] = useState(false)
  const [removeDeviceError, setRemoveDeviceError] = useState<string | null>(
    null
  )
  const [isAssignDeviceDialogOpen, setIsAssignDeviceDialogOpen] =
    useState(false)
  const [validationError, setValidationError] = useState<string | null>(null)

  const parsedProjectId = projectId ? Number(projectId) : undefined

  const { project, projectData, isLoading, error, update, updateError } =
    useProject({
      projectId: parsedProjectId,
    })

  const [devices, setDevices] = useState(projectData?.devices || [])

  // Sync devices when projectData changes
  useEffect(() => {
    if (projectData?.devices) {
      setDevices(projectData.devices)
    }
  }, [projectData?.devices])

  const handleUpdate = (data: ProjectPutDto) => {
    update(data).then((result) => {
      if (result.success) {
        reload()
        navigate("/projects")
      }
    })
  }

  const handleDelete = () => {
    if (!parsedProjectId) return

    setIsDeleting(true)
    setDeleteError(null)
    deleteProject(parsedProjectId)
      .then(() => {
        setIsDeleteDialogOpen(false)
        reload()
        navigate("/projects")
      })
      .catch((error) => {
        console.error("Error deleting project:", error)
        setDeleteError("Something went wrong. Please try again.")
      })
      .finally(() => {
        setIsDeleting(false)
      })
  }

  const handleDeviceAssigned = (device: FieldDeviceDto) => {
    setDevices((prev) => [...prev, device])
  }

  const handleDeviceRemoveClick = (deviceId: string | undefined) => {
    setDeviceToRemove(deviceId)
    setIsRemoveDeviceDialogOpen(true)
    setRemoveDeviceError(null)
  }

  const handleRemoveDevice = () => {
    if (!deviceToRemove || !parsedProjectId) return

    setIsRemovingDevice(true)
    setRemoveDeviceError(null)
    removeDevice(parsedProjectId, deviceToRemove)
      .then(() => {
        setDevices((prev) =>
          prev.filter((device) => device.id !== deviceToRemove)
        )
      })
      .catch((error) => {
        console.error("Error removing device:", error)
        setRemoveDeviceError("Failed to remove device. Please try again.")
      })
      .finally(() => {
        setIsRemoveDeviceDialogOpen(false)
        setDeviceToRemove(undefined)
        setIsRemovingDevice(false)
      })
  }

  return (
    <div className="page w-full">
      <div className="bg-surface sticky top-0 mt-1 p-2 pb-0">
        <Link to="/projects" className="group/link mb-4 flex items-center">
          <BiChevronLeft className="text-sm transition duration-300 group-hover/link:-translate-x-1" />
          Back to Project List
        </Link>
        <div className="me-2 mb-1 flex items-center justify-between">
          <h1>Edit Project</h1>
          {parsedProjectId && project && (
            <NotificationHistoryButton
              recordId={String(parsedProjectId)}
              recordName={project.name ?? "Project"}
              recordType={NotificationRecordType.Project}
            />
          )}
        </div>
        {validationError && <Alert variant="error" message={validationError} />}
      </div>
      <div className="flex-1 overflow-y-auto p-4 pb-0">
        <Loader isLoading={isLoading} />
        {error && (
          <StateMessage
            icon={FaRobot}
            variant="error"
            title="Error loading project"
            message={"Oops, something went wrong while loading the project."}
            className="mx-2 mt-4"
          />
        )}
        {!error && !isLoading && project && (
          <>
            {updateError && (
              <Alert
                variant="error"
                message="Failed to update project"
                details={updateError.toString()}
              />
            )}
            {deleteError && <Alert variant="error" message={deleteError} />}
            {removeDeviceError && (
              <Alert variant="error" message={removeDeviceError} />
            )}
            <ProjectForm
              initialValues={project}
              initialRoadEventTowns={projectData?.roadEvent?.towns}
              devices={devices}
              setValidationError={setValidationError}
              onDeviceAdd={() => setIsAssignDeviceDialogOpen(true)}
              onDeviceRemove={handleDeviceRemoveClick}
              onSubmit={handleUpdate}
              onDelete={() => setIsDeleteDialogOpen(true)}
            />
          </>
        )}
      </div>

      <FieldDevicesLayers
        devices={devices}
        highlightedDeviceId={null}
        setHighlightedDeviceId={() => {}}
      />

      {projectData?.roadEvent?.id && (
        <AssignDeviceToRoadEventDialog
          open={isAssignDeviceDialogOpen}
          onOpenChange={setIsAssignDeviceDialogOpen}
          roadEventId={projectData.roadEvent.id}
          onAssignSuccess={handleDeviceAssigned}
        />
      )}

      <ConfirmationDialog
        open={isDeleteDialogOpen}
        onOpenChange={setIsDeleteDialogOpen}
        title="Delete Project"
        description={`Are you sure you want to delete "${project?.name}"? This action cannot be undone.`}
        confirmLabel="Delete"
        cancelLabel="Cancel"
        variant="danger"
        onConfirm={handleDelete}
        onCancel={() => setDeleteError(null)}
        isLoading={isDeleting}
      />

      <ConfirmationDialog
        open={isRemoveDeviceDialogOpen}
        onOpenChange={setIsRemoveDeviceDialogOpen}
        title="Remove Device"
        description={`Are you sure you want to remove this device from "${project?.name}"? This action cannot be undone.`}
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
    </div>
  )
}
export default ProjectEdit
