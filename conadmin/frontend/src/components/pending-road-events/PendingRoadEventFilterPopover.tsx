import { useMemo } from "react"
import {
  RoadEventGetDtoStatusEnum,
  RoadEventGetDtoWorkZoneTypeEnum,
  WorkTypeDtoCodeEnum,
  RoadEventUpdateSourceGetDtoSourceTypeEnum,
} from "@client-api"
import { enumToOptions } from "../../utils/textFormatting"
import {
  FilterPopover,
  FilterOption,
  FilterSectionConfig,
} from "../shared/FilterPopover"

export interface PendingRoadEventFilterPopoverProps {
  statuses: string[]
  workZoneTypes: string[]
  workTypes: string[]
  updateSourceTypes: string[]
  onFiltersChange: (filters: {
    statuses: string[]
    workZoneTypes: string[]
    workTypes: string[]
    updateSourceTypes: string[]
  }) => void
}

export const PendingRoadEventFilterPopover = ({
  statuses,
  workZoneTypes,
  workTypes,
  updateSourceTypes,
  onFiltersChange,
}: PendingRoadEventFilterPopoverProps) => {
  const statusOptions: FilterOption[] = useMemo(
    () => enumToOptions(RoadEventGetDtoStatusEnum),
    []
  )

  const workZoneTypeOptions: FilterOption[] = useMemo(
    () => enumToOptions(RoadEventGetDtoWorkZoneTypeEnum),
    []
  )

  const workTypeOptions: FilterOption[] = useMemo(
    () => enumToOptions(WorkTypeDtoCodeEnum),
    []
  )

  const updateSourceTypeOptions: FilterOption[] = useMemo(
    () => enumToOptions(RoadEventUpdateSourceGetDtoSourceTypeEnum),
    []
  )

  const sections: FilterSectionConfig[] = useMemo(
    () => [
      { key: "statuses", title: "Status", options: statusOptions },
      {
        key: "workZoneTypes",
        title: "Work Zone Type",
        options: workZoneTypeOptions,
      },
      { key: "workTypes", title: "Work Type", options: workTypeOptions },
      {
        key: "updateSourceTypes",
        title: "Update Source",
        options: updateSourceTypeOptions,
      },
    ],
    [
      statusOptions,
      workZoneTypeOptions,
      workTypeOptions,
      updateSourceTypeOptions,
    ]
  )

  const initialValues = useMemo(
    () => ({ statuses, workZoneTypes, workTypes, updateSourceTypes }),
    [statuses, workZoneTypes, workTypes, updateSourceTypes]
  )

  const handleFiltersChange = (values: Record<string, string[]>) => {
    onFiltersChange({
      statuses: values.statuses ?? [],
      workZoneTypes: values.workZoneTypes ?? [],
      workTypes: values.workTypes ?? [],
      updateSourceTypes: values.updateSourceTypes ?? [],
    })
  }

  return (
    <FilterPopover
      ariaLabel="Filter pending road events"
      sections={sections}
      initialValues={initialValues}
      onFiltersChange={handleFiltersChange}
    />
  )
}
