import { RoadEventGetDtoStatusEnum as RoadEventStatusEnum } from "@client-api"
import React from "react"

interface RoadEventStatusCircleProps {
  status?: RoadEventStatusEnum
  workZoneType?: string
}

const RoadEventStatusCircle: React.FC<RoadEventStatusCircleProps> = ({
  status,
}) => {
  const getStatusColor = (status?: RoadEventStatusEnum): string => {
    switch (status) {
      case RoadEventStatusEnum.Active:
        return "active-status"
      case RoadEventStatusEnum.Inactive:
        return "bg-gray-450"
      case RoadEventStatusEnum.Unknown:
      default:
        return "bg-muted-ink"
    }
  }
  return <span className={`h-3 w-3 rounded-full ${getStatusColor(status)}`} />
}

export default RoadEventStatusCircle
