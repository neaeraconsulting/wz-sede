import { useMemo } from "react"
import { FieldDeviceDtoStatusEnum, FieldDeviceDtoTypeEnum } from "@client-api"
import { enumToOptions } from "../../utils/textFormatting"
import {
  FilterPopover,
  FilterOption,
  FilterSectionConfig,
} from "../shared/FilterPopover"

export interface FieldDeviceFilterPopoverProps {
  models: string[]
  types: string[]
  statuses: string[]
  availableModels: string[]
  onFiltersChange: (filters: {
    models: string[]
    types: string[]
    statuses: string[]
  }) => void
}

export const FieldDeviceFilterPopover = ({
  models,
  types,
  statuses,
  availableModels,
  onFiltersChange,
}: FieldDeviceFilterPopoverProps) => {
  const modelOptions: FilterOption[] = useMemo(
    () =>
      availableModels
        .filter((model) => model && model.trim())
        .sort()
        .map((model) => ({ value: model, label: model })),
    [availableModels]
  )

  const typeOptions: FilterOption[] = useMemo(
    () => enumToOptions(FieldDeviceDtoTypeEnum),
    []
  )

  const statusOptions: FilterOption[] = useMemo(
    () => enumToOptions(FieldDeviceDtoStatusEnum),
    []
  )

  const sections: FilterSectionConfig[] = useMemo(
    () => [
      { key: "models", title: "Model", options: modelOptions },
      { key: "types", title: "Type", options: typeOptions },
      { key: "statuses", title: "Status", options: statusOptions },
    ],
    [modelOptions, typeOptions, statusOptions]
  )

  const initialValues = useMemo(
    () => ({
      models,
      types,
      statuses,
    }),
    [models, types, statuses]
  )

  const handleFiltersChange = (values: Record<string, string[]>) => {
    onFiltersChange({
      models: values.models ?? [],
      types: values.types ?? [],
      statuses: values.statuses ?? [],
    })
  }

  return (
    <FilterPopover
      ariaLabel="Filter devices"
      sections={sections}
      initialValues={initialValues}
      onFiltersChange={handleFiltersChange}
    />
  )
}
