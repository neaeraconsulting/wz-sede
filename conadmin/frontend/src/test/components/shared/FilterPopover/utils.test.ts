import { describe, expect, it } from "vitest"
import {
  buildInitialValues,
  toArrayRecord,
} from "../../../../components/shared/FilterPopover/utils"
import type { FilterSectionConfig } from "../../../../components/shared/FilterPopover/types"

describe("toArrayRecord", () => {
  it("converts a record of Sets to a record of arrays", () => {
    const input = {
      colors: new Set(["red", "blue"]),
      sizes: new Set(["small", "large"]),
    }

    const result = toArrayRecord(input)

    expect(result).toEqual({
      colors: ["red", "blue"],
      sizes: ["small", "large"],
    })
  })

  it("handles empty Sets", () => {
    const input = {
      colors: new Set<string>(),
      sizes: new Set(["small"]),
    }

    const result = toArrayRecord(input)

    expect(result).toEqual({
      colors: [],
      sizes: ["small"],
    })
  })

  it("handles empty record", () => {
    const result = toArrayRecord({})
    expect(result).toEqual({})
  })
})

describe("buildInitialValues", () => {
  const sections: FilterSectionConfig[] = [
    {
      key: "status",
      title: "Status",
      options: [
        { value: "active", label: "Active" },
        { value: "inactive", label: "Inactive" },
        { value: "pending", label: "Pending" },
      ],
    },
    {
      key: "category",
      title: "Category",
      options: [
        { value: "a", label: "Category A" },
        { value: "b", label: "Category B" },
      ],
    },
  ]

  it("builds filter values from initial values", () => {
    const initialValues = {
      status: ["active", "pending"],
      category: ["a"],
    }

    const result = buildInitialValues(sections, initialValues)

    expect(result.status).toEqual(new Set(["active", "pending"]))
    expect(result.category).toEqual(new Set(["a"]))
  })

  it("filters out values not in section options", () => {
    const initialValues = {
      status: ["active", "invalid_value", "pending"],
      category: ["a", "nonexistent"],
    }

    const result = buildInitialValues(sections, initialValues)

    expect(result.status).toEqual(new Set(["active", "pending"]))
    expect(result.category).toEqual(new Set(["a"]))
  })

  it("handles missing keys in initial values", () => {
    const initialValues = {
      status: ["active"],
    }

    const result = buildInitialValues(sections, initialValues)

    expect(result.status).toEqual(new Set(["active"]))
    expect(result.category).toEqual(new Set())
  })

  it("handles empty initial values", () => {
    const result = buildInitialValues(sections, {})

    expect(result.status).toEqual(new Set())
    expect(result.category).toEqual(new Set())
  })

  it("handles empty sections array", () => {
    const result = buildInitialValues([], { status: ["active"] })
    expect(result).toEqual({})
  })
})
