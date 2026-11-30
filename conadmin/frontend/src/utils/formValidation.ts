import { FieldPath, FieldValues, UseFormGetValues } from "react-hook-form"

/**
 * Checks if a value is defined (not null or undefined)
 */
export function isPresent(value: unknown): boolean {
  return value !== null && value !== undefined
}

/**
 * Checks if a number is positive
 */
export function isPositive(value: number | null | undefined): boolean {
  return typeof value === "number" && value > 0
}

/**
 * Checks if two values are equal
 */
export function areEqual<T>(value1: T, value2: T): boolean {
  return value1 === value2
}

/**
 * Validates that an end date occurs after a start date
 * @param startFieldName - The name of the start date field to compare against
 * @param getValues - The react-hook-form getValues function
 * @param customMessage - Optional custom error message
 * @returns Validation function for react-hook-form
 *
 * @example
 * <Controller
 *   name="record.endDate"
 *   control={control}
 *   rules={{
 *     validate: validateEndDateAfterStart("record.startDate", getValues)
 *   }}
 *   ...
 * />
 */
export function validateEndDateAfterStart<T extends FieldValues>(
  startFieldName: FieldPath<T>,
  getValues: UseFormGetValues<T>,
  customMessage?: string
) {
  return (endDate: Date | null | undefined) => {
    const startDate = getValues(startFieldName) as Date | null | undefined
    if (!endDate || !startDate) return true
    if (startDate && endDate > startDate) return true
    return customMessage || "End date must be after start date"
  }
}

/**
 * Validates that a number is positive (greater than 0)
 * @param customMessage - Optional custom error message
 * @returns Validation function for react-hook-form
 *
 * @example
 * register("milePostStart", {
 *   validate: {
 *     positive: validatePositiveNumber("Start must be > 0")
 *   }
 * })
 */
export function validatePositiveNumber(customMessage?: string) {
  return (value: number | undefined) => {
    if (typeof value !== "number") return true
    if (isPositive(value)) return true
    return customMessage || "Value must be greater than 0"
  }
}

/**
 * Validates that a value is not equal to another field's value
 * @param otherFieldName - The name of the other field to compare against
 * @param getValues - The react-hook-form getValues function
 * @param customMessage - Optional custom error message
 * @returns Validation function for react-hook-form
 *
 * @example
 * register("endValue", {
 *   validate: {
 *     notEqual: validateNotEqual("startValue", getValues, "Values must be different")
 *   }
 * })
 */
export function validateNotEqual<T extends FieldValues>(
  otherFieldName: FieldPath<T>,
  getValues: UseFormGetValues<T>,
  customMessage?: string
) {
  return (value: number | undefined) => {
    const otherValue = getValues(otherFieldName) as number | undefined
    if (
      typeof value === "number" &&
      typeof otherValue === "number" &&
      areEqual(value, otherValue)
    ) {
      return customMessage || "Values cannot be equal"
    }
    return true
  }
}
