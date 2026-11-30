import React, { JSX, useMemo } from "react"
import {
  RoadEventGetDtoStatusEnum as RoadEventStatusEnum,
  RoadEventGetDtoWorkZoneTypeEnum as WorkZoneTypeEnum,
  TownGetDto,
} from "@client-api"
import { RxDividerVertical } from "react-icons/rx"
import { formatTownsText } from "../../utils/textFormatting"

function getWorkZoneTypeText(workZoneType?: WorkZoneTypeEnum): string {
  if (!workZoneType) return ""

  switch (workZoneType) {
    case WorkZoneTypeEnum.Static:
      return "Static"
    case WorkZoneTypeEnum.Moving:
      return "Moving"
    case WorkZoneTypeEnum.PlannedMovingArea:
      return "Planned Moving"
    case WorkZoneTypeEnum.Unknown:
    default:
      return "Unknown Type"
  }
}

function getStatusBadge(
  status?: RoadEventStatusEnum,
  startDate?: Date,
  endDate?: Date
): JSX.Element {
  const now = new Date()

  if (status === RoadEventStatusEnum.Inactive) {
    return <span className="suspended-text">(Inactive)</span>
  }

  if (status === RoadEventStatusEnum.Unknown) {
    return <span className="text-muted-ink">(Unknown Status)</span>
  }

  if (endDate && endDate < now) {
    const days = Math.floor((now.getTime() - endDate.getTime()) / 86400000)
    return <span className="overdue-text">(Completed, {days} days ago)</span>
  }

  if (startDate && startDate > now) {
    const days = Math.floor((startDate.getTime() - now.getTime()) / 86400000)
    return <span className="active-text">(Scheduled, in {days} days)</span>
  }

  if (startDate) {
    const days = Math.floor((now.getTime() - startDate.getTime()) / 86400000)
    return <span className="active-text">(Active, {days} days)</span>
  }

  return <span className="active-text">(Active)</span>
}

interface RoadEventCardFooterProps {
  status?: RoadEventStatusEnum
  workZoneType?: WorkZoneTypeEnum
  towns?: TownGetDto[]
  startDate?: Date
  endDate?: Date
}

const RoadEventCardFooter: React.FC<RoadEventCardFooterProps> = ({
  status,
  workZoneType,
  towns = [],
  startDate,
  endDate,
}) => {
  const formattedStart = useMemo(
    () => startDate?.toLocaleDateString() || "N/A",
    [startDate]
  )
  const formattedEnd = useMemo(
    () => endDate?.toLocaleDateString() || "N/A",
    [endDate]
  )

  const workZoneText = useMemo(
    () => getWorkZoneTypeText(workZoneType),
    [workZoneType]
  )

  const townsText = useMemo(() => formatTownsText(towns), [towns])

  const statusBadge = useMemo(
    () => getStatusBadge(status, startDate, endDate),
    [status, startDate, endDate]
  )

  return (
    <div className="text-ink body2 mt-1 flex flex-wrap gap-1">
      {workZoneText && (
        <>
          <span>{workZoneText}</span>
          <RxDividerVertical className="text-divider-color my-auto text-lg" />
        </>
      )}
      <span>{townsText ?? "No assigned towns"}</span>
      <RxDividerVertical className="text-divider-color my-auto text-lg" />
      <span>
        {formattedStart} to {formattedEnd}
      </span>
      {statusBadge}
    </div>
  )
}

export default RoadEventCardFooter
