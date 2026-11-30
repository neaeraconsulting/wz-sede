import { useEffect, useMemo, useState } from "react"
import { FaFilter } from "react-icons/fa"
import { Popover } from "../Popover"
import { FilterSection } from "./FilterSection"
import type { FilterPopoverProps, FilterValues } from "./types"
import { buildInitialValues, toArrayRecord } from "./utils"

export const FilterPopover = ({
  ariaLabel,
  sections,
  initialValues,
  onFiltersChange,
}: FilterPopoverProps) => {
  const [open, setOpen] = useState(false)
  const visibleSections = useMemo(
    () => sections.filter((s) => s.options.length > 0),
    [sections]
  )

  const [filterValues, setFilterValues] = useState<FilterValues>(() =>
    buildInitialValues(visibleSections, initialValues)
  )

  useEffect(() => {
    setFilterValues(buildInitialValues(visibleSections, initialValues))
  }, [visibleSections, initialValues])

  const handleSectionChange = (key: string, next: Set<string>) => {
    setFilterValues((prev) => {
      const updated: FilterValues = { ...prev, [key]: next }
      onFiltersChange(toArrayRecord(updated))
      return updated
    })
  }

  const activeFilterCount = useMemo(() => {
    const optionLookup: Record<string, Set<string>> = {}
    for (const section of visibleSections) {
      optionLookup[section.key] = new Set(section.options.map((o) => o.value))
    }

    let total = 0
    for (const [key, set] of Object.entries(filterValues)) {
      const allowed = optionLookup[key]
      if (!allowed) continue
      for (const v of set) if (allowed.has(v)) total++
    }
    return total
  }, [filterValues, visibleSections])

  return (
    <Popover
      open={open}
      onOpenChange={setOpen}
      trigger={
        <button
          type="button"
          aria-label={`${ariaLabel}${activeFilterCount ? ` (${activeFilterCount} active)` : ""}`}
          className="relative">
          <FaFilter className="cursor-pointer" />
          {activeFilterCount > 0 && (
            <span
              aria-hidden="true"
              className="absolute -top-3 -right-3 flex h-4 w-4 items-center justify-center rounded-full bg-blue-600 text-xs font-bold text-white">
              {activeFilterCount}
            </span>
          )}
        </button>
      }>
      <div className="space-y-4">
        {visibleSections.map((section) => (
          <FilterSection
            key={section.key}
            title={section.title}
            items={section.options}
            selected={filterValues[section.key] ?? new Set()}
            onChange={(next) => handleSectionChange(section.key, next)}
          />
        ))}
      </div>
    </Popover>
  )
}
