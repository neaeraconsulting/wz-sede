import React, { useMemo } from "react"
import { RoadSubEventPutDto } from "@client-api"
import { Pill, PillVariant } from "../../shared/Pill"
import {
  getTypeIcon,
  getTypeLabel,
} from "../../../utils/road-sub-event/displayUtils"

interface RoadSubEventSummaryProps {
  subEvent: RoadSubEventPutDto
  pill?: { label: string; variant: PillVariant }
  className?: string
}

export const RoadSubEventSummary: React.FC<RoadSubEventSummaryProps> = ({
  subEvent,
  pill,
  className = "",
}) => {
  const locationDetails = useMemo(() => {
    const parts: string[] = []
    if (subEvent.route) parts.push(subEvent.route)
    if (subEvent.milePostStart != null && subEvent.milePostEnd != null) {
      parts.push(`${subEvent.milePostStart} to ${subEvent.milePostEnd}`)
    }
    if (subEvent.cardinalDirection) parts.push(subEvent.cardinalDirection)
    return parts.join(" ") || "Location Not Set"
  }, [subEvent])

  const typeIcon = useMemo(
    () => getTypeIcon(subEvent.layerType),
    [subEvent.layerType]
  )
  const typeLabel = useMemo(() => getTypeLabel(subEvent), [subEvent])

  return (
    <div className={`flex flex-row items-center gap-4 text-xl ${className}`}>
      {pill && (
        <Pill variant={pill.variant} className="text-3xl">
          {pill.label}
        </Pill>
      )}
      <span className="text-3xl">{typeIcon}</span>
      <span className="font-semibold">{typeLabel}</span>
      <span className="text-sm">{locationDetails}</span>
    </div>
  )
}
