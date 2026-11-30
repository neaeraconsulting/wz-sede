import React, { useEffect, useMemo, useState } from "react"
import { Button } from "../shared/Button"
import { RoadSubEventPutDto as RoadSubEvent } from "@client-api"

import { BiTrash, BiUndo } from "react-icons/bi"
import ExpandableCard from "../shared/ExpandableCard"
import { RoadSubEventSummary } from "./shared/RoadSubEventSummary"
import { RoadSubEventForm } from "./RoadSubEventForm"
import { SubEventFormStatus } from "../../utils/road-sub-event/types"

export interface RoadSubEventCardProps {
  subEvent: RoadSubEvent
  subEventKey: string
  status: SubEventFormStatus
  onDelete: () => void
  onSave: (eventData: RoadSubEvent) => void
  onUndo?: () => void
  onCardToggle: (open: boolean, eventKey: string) => void
  isInvalid?: boolean
  isOpen?: boolean
}

const RoadSubEventCard: React.FC<RoadSubEventCardProps> = ({
  subEvent,
  subEventKey,
  status,
  onDelete,
  onSave,
  onUndo,
  onCardToggle,
  isInvalid = false,
  isOpen = false,
}) => {
  const [isEditing, setIsEditing] = useState(isOpen)
  const isDeleted = status === SubEventFormStatus.deleted

  // Sync with external isOpen prop
  useEffect(() => {
    if (isOpen && !isEditing) {
      setIsEditing(true)
    }
  }, [isOpen, isEditing])

  const handleToggle = (open: boolean) => {
    setIsEditing(open)
    onCardToggle(open, subEventKey)
  }

  const handleSave = (data: RoadSubEvent) => {
    handleToggle(false)
    onSave(data)
  }

  const handleCancel = () => {
    handleToggle(false)
  }

  const summaryPill = useMemo(() => {
    switch (status) {
      case SubEventFormStatus.deleted:
        return { label: "DELETED", variant: "danger" as const }
      default:
        return undefined
    }
  }, [status])
  const summary = isEditing ? null : (
    <RoadSubEventSummary
      subEvent={subEvent}
      pill={summaryPill}
      className="text-xl"
    />
  )

  const actions = !isEditing && (
    <div className="flex gap-2 opacity-100">
      {isDeleted && onUndo ? (
        <Button variant="outline" onClick={onUndo} icon={<BiUndo />}>
          UNDO
        </Button>
      ) : (
        !isDeleted && (
          <Button variant="outline" onClick={onDelete} icon={<BiTrash />}>
            DELETE
          </Button>
        )
      )}
    </div>
  )

  return (
    <div className={`${isDeleted ? "opacity-80" : ""}`}>
      <ExpandableCard
        summary={summary}
        actions={actions}
        open={isEditing}
        onToggle={handleToggle}
        className={
          isInvalid ? "border-s-2 border-red-500 transition-none" : ""
        }>
        {isEditing && (
          <RoadSubEventForm
            subEvent={subEvent}
            onSave={handleSave}
            onCardToggle={handleCancel}
          />
        )}
      </ExpandableCard>
    </div>
  )
}

export default RoadSubEventCard
