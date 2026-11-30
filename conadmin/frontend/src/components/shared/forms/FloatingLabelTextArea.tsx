import React, { forwardRef } from "react"
import { FieldError } from "react-hook-form"

export interface FloatingLabelTextAreaProps
  extends Omit<
    React.TextareaHTMLAttributes<HTMLTextAreaElement>,
    "placeholder"
  > {
  id: string
  labelText: string
  placeholder: string
  error?: FieldError
  background?: "page" | "surface"
}

const FloatingLabelTextArea = forwardRef<
  HTMLTextAreaElement,
  FloatingLabelTextAreaProps
>(
  (
    {
      id,
      labelText,
      placeholder,
      className = "",
      required,
      rows = 4,
      error,
      background = "surface",
      ...textareaProps
    },
    ref
  ) => {
    const bgClass = background === "page" ? "bg-page" : "bg-surface"

    return (
      <div className="relative">
        <fieldset
          className={`group/floatingTextArea form-border relative rounded-md ${bgClass} overflow-hidden transition-colors ${
            error
              ? "form-error-border form-error-focus-border form-error-focus-ring"
              : "form-focus-border"
          }`}>
          <legend
            className={`ml-2 px-1 text-sm font-medium drop-shadow-sm transition-all ${
              error ? "form-error-text" : "text-ink"
            } group-focus-within/floatingTextArea:font-bold ${
              error
                ? "form-error-focus-text group-focus-within/floatingTextArea:drop-shadow-md"
                : "form-focus-text group-focus-within/floatingTextArea:drop-shadow-md"
            }`}>
            <label htmlFor={id} data-invalid={error ? true : undefined}>
              {labelText}
            </label>
            {required && (
              <span aria-hidden="true" className="ms-1">
                *
              </span>
            )}
          </legend>
          <textarea
            id={id}
            ref={ref}
            required={required}
            placeholder={placeholder}
            aria-required={required}
            aria-invalid={error ? true : undefined}
            data-invalid={error ? true : undefined}
            rows={rows}
            {...textareaProps}
            className={`form-input-text block w-full resize-y border-0 bg-transparent px-3 pb-2 focus:ring-0 focus:outline-none ${className}`}
          />
        </fieldset>
        {error && (
          <span className="form-error-message ms-2 text-sm" role="alert">
            {error.message}
          </span>
        )}
      </div>
    )
  }
)

FloatingLabelTextArea.displayName = "FloatingLabelTextArea"
export default FloatingLabelTextArea
