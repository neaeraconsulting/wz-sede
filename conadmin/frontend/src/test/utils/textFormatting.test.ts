import { describe, it, expect } from "vitest"
import {
  enumToTitleCase,
  enumToOptions,
  formatTownsText,
  formatLocationText,
} from "../../utils/textFormatting"
import { RoadSubEventGetDtoCardinalDirectionEnum as DirectionEnum } from "@client-api"
import { makeRoadSubEvent, makeTown } from "../fixtures"

describe("enumToTitleCase", () => {
  it("converts single word enum to title case", () => {
    expect(enumToTitleCase("ACTIVE")).toBe("Active")
  })

  it("converts multi-word enum with underscores to title case", () => {
    expect(enumToTitleCase("FIELD_DEVICE_SUMMARIES")).toBe(
      "Field Device Summaries"
    )
  })

  it("handles lowercase input", () => {
    expect(enumToTitleCase("test_value")).toBe("Test Value")
  })

  it("handles mixed case input", () => {
    expect(enumToTitleCase("TeSt_VaLue")).toBe("Test Value")
  })

  it("handles empty string", () => {
    expect(enumToTitleCase("")).toBe("")
  })

  it("handles string without underscores", () => {
    expect(enumToTitleCase("test")).toBe("Test")
  })

  it("handles multiple consecutive underscores", () => {
    expect(enumToTitleCase("TEST__VALUE")).toBe("Test  Value")
  })

  it("handles null input", () => {
    expect(enumToTitleCase(null)).toBe("")
  })
})

describe("enumToOptions", () => {
  enum TestStatus {
    Active = "ACTIVE",
    Inactive = "INACTIVE",
    Unknown = "UNKNOWN",
  }

  enum WorkZoneType {
    Static = "STATIC",
    Moving = "MOVING",
    PlannedMovingArea = "PLANNED_MOVING_AREA",
  }

  it("converts enum to options array with correct structure", () => {
    const options = enumToOptions(TestStatus)

    expect(options).toHaveLength(3)
    options.forEach((opt) => {
      expect(opt).toHaveProperty("value")
      expect(opt).toHaveProperty("label")
    })
  })

  it("converts single-word enum values correctly", () => {
    const options = enumToOptions(TestStatus)

    expect(options).toContainEqual({ value: "ACTIVE", label: "Active" })
    expect(options).toContainEqual({ value: "INACTIVE", label: "Inactive" })
    expect(options).toContainEqual({ value: "UNKNOWN", label: "Unknown" })
  })

  it("converts multi-word enum values with underscores to title case labels", () => {
    const options = enumToOptions(WorkZoneType)

    expect(options).toContainEqual({ value: "STATIC", label: "Static" })
    expect(options).toContainEqual({ value: "MOVING", label: "Moving" })
    expect(options).toContainEqual({
      value: "PLANNED_MOVING_AREA",
      label: "Planned Moving Area",
    })
  })

  it("preserves original enum values in value property", () => {
    const options = enumToOptions(TestStatus)
    const values = options.map((opt) => opt.value)

    expect(values).toContain(TestStatus.Active)
    expect(values).toContain(TestStatus.Inactive)
    expect(values).toContain(TestStatus.Unknown)
  })

  it("handles empty enum", () => {
    enum EmptyEnum {}
    const options = enumToOptions(EmptyEnum)

    expect(options).toHaveLength(0)
    expect(options).toEqual([])
  })

  it("applies label overrides for specific values", () => {
    enum LayerType {
      Base = "BASE",
      SpeedReduction = "SPEED_REDUCTION",
      WorkerPresence = "WORKER_PRESENCE",
    }

    const options = enumToOptions(LayerType, { BASE: "Vehicle Impact" })

    expect(options).toContainEqual({ value: "BASE", label: "Vehicle Impact" })
    expect(options).toContainEqual({
      value: "SPEED_REDUCTION",
      label: "Speed Reduction",
    })
    expect(options).toContainEqual({
      value: "WORKER_PRESENCE",
      label: "Worker Presence",
    })
  })

  it("applies postLabelTransform to all labels", () => {
    enum VehicleImpact {
      Unknown = "VEHICLE_IMPACT_UNKNOWN",
      AllLanesClosed = "VEHICLE_IMPACT_ALL_LANES_CLOSED",
      SomeLanesClosed = "VEHICLE_IMPACT_SOME_LANES_CLOSED",
    }

    const options = enumToOptions(VehicleImpact, {}, (label) =>
      label.replace("Vehicle Impact ", "")
    )

    expect(options).toContainEqual({
      value: "VEHICLE_IMPACT_UNKNOWN",
      label: "Unknown",
    })
    expect(options).toContainEqual({
      value: "VEHICLE_IMPACT_ALL_LANES_CLOSED",
      label: "All Lanes Closed",
    })
    expect(options).toContainEqual({
      value: "VEHICLE_IMPACT_SOME_LANES_CLOSED",
      label: "Some Lanes Closed",
    })
  })

  it("applies postLabelTransform after label overrides", () => {
    enum Status {
      Active = "STATUS_ACTIVE",
      Custom = "STATUS_CUSTOM",
    }

    const options = enumToOptions(
      Status,
      { STATUS_CUSTOM: "Special Custom Status" },
      (label) => label.toUpperCase()
    )

    expect(options).toContainEqual({
      value: "STATUS_ACTIVE",
      label: "STATUS ACTIVE",
    })
    expect(options).toContainEqual({
      value: "STATUS_CUSTOM",
      label: "SPECIAL CUSTOM STATUS",
    })
  })

  it("handles postLabelTransform without label overrides", () => {
    const options = enumToOptions(
      TestStatus,
      undefined,
      (label) => `[${label}]`
    )

    expect(options).toContainEqual({ value: "ACTIVE", label: "[Active]" })
    expect(options).toContainEqual({ value: "INACTIVE", label: "[Inactive]" })
    expect(options).toContainEqual({ value: "UNKNOWN", label: "[Unknown]" })
  })

  it("works without any optional parameters", () => {
    const options = enumToOptions(TestStatus)

    expect(options).toContainEqual({ value: "ACTIVE", label: "Active" })
    expect(options).toContainEqual({ value: "INACTIVE", label: "Inactive" })
    expect(options).toContainEqual({ value: "UNKNOWN", label: "Unknown" })
  })
})

describe("formatTownsText", () => {
  it("returns null for empty array", () => {
    expect(formatTownsText([])).toBeNull()
  })

  it("returns null when all towns have no name", () => {
    const towns = [makeTown({ name: undefined }), makeTown({ name: undefined })]
    expect(formatTownsText(towns)).toBeNull()
  })

  it("formats single town", () => {
    const towns = [makeTown({ name: "Laramie" })]
    expect(formatTownsText(towns)).toBe("Laramie")
  })

  it("formats two towns alphabetically", () => {
    const towns = [
      makeTown({ id: 1, name: "Rawlins" }),
      makeTown({ id: 2, name: "Casper" }),
    ]
    expect(formatTownsText(towns)).toBe("Casper, Rawlins")
  })

  it("formats three or more towns with overflow", () => {
    const towns = [
      makeTown({ id: 1, name: "Rawlins" }),
      makeTown({ id: 2, name: "Casper" }),
      makeTown({ id: 3, name: "Cheyenne" }),
      makeTown({ id: 4, name: "Laramie" }),
    ]
    expect(formatTownsText(towns)).toBe("Casper, Cheyenne + 2 more")
  })

  it("matches snapshot for multiple towns", () => {
    const towns = [
      makeTown({ id: 1, name: "Sheridan" }),
      makeTown({ id: 2, name: "Buffalo" }),
      makeTown({ id: 3, name: "Gillette" }),
    ]
    expect(formatTownsText(towns)).toMatchInlineSnapshot(
      `"Buffalo, Gillette + 1 more"`
    )
  })
})

describe("formatLocationText", () => {
  it("returns empty string for undefined input", () => {
    expect(formatLocationText(undefined)).toBe("")
  })

  it("returns empty string for empty array", () => {
    expect(formatLocationText([])).toBe("")
  })

  it("formats single road sub-event with full details", () => {
    const events = [
      makeRoadSubEvent({
        route: "I-80",
        milePostStart: 10.5,
        milePostEnd: 15.2,
        cardinalDirection: DirectionEnum.Eastbound,
      }),
    ]
    expect(formatLocationText(events)).toBe("I-80 10.5 to 15.2 (Eastbound)")
  })

  it("formats multiple road sub-events with count", () => {
    const events = [
      makeRoadSubEvent({ route: "US-30" }),
      makeRoadSubEvent({ route: "US-30" }),
      makeRoadSubEvent({ route: "US-30" }),
    ]
    expect(formatLocationText(events)).toBe("US-30 + 2 sections")
  })

  it("matches snapshot for single section", () => {
    const events = [
      makeRoadSubEvent({
        route: "WY-220",
        milePostStart: 0,
        milePostEnd: 5.8,
        cardinalDirection: DirectionEnum.Northbound,
      }),
    ]
    expect(formatLocationText(events)).toMatchInlineSnapshot(
      `"WY-220 0 to 5.8 (Northbound)"`
    )
  })
})
