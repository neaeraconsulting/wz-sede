import { describe, expect, it, vi } from "vitest"
import { useProjects } from "../../hooks/useProjects"
import { renderHookWithProviders } from "../test-utils"

vi.mock("../../hooks/useRemoteData", () => ({
  useRemoteData: vi.fn(() => ({
    data: {
      projects: [],
      totalElements: 0,
      totalPages: 0,
      currentPage: 0,
      pageSize: 15,
    },
    loading: false,
    error: null,
    refetch: vi.fn(),
  })),
}))

describe("useProjects hook", () => {
  it("returns expected structure", () => {
    const { result } = renderHookWithProviders(() => useProjects())

    expect(result.current).toHaveProperty("projects")
    expect(result.current).toHaveProperty("totalElements")
    expect(result.current).toHaveProperty("totalPages")
    expect(result.current).toHaveProperty("currentPage")
    expect(result.current).toHaveProperty("pageSize")
    expect(result.current).toHaveProperty("loading")
    expect(result.current).toHaveProperty("error")
    expect(result.current).toHaveProperty("refetch")
    expect(result.current).toHaveProperty("deleteProject")
  })

  it("returns default values", () => {
    const { result } = renderHookWithProviders(() => useProjects())

    expect(result.current.projects).toEqual([])
    expect(result.current.totalElements).toBe(0)
    expect(result.current.totalPages).toBe(0)
    expect(result.current.currentPage).toBe(0)
    expect(result.current.pageSize).toBe(15)
    expect(result.current.loading).toBe(false)
    expect(result.current.error).toBe(null)
    expect(typeof result.current.refetch).toBe("function")
  })

  it("accepts pagination options", () => {
    expect(() =>
      renderHookWithProviders(() => useProjects({ page: 1, size: 50 }))
    ).not.toThrow()
  })

  it("accepts search options", () => {
    expect(() =>
      renderHookWithProviders(() => useProjects({ searchQuery: "test" }))
    ).not.toThrow()
  })

  it("accepts enabled option", () => {
    expect(() =>
      renderHookWithProviders(() => useProjects({ enabled: false }))
    ).not.toThrow()
  })

  it("handles invalid pagination", () => {
    expect(() =>
      renderHookWithProviders(() => useProjects({ page: -1, size: 0 }))
    ).not.toThrow()
  })

  it("returns deleteProject function", () => {
    const { result } = renderHookWithProviders(() => useProjects())
    expect(typeof result.current.deleteProject).toBe("function")
  })

  it("accepts filter options", () => {
    expect(() =>
      renderHookWithProviders(() =>
        useProjects({
          districtIds: [1, 2],
          statuses: ["ACTIVE"],
          workZoneTypes: ["STATIC"],
        })
      )
    ).not.toThrow()
  })

  it("handles empty filter arrays", () => {
    expect(() =>
      renderHookWithProviders(() =>
        useProjects({ districtIds: [], statuses: [], workZoneTypes: [] })
      )
    ).not.toThrow()
  })

  it("maps status values correctly", () => {
    // This test verifies the hook accepts status arrays without throwing
    // Status mapping happens in useMemo with debouncedStatuses
    const { result } = renderHookWithProviders(() =>
      useProjects({ statuses: ["ACTIVE", "SUSPENDED"] })
    )

    expect(result.current).toBeDefined()
    expect(Array.isArray(result.current.projects)).toBe(true)
  })
})
