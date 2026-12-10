import React from "react"
import {
  useFieldArray,
  Control,
  Controller,
  FieldErrors,
} from "react-hook-form"
import {
  WorkTypeDtoCodeEnum,
  type RoadEventPutDto as RoadEventFormData,
} from "@client-api"
import { Button } from "../../shared/Button"
import { FaPlus } from "react-icons/fa6"
import FloatingLabelSelect from "../../shared/forms/FloatingLabelSelect"
import Checkbox from "../../shared/forms/Checkbox"
import { IoIosWarning } from "react-icons/io"
import { enumToOptions } from "../../../utils/textFormatting.ts"

export interface TypeOfWorkFormProps {
  control: Control<RoadEventFormData>
  errors: FieldErrors<RoadEventFormData>
}

export const TypeOfWorkForm: React.FC<TypeOfWorkFormProps> = ({
  control,
  errors,
}) => {
  const { fields, append, remove } = useFieldArray({
    control,
    name: "workTypes",
    rules: {
      required: "At least one type of work is required",
    },
  })

  const workTypeOptions = enumToOptions(WorkTypeDtoCodeEnum)
  const workTypesErrorMessage = errors.workTypes?.root?.message

  const addWorkType = () => {
    append({
      code: workTypeOptions[0].value,
      architecturalChange: false,
    })
  }

  return (
    <div>
      <div className="mb-2 flex items-center justify-between">
        <h3 className="text-sm font-medium">Type of Work</h3>
      </div>
      <div className="flex items-center justify-center gap-1 text-sm text-red-500">
        {workTypesErrorMessage && <IoIosWarning />}
        {workTypesErrorMessage}
      </div>

      {fields.map((field, idx) => {
        return (
          <div key={field.id} className="bg-page relative my-2 rounded-lg p-4">
            <div className="flex flex-col gap-2">
              <div className="flex w-full items-start gap-2">
                <FloatingLabelSelect
                  id={`workTypes.${idx}.code`}
                  name={`workTypes.${idx}.code`}
                  labelText="Type of Work"
                  placeholder="Select type of work"
                  rules={{
                    required: "Type of work is required",
                  }}
                  parentClassName="w-full"
                  control={control}
                  options={workTypeOptions}
                  background="page"
                />

                <Button
                  type="button"
                  size="md"
                  className="mt-3"
                  onClick={() => remove(idx)}
                  title="Remove work type"
                  aria-label="Remove work type">
                  Remove
                </Button>
              </div>

              <Controller
                control={control}
                name={`workTypes.${idx}.architecturalChange`}
                render={({ field }) => (
                  <Checkbox
                    label="Is Architectural"
                    checked={field.value}
                    onChange={(e) => field.onChange(e.target.checked)}
                  />
                )}
              />
            </div>
          </div>
        )
      })}

      <Button icon={<FaPlus />} onClick={addWorkType}>
        Add Type of Work
      </Button>
    </div>
  )
}
