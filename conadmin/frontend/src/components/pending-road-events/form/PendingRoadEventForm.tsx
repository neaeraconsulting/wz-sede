import React from "react"
import { Controller, useForm } from "react-hook-form"
import FloatingLabelInput from "../../shared/forms/FloatingLabelInput"
import FloatingLabelDatePicker from "../../shared/forms/FloatingLabelDatePicker"
import FloatingLabelTextArea from "../../shared/forms/FloatingLabelTextArea"
import RadioGroup from "../../shared/forms/RadioGroup"
import { Button } from "../../shared/Button"
import { FORMAT } from "../../../utils/Dates"
import {
  RoadEventPutDto as RoadEventFormData,
  RoadEventPutDtoStatusEnum as RoadEventFormDataStatusEnum,
  RoadEventPutDtoWorkZoneTypeEnum as WorkZoneTypeEnum,
  RoadEventGetDto as RoadEvent,
  ProjectGetDto,
} from "@client-api"
import { TypeOfWorkForm } from "./TypeOfWorkForm"
import { ScheduleForm } from "./ScheduleForm"
import { enumToOptions } from "../../../utils/textFormatting"
import { validateEndDateAfterStart } from "../../../utils/formValidation"
import { ProjectForm } from "../../road-events/form/ProjectForm"

export interface PendingRoadEventFormProps {
  pendingRoadEvent?: RoadEventFormData
  existingRoadEvent?: RoadEvent
  onSubmit: (data: RoadEventFormData) => void
  isSubmitting?: boolean
  validateSubEvents?: () => string | true
  currentProject?: ProjectGetDto
  projectLoading?: boolean
  onProjectChange?: (project: ProjectGetDto | null) => void
}

export const PendingRoadEventForm: React.FC<PendingRoadEventFormProps> = ({
  pendingRoadEvent,
  existingRoadEvent,
  onSubmit,
  isSubmitting = false,
  validateSubEvents,
  currentProject,
  projectLoading,
  onProjectChange,
}) => {
  const {
    register,
    handleSubmit,
    control,
    getValues,
    setValue,
    formState: { errors },
  } = useForm<RoadEventFormData>({
    defaultValues: pendingRoadEvent ?? {
      name: "",
      description: "",
      status: RoadEventFormDataStatusEnum.Active,
      workZoneType: WorkZoneTypeEnum.Static,
      workTypes: [],
      roadSubEvents: [],
    },
  })

  const handleForm = handleSubmit((data: RoadEventFormData) => {
    onSubmit(data)
  })

  return (
    <form noValidate onSubmit={handleForm} className="flex flex-col gap-3">
      {pendingRoadEvent?.id && (
        <input type="hidden" {...register("id")} value={pendingRoadEvent.id} />
      )}

      {/* Hidden field for sub-events validation */}
      <input
        type="hidden"
        {...register("roadSubEvents", {
          validate: validateSubEvents,
        })}
      />

      <FloatingLabelInput
        id="roadEventName"
        placeholder="Enter road event name here"
        labelText="Road Event Name"
        error={errors.name}
        {...register("name", {
          required: "Road event name is required",
        })}
      />

      <div className="grid grid-cols-2 gap-4">
        <div>
          <Controller
            name="startDate"
            control={control}
            rules={{
              required: "Start date is required",
            }}
            render={({ field }) => {
              return (
                <FloatingLabelDatePicker
                  id="startDate"
                  labelText="Start Date"
                  selected={field.value ?? null}
                  onChange={field.onChange}
                  showTimeSelect
                  dateFormat={FORMAT.SERVER.long}
                  placeholder={FORMAT.DATE_TIME.long}
                  error={errors.startDate}
                />
              )
            }}
          />
        </div>
        <div>
          <Controller
            name="endDate"
            control={control}
            rules={{
              validate: validateEndDateAfterStart("startDate", getValues),
            }}
            render={({ field }) => {
              return (
                <FloatingLabelDatePicker
                  id="endDate"
                  labelText="End Date"
                  selected={field.value ?? null}
                  onChange={field.onChange}
                  showTimeSelect
                  dateFormat={FORMAT.SERVER.long}
                  placeholder={FORMAT.DATE_TIME.long}
                  error={errors.endDate}
                />
              )
            }}
          />
        </div>
      </div>

      <FloatingLabelTextArea
        id="description"
        placeholder="Note road event details"
        labelText="Description"
        rows={2}
        {...register("description")}
        error={errors.description}
      />
      <fieldset>
        <RadioGroup
          name="status"
          legend="Status"
          options={enumToOptions(RoadEventFormDataStatusEnum)}
          control={control}
          rules={{ required: "Status is required" }}
        />
      </fieldset>
      <fieldset>
        <RadioGroup
          name="workZoneType"
          legend="Work Zone Type"
          options={enumToOptions(WorkZoneTypeEnum)}
          control={control}
          rules={{ required: "Work zone type is required" }}
        />
      </fieldset>

      {/* We don't currently allow project assignment changes for pending road events 
      that create new road event records (instead of updating existing ones) */}
      {existingRoadEvent && onProjectChange && (
        <ProjectForm
          currentProject={currentProject}
          projectLoading={projectLoading}
          onProjectChange={onProjectChange}
        />
      )}

      <TypeOfWorkForm control={control} errors={errors} />

      <ScheduleForm control={control} setValue={setValue} />

      <div className="border-divider-color bg-surface sticky bottom-0 mt-4 flex justify-end space-x-3 border-t p-4">
        <Button
          size="md"
          variant="secondary"
          onClick={() => window.history.back()}>
          Reject
        </Button>
        <Button
          size="md"
          type="submit"
          variant="primary"
          disabled={isSubmitting}>
          {isSubmitting ? "Approving..." : "Approve"}
        </Button>
      </div>
    </form>
  )
}
