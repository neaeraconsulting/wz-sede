export interface SortOption<T extends string = string> {
  value: T
  label: string
}

interface SortSelectProps<T extends string = string> {
  value: T
  onChange: (value: T) => void
  options: SortOption<T>[]
}

export const SortSelect = <T extends string = string>({
  value,
  onChange,
  options,
}: SortSelectProps<T>) => {
  return (
    <div className="ml-auto flex items-center gap-1">
      <label htmlFor="sort-select" className="block text-sm font-medium">
        Sort:
      </label>
      <select
        id="sort-select"
        value={value}
        onChange={(e) => onChange(e.target.value as T)}
        className="bg-page cursor-pointer rounded ps-1 text-sm">
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    </div>
  )
}
