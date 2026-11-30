import { describe, it, expect } from "vitest"
import {
  getStringParam,
  getNumberParam,
  getStringArrayParam,
  getNumberArrayParam,
  updateParams,
} from "../../utils/searchParams"

describe("searchParams utilities", () => {
  describe("getStringParam", () => {
    it("returns value when present", () => {
      const params = new URLSearchParams("search=hello")
      expect(getStringParam(params, "search")).toBe("hello")
    })

    it("returns fallback when missing", () => {
      const params = new URLSearchParams()
      expect(getStringParam(params, "search", "default")).toBe("default")
    })

    it("returns empty string as default fallback", () => {
      const params = new URLSearchParams()
      expect(getStringParam(params, "search")).toBe("")
    })
  })

  describe("getNumberParam", () => {
    it("returns parsed number when present", () => {
      const params = new URLSearchParams("page=5")
      expect(getNumberParam(params, "page")).toBe(5)
    })

    it("returns fallback when missing", () => {
      const params = new URLSearchParams()
      expect(getNumberParam(params, "page", 10)).toBe(10)
    })

    it("returns fallback when value is not a number", () => {
      const params = new URLSearchParams("page=abc")
      expect(getNumberParam(params, "page", 0)).toBe(0)
    })
  })

  describe("getStringArrayParam", () => {
    it("returns array of strings from comma-separated value", () => {
      const params = new URLSearchParams("statuses=A,S")
      expect(getStringArrayParam(params, "statuses")).toEqual(["A", "S"])
    })

    it("filters out empty strings", () => {
      const params = new URLSearchParams("statuses=A,,S,")
      expect(getStringArrayParam(params, "statuses")).toEqual(["A", "S"])
    })

    it("returns fallback when missing", () => {
      const params = new URLSearchParams()
      expect(getStringArrayParam(params, "statuses", ["default"])).toEqual([
        "default",
      ])
    })
  })

  describe("getNumberArrayParam", () => {
    it("returns array of numbers from comma-separated value", () => {
      const params = new URLSearchParams("districtIds=1,2,3")
      expect(getNumberArrayParam(params, "districtIds")).toEqual([1, 2, 3])
    })

    it("filters out non-numeric values", () => {
      const params = new URLSearchParams("districtIds=1,abc,3")
      expect(getNumberArrayParam(params, "districtIds")).toEqual([1, 3])
    })

    it("returns fallback when missing", () => {
      const params = new URLSearchParams()
      expect(getNumberArrayParam(params, "districtIds", [5])).toEqual([5])
    })
  })

  describe("updateParams", () => {
    it("adds new parameters", () => {
      const params = new URLSearchParams()
      const updated = updateParams(params, { search: "test", page: 1 })
      expect(updated.get("search")).toBe("test")
      expect(updated.get("page")).toBe("1")
    })

    it("removes parameters when value is null", () => {
      const params = new URLSearchParams("search=test")
      const updated = updateParams(params, { search: null })
      expect(updated.has("search")).toBe(false)
    })

    it("removes parameters when value is empty string", () => {
      const params = new URLSearchParams("search=test")
      const updated = updateParams(params, { search: "" })
      expect(updated.has("search")).toBe(false)
    })

    it("removes parameters when value is 0", () => {
      const params = new URLSearchParams("page=5")
      const updated = updateParams(params, { page: 0 })
      expect(updated.has("page")).toBe(false)
    })

    it("removes parameters when array is empty", () => {
      const params = new URLSearchParams("districtIds=1,2,3")
      const updated = updateParams(params, { districtIds: [] })
      expect(updated.has("districtIds")).toBe(false)
    })

    it("converts arrays to comma-separated strings", () => {
      const params = new URLSearchParams()
      const updated = updateParams(params, {
        districtIds: [1, 2, 3],
        statuses: ["A", "S"],
      })
      expect(updated.get("districtIds")).toBe("1,2,3")
      expect(updated.get("statuses")).toBe("A,S")
    })

    it("preserves existing parameters", () => {
      const params = new URLSearchParams("sort=name&size=15")
      const updated = updateParams(params, { page: 1 })
      expect(updated.get("sort")).toBe("name")
      expect(updated.get("size")).toBe("15")
      expect(updated.get("page")).toBe("1")
    })
  })
})
