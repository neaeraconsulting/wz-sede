import React from "react"
import { forwardRef } from "react"

interface CheckboxProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label: string
  error?: string
}

const Checkbox = forwardRef<HTMLInputElement, CheckboxProps>(
  ({ label, error, ...props }, ref) => {
    return (
      <div>
        <label className="inline-flex cursor-pointer items-center">
          <input
            ref={ref}
            type="checkbox"
            className="peer accent-med-blue focus:ring-med-blue dark:accent-light-blue cursor-pointer"
            {...props}
          />
          <span className="ml-2 text-neutral-700 peer-checked:font-bold dark:text-white">
            {label}
          </span>
        </label>
        {error && (
          <p className="form-error-message mt-1 text-sm" role="alert">
            {error}
          </p>
        )}
      </div>
    )
  }
)

Checkbox.displayName = "Checkbox"

export default Checkbox
