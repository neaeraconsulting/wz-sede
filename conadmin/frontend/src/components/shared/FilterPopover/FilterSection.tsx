import { useMemo } from "react"
import { FaEraser } from "react-icons/fa6"
import Checkbox from "../forms/Checkbox"
import type { FilterSectionProps } from "./types"

export const FilterSection = ({
  title,
  items,
  selected,
  onChange,
}: FilterSectionProps) => {
  const valuesInSection = useMemo(
    () => new Set(items.map((i) => i.value)),
    [items]
  )

  const selectedCount = useMemo(() => {
    let count = 0
    for (const v of selected) if (valuesInSection.has(v)) count++
    return count
  }, [selected, valuesInSection])

  const allSelected = items.length > 0 && selectedCount === items.length
  const noneSelected = selectedCount === 0

  const toggle = (value: string) => {
    const next = new Set(selected)
    if (next.has(value)) next.delete(value)
    else next.add(value)
    onChange(next)
  }

  return (
    <div className="mb-4 last:mb-0">
      <div className="mb-2 flex items-center justify-between">
        <h3 className="text-ink text-sm font-semibold">{title}</h3>

        <button
          type="button"
          onClick={() => onChange(new Set())}
          disabled={noneSelected}
          className="text-muted-ink hover:text-ink group flex items-center gap-1 text-xs hover:underline disabled:cursor-not-allowed disabled:no-underline disabled:opacity-50"
          aria-label={`Clear ${title} filters`}>
          <FaEraser className="group-hover:animate-bounce group-disabled:animate-none" />
          Clear
        </button>
      </div>

      <div className="grid grid-cols-1 gap-y-2 sm:grid-cols-2 sm:gap-x-4 lg:grid-cols-3">
        <Checkbox
          label="All"
          checked={allSelected}
          onChange={() =>
            onChange(
              allSelected ? new Set() : new Set(items.map((i) => i.value))
            )
          }
          className="font-semibold"
        />

        {items.map((item) => (
          <Checkbox
            key={item.value}
            label={item.label}
            checked={selected.has(item.value)}
            onChange={() => toggle(item.value)}
          />
        ))}
      </div>
    </div>
  )
}
