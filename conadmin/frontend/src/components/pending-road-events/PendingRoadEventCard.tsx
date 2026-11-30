import { forwardRef, useState } from "react"
import {
  RoadEventGetDto as RoadEvent,
  RoadEventUpdateSourceGetDto as RoadEventUpdateSource,
} from "@client-api"
import { Button } from "../shared/Button"
import { useNavigate } from "react-router-dom"
import ExpandableCard from "../shared/ExpandableCard"
import RoadEventStatusCircle from "../road-events/RoadEventStatusCircle"
import RoadEventCardFooter from "../road-events/RoadEventCardFooter"
import { Pill } from "../shared/Pill"
import { BiChevronRight } from "react-icons/bi"
import { enumToTitleCase } from "../../utils/textFormatting"
import { ConfirmationDialog } from "../shared/ConfirmationDialog"
import { usePendingRoadEventsContext } from "../../context/PendingRoadEventsContext"
import { useUser } from "../../hooks/useUser"

interface PendingRoadEventCardProps {
  pendingRoadEvent: RoadEvent
  existingRoadEvent?: RoadEvent
  updateSource?: RoadEventUpdateSource
  highlightedPendingRoadEventId: number | null
  setHighlightedPendingRoadEventId: (id: number | null) => void
  onRejectSuccess?: () => void
}

const PendingRoadEventCard = forwardRef<
  HTMLDivElement,
  PendingRoadEventCardProps
>(
  (
    {
      pendingRoadEvent,
      updateSource,
      existingRoadEvent,
      highlightedPendingRoadEventId,
      setHighlightedPendingRoadEventId,
      onRejectSuccess,
    },
    ref
  ) => {
    const navigate = useNavigate()
    const { canEdit } = useUser()
    const [isRejectDialogOpen, setIsRejectDialogOpen] = useState(false)
    const [isRejecting, setIsRejecting] = useState(false)
    const { rejectPendingRoadEvent } = usePendingRoadEventsContext()
    const isExpanded =
      highlightedPendingRoadEventId === pendingRoadEvent.externalId

    const isNew = !existingRoadEvent

    const handleReview = () => {
      navigate("/pending-road-events/edit", {
        state: {
          pendingRoadEvent,
          existingRoadEvent,
          updateSource,
        },
      })
    }

    const handleReject = async () => {
      if (!updateSource?.requestId) {
        console.error("Missing requestId for pending road event")
        return
      }

      setIsRejecting(true)
      rejectPendingRoadEvent(updateSource.requestId)
        .then(() => {
          setIsRejectDialogOpen(false)
          onRejectSuccess?.()
        })
        .catch((error) =>
          console.error("Failed to reject pending road event:", error)
        )
        .finally(() => setIsRejecting(false))
    }

    const summary = (
      <div className="flex flex-col justify-between">
        <div className="flex flex-wrap items-center space-x-2">
          <RoadEventStatusCircle status={pendingRoadEvent.status} />
          <h4 className="capitalize">{pendingRoadEvent.name}</h4>
        </div>
        <RoadEventCardFooter
          status={pendingRoadEvent.status}
          workZoneType={pendingRoadEvent.workZoneType}
          startDate={pendingRoadEvent.startDate}
          endDate={pendingRoadEvent.endDate}
        />
      </div>
    )

    const footerClassName = isNew
      ? "bg-orange-page hover:bg-orange-surface/40"
      : "bg-blue-page hover:bg-blue-surface/60"
    const footerContentColor = isNew
      ? "text-orange-content"
      : "text-blue-content"
    const footer = (
      <div
        className={`group flex cursor-pointer justify-between text-xs ${footerClassName} px-3 py-2`}
        onClick={handleReview}>
        <span className={`${footerContentColor} body3`}>
          {enumToTitleCase(updateSource?.sourceType || "Unknown")}
        </span>
        <div className="flex items-center gap-2">
          {isNew ? (
            <Pill variant="new">New</Pill>
          ) : (
            <Pill variant="change">Change</Pill>
          )}
          <BiChevronRight
            className={`${footerContentColor} text-lg transition-transform duration-300 group-hover:translate-x-1`}
          />
        </div>
      </div>
    )

    const actions = (
      <>
        {canEdit && (
          <Button
            variant="secondary"
            onClick={() => setIsRejectDialogOpen(true)}>
            Reject
          </Button>
        )}
        <Button variant="outline" onClick={handleReview}>
          {canEdit ? "Review" : "View"}
        </Button>
      </>
    )

    const handleToggle = (isOpen: boolean) => {
      if (isOpen) {
        setHighlightedPendingRoadEventId(pendingRoadEvent.externalId!)
        return
      }

      if (highlightedPendingRoadEventId === pendingRoadEvent.externalId) {
        setHighlightedPendingRoadEventId(null)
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
          footer={footer}
          onToggle={handleToggle}
          open={isExpanded}>
          <p className="text-sm">
            {pendingRoadEvent.description || "No description available"}
          </p>

          {pendingRoadEvent.workZoneType && (
            <div className="mt-2 flex text-xs italic">
              <span className="pe-1">Work Zone Type:</span>
              <p>{enumToTitleCase(pendingRoadEvent.workZoneType)}</p>
            </div>
          )}

          <div className="mt-4 flex flex-col gap-0 text-xs text-gray-500 dark:text-gray-400">
            <span className="italic">
              Created: {pendingRoadEvent?.createdAt?.toLocaleString()}
            </span>
            <span className="italic">
              Last Updated: {pendingRoadEvent?.lastUpdatedAt?.toLocaleString()}
            </span>
          </div>
        </ExpandableCard>

        <ConfirmationDialog
          open={isRejectDialogOpen}
          onOpenChange={setIsRejectDialogOpen}
          title="Reject Road Event"
          description={`Are you sure you want to reject "${pendingRoadEvent.name}"? This action cannot be undone.`}
          confirmLabel={"Reject"}
          cancelLabel="Cancel"
          variant="danger"
          onConfirm={handleReject}
          isLoading={isRejecting}
        />
      </div>
    )
  }
)

PendingRoadEventCard.displayName = "PendingRoadEventCard"
export default PendingRoadEventCard
