import React from "react"
import { Control, Controller, useWatch, UseFormSetValue } from "react-hook-form"
import type { RoadEventPutDto as RoadEventFormData } from "@client-api"
import FloatingLabelDatePicker from "../../shared/forms/FloatingLabelDatePicker"
import FloatingLabelMultiSelect from "../../shared/forms/FloatingLabelMultiSelect"
import { FORMAT } from "../../../utils/Dates"

export interface ScheduleFormProps {
  control: Control<RoadEventFormData>
  setValue: UseFormSetValue<RoadEventFormData>
}

export const ScheduleForm: React.FC<ScheduleFormProps> = ({
  control,
  setValue,
}) => {
  const daysOfWeek = [
    { value: "sunday", label: "Sunday" },
    { value: "monday", label: "Monday" },
    { value: "tuesday", label: "Tuesday" },
    { value: "wednesday", label: "Wednesday" },
    { value: "thursday", label: "Thursday" },
    { value: "friday", label: "Friday" },
    { value: "saturday", label: "Saturday" },
  ] as const

  // Watch the recurrence object to get current day values
  const recurrence = useWatch({
    control,
    name: "roadEventRecurrence",
  })

  // Convert boolean fields to array of selected day values
  const getSelectedDays = (): string[] => {
    if (!recurrence) return []
    return daysOfWeek
      .filter((day) => recurrence[day.value] === true)
      .map((day) => day.value)
  }

  // Convert array of selected days back to boolean fields
  const handleDaysChange = (selectedDays: string[]) => {
    daysOfWeek.forEach((day) => {
      setValue(
        `roadEventRecurrence.${day.value}`,
        selectedDays.includes(day.value)
      )
    })
  }

  return (
    <div className="space-y-4">
      <h3 className="mb-0 text-sm font-medium">Schedule</h3>
      <div className="rounded-lg p-4">
        <div className="grid grid-cols-2 gap-4">
          <div>
            <Controller
              name="roadEventRecurrence.startDate"
              control={control}
              render={({ field, fieldState: { error } }) => (
                <FloatingLabelDatePicker
                  id="recurrence-start-date"
                  labelText="Start Date"
                  selected={field.value ?? null}
                  onChange={field.onChange}
                  showTimeSelect={false}
                  dateFormat={FORMAT.DATE_TIME.short}
                  placeholder={FORMAT.DATE_TIME.short}
                  error={error}
                />
              )}
            />
          </div>
          <div>
            <Controller
              name="roadEventRecurrence.endDate"
              control={control}
              render={({ field, fieldState: { error } }) => (
                <FloatingLabelDatePicker
                  id="recurrence-end-date"
                  labelText="End Date"
                  selected={field.value ?? null}
                  onChange={field.onChange}
                  showTimeSelect={false}
                  dateFormat={FORMAT.DATE_TIME.short}
                  placeholder={FORMAT.DATE_TIME.short}
                  error={error}
                />
              )}
            />
          </div>
        </div>

        <div className="mt-4 grid grid-cols-1 gap-4 lg:grid-cols-[3fr_1fr_1fr]">
          <div>
            <FloatingLabelMultiSelect
              id="recurrence-days"
              labelText="Days of Week"
              options={daysOfWeek.map((day) => ({
                value: day.value,
                label: day.label,
              }))}
              value={getSelectedDays()}
              onChange={handleDaysChange}
              placeholder="Select days"
            />
          </div>
          <div>
            <Controller
              name="roadEventRecurrence.startTime"
              control={control}
              render={({ field, fieldState: { error } }) => (
                <FloatingLabelDatePicker
                  id="recurrence-start-time"
                  labelText="Start Time"
                  selected={
                    field.value ? new Date(`1970-01-01T${field.value}`) : null
                  }
                  onChange={(date) => {
                    if (date) {
                      const hours = date.getHours().toString().padStart(2, "0")
                      const minutes = date
                        .getMinutes()
                        .toString()
                        .padStart(2, "0")
                      field.onChange(`${hours}:${minutes}`)
                    } else {
                      field.onChange(null)
                    }
                  }}
                  showTimeSelect
                  showTimeSelectOnly
                  dateFormat={FORMAT.TIME.short}
                  placeholder={FORMAT.TIME.placeholder}
                  error={error}
                  withPortal={false}
                />
              )}
            />
          </div>
          <div>
            <Controller
              name="roadEventRecurrence.endTime"
              control={control}
              render={({ field, fieldState: { error } }) => (
                <FloatingLabelDatePicker
                  id="recurrence-end-time"
                  labelText="End Time"
                  selected={
                    field.value ? new Date(`1970-01-01T${field.value}`) : null
                  }
                  onChange={(date) => {
                    if (date) {
                      const hours = date.getHours().toString().padStart(2, "0")
                      const minutes = date
                        .getMinutes()
                        .toString()
                        .padStart(2, "0")
                      field.onChange(`${hours}:${minutes}`)
                    } else {
                      field.onChange(null)
                    }
                  }}
                  showTimeSelect
                  showTimeSelectOnly
                  dateFormat={FORMAT.TIME.short}
                  placeholder={FORMAT.TIME.placeholder}
                  error={error}
                  withPortal={false}
                />
              )}
            />
          </div>
        </div>
      </div>
    </div>
  )
}
