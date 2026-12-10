import React, { useState } from "react"
import { RoadSubEventPutDto as RoadSubEvent } from "@client-api"
import ExpandableCard from "../../shared/ExpandableCard"
import { Button } from "../../shared/Button"
import { PendingRoadSubEventForm } from "./PendingRoadSubEventForm"
import { SubEventDecision } from "../../../utils/road-sub-event/types"
import { BiCheck, BiPlus, BiX } from "react-icons/bi"
import { RoadSubEventSummary } from "../../road-sub-events/shared/RoadSubEventSummary"

interface PendingRoadSubEventCardProps {
  subEvent: RoadSubEvent
  subEventKey: string
  status: SubEventDecision
  onDecision: (
    subEventKey: string,
    decision: SubEventDecision,
    updatedData?: RoadSubEvent
  ) => void
  onCardToggle: (open: boolean, subEventKey: string) => void
  isInvalid?: boolean
}

export const PendingRoadSubEventCard: React.FC<
  PendingRoadSubEventCardProps
> = ({
  subEvent,
  subEventKey,
  status,
  onDecision,
  onCardToggle,
  isInvalid,
}) => {
  const [isEditing, setIsEditing] = useState(false)

  const handleToggle = (open: boolean) => {
    onCardToggle(open, subEventKey)
    onDecision(subEventKey, SubEventDecision.None)
    setIsEditing(open)
  }

  const handleDecision = (
    key: string,
    decision: SubEventDecision,
    updatedData?: RoadSubEvent
  ) => {
    handleToggle(false)
    onDecision(key, decision, updatedData)
  }

  const summaryPill = subEvent.id
    ? { label: "EDITED", variant: "change" as const }
    : { label: "NEW", variant: "new" as const }

  const summary = isEditing ? null : (
    <RoadSubEventSummary subEvent={subEvent} pill={summaryPill} />
  )

  const actions = !isEditing && (
    <div className="flex items-center gap-2">
      {status !== SubEventDecision.None ? (
        <>
          <Button
            onClick={() => handleDecision(subEventKey, SubEventDecision.None)}
            variant="secondary">
            UNDO
          </Button>
          {status === SubEventDecision.Accepted && (
            <Button variant="outline" className="text-3xl" disabled>
              <BiCheck />
              ACCEPTED
            </Button>
          )}
          {status === SubEventDecision.Rejected && (
            <Button variant="outline" className="text-3xl" disabled>
              <BiX />
              REJECTED
            </Button>
          )}
        </>
      ) : (
        <>
          <Button
            onClick={() =>
              handleDecision(subEventKey, SubEventDecision.Rejected)
            }
            variant="secondary">
            REJECT
          </Button>
          <Button
            onClick={() =>
              handleDecision(subEventKey, SubEventDecision.Accepted)
            }
            variant="outline">
            <BiPlus />
            ACCEPT
          </Button>
        </>
      )}
    </div>
  )

  return (
    <ExpandableCard
      summary={summary}
      actions={actions}
      className={`overflow-y-auto ${status === SubEventDecision.Rejected ? "bg-page/70" : ""} ${isInvalid ? "border-s-2 border-red-500" : ""}`}
      open={isEditing}
      onToggle={handleToggle}>
      {isEditing && (
        <PendingRoadSubEventForm
          subEvent={subEvent}
          subEventKey={subEventKey}
          onDecision={handleDecision}
          onCardToggle={handleToggle}
        />
      )}
    </ExpandableCard>
  )
}
