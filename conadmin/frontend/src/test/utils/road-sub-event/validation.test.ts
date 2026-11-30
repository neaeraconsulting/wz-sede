import { describe, it, expect } from "vitest"
import { validateRoadSubEvent } from "../../../utils/road-sub-event/validation"
import { makeRoadSubEventFormData } from "../../fixtures"

describe("validateRoadSubEvent", () => {
  it("returns no errors for valid sub event", () => {
    const validSubEvent = makeRoadSubEventFormData()
    const errors = validateRoadSubEvent(validSubEvent)
    expect(errors).toHaveLength(0)
  })

  it("returns errors for invalid sub event", () => {
    const invalidSubEvent = makeRoadSubEventFormData({
      milePostStart: 0,
      milePostEnd: -5,
    })
    const errors = validateRoadSubEvent(invalidSubEvent)
    expect(errors.length).toBeGreaterThan(0)
    expect(errors.some((e) => e.field === "milePostStart")).toBe(false)
    expect(errors.some((e) => e.field === "milePostEnd")).toBe(true)
  })
})
