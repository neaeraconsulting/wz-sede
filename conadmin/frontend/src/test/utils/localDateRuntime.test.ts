import { describe, expect, it } from "vitest"
import {
  localDateFromJSON,
  localDateToJSON,
} from "../../../../client-api/src/runtime"
import { ProjectGetDtoFromJSONTyped } from "../../../../client-api/src/models/ProjectGetDto"
import { ProjectPutDtoFromJSONTyped } from "../../../../client-api/src/models/ProjectPutDto"

// This suite guards the generated client-api Mustache template overrides for
// OpenAPI `date` fields. It intentionally exercises both the shared runtime
// helpers and a couple of generated model mappers that consume them.
describe("local date runtime helpers", () => {
  it("parses a valid date-only string into the same local calendar date", () => {
    const result = localDateFromJSON("2026-04-23")

    expect(result.getFullYear()).toBe(2026)
    expect(result.getMonth()).toBe(3) // Months are zero-indexed in JavaScript Date objects
    expect(result.getDate()).toBe(23)
  })

  it("round-trips a valid date-only value without changing the day", () => {
    const result = localDateFromJSON("2026-12-05")

    expect(localDateToJSON(result)).toBe("2026-12-05")
  })

  it("accepts valid leap-day dates", () => {
    const result = localDateFromJSON("2024-02-29")

    expect(localDateToJSON(result)).toBe("2024-02-29")
  })

  it("still handles single-digit month/day values that Date accepts", () => {
    const result = localDateFromJSON("2026-4-23")

    expect(result.getFullYear()).toBe(2026)
    expect(result.getMonth()).toBe(3)
    expect(result.getDate()).toBe(23)
  })

  it("still normalizes impossible calendar dates the way Date does", () => {
    const nonLeapDay = localDateFromJSON("2025-02-29")
    const overflowDay = localDateFromJSON("2025-02-31")

    expect(localDateToJSON(nonLeapDay)).toBe("2025-03-01")
    expect(localDateToJSON(overflowDay)).toBe("2025-03-03")
  })

  it("returns an invalid date instead of throwing for unexpected non-string input", () => {
    const result = localDateFromJSON(undefined as unknown as string)

    expect(Number.isNaN(result.getTime())).toBe(true)
  })

  it("maps ProjectGetDto date-only fields through the generated model mapper", () => {
    const result = ProjectGetDtoFromJSONTyped(
      {
        id: 1,
        number: "TEST-123",
        districts: [1],
        status: "ACTIVE",
        createdAt: "2026-04-23T12:00:00Z",
        updatedAt: "2026-04-24T12:00:00Z",
        startAt: "2026-04-23",
        endAt: "2026-12-05",
        roadEvent: {
          id: 99,
          externalId: 100,
          name: "Road Event",
          status: "ACTIVE",
          createdAt: "2026-04-23T12:00:00Z",
          lastUpdatedAt: "2026-04-24T12:00:00Z",
        },
      },
      false
    )

    expect(localDateToJSON(result.startAt!)).toBe("2026-04-23")
    expect(localDateToJSON(result.endAt!)).toBe("2026-12-05")
    expect(result.createdAt.toISOString()).toBe("2026-04-23T12:00:00.000Z")
    expect(result.updatedAt.toISOString()).toBe("2026-04-24T12:00:00.000Z")
  })

  it("maps ProjectPutDto date-only fields through the generated model mapper", () => {
    const result = ProjectPutDtoFromJSONTyped(
      {
        id: 1,
        name: "Project",
        number: "TEST-123",
        districtIds: [1],
        status: "ACTIVE",
        startAt: "2026-04-23",
        endAt: "2026-12-05",
        roadEvent: {
          name: "Road Event",
          status: "ACTIVE",
          startDate: "2026-04-23T12:00:00Z",
          endDate: "2026-04-24T12:00:00Z",
          roadSubEvents: [],
          workTypes: [],
          workZoneType: "STATIC",
        },
      },
      false
    )

    expect(localDateToJSON(result.startAt!)).toBe("2026-04-23")
    expect(localDateToJSON(result.endAt!)).toBe("2026-12-05")
    expect(result.roadEvent.startDate?.toISOString()).toBe(
      "2026-04-23T12:00:00.000Z"
    )
    expect(result.roadEvent.endDate?.toISOString()).toBe(
      "2026-04-24T12:00:00.000Z"
    )
  })
})
