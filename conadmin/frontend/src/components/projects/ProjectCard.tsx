import { forwardRef, useState } from "react"
import { ProjectGetDto as Project } from "@client-api"
import { FaLocationDot } from "react-icons/fa6"
import { FaTrash } from "react-icons/fa"
import { Button } from "../shared/Button"
import ProjectStatusCircle from "./ProjectStatusCircle"
import ProjectCardContact from "./ProjectCardContact"
import { useNavigate } from "react-router-dom"
import ExpandableCard from "../shared/ExpandableCard"
import ProjectCardFooter from "./ProjectCardFooter"
import { useProjectsContext } from "../../context/ProjectsContext"
import { ConfirmationDialog } from "../shared/ConfirmationDialog"
import { Alert } from "../shared/Alert"
import { formatLocationText } from "../../utils/textFormatting"
import { useUser } from "../../hooks/useUser"

const ProjectCard = forwardRef<HTMLDivElement, { project: Project }>(
  ({ project }, ref) => {
    const navigate = useNavigate()
    const { canEdit } = useUser()
    const { setHighlightedProjectId, highlightedProjectId, deleteProject } =
      useProjectsContext()
    const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false)
    const [isDeleting, setIsDeleting] = useState(false)
    const [deleteError, setDeleteError] = useState<string | null>(null)
    const isExpanded = highlightedProjectId === project.id
    const locationText = formatLocationText(project?.roadEvent?.roadSubEvents)

    const summary = (
      <div className="flex flex-col justify-between">
        <div className="flex flex-wrap items-center space-x-2">
          <ProjectStatusCircle
            status={project.status}
            startAt={project.startAt}
            endAt={project.endAt}
          />
          <h4 className="capitalize">{project.name}</h4>
          {locationText && (
            <div className="location-text flex items-center space-x-1 text-sm text-nowrap">
              <FaLocationDot className="mb-0.5 text-sm" />
              <p className="body2 mt-0.5">{locationText}</p>
            </div>
          )}
        </div>
        <ProjectCardFooter
          status={project.status}
          districts={project.districts}
          towns={project?.roadEvent?.towns}
          startAt={project.startAt}
          endAt={project.endAt}
        />
      </div>
    )

    const handleDelete = async () => {
      setIsDeleting(true)
      setDeleteError(null)
      try {
        await deleteProject(project.id)
        setIsDeleteDialogOpen(false)
      } catch (error) {
        console.error("Error deleting project:", error)
        setDeleteError("Something went wrong. Please try again.")
      } finally {
        setIsDeleting(false)
      }
    }

    const actions = (
      <div className="flex gap-2">
        <Button
          variant="outline"
          onClick={() =>
            navigate(
              canEdit
                ? `/projects/${project.id}/edit`
                : `/projects/${project.id}`
            )
          }>
          {canEdit ? "Edit" : "View"}
        </Button>
      </div>
    )

    const handleToggle = (isOpen: boolean) => {
      if (isOpen) {
        setHighlightedProjectId(project.id)
        return
      }

      if (highlightedProjectId === project.id) {
        setHighlightedProjectId(null)
      }
    }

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
          onToggle={handleToggle}
          open={isExpanded}>
          {deleteError && <Alert variant="error" message={deleteError} />}
          <p className="text-sm">
            {project.description}
            {project.hyperlink && (
              <a
                href={project.hyperlink}
                target="_blank"
                rel="noopener noreferrer"
                className="ps-2 hover:underline">
                {project.hyperlink}
              </a>
            )}
          </p>
          <div className="mt-2 flex text-xs italic">
            <span className="pe-1">TMC Notes:</span>
            <p>{project.notes}</p>
          </div>
          {(project.contacts?.length ?? 0) > 0 && (
            <div className="bg-surface relative mt-4 rounded-lg p-2">
              <span className="bg-surface absolute -top-3 -left-[0px] mt-1 rounded p-1 text-xs font-semibold">
                Contacts
              </span>
              <div className="mt-2 flex flex-wrap gap-4">
                {(project.contacts ?? []).map((c) => (
                  <ProjectCardContact contact={c} key={c.id} />
                ))}
              </div>
            </div>
          )}
          {project.contractor && (
            <div className="bg-surface relative mt-3 rounded-lg p-2 ps-3">
              <span className="bg-surface absolute -top-3 -left-[0px] mt-1 rounded p-1 text-xs font-semibold">
                Contractor
              </span>
              <div className="mt-2 text-lg font-semibold">
                {project.contractor.name}
              </div>
              <div className="flex flex-col gap-0 text-xs">
                {project.contractor.phone && (
                  <span className="my-1 mt-2 font-medium">
                    {project.contractor.phone}
                  </span>
                )}
                <span>
                  {project.contractor.addr1} {project.contractor.addr2}
                </span>
                <span>
                  {project.contractor.city}
                  {project.contractor.city && project.contractor.state
                    ? ", "
                    : ""}
                  {project.contractor.state}
                  {(project.contractor.state || project.contractor.city) &&
                  project.contractor.zip
                    ? " "
                    : ""}
                  {project.contractor.zip}
                </span>
              </div>
            </div>
          )}
          <div className="mt-4 flex items-center justify-between">
            <div className="flex flex-col gap-0 text-xs text-gray-500 dark:text-gray-400">
              <span>{project.number}</span>
              <span className="italic">
                Last Updated: {project.updatedAt.toLocaleString()}
              </span>
            </div>
            {canEdit && (
              <Button
                variant="danger"
                icon={<FaTrash />}
                onClick={() => setIsDeleteDialogOpen(true)}
                disabled={isDeleting}>
                {isDeleting ? "Deleting..." : "Delete"}
              </Button>
            )}
          </div>
        </ExpandableCard>

        {canEdit && (
          <ConfirmationDialog
            open={isDeleteDialogOpen}
            onOpenChange={setIsDeleteDialogOpen}
            title="Delete Project"
            description={`Are you sure you want to delete "${project.name}"? This action cannot be undone.`}
            confirmLabel="Delete"
            cancelLabel="Cancel"
            variant="danger"
            onConfirm={handleDelete}
            onCancel={() => setDeleteError(null)}
            isLoading={isDeleting}
          />
        )}
      </div>
    )
  }
)

ProjectCard.displayName = "ProjectCard"
export default ProjectCard
