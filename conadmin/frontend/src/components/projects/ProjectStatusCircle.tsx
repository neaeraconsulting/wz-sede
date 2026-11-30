import { ProjectGetDtoStatusEnum as ProjectStatusEnum } from "@client-api"
import React from "react"

interface ProjectStatusCircleProps {
  status: ProjectStatusEnum
  startAt?: Date
  endAt?: Date
}

const ProjectStatusCircle: React.FC<ProjectStatusCircleProps> = ({
  status,
}) => {
  // TODO: Handle the half filled state for projects that have not started yet
  const getStatusColor = (status: ProjectStatusEnum): string => {
    switch (status) {
      case ProjectStatusEnum.Active:
        return "active-status"
      case ProjectStatusEnum.Suspended:
        return "bg-gray-450"
      default:
        return "bg-gray-500"
    }
  }
  return <span className={`h-3 w-3 rounded-full ${getStatusColor(status)}`} />
}

export default ProjectStatusCircle
