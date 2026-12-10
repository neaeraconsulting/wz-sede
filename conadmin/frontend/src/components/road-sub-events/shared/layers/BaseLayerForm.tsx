import { Control, FieldErrors } from "react-hook-form"
import FloatingLabelSelect from "../../../shared/forms/FloatingLabelSelect"
import {
  BaseLayerPutDtoRoadSurfaceTypeEnum as RoadSurfaceType,
  BaseLayerPutDtoVehicleImpactEnum as VehicleImpact,
} from "@client-api"
import { enumToOptions } from "../../../../utils/textFormatting"
import { LaneFormSection } from "./LaneFormSection"
import { RoadSubEventFormValues } from "../formTypes"

interface BaseLayerFormProps {
  control: Control<RoadSubEventFormValues>
  errors: FieldErrors<RoadSubEventFormValues>
}

export const BaseLayerForm = ({ control, errors }: BaseLayerFormProps) => {
  return (
    <div className="grid grid-cols-2 gap-3">
      <FloatingLabelSelect<RoadSubEventFormValues, "baseLayer.vehicleImpact">
        id="baseLayer.vehicleImpact"
        name="baseLayer.vehicleImpact"
        control={control}
        labelText="Vehicle Impact"
        placeholder="Select vehicle impact"
        background="page"
        required
        options={enumToOptions(VehicleImpact, {}, (label) =>
          label.replace("Vehicle Impact ", "")
        )}
      />

      <FloatingLabelSelect<RoadSubEventFormValues, "baseLayer.roadSurfaceType">
        id="baseLayer.roadSurfaceType"
        name="baseLayer.roadSurfaceType"
        control={control}
        labelText="Road Surface Type"
        placeholder="Select surface type"
        background="page"
        required
        options={enumToOptions(RoadSurfaceType)}
      />

      <div className="col-span-2">
        <LaneFormSection control={control} errors={errors} />
      </div>
    </div>
  )
}
