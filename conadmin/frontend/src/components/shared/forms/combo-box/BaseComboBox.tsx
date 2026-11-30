import { ComboboxOptions } from "@headlessui/react"
import { GrDocumentMissing } from "react-icons/gr"

import Loader from "../../Loader"
import { cx } from "../../../../utils/styleHelpers"

export interface BaseComboBoxProps {
  id: string
  labelText: string
  required?: boolean
  error?: string
  background?: "page" | "surface"
  isLoading?: boolean
  loadingText?: string
  hasOptions: boolean
  noResultsText?: string
  className?: string
  children: React.ReactNode
  optionsContent: React.ReactNode
  footer?: React.ReactNode
}

export const BaseComboBox = ({
  id,
  labelText,
  required = false,
  error,
  background = "surface",
  isLoading = false,
  loadingText = "Searching…",
  hasOptions,
  noResultsText = "No results",
  className = "",
  children,
  optionsContent,
  footer,
}: BaseComboBoxProps) => {
  const bgClass = background === "page" ? "bg-page" : "bg-surface"

  return (
    <div className={cx("relative w-full", className)}>
      <div className="relative">
        <fieldset
          className={cx(
            "group form-border relative overflow-hidden rounded-md transition-colors",
            bgClass,
            error
              ? "form-error-border form-error-focus-border form-error-focus-ring"
              : "form-focus-border"
          )}>
          <legend
            className={cx(
              "ml-2 px-1 text-sm font-medium drop-shadow-sm transition-all group-focus-within:font-bold",
              error
                ? "form-error-text form-error-focus-text group-focus-within:drop-shadow-md"
                : "text-ink form-focus-text group-focus-within:drop-shadow-md"
            )}>
            <label htmlFor={id} data-invalid={error ? true : undefined}>
              {labelText}
            </label>
            {required && (
              <span aria-hidden="true" className="ms-1">
                *
              </span>
            )}
          </legend>

          {children}
        </fieldset>

        <ComboboxOptions className="absolute top-full left-0 z-50 mt-1 max-h-60 w-full overflow-y-auto rounded-lg border border-gray-200 bg-white shadow-lg focus:outline-none dark:border-neutral-700 dark:bg-neutral-800">
          {isLoading && !hasOptions ? (
            <div className="flex items-center justify-center p-3">
              <Loader isLoading compact srText={loadingText} />
            </div>
          ) : hasOptions ? (
            <>
              {optionsContent}
              {footer && (
                <div className="border-t border-gray-200 dark:border-neutral-700">
                  {footer}
                </div>
              )}
            </>
          ) : (
            <>
              <div className="flex items-center justify-center px-3 py-2 text-gray-500 select-none">
                <GrDocumentMissing className="mr-2" aria-hidden="true" />
                {noResultsText}
              </div>
              {footer && (
                <div className="border-t border-gray-200 dark:border-neutral-700">
                  {footer}
                </div>
              )}
            </>
          )}
        </ComboboxOptions>
      </div>

      {error && (
        <p className="form-error-message ms-2 mt-1 text-sm" role="alert">
          {error}
        </p>
      )}
    </div>
  )
}
