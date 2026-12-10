export type FilterOption = { value: string; label: string }

export interface FilterSectionConfig {
  key: string
  title: string
  options: FilterOption[]
}

export type FilterValues = Record<string, Set<string>>
export type FilterValuesArray = Record<string, string[]>

export interface FilterSectionProps {
  title: string
  items: FilterOption[]
  selected: Set<string>
  onChange: (next: Set<string>) => void
}

export interface FilterPopoverProps {
  ariaLabel: string
  sections: FilterSectionConfig[]
  initialValues: Record<string, string[]>
  onFiltersChange: (values: Record<string, string[]>) => void
}
