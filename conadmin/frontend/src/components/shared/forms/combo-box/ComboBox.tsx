import {
  Combobox,
  ComboboxButton,
  ComboboxInput,
  ComboboxOption,
} from "@headlessui/react"
import { BiChevronDown } from "react-icons/bi"

import Loader from "../../Loader"
import { BaseComboBox } from "./BaseComboBox"
import { ComboBoxProps, Primitive } from "./types"

export const ComboBox = <T extends Primitive = string>({
  id,
  labelText,
  inputValue,
  onInputValueChange,
  value,
  onSelect,
  options,
  placeholder = "",
  required = false,
  error,
  className = "",
  isLoading = false,
  loadingText = "Searching…",
  noResultsText = "No results",
  renderFooter,
  background = "surface",
  onOptionHover,
}: ComboBoxProps<T>) => {
  return (
    <Combobox value={value} onChange={onSelect}>
      <BaseComboBox
        id={id}
        labelText={labelText}
        required={required}
        error={error}
        background={background}
        isLoading={isLoading}
        loadingText={loadingText}
        hasOptions={options.length > 0}
        noResultsText={noResultsText}
        className={className}
        footer={renderFooter?.()}
        optionsContent={
          <>
            <div className="p-2 text-sm font-medium text-gray-600 dark:text-neutral-300">
              Found {options.length} result(s):
            </div>
            {options.map((option) => (
              <ComboboxOption
                key={String(option.value)}
                value={option.value}
                onMouseEnter={() => onOptionHover?.(option.value)}
                onMouseLeave={() => onOptionHover?.(null)}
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
        <div className="relative">
          <ComboboxInput
            id={id}
            value={inputValue}
            onChange={(e) => onInputValueChange(e.target.value)}
            placeholder={placeholder}
            className="form-input-text block w-full border-0 bg-transparent px-3 pb-2 focus:ring-0 focus:outline-none"
            displayValue={() => inputValue}
            autoComplete="off"
          />

          <ComboboxButton className="absolute inset-y-0 -top-2 right-0 flex cursor-pointer items-center pr-2">
            {isLoading ? (
              <Loader isLoading compact className="p-2" srText={loadingText} />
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
