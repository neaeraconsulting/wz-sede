import { useMemo } from "react"
import {
  ProjectGetDtoStatusEnum,
  RoadEventGetDtoWorkZoneTypeEnum,
} from "@client-api"
import { enumToOptions } from "../../utils/textFormatting"
import {
  FilterPopover,
  FilterOption,
  FilterSectionConfig,
} from "../shared/FilterPopover"

export interface ProjectFilterPopoverProps {
  districtIds: number[]
  statuses: string[]
  workZoneTypes: string[]
  onFiltersChange: (filters: {
    districts: number[]
    statuses: string[]
    workZoneTypes: string[]
  }) => void
}

export const ProjectFilterPopover = ({
  districtIds,
  statuses,
  workZoneTypes,
  onFiltersChange,
}: ProjectFilterPopoverProps) => {
  const districtOptions: FilterOption[] = useMemo(
    () => ["1", "2", "3", "4", "5"].map((d) => ({ value: d, label: d })),
    []
  )

  const statusOptions: FilterOption[] = useMemo(
    () =>
      enumToOptions(ProjectGetDtoStatusEnum).map((s) => ({
        value: String(s.value),
        label: s.label,
      })),
    []
  )

  const workZoneTypeOptions: FilterOption[] = useMemo(
    () => enumToOptions(RoadEventGetDtoWorkZoneTypeEnum),
    []
  )

  const sections: FilterSectionConfig[] = useMemo(
    () => [
      { key: "districts", title: "Districts", options: districtOptions },
      { key: "statuses", title: "Status", options: statusOptions },
      {
        key: "workZoneTypes",
        title: "Work Zone Type",
        options: workZoneTypeOptions,
      },
    ],
    [districtOptions, statusOptions, workZoneTypeOptions]
  )

  const initialValues = useMemo(
    () => ({
      districts: districtIds.map(String),
      statuses,
      workZoneTypes,
    }),
    [districtIds, statuses, workZoneTypes]
  )

  const handleFiltersChange = (values: Record<string, string[]>) => {
    onFiltersChange({
      districts: (values.districts ?? []).map(Number),
      statuses: values.statuses ?? [],
      workZoneTypes: values.workZoneTypes ?? [],
    })
  }

  return (
    <FilterPopover
      ariaLabel="Filter projects"
      sections={sections}
      initialValues={initialValues}
      onFiltersChange={handleFiltersChange}
    />
  )
}
