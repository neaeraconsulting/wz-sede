import React, { useRef } from "react"
import { Controller, useForm } from "react-hook-form"
import FloatingLabelInput from "../../shared/forms/FloatingLabelInput"
import FloatingLabelDatePicker from "../../shared/forms/FloatingLabelDatePicker"
import {
  FieldDeviceDto as FieldDevice,
  ProjectPutDto as ProjectFormData,
  ProjectPutDtoStatusEnum as ProjectStatus,
  RoadEventPutDtoStatusEnum as RoadEventStatus,
  TownGetDto,
} from "@client-api"
import FloatingLabelTextArea from "../../shared/forms/FloatingLabelTextArea"
import RadioGroup from "../../shared/forms/RadioGroup"
import CheckboxGroup from "../../shared/forms/CheckboxGroup"
import { ContactsForm } from "./ContactsForm"
import { ContractorForm } from "./ContractorForm"
import { Button } from "../../shared/Button"
import { FORMAT } from "../../../utils/Dates"
import { validateEndDateAfterStart } from "../../../utils/formValidation"
import {
  RoadEventFormSection,
  RoadEventFormHandle,
} from "./RoadEventFormSection"
import { enumToOptions } from "../../../utils/textFormatting"
import { FaTrash } from "react-icons/fa"
import { DevicesFormSection } from "../../field-devices/DevicesFormSection"

export interface ProjectFormProps {
  initialValues?: ProjectFormData
  initialRoadEventTowns?: TownGetDto[]
  devices?: FieldDevice[]
  setValidationError?: (errorMessage: string | null) => void
  onDeviceAdd?: () => void
  onDeviceRemove?: (deviceId: FieldDevice["id"]) => void
  onSubmit: (project: ProjectFormData) => void
  onDelete?: () => void
}
export const ProjectForm: React.FC<ProjectFormProps> = ({
  initialValues,
  initialRoadEventTowns,
  devices,
  setValidationError,
  onDeviceAdd,
  onDeviceRemove,
  onSubmit,
  onDelete,
}) => {
  const roadEventFormRef = useRef<RoadEventFormHandle>(null)

  const {
    register,
    handleSubmit,
    control,
    getValues,
    setValue,
    formState: { errors },
  } = useForm<ProjectFormData>({
    defaultValues: initialValues,
  })

  const handleForm = handleSubmit(async (data: ProjectFormData) => {
    // Validate child form before submitting
    const isRoadEventValid = await roadEventFormRef.current?.validate()

    if (isRoadEventValid === false) {
      const error = roadEventFormRef.current?.getValidationError()
      setValidationError?.(error || null)
      console.error("Road event form validation failed")
      return // Don't submit if child form is invalid
    }

    // Clear validation error on successful validation
    setValidationError?.(null)

    // Get the latest data from child form
    const latestRoadEventData = roadEventFormRef.current?.getData()
    // Update road event fields that are also on project form
    if (latestRoadEventData) {
      latestRoadEventData.status =
        data.status === ProjectStatus.Active
          ? RoadEventStatus.Active
          : RoadEventStatus.Inactive
      latestRoadEventData.name = data.name
      latestRoadEventData.startDate = data.startAt
      latestRoadEventData.endDate = data.endAt
    }

    // Merge project data with road event data
    onSubmit({
      ...data,
      ...(latestRoadEventData && { roadEvent: latestRoadEventData }),
    })
  })

  return (
    <form noValidate onSubmit={handleForm} className="flex flex-col gap-3">
      <FloatingLabelInput
        id="projectNumber"
        placeholder="Project Identifier"
        labelText="Project Number"
        {...register("number")}
        error={errors.number}
      />

      <FloatingLabelInput
        id="projectName"
        placeholder="Enter project name here"
        labelText="Project Name"
        error={errors.name}
        {...register("name")}
      />
      <div className="grid grid-cols-2 gap-4">
        <div className="bg-surface">
          <Controller
            name="startAt"
            control={control}
            rules={{
              required: "Start date is required",
            }}
            render={({ field }) => {
              return (
                <FloatingLabelDatePicker
                  id="startAt"
                  labelText="Start Date"
                  selected={field.value}
                  onChange={field.onChange}
                  showTimeSelect
                  dateFormat={FORMAT.SERVER.long}
                  placeholder={FORMAT.DATE_TIME.long}
                  error={errors.startAt}
                />
              )
            }}
          />
        </div>
        <div>
          <Controller
            name="endAt"
            control={control}
            rules={{
              validate: validateEndDateAfterStart("startAt", getValues),
            }}
            render={({ field }) => {
              return (
                <FloatingLabelDatePicker
                  id="endAt"
                  labelText="End Date"
                  selected={field.value}
                  onChange={field.onChange}
                  showTimeSelect
                  dateFormat={FORMAT.SERVER.long}
                  placeholder={FORMAT.DATE_TIME.long}
                  error={errors.endAt}
                />
              )
            }}
          />
        </div>
      </div>
      <FloatingLabelTextArea
        id="description"
        placeholder="Note project details"
        labelText="Description"
        rows={2}
        {...register("description")}
        error={errors.description}
      />

      <FloatingLabelTextArea
        id="tmcNotes"
        placeholder="Add operator notes"
        {...register("notes")}
        labelText="TMC Notes"
        error={errors.notes}
        rows={1}
      />

      <FloatingLabelInput
        id="hyperlink"
        type="url"
        placeholder="Link any related content here"
        labelText="Hyperlink"
        {...register("hyperlink")}
        error={errors.hyperlink}
      />
      <fieldset>
        <RadioGroup
          name="status"
          legend="Status"
          options={enumToOptions(ProjectStatus)}
          control={control}
          rules={{ required: "Status is required" }}
        />
      </fieldset>
      <div>
        <CheckboxGroup
          legend="Districts"
          {...register("districtIds")}
          options={[
            { value: 1, label: "1" },
            { value: 2, label: "2" },
            { value: 3, label: "3" },
            { value: 4, label: "4" },
            { value: 5, label: "5" },
          ]}
          control={control}
        />
      </div>

      <RoadEventFormSection
        ref={roadEventFormRef}
        initialValues={initialValues?.roadEvent}
        initialTowns={initialRoadEventTowns}
      />

      <div>
        <h3 className="mb-4 text-sm font-medium">Contacts</h3>
        <ContactsForm
          control={control}
          register={register}
          errors={errors}
          setValue={setValue}
        />
      </div>
      <div>
        <fieldset>
          <legend className="mb-4 text-sm font-medium">Contractor</legend>
          <ContractorForm
            register={register}
            errors={errors}
            control={control}
            setValue={setValue}
          />
        </fieldset>
      </div>

      <DevicesFormSection
        devices={devices ?? []}
        onDeviceAdd={onDeviceAdd}
        onDeviceRemove={onDeviceRemove}
      />

      <div className="border-divider-color bg-surface sticky bottom-0 flex items-center justify-between border-t p-4">
        {onDelete && (
          <Button
            type="button"
            variant="danger"
            icon={<FaTrash />}
            onClick={onDelete}>
            Delete
          </Button>
        )}
        <div className="ml-auto flex space-x-3">
          <Button
            type="button"
            variant="secondary"
            onClick={() => window.history.back()}>
            Cancel
          </Button>
          <Button size="sm" type="submit" variant="primary">
            Save
          </Button>
        </div>
      </div>
    </form>
  )
}
