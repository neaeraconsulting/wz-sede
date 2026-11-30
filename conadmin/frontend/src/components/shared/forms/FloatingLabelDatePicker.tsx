import React, { useRef } from "react"
import DatePicker from "react-datepicker"
import "react-datepicker/dist/react-datepicker.css"
import FloatingLabelInput from "./FloatingLabelInput"
import { FieldError } from "react-hook-form"

export interface FloatingLabelDatePickerProps {
  id: string
  labelText: string
  selected: Date | null | undefined
  onChange: (date: Date | null) => void
  showTimeSelect?: boolean
  showTimeSelectOnly?: boolean
  dateFormat?: string
  placeholder?: string
  className?: string
  error?: FieldError
  background?: "page" | "surface"
  withPortal?: boolean
}

/**
 * A date/time picker with a floating label input.
 * Renders a FloatingLabelInput as the picker input and
 * opens the calendar on click.
 */
const FloatingLabelDatePicker: React.FC<FloatingLabelDatePickerProps> = ({
  id,
  labelText,
  selected,
  onChange,
  showTimeSelect = true,
  showTimeSelectOnly = false,
  dateFormat = "Pp",
  placeholder = "",
  className = "",
  error,
  background = "surface",
  withPortal = true,
}) => {
  const datePickerRef = useRef<DatePicker | null>(null)

  const handleInputClick = () => {
    datePickerRef.current?.setOpen(true)
  }

  return (
    <DatePicker
      ref={datePickerRef}
      selected={selected ?? null}
      onChange={onChange}
      showTimeSelect={showTimeSelect}
      showTimeSelectOnly={showTimeSelectOnly}
      placeholderText={placeholder}
      dateFormat={dateFormat}
      withPortal={withPortal}
      portalId={withPortal ? "date-picker-portal" : undefined}
      customInput={
        <FloatingLabelInput
          id={id}
          labelText={labelText}
          placeholder={placeholder}
          onClick={handleInputClick}
          readOnly
          error={error}
          className={className + " cursor-pointer"}
          background={background}
        />
      }
    />
  )
}

export default FloatingLabelDatePicker
