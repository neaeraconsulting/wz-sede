import { useEffect, useMemo, useRef, useState } from "react"
import {
  Combobox,
  ComboboxButton,
  ComboboxInput,
  ComboboxOption,
} from "@headlessui/react"
import { BiChevronDown } from "react-icons/bi"

import Loader from "../../Loader"
import { RemovableChip } from "../RemovableChip"
import { BaseComboBox } from "./BaseComboBox"
import { ComboBoxOption, Primitive } from "./types"

export interface MultiSelectComboBoxProps<T extends Primitive = string> {
  id: string
  labelText: string
  inputValue: string
  onInputValueChange: (text: string) => void
  value: T[]
  onChange: (values: T[]) => void
  options: Array<ComboBoxOption<T>>
  initialSelectedItems?: Array<ComboBoxOption<T>>
  placeholder?: string
  required?: boolean
  error?: string
  className?: string
  background?: "page" | "surface"
  isLoading?: boolean
  loadingText?: string
  noResultsText?: string
}

export const MultiSelectComboBox = <T extends Primitive = string>({
  id,
  labelText,
  inputValue,
  onInputValueChange,
  value,
  onChange,
  options,
  initialSelectedItems,
  placeholder = "",
  required = false,
  error,
  className = "",
  isLoading = false,
  loadingText = "Searching…",
  noResultsText = "No results",
  background = "surface",
}: MultiSelectComboBoxProps<T>) => {
  const [selectedItems, setSelectedItems] = useState<Map<T, string>>(() => {
    const map = new Map<T, string>()
    if (initialSelectedItems) {
      for (const item of initialSelectedItems) {
        map.set(item.value, item.label)
      }
    }
    return map
  })
  const inputRef = useRef<HTMLInputElement>(null)

  const hasOptions = options.length > 0
  const valueSet = useMemo(() => new Set(value), [value])

  // Update selectedItems when options change (to capture labels for newly selected items)
  useEffect(() => {
    setSelectedItems((prev) => {
      const newMap = new Map(prev)
      let changed = false

      for (const opt of options) {
        if (valueSet.has(opt.value) && !newMap.has(opt.value)) {
          newMap.set(opt.value, opt.label)
          changed = true
        }
      }

      // Remove items that are no longer in value
      for (const key of newMap.keys()) {
        if (!valueSet.has(key)) {
          newMap.delete(key)
          changed = true
        }
      }

      return changed ? newMap : prev
    })
  }, [options, valueSet])

  // Filter out already-selected options from the dropdown
  const availableOptions = useMemo(
    () => options.filter((opt) => !valueSet.has(opt.value)),
    [options, valueSet]
  )

  const handleRemove = (valueToRemove: T, e: React.MouseEvent) => {
    e.stopPropagation()
    e.preventDefault()
    onChange(value.filter((v) => v !== valueToRemove))
  }

  const handleSelect = (selectedValues: T[]) => {
    onChange(selectedValues)
    onInputValueChange("")
  }

  const handleChipContainerClick = () => {
    inputRef.current?.focus()
  }

  return (
    <Combobox multiple value={value} onChange={handleSelect}>
      <BaseComboBox
        id={id}
        labelText={labelText}
        required={required}
        error={error}
        background={background}
        isLoading={isLoading}
        loadingText={loadingText}
        hasOptions={availableOptions.length > 0}
        noResultsText={hasOptions ? "All options selected" : noResultsText}
        className={className}
        optionsContent={
          <>
            <div className="p-2 text-sm font-medium text-gray-600 dark:text-neutral-300">
              {availableOptions.length} option(s) available:
            </div>
            {availableOptions.map((option) => (
              <ComboboxOption
                key={String(option.value)}
                value={option.value}
                className="cursor-pointer border-b border-gray-100 p-3 text-sm hover:bg-gray-50 data-[focus]:bg-gray-50 dark:border-neutral-700 dark:hover:bg-neutral-700 dark:data-[focus]:bg-neutral-700">
                <div className="font-medium text-gray-900 dark:text-neutral-100">
                  {option.label}
                </div>
                {option.subLabels && (
                  <div className="mt-1">
                    {option.subLabels.map((subLabel) => (
                      <div
                        key={subLabel.key}
                        className="text-xs text-gray-600 dark:text-neutral-300">
                        {subLabel.key}: {subLabel.value}
                      </div>
                    ))}
                  </div>
                )}
              </ComboboxOption>
            ))}
          </>
        }>
        <div
          className="flex flex-wrap items-center gap-1 px-3 pt-1 pb-2"
          onClick={handleChipContainerClick}>
          {Array.from(selectedItems.entries()).map(([val, label]) => (
            <RemovableChip
              key={String(val)}
              label={label}
              onRemove={(e) => handleRemove(val, e)}
            />
          ))}

          <div className="relative min-w-[120px] flex-1">
            <ComboboxInput
              ref={inputRef}
              id={id}
              value={inputValue}
              onChange={(e) => onInputValueChange(e.target.value)}
              placeholder={value.length === 0 ? placeholder : ""}
              className="form-input-text w-full border-0 bg-transparent p-0 focus:ring-0 focus:outline-none"
              autoComplete="off"
            />
          </div>

          <ComboboxButton className="flex cursor-pointer items-center">
            {isLoading ? (
              <Loader isLoading compact className="p-1" srText={loadingText} />
            ) : (
              <BiChevronDown
                className="h-5 w-5 text-neutral-500 data-[invalid]:text-red-500 dark:text-neutral-400"
                aria-hidden="true"
              />
            )}
          </ComboboxButton>
        </div>
      </BaseComboBox>
    </Combobox>
  )
}
