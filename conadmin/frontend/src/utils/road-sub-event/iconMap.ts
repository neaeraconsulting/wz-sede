import { IconType } from "react-icons"
import { FaCarOn } from "react-icons/fa6"
import { MdOutlineSpeed } from "react-icons/md"
import { GrUserWorker } from "react-icons/gr"
import { RoadSubEventGetDtoLayerTypeEnum as RoadSubEventLayerTypeEnum } from "@client-api"
import { IoWarningSharp } from "react-icons/io5"

const roadSubEventLayerTypeIconMap: Record<
  RoadSubEventLayerTypeEnum,
  IconType
> = {
  [RoadSubEventLayerTypeEnum.Base]: FaCarOn,
  [RoadSubEventLayerTypeEnum.SpeedReduction]: MdOutlineSpeed,
  [RoadSubEventLayerTypeEnum.WorkerPresence]: GrUserWorker,
}

/**
 * Get the IconType for a road sub event layer type.
 * Falls back to FaCarOn if the type is missing.
 */
export function getLayerTypeIcon(
  layerType: RoadSubEventLayerTypeEnum
): IconType {
  return roadSubEventLayerTypeIconMap[layerType] ?? IoWarningSharp
}
