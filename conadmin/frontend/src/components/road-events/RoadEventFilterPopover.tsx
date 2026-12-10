import { useMemo } from "react"
import {
  RoadEventGetDtoStatusEnum,
  RoadEventGetDtoWorkZoneTypeEnum,
} from "@client-api"
import { enumToOptions } from "../../utils/textFormatting"
import {
  FilterPopover,
  FilterOption,
  FilterSectionConfig,
} from "../shared/FilterPopover"

export interface RoadEventFilterPopoverProps {
  statuses: string[]
  workZoneTypes: string[]
  onFiltersChange: (filters: {
    statuses: string[]
    workZoneTypes: string[]
  }) => void
}

export const RoadEventFilterPopover = ({
  statuses,
  workZoneTypes,
  onFiltersChange,
}: RoadEventFilterPopoverProps) => {
  const statusOptions: FilterOption[] = useMemo(
    () => enumToOptions(RoadEventGetDtoStatusEnum),
    []
  )

  const workZoneTypeOptions: FilterOption[] = useMemo(
    () => enumToOptions(RoadEventGetDtoWorkZoneTypeEnum),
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
    ],
    [statusOptions, workZoneTypeOptions]
  )

  const initialValues = useMemo(
    () => ({
      statuses,
      workZoneTypes,
    }),
    [statuses, workZoneTypes]
  )

  const handleFiltersChange = (values: Record<string, string[]>) => {
    onFiltersChange({
      statuses: values.statuses ?? [],
      workZoneTypes: values.workZoneTypes ?? [],
    })
  }

  return (
    <FilterPopover
      ariaLabel="Filter road events"
      sections={sections}
      initialValues={initialValues}
      onFiltersChange={handleFiltersChange}
    />
  )
}
