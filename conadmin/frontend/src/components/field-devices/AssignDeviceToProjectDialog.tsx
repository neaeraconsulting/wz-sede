import { useState } from "react"
import * as Dialog from "@radix-ui/react-dialog"
import { FieldDeviceDto as Device, ProjectGetDto as Project } from "@client-api"
import { useApi } from "../../hooks/useApi"
import { Button } from "../shared/Button"
import { ComboBox } from "../shared/forms/combo-box/ComboBox"
import { Alert } from "../shared/Alert"
import { useProjects } from "../../hooks/lookups/useProjects"

export interface AssignDeviceToProjectDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  device: Device
  onAssignSuccess?: () => void
}

export const AssignDeviceToProjectDialog = ({
  open,
  onOpenChange,
  device,
  onAssignSuccess,
}: AssignDeviceToProjectDialogProps) => {
  const [searchQuery, setSearchQuery] = useState("")
  const [selectedProject, setSelectedProject] = useState<Project | null>(null)
  const [isAssigning, setIsAssigning] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const { fieldDeviceApi } = useApi()

  const { options, projects, loading } = useProjects({
    term: searchQuery,
    size: 20,
    enabled: open && !selectedProject,
  })

  const resetForm = () => {
    setSearchQuery("")
    setSelectedProject(null)
    setError(null)
  }

  const handleSelectProject = (projectId: number) => {
    const project = projects.find((p) => p.id === projectId)
    if (!project) return

    setSelectedProject(project)
    setSearchQuery("")
  }

  const handleAssign = async () => {
    if (!selectedProject?.roadEvent?.id || !device.id) {
      return
    }

    setIsAssigning(true)
    setError(null)
    try {
      await fieldDeviceApi.assignDeviceToRoadEvent({
        deviceId: device.id,
        roadEventId: selectedProject.roadEvent.id,
      })
      resetForm()
      onOpenChange(false)
      onAssignSuccess?.()
    } catch (err) {
      console.error("Failed to assign device:", err)
      setError("Failed to assign device to project.")
    } finally {
      setIsAssigning(false)
    }
  }

  const handleCancel = () => {
    resetForm()
    onOpenChange(false)
  }

  const handleOpenChange = (open: boolean) => {
    if (!open) {
      resetForm()
    }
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
                Assign Device to Project
              </Dialog.Title>
              <Dialog.Description asChild>
                <div className="text-muted-ink text-sm">
                  Assign <span className="font-medium">{device.name}</span> to a
                  project.
                </div>
              </Dialog.Description>
            </div>

            {selectedProject && !selectedProject.roadEvent && (
              <Alert
                variant="error"
                message="This project does not have an associated road event and cannot be assigned a device."
              />
            )}
            {error && <Alert variant="error" message={error} />}

            {!selectedProject && (
              <ComboBox<number>
                id={`project-combo-${device.id}`}
                labelText="Search Projects"
                inputValue={searchQuery}
                onInputValueChange={setSearchQuery}
                value={null}
                onSelect={handleSelectProject}
                options={options}
                placeholder="Search projects by name..."
                isLoading={loading}
                loadingText="Searching projects..."
                noResultsText="No projects found"
              />
            )}

            {selectedProject && (
              <div className="bg-page border-divider-color rounded border p-3">
                <div className="mb-1 flex items-center justify-between">
                  <span className="text-muted-ink text-sm font-medium">
                    Selected Project
                  </span>
                  <Button variant="outline" size="sm" onClick={resetForm}>
                    Change
                  </Button>
                </div>
                <div className="text-ink text-base font-semibold">
                  {selectedProject.name ?? "Unnamed Project"}
                </div>
                {selectedProject.status && (
                  <div className="text-muted-ink text-sm">
                    {selectedProject.status}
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
                disabled={isAssigning || !selectedProject?.roadEvent?.id}>
                {isAssigning ? "Assigning..." : "Assign to Project"}
              </Button>
            </div>
          </div>
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  )
}
