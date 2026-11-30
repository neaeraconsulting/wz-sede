import { forwardRef, useState } from "react"
import { RoadEventGetDto as RoadEvent } from "@client-api"
import { FaTrash } from "react-icons/fa"
import { FaLocationDot } from "react-icons/fa6"
import { Button } from "../shared/Button"
import RoadEventStatusCircle from "./RoadEventStatusCircle"
import { useNavigate } from "react-router-dom"
import ExpandableCard from "../shared/ExpandableCard"
import RoadEventCardFooter from "./RoadEventCardFooter"
import { useRoadEventsContext } from "../../context/RoadEventsContext"
import { ConfirmationDialog } from "../shared/ConfirmationDialog"
import { IoWarning } from "react-icons/io5"
import { formatLocationText } from "../../utils/textFormatting"
import { useUser } from "../../hooks/useUser"

const RoadEventCard = forwardRef<HTMLDivElement, { roadEvent: RoadEvent }>(
  ({ roadEvent }, ref) => {
    const navigate = useNavigate()
    const { canEdit } = useUser()
    const { setHighlightedRoadEventId, highlightedRoadEventId } =
      useRoadEventsContext()
    const isExpanded = highlightedRoadEventId === roadEvent.id
    const { deleteRoadEvent } = useRoadEventsContext()
    const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false)
    const [isDeleting, setIsDeleting] = useState(false)
    const [deleteError, setDeleteError] = useState<string | null>(null)

    const locationText = formatLocationText(roadEvent?.roadSubEvents)

    const summary = (
      <div className="flex flex-col justify-between">
        <div className="flex flex-wrap items-center space-x-2">
          <RoadEventStatusCircle
            status={roadEvent.status}
            workZoneType={roadEvent.workZoneType}
          />
          <h4 className="capitalize">{roadEvent.name}</h4>
          {locationText && (
            <div className="location-text flex items-center space-x-1 text-sm text-nowrap">
              <FaLocationDot className="mb-0.5 text-sm" />
              <p className="body2 mt-0.5">{locationText}</p>
            </div>
          )}
        </div>
        <RoadEventCardFooter
          status={roadEvent.status}
          workZoneType={roadEvent.workZoneType}
          towns={roadEvent.towns}
          startDate={roadEvent.startDate}
          endDate={roadEvent.endDate}
        />
      </div>
    )

    const handleDelete = async () => {
      setIsDeleting(true)
      setDeleteError(null)
      deleteRoadEvent(roadEvent.id)
        .then(() => setIsDeleteDialogOpen(false))
        .catch((error) => {
          console.error("Error deleting road event:", error)
          setDeleteError("Failed to delete road event. Please try again.")
        })
        .finally(() => setIsDeleting(false))
    }

    const actions = (
      <div className="flex gap-2">
        <Button
          variant="outline"
          onClick={() =>
            navigate(
              canEdit
                ? `/road-events/edit/${roadEvent.id}`
                : `/road-events/view/${roadEvent.id}`
            )
          }>
          {canEdit ? "Edit" : "View"}
        </Button>
      </div>
    )

    const handleToggle = (isOpen: boolean) => {
      if (isOpen) {
        setHighlightedRoadEventId(roadEvent.id!)
        return
      }

      if (highlightedRoadEventId === roadEvent.id) {
        setHighlightedRoadEventId(null)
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
          <p className="text-sm">
            {roadEvent.description || "No description available"}
          </p>

          {roadEvent.workZoneType && (
            <div className="mt-2 flex text-xs italic">
              <span className="pe-1">Work Zone Type:</span>
              <p className="capitalize">
                {roadEvent.workZoneType.toLowerCase().replace("_", " ")}
              </p>
            </div>
          )}

          <div className="mt-4 flex items-center justify-between">
            <div className="flex flex-col gap-0 text-xs text-gray-500 dark:text-gray-400">
              <span className="italic">
                Created: {roadEvent?.createdAt?.toLocaleString()}
              </span>
              <span className="italic">
                Last Updated: {roadEvent?.lastUpdatedAt?.toLocaleString()}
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
            title="Delete Road Event"
            description={
              <>
                <p>
                  Are you sure you want to delete &quot;{roadEvent.name}&quot;?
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
            onCancel={() => setDeleteError(null)}
            isLoading={isDeleting}
          />
        )}
      </div>
    )
  }
)

RoadEventCard.displayName = "RoadEventCard"
export default RoadEventCard
