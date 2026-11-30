import {
  ProjectGetDto as Project,
  RoadSubEventGetDtoLayerTypeEnum as RoadEventLayerTypeEnum,
  RoadSubEventGetDto as RoadSubEvent,
  RoadSubEventPutDto as RoadSubEventFormData,
} from "@client-api"
import { FaCarOn } from "react-icons/fa6"
import { GrUserWorker } from "react-icons/gr"
import { IoIosWarning } from "react-icons/io"
import { MdOutlineSpeed } from "react-icons/md"
import { ComboBoxOption } from "../../components/shared/forms/combo-box/types"
import { RouteCandidate } from "../geometry/types"

export const getTypeIcon = (input: RoadEventLayerTypeEnum) => {
  switch (input) {
    case RoadEventLayerTypeEnum.Base:
      return <FaCarOn />
    case RoadEventLayerTypeEnum.SpeedReduction:
      return <MdOutlineSpeed />
    case RoadEventLayerTypeEnum.WorkerPresence:
      return <GrUserWorker />
    default:
      return <IoIosWarning />
  }
}

export const getTypeLabel = (rse: RoadSubEvent | RoadSubEventFormData) => {
  // TODO: Set the Base and Worker Presence labels based on the actual layer data
  switch (rse.layerType) {
    case RoadEventLayerTypeEnum.Base:
      return "Vehicle Impact"
    case RoadEventLayerTypeEnum.SpeedReduction:
      return rse.speedReductionLayer?.reducedSpeedLimitMph + " mph"
    case RoadEventLayerTypeEnum.WorkerPresence:
      return "Workers Present"
    default:
      return "Unknown"
  }
}

// Converts route candidates to ComboBox options
export const toRouteOptions = (
  candidates: RouteCandidate[]
): ComboBoxOption<string>[] => {
  const map = new Map<string, ComboBoxOption<string>>()

  for (const candidate of candidates ?? []) {
    const value = candidate.routeId
    if (!value || map.has(value)) continue

    const label = value
    const subLabels = []

    if (candidate.fullName && candidate.fullName !== value) {
      subLabels.push({
        key: "Road Name",
        value: candidate.fullName,
      })
    }

    if (
      candidate.startMilepost !== undefined &&
      candidate.endMilepost !== undefined
    ) {
      subLabels.push({
        key: "Mileposts",
        value: `${candidate.startMilepost.toFixed(2)} - ${candidate.endMilepost.toFixed(2)}`,
      })
    }

    if (candidate.cityCounty && candidate.cityCounty !== "VARIOUS") {
      subLabels.push({
        key: "City/County",
        value: candidate.cityCounty,
      })
    }

    map.set(value, { value, label, subLabels })
  }

  return Array.from(map.values())
}

// Converts projects to ComboBox options
export const toProjectOptions = (
  projects: Project[]
): ComboBoxOption<number>[] => {
  return projects.map((project) => ({
    value: project.id!,
    label: project.name ?? "Unnamed Project",
    subLabels: [
      ...(project.number ? [{ key: "Number", value: project.number }] : []),
      ...(project.description
        ? [
            {
              key: "Description",
              value:
                project.description.length > 60
                  ? `${project.description.substring(0, 60)}...`
                  : project.description,
            },
          ]
        : []),
    ],
  }))
}
