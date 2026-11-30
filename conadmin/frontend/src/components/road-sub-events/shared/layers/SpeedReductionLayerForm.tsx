import { UseFormRegister, FieldErrors } from "react-hook-form"
import FloatingLabelInput from "../../../shared/forms/FloatingLabelInput"
import { RoadSubEventFormValues } from "../formTypes"

interface SpeedReductionLayerFormProps {
  register: UseFormRegister<RoadSubEventFormValues>
  errors: FieldErrors<RoadSubEventFormValues>
}

export const SpeedReductionLayerForm = ({
  register,
  errors,
}: SpeedReductionLayerFormProps) => {
  return (
    <FloatingLabelInput
      id="speedReductionLayer.reducedSpeedLimitMph"
      labelText="Speed Limit (mph)"
      type="number"
      placeholder="45"
      background="page"
      required
      {...register("speedReductionLayer.reducedSpeedLimitMph", {
        valueAsNumber: true,
      })}
      error={errors.speedReductionLayer?.reducedSpeedLimitMph}
    />
  )
}
