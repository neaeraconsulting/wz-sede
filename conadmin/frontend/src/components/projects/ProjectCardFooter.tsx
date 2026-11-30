import React, { useMemo } from "react"
import {
  ProjectGetDtoStatusEnum as ProjectStatusEnum,
  TownGetDto,
} from "@client-api"
import { RxDividerVertical } from "react-icons/rx"
import { formatTownsText } from "../../utils/textFormatting"

const DistrictInfo: React.FC<{ districts: number[] }> = ({ districts }) => (
  <>
    <div className="flex items-center space-x-1">
      <span className="text-sm">District(s) {districts.join(", ")}</span>
    </div>
    <RxDividerVertical className="text-divider-color my-auto text-lg" />
  </>
)

interface ProjectCardFooterProps {
  status: ProjectStatusEnum
  districts?: number[]
  towns?: TownGetDto[]
  startAt?: Date
  endAt?: Date
}

const ProjectCardFooter: React.FC<ProjectCardFooterProps> = ({
  status,
  districts = [],
  towns = [],
  startAt,
  endAt,
}) => {
  const formattedStart = useMemo(() => startAt?.toLocaleDateString(), [startAt])
  const formattedEnd = useMemo(() => endAt?.toLocaleDateString(), [endAt])

  const townsText = useMemo(() => formatTownsText(towns), [towns])

  const dateDisplay = useMemo(() => {
    if (!formattedStart && !formattedEnd) return null
    if (formattedStart && formattedEnd)
      return `${formattedStart} to ${formattedEnd}`
    return (
      (formattedStart && "Start Date: " + formattedStart) ||
      "End Date: " + formattedEnd
    )
  }, [formattedStart, formattedEnd])

  const statusBadge = useMemo(() => {
    if (!startAt || !endAt) return null
    const now = new Date()
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
    if (status === ProjectStatusEnum.Suspended)
      return <span className="suspended-text">(Suspended)</span>
    if (endAt < today) {
      const days = Math.floor((now.getTime() - endAt.getTime()) / 86400000)
      return <span className="overdue-text">(Overdue, {days} days)</span>
    }
    if (startAt > now) return <span className="active-text">(Planned)</span>
    const days = Math.floor((now.getTime() - startAt.getTime()) / 86400000)
    return <span className="active-text">(Active, {days} days)</span>
  }, [status, startAt, endAt])

  return (
    <div className="text-ink body2 mt-1 flex flex-wrap gap-1">
      {districts.length > 0 && <DistrictInfo districts={districts} />}
      <span>{townsText ?? "No assigned towns"}</span>
      <RxDividerVertical className="text-divider-color my-auto text-lg" />
      {dateDisplay && <span>{dateDisplay}</span>}
      {statusBadge}
    </div>
  )
}

export default ProjectCardFooter
