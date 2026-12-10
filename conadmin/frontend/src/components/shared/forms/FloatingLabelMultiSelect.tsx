import React from "react"
import * as Popover from "@radix-ui/react-popover"
import { FieldError } from "react-hook-form"
import { BiChevronDown, BiCheck } from "react-icons/bi"
import { RemovableChip } from "./RemovableChip"

export interface MultiSelectOption {
  value: string
  label: string
}

export interface FloatingLabelMultiSelectProps {
  id: string
  labelText: string
  options: MultiSelectOption[]
  value: string[]
  onChange: (value: string[]) => void
  placeholder?: string
  className?: string
  error?: FieldError
  background?: "page" | "surface"
  required?: boolean
}

const FloatingLabelMultiSelect: React.FC<FloatingLabelMultiSelectProps> = ({
  id,
  labelText,
  options,
  value = [],
  onChange,
  placeholder = "Select options",
  className = "",
  error,
  background = "surface",
  required = false,
}) => {
  const hasError = !!error
  const bgClass = background === "page" ? "bg-page" : "bg-surface"

  const handleOptionToggle = (optionValue: string) => {
    const newValue = value.includes(optionValue)
      ? value.filter((v) => v !== optionValue)
      : [...value, optionValue]
    onChange(newValue)
  }

  const handleRemoveItem = (optionValue: string, e: React.MouseEvent) => {
    e.stopPropagation()
    onChange(value.filter((v) => v !== optionValue))
  }

  const getOrderedSelectedItems = () => {
    return options
      .filter((opt) => value.includes(opt.value))
      .map((opt) => ({ value: opt.value, label: opt.label }))
  }

  return (
    <div className={`relative w-full ${className}`}>
      <Popover.Root>
        <fieldset
          className={`group/floatingMultiSelect form-border relative overflow-hidden rounded-md transition-colors ${bgClass} ${
            hasError
              ? "form-error-border form-error-focus-border form-error-focus-ring"
              : "form-focus-border"
          }`}>
          <legend
            className={`ml-2 px-1 text-sm font-medium drop-shadow-sm transition-all group-focus-within/floatingMultiSelect:font-bold ${
              hasError
                ? "form-error-text form-error-focus-text group-focus-within/floatingMultiSelect:drop-shadow-md"
                : "text-ink form-focus-text group-focus-within/floatingMultiSelect:drop-shadow-md"
            }`}>
            <label htmlFor={id} data-invalid={hasError ? true : undefined}>
              {labelText}
            </label>
            {required && (
              <span aria-hidden="true" className="ms-1">
                *
              </span>
            )}
          </legend>

          <Popover.Trigger asChild>
            <button
              id={id}
              type="button"
              aria-required={required}
              aria-invalid={hasError}
              aria-expanded={false}
              aria-haspopup="listbox"
              aria-label={`${labelText} - ${value.length} selected`}
              className="relative w-full">
              <div className="form-input-text block min-h-[2rem] w-full cursor-pointer border-0 bg-transparent px-3 text-left focus:ring-0 focus:outline-none">
                <div className="flex flex-wrap gap-1">
                  {value.length > 0 ? (
                    getOrderedSelectedItems().map((item) => (
                      <RemovableChip
                        key={item.value}
                        label={item.label}
                        onRemove={(e) => handleRemoveItem(item.value, e)}
                      />
                    ))
                  ) : (
                    <span className="text-gray-500">{placeholder}</span>
                  )}
                </div>
              </div>

              <div className="pointer-events-none absolute inset-y-0 -top-2 right-0 flex items-center pr-2">
                <BiChevronDown
                  className="h-5 w-5 text-neutral-500 transition-transform data-[invalid]:text-red-500 dark:text-neutral-400"
                  aria-hidden="true"
                />
              </div>
            </button>
          </Popover.Trigger>
        </fieldset>

        <Popover.Portal>
          <Popover.Content
            className="z-50 mt-1 max-h-60 w-[var(--radix-popover-trigger-width)] overflow-y-auto rounded-lg border border-gray-200 bg-white shadow-lg focus:outline-none dark:border-neutral-700 dark:bg-neutral-800"
            align="start"
            sideOffset={4}>
            <div role="listbox" aria-multiselectable="true">
              {options.map((option) => (
                <div
                  key={option.value}
                  role="option"
                  aria-selected={value.includes(option.value)}
                  className={`cursor-pointer px-3 py-2 text-sm hover:bg-blue-50 dark:hover:bg-blue-900/20 ${
                    value.includes(option.value)
                      ? "bg-gray-100 dark:bg-neutral-700"
                      : ""
                  } text-gray-900 dark:text-gray-100`}
                  onClick={() => handleOptionToggle(option.value)}>
                  <div className="flex items-center gap-2">
                    <div className="flex h-5 w-5 items-center justify-center">
                      {value.includes(option.value) && (
                        <BiCheck className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                      )}
                    </div>
                    <span>{option.label}</span>
                  </div>
                </div>
              ))}
            </div>
          </Popover.Content>
        </Popover.Portal>
      </Popover.Root>

      {hasError && error?.message && (
        <p className="mt-1 text-xs text-red-600 dark:text-red-400" role="alert">
          {error.message}
        </p>
      )}
    </div>
  )
}

export default FloatingLabelMultiSelect
