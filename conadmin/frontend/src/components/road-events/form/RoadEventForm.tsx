import React, { ReactNode, useEffect, useMemo, useState } from "react"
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
  ProjectGetDto,
  TownGetDto,
} from "@client-api"
import { validateEndDateAfterStart } from "../../../utils/formValidation"
import { enumToOptions } from "../../../utils/textFormatting"
import { ScheduleForm } from "../../pending-road-events/form/ScheduleForm"
import { TypeOfWorkForm } from "../../pending-road-events/form/TypeOfWorkForm"
import { ProjectForm } from "./ProjectForm"
import { FaTrash } from "react-icons/fa"
import { useTowns } from "../../../hooks/lookups/useTowns"
import { MultiSelectComboBox } from "../../shared/forms/combo-box/MultiSelectComboBox"

export interface RoadEventFormProps {
  initialValues?: RoadEventFormData
  initialTowns?: TownGetDto[]
  currentProject?: ProjectGetDto
  projectLoading?: boolean
  onProjectChange: (project: ProjectGetDto | null) => void
  onSubmit: (data: RoadEventFormData) => void
  isSubmitting?: boolean
  onDelete?: () => void
  validateRoadSubEvents?: () => boolean
  onValidationError?: (error: string | null) => void
  devicesSection?: ReactNode
}

export const RoadEventForm: React.FC<RoadEventFormProps> = ({
  initialValues,
  initialTowns,
  currentProject,
  projectLoading,
  onProjectChange,
  onSubmit,
  isSubmitting = false,
  onDelete,
  validateRoadSubEvents,
  onValidationError,
  devicesSection,
}) => {
  const [townSearchTerm, setTownSearchTerm] = useState("")
  const [selectedTownIds, setSelectedTownIds] = useState<number[]>(
    initialValues?.townIds ?? []
  )
  const { options: townOptions, loading: townsLoading } = useTowns({
    term: townSearchTerm,
  })

  const initialTownOptions = useMemo(
    () =>
      initialTowns
        ?.filter((t): t is TownGetDto & { id: number } => t.id != null)
        .map((t) => ({
          value: t.id,
          label: t.name ?? "Unknown",
        }))
        .sort((a, b) => a.label.localeCompare(b.label)) ?? [],
    [initialTowns]
  )

  const {
    register,
    handleSubmit,
    control,
    getValues,
    reset,
    setValue,
    formState: { errors },
  } = useForm<RoadEventFormData>({
    defaultValues: {
      name: "",
      description: "",
      status: RoadEventFormDataStatusEnum.Active,
      workZoneType: WorkZoneTypeEnum.Static,
    },
  })

  useEffect(() => {
    if (initialValues) {
      reset({
        ...initialValues,
      })
      setSelectedTownIds(initialValues.townIds ?? [])
    }
  }, [initialValues, reset])

  const handleFormSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault()

    // Always run road sub events validation when form is submitted
    let roadSubEventsValid = true
    if (validateRoadSubEvents) {
      roadSubEventsValid = validateRoadSubEvents()
    }

    // Then run react-hook-form validation and submit if both pass
    handleSubmit((data: RoadEventFormData) => {
      if (roadSubEventsValid) {
        // Clear validation error on successful submission
        onValidationError?.(null)
        onSubmit({
          ...data,
          townIds: selectedTownIds,
        })
      }
    })()
  }

  return (
    <form
      noValidate
      onSubmit={handleFormSubmit}
      className="flex flex-col gap-3">
      {initialValues?.id && (
        <input type="hidden" {...register("id")} value={initialValues.id} />
      )}

      <FloatingLabelInput
        id="roadEventName"
        placeholder="Enter road event name here"
        labelText="Road Event Name"
        error={errors.name}
        required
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
      <MultiSelectComboBox
        id="town-search"
        labelText="Towns"
        placeholder="Search for towns..."
        inputValue={townSearchTerm}
        onInputValueChange={setTownSearchTerm}
        value={selectedTownIds}
        onChange={setSelectedTownIds}
        options={townOptions}
        initialSelectedItems={initialTownOptions}
        isLoading={townsLoading}
        loadingText="Searching towns..."
        noResultsText="No towns found"
      />
      <ProjectForm
        currentProject={currentProject}
        projectLoading={projectLoading}
        onProjectChange={onProjectChange}
      />
      <TypeOfWorkForm control={control} errors={errors} />
      <ScheduleForm control={control} setValue={setValue} />
      {devicesSection}
      <div className="border-divider-color bg-surface sticky bottom-0 mt-4 flex items-center justify-between border-t p-4">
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
            size="md"
            variant="secondary"
            onClick={() => window.history.back()}>
            Cancel
          </Button>
          <Button
            size="md"
            type="submit"
            variant="primary"
            disabled={isSubmitting}>
            {isSubmitting ? "Saving..." : "Save"}
          </Button>
        </div>
      </div>
    </form>
  )
}
