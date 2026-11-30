import {
  useEffect,
  forwardRef,
  useImperativeHandle,
  useState,
  useMemo,
} from "react"
import { useForm } from "react-hook-form"
import RadioGroup from "../../shared/forms/RadioGroup"
import {
  RoadEventPutDto,
  RoadEventPutDtoWorkZoneTypeEnum as WorkZoneTypeEnum,
  TownGetDto,
} from "@client-api"
import { enumToOptions } from "../../../utils/textFormatting"
import { ScheduleForm } from "../../pending-road-events/form/ScheduleForm"
import { TypeOfWorkForm } from "../../pending-road-events/form/TypeOfWorkForm"
import RoadSubEventsList from "../../road-sub-events/RoadSubEventsList"
import { useRoadSubEvents } from "../../../hooks/useRoadSubEvents"
import { useRoadSubEventValidation } from "../../../hooks/useRoadSubEventValidation"
import { useTowns } from "../../../hooks/lookups/useTowns"
import { MultiSelectComboBox } from "../../shared/forms/combo-box/MultiSelectComboBox"

export interface RoadEventFormSectionProps {
  initialValues?: RoadEventPutDto
  initialTowns?: TownGetDto[]
}

export interface RoadEventFormHandle {
  validate: () => Promise<boolean>
  getData: () => RoadEventPutDto
  getValidationError: () => string | null
}

export const RoadEventFormSection = forwardRef<
  RoadEventFormHandle,
  RoadEventFormSectionProps
>(({ initialValues, initialTowns }, ref) => {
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
    control,
    reset,
    setValue,
    trigger,
    getValues,
    formState: { errors },
  } = useForm<RoadEventPutDto>({
    defaultValues: initialValues,
  })

  const {
    roadSubEvents,
    subEventStatuses,
    handleAdd,
    handleStatusChange,
    prepareForSubmission,
  } = useRoadSubEvents({
    initialSubEvents: initialValues?.roadSubEvents,
  })

  const { validationError, invalidSubEventKeys, validateSubEvents } =
    useRoadSubEventValidation(roadSubEvents, subEventStatuses)

  useImperativeHandle(
    ref,
    () => ({
      validate: async (): Promise<boolean> => {
        const isValid = await trigger()

        // Validate road sub events
        const subEventsValid = validateSubEvents()

        return isValid && subEventsValid
      },
      getData: () => ({
        ...getValues(),
        roadSubEvents: prepareForSubmission(),
        townIds: selectedTownIds,
      }),
      getValidationError: () => validationError,
    }),
    [
      trigger,
      getValues,
      prepareForSubmission,
      validateSubEvents,
      validationError,
      selectedTownIds,
    ]
  )

  useEffect(() => {
    if (initialValues) {
      reset(initialValues)
      setSelectedTownIds(initialValues.townIds ?? [])
    }
  }, [initialValues, reset])

  return (
    <>
      <div className="flex flex-col gap-3">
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
          id="road-event-town-search"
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
        <TypeOfWorkForm control={control} errors={errors} />
        <ScheduleForm control={control} setValue={setValue} />
      </div>

      <RoadSubEventsList
        subEvents={roadSubEvents}
        onChange={handleStatusChange}
        subEventStatuses={subEventStatuses}
        onAddNew={handleAdd}
        invalidSubEventKeys={invalidSubEventKeys}
      />
    </>
  )
})

RoadEventFormSection.displayName = "RoadEventFormSection"
