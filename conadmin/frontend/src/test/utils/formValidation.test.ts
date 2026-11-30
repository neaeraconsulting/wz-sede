import { describe, it, expect, vi } from "vitest"
import {
  isPresent,
  isPositive,
  areEqual,
  validateEndDateAfterStart,
  validatePositiveNumber,
  validateNotEqual,
} from "../../utils/formValidation"

describe("formValidation", () => {
  describe("isPresent", () => {
    it("returns true for defined values", () => {
      expect(isPresent(0)).toBe(true)
      expect(isPresent("")).toBe(true)
      expect(isPresent(false)).toBe(true)
      expect(isPresent([])).toBe(true)
      expect(isPresent({})).toBe(true)
    })

    it("returns false for null or undefined", () => {
      expect(isPresent(null)).toBe(false)
      expect(isPresent(undefined)).toBe(false)
    })
  })

  describe("isPositive", () => {
    it("returns true for positive numbers", () => {
      expect(isPositive(1)).toBe(true)
      expect(isPositive(0.01)).toBe(true)
      expect(isPositive(100)).toBe(true)
    })

    it("returns false for zero, negative numbers, null, or undefined", () => {
      expect(isPositive(0)).toBe(false)
      expect(isPositive(-1)).toBe(false)
      expect(isPositive(null)).toBe(false)
      expect(isPositive(undefined)).toBe(false)
    })
  })

  describe("areEqual", () => {
    it("returns true for equal values", () => {
      expect(areEqual(5, 5)).toBe(true)
      expect(areEqual("test", "test")).toBe(true)
      expect(areEqual(null, null)).toBe(true)
    })

    it("returns false for different values", () => {
      expect(areEqual(5, 10)).toBe(false)
      expect(areEqual("test", "other")).toBe(false)
      expect(areEqual(null, undefined)).toBe(false)
    })
  })

  describe("validateEndDateAfterStart", () => {
    it("returns true when endDate is null or undefined", () => {
      const getValues = vi.fn()
      const validator = validateEndDateAfterStart("startDate", getValues)

      expect(validator(null)).toBe(true)
      expect(validator(undefined)).toBe(true)
    })

    it("returns true when endDate is after startDate", () => {
      const startDate = new Date("2062-01-01")
      const endDate = new Date("2062-01-31")
      const getValues = vi.fn().mockReturnValue(startDate)

      const validator = validateEndDateAfterStart("startDate", getValues)

      expect(validator(endDate)).toBe(true)
    })

    it("returns error message when endDate is before startDate", () => {
      const startDate = new Date("2062-01-31")
      const endDate = new Date("2062-01-01")
      const getValues = vi.fn().mockReturnValue(startDate)

      const validator = validateEndDateAfterStart("startDate", getValues)

      expect(validator(endDate)).toBe("End date must be after start date")
    })

    it("returns error message when endDate equals startDate", () => {
      const date = new Date("2062-01-15")
      const getValues = vi.fn().mockReturnValue(date)

      const validator = validateEndDateAfterStart("startDate", getValues)

      expect(validator(date)).toBe("End date must be after start date")
    })

    it("uses custom error message when provided", () => {
      const startDate = new Date("2062-01-31")
      const endDate = new Date("2062-01-01")
      const getValues = vi.fn().mockReturnValue(startDate)
      const customMessage = "Custom error message"

      const validator = validateEndDateAfterStart(
        "startDate",
        getValues,
        customMessage
      )

      expect(validator(endDate)).toBe(customMessage)
    })
  })

  describe("validatePositiveNumber", () => {
    it("returns true when value is undefined", () => {
      const validator = validatePositiveNumber()
      expect(validator(undefined)).toBe(true)
    })

    it("returns true when value is a positive number", () => {
      const validator = validatePositiveNumber()
      expect(validator(5)).toBe(true)
      expect(validator(0.01)).toBe(true)
      expect(validator(100)).toBe(true)
    })

    it("returns error message when value is zero", () => {
      const validator = validatePositiveNumber()
      expect(validator(0)).toBe("Value must be greater than 0")
    })

    it("returns error message when value is negative", () => {
      const validator = validatePositiveNumber()
      expect(validator(-5)).toBe("Value must be greater than 0")
    })

    it("uses custom error message when provided", () => {
      const customMessage = "Must be positive"
      const validator = validatePositiveNumber(customMessage)
      expect(validator(-1)).toBe(customMessage)
    })
  })

  describe("validateNotEqual", () => {
    it("returns true when values are different", () => {
      const getValues = vi.fn().mockReturnValue(10.5)
      const validator = validateNotEqual("startValue", getValues)
      expect(validator(20.5)).toBe(true)
    })

    it("returns true when either value is undefined", () => {
      const getValues = vi.fn().mockReturnValue(undefined)
      const validator = validateNotEqual("startValue", getValues)
      expect(validator(20.5)).toBe(true)
      expect(validator(undefined)).toBe(true)
    })

    it("returns error message when values are equal", () => {
      const getValues = vi.fn().mockReturnValue(10.5)
      const validator = validateNotEqual("startValue", getValues)
      expect(validator(10.5)).toBe("Values cannot be equal")
    })

    it("uses custom error message when provided", () => {
      const customMessage = "Values must differ"
      const getValues = vi.fn().mockReturnValue(10.5)
      const validator = validateNotEqual("startValue", getValues, customMessage)
      expect(validator(10.5)).toBe(customMessage)
    })
  })
})
