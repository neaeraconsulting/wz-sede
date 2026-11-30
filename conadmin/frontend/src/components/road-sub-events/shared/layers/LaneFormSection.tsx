import { Control, FieldErrors, useFieldArray } from "react-hook-form"
import { Button } from "../../../shared/Button"
import FloatingLabelSelect from "../../../shared/forms/FloatingLabelSelect"
import {
  LanePutDtoLaneStatusEnum as LaneStatus,
  LanePutDtoLaneTypeEnum as LaneType,
} from "@client-api"
import { FiTrash2, FiPlus } from "react-icons/fi"
import { enumToOptions } from "../../../../utils/textFormatting"
import { RoadSubEventFormValues } from "../formTypes"
import { IoIosWarning } from "react-icons/io"

interface LaneFormSectionProps {
  control: Control<RoadSubEventFormValues>
  errors: FieldErrors<RoadSubEventFormValues>
}

export const LaneFormSection: React.FC<LaneFormSectionProps> = ({
  control,
  errors,
}: LaneFormSectionProps) => {
  const { fields, append, remove } = useFieldArray({
    control,
    name: "baseLayer.lanes",
  })

  const addLane = () => {
    append({
      laneType: LaneType.LaneTypeGeneral,
      laneStatus: LaneStatus.LaneStatusOpen,
    })
  }
  const error = errors.baseLayer?.lanes?.root?.message

  return (
    <div className="space-y-1">
      <div className="flex items-center justify-between">
        <h3>Lanes</h3>
        <Button
          type="button"
          variant="outline"
          size="sm"
          onClick={addLane}
          className="flex items-center gap-1">
          <FiPlus /> Add Lane
        </Button>
      </div>
      <div className="flex items-center justify-center gap-1 text-sm text-red-500">
        {error && <IoIosWarning />}
        {error}
      </div>

      {fields.length === 0 && (
        <p className="body3">
          No lanes added. Click
          <span className="font-semibold"> + Add Lane </span>
          to create one.
        </p>
      )}

      {fields.map((field, index) => (
        <div
          key={field.id}
          className="grid grid-cols-[1fr_1fr_auto] items-center gap-2">
          <FloatingLabelSelect<
            RoadSubEventFormValues,
            `baseLayer.lanes.${number}.laneType`
          >
            id={`baseLayer.lanes.${index}.laneType`}
            name={`baseLayer.lanes.${index}.laneType`}
            control={control}
            labelText="Lane Type"
            placeholder="Select lane type"
            background="page"
            required
            options={enumToOptions(LaneType, {}, (label) =>
              label.replace("Lane Type ", "")
            )}
          />

          <FloatingLabelSelect<
            RoadSubEventFormValues,
            `baseLayer.lanes.${number}.laneStatus`
          >
            id={`baseLayer.lanes.${index}.laneStatus`}
            name={`baseLayer.lanes.${index}.laneStatus`}
            control={control}
            labelText="Lane Status"
            placeholder="Select lane status"
            background="page"
            required
            options={enumToOptions(LaneStatus, {}, (label) =>
              label.replace("Lane Status ", "")
            )}
          />

          <Button
            variant="icon"
            size="lg"
            onClick={() => remove(index)}
            className="mt-1 hover:border-red-500 hover:text-red-500"
            icon={<FiTrash2 />}
          />
        </div>
      ))}
    </div>
  )
}
