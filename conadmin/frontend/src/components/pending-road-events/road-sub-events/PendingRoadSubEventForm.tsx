import React, { useMemo } from "react"
import { useForm, Controller } from "react-hook-form"
import {
  RoadSubEventPutDto,
  RoadSubEventPutDtoLayerTypeEnum as LayerType,
  RoadSubEventPutDtoCardinalDirectionEnum as Direction,
} from "@client-api"
import FloatingLabelInput from "../../shared/forms/FloatingLabelInput"
import FloatingLabelSelect from "../../shared/forms/FloatingLabelSelect"
import { DelayComboBox } from "../../shared/forms/DelayComboBox"
import { Button } from "../../shared/Button"
import { enumToOptions } from "../../../utils/textFormatting"
import { BaseLayerForm } from "../../road-sub-events/shared/layers/BaseLayerForm"
import { SpeedReductionLayerForm } from "../../road-sub-events/shared/layers/SpeedReductionLayerForm"
import { WorkerPresenceLayerForm } from "../../road-sub-events/shared/layers/WorkerPresenceLayerForm"
import { Pill } from "../../shared/Pill"
import { getTypeIcon } from "../../../utils/road-sub-event/displayUtils"
import { SubEventDecision } from "../../../utils/road-sub-event/types"
import { useRouteSearch } from "../../../hooks/gis/useRouteSearch"
import { useMapState } from "../../../context/MapContext"
import { ComboBox } from "../../shared/forms/combo-box/ComboBox"
import { BiX } from "react-icons/bi"
import { RoadSubEventFormValues } from "../../road-sub-events/shared/formTypes"
import { roadSubEventResolver } from "../../../utils/road-sub-event/validation"
import RouteSearchLayers from "../../mapping/RouteSearchLayers"

interface PendingRoadSubEventFormProps {
  subEvent: RoadSubEventPutDto
  subEventKey: string
  onDecision: (
    subEventKey: string,
    decision: SubEventDecision,
    updatedData?: RoadSubEventPutDto
  ) => void
  onCardToggle: (open: boolean) => void
}

export const PendingRoadSubEventForm: React.FC<
  PendingRoadSubEventFormProps
> = ({ subEvent, subEventKey, onDecision, onCardToggle }) => {
  const defaultValues = useMemo(() => subEvent, [subEvent])

  const {
    control,
    register,
    setValue,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm<RoadSubEventFormValues>({
    mode: "onChange",
    resolver: roadSubEventResolver(),
    defaultValues,
  })

  const { context } = useMapState()
  const layerType = watch("layerType")

  const {
    query,
    selectedRouteId,
    hoveredRouteId,
    setHoveredRouteId,
    searching,
    areaSearching,
    generatingRoute,
    searchError,
    areaSearchError,
    milepostError,
    options,
    displayCandidates,
    handleRouteSelect,
    handleSearchArea,
    handleRouteClick,
    handleInputChange,
  } = useRouteSearch({
    initialRoute: subEvent.route || null,
    initialStartMp: subEvent.milePostStart,
    initialEndMp: subEvent.milePostEnd,
    setValue,
    control,
  })

  const onSubmit = (data: RoadSubEventFormValues) => {
    onDecision(
      subEventKey,
      SubEventDecision.Accepted,
      data as RoadSubEventPutDto
    )
  }

  const handleReject = () => {
    onDecision(subEventKey, SubEventDecision.Rejected)
  }

  const rseIcon = useMemo(() => getTypeIcon(layerType), [layerType])

  return (
    <div className="space-y-4">
      <RouteSearchLayers
        candidates={displayCandidates}
        selectedRouteId={selectedRouteId}
        hoveredRouteId={hoveredRouteId}
        onRouteClick={handleRouteClick}
      />

      <input type="hidden" {...register("id")} />
      <input type="hidden" {...register("externalId")} />
      <input type="hidden" {...register("geojson")} />

      <div className="grid grid-cols-[auto_1fr_1fr_auto_auto] items-start gap-2">
        <div className="mt-2 flex items-center justify-evenly gap-2 text-3xl">
          <Pill variant="new">NEW</Pill>
          {rseIcon}
        </div>

        <FloatingLabelSelect<RoadSubEventFormValues, "layerType">
          id="layerType"
          name="layerType"
          control={control}
          labelText="Road Event Type"
          placeholder="Select event type"
          background="page"
          required
          options={enumToOptions(LayerType, {
            [LayerType.Base]: "Vehicle Impact",
          })}
        />

        <Controller
          control={control}
          name="route"
          render={({ field: { value, onChange } }) => (
            <ComboBox
              id="route-name"
              labelText="Route"
              value={value ?? ""}
              inputValue={query}
              required
              onInputValueChange={handleInputChange}
              onSelect={(v) => {
                handleRouteSelect(v)
                onChange(v)
              }}
              placeholder="e.g. US 287"
              options={options}
              isLoading={searching || areaSearching}
              error={
                searchError ||
                areaSearchError ||
                milepostError ||
                errors.route?.message
              }
              className="bg-page w-full"
              background="page"
              onOptionHover={(rid) => setHoveredRouteId(rid)}
            />
          )}
        />

        <Button
          type="button"
          variant="outline"
          onClick={handleSearchArea}
          disabled={!context?.mainMap?.view}
          className="mt-4 self-start whitespace-nowrap">
          Search Area
        </Button>

        <BiX
          onClick={() => onCardToggle(false)}
          className="ms-auto cursor-pointer self-start text-xl"
        />
      </div>

      <div className="grid grid-cols-2 gap-2">
        <FloatingLabelInput
          id="milePostStart"
          labelText="Start MP"
          type="number"
          step="0.01"
          placeholder="0.00"
          background="page"
          required
          {...register("milePostStart", {
            setValueAs: (v) => (v === "" || v == null ? undefined : Number(v)),
          })}
          error={errors.milePostStart}
        />
        <FloatingLabelInput
          id="milePostEnd"
          labelText="End MP"
          type="number"
          step="0.01"
          placeholder="0.00"
          background="page"
          required
          {...register("milePostEnd", {
            setValueAs: (v) => (v === "" || v == null ? undefined : Number(v)),
          })}
          error={errors.milePostEnd}
        />
        <FloatingLabelSelect<RoadSubEventFormValues, "cardinalDirection">
          id="cardinalDirection"
          name="cardinalDirection"
          control={control}
          labelText="Direction"
          background="page"
          placeholder="Select direction"
          required
          options={enumToOptions(Direction)}
        />
        <DelayComboBox
          control={control}
          name="delayCode"
          layerType={layerType}
          error={errors.delayCode?.message}
        />
      </div>

      {layerType === LayerType.Base && (
        <BaseLayerForm control={control} errors={errors} />
      )}

      {layerType === LayerType.SpeedReduction && (
        <SpeedReductionLayerForm register={register} errors={errors} />
      )}

      {layerType === LayerType.WorkerPresence && (
        <WorkerPresenceLayerForm
          register={register}
          errors={errors}
          control={control}
        />
      )}

      <div className="flex flex-col items-end gap-2">
        {!generatingRoute && errors.geojson && (
          <span className="form-error-text text-sm">
            {errors.geojson.message}
          </span>
        )}
        <div className="flex gap-2">
          <Button type="button" variant="secondary" onClick={handleReject}>
            Reject
          </Button>
          <Button
            type="button"
            variant="outline"
            disabled={generatingRoute}
            onClick={handleSubmit(onSubmit)}>
            {generatingRoute ? "Generating..." : "Accept"}
          </Button>
        </div>
      </div>
    </div>
  )
}
