import {
  Control,
  Controller,
  FieldErrors,
  UseFormRegister,
} from "react-hook-form"
import {
  WorkerPresenceLayerPutDtoWorkerPresenceConfidenceEnum as WorkerPresenceConfidence,
  WorkerPresenceLayerPutDtoWorkerPresenceDefinitionEnum as WorkerPresenceDefinition,
  WorkerPresenceLayerPutDtoWorkerPresenceMethodEnum as WorkerPresenceMethod,
} from "@client-api"
import Checkbox from "../../../shared/forms/Checkbox"
import FloatingLabelDatePicker from "../../../shared/forms/FloatingLabelDatePicker"
import FloatingLabelSelect from "../../../shared/forms/FloatingLabelSelect"
import { enumToOptions } from "../../../../utils/textFormatting"
import { RoadSubEventFormValues } from "../formTypes"
import RadioGroup from "../../../shared/forms/RadioGroup"
import { FORMAT } from "../../../../utils/Dates"

interface WorkerPresenceLayerFormProps {
  control: Control<RoadSubEventFormValues>
  register: UseFormRegister<RoadSubEventFormValues>
  errors: FieldErrors<RoadSubEventFormValues>
}

export const WorkerPresenceLayerForm = ({
  control,
  register,
  errors,
}: WorkerPresenceLayerFormProps) => {
  return (
    <>
      <Checkbox
        label="Workers are present"
        {...register("workerPresenceLayer.areWorkersPresent")}
        error={errors.workerPresenceLayer?.areWorkersPresent?.message}
      />

      <RadioGroup
        name="workerPresenceLayer.workerPresenceConfidence"
        legend="Confidence Level"
        options={enumToOptions(WorkerPresenceConfidence)}
        control={control}
      />
      <div className="grid grid-cols-2 gap-2">
        <FloatingLabelSelect<
          RoadSubEventFormValues,
          "workerPresenceLayer.workerPresenceDefinition"
        >
          id="workerPresenceLayer.workerPresenceDefinition"
          name="workerPresenceLayer.workerPresenceDefinition"
          control={control}
          labelText="Presence Type"
          placeholder="Select presence type"
          background="page"
          options={enumToOptions(WorkerPresenceDefinition)}
        />

        <FloatingLabelSelect<
          RoadSubEventFormValues,
          "workerPresenceLayer.workerPresenceMethod"
        >
          id="workerPresenceLayer.workerPresenceMethod"
          name="workerPresenceLayer.workerPresenceMethod"
          control={control}
          labelText="Detection Method"
          placeholder="Select detection method"
          background="page"
          options={enumToOptions(WorkerPresenceMethod)}
        />
      </div>
      <Controller
        control={control}
        name="workerPresenceLayer.lastConfirmedDate"
        render={({ field }) => (
          <FloatingLabelDatePicker
            id="workerPresenceLayer.lastConfirmedDate"
            labelText="Last Confirmed"
            selected={field.value ?? null}
            onChange={field.onChange}
            showTimeSelect
            dateFormat={FORMAT.SERVER.long}
            placeholder={FORMAT.DATE_TIME.long}
            background="page"
            error={errors.workerPresenceLayer?.lastConfirmedDate}
          />
        )}
      />
    </>
  )
}
