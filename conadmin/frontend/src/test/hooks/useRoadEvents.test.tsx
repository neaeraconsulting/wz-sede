import { describe, it, expect, vi, beforeEach } from "vitest"
import { useRoadEvents } from "../../hooks/useRoadEvents"
import { renderHookWithProviders } from "../test-utils"

vi.mock("../../hooks/useDebounce", () => ({
  useDebounce: vi.fn(),
}))

vi.mock("../../hooks/useRemoteData", () => ({
  useRemoteData: vi.fn(),
}))

import { useDebounce } from "../../hooks/useDebounce"
import { useRemoteData } from "../../hooks/useRemoteData"
const mockUseDebounce = vi.mocked(useDebounce)
const mockUseRemoteData = vi.mocked(useRemoteData)

describe("useRoadEvents", () => {
  const mockRemoteDataReturn = {
    data: undefined,
    loading: false,
    error: null,
    refetch: vi.fn(),
    reset: vi.fn(),
  }

  beforeEach(() => {
    vi.clearAllMocks()
    mockUseRemoteData.mockReturnValue(mockRemoteDataReturn)
    mockUseDebounce.mockReturnValue(["", false])
  })
  it("should return road events data when available", () => {
    const mockData = {
      roadEvents: [
        { id: "1", name: "Road Work", status: "ACTIVE" },
        { id: "2", name: "Traffic Incident", status: "PENDING" },
      ],
      totalElements: 2,
      totalPages: 1,
      currentPage: 0,
      pageSize: 15,
    }

    mockUseRemoteData.mockReturnValue({
      ...mockRemoteDataReturn,
      data: mockData,
    })

    const { result } = renderHookWithProviders(() => useRoadEvents())

    expect(result.current.roadEvents).toEqual(mockData.roadEvents)
    expect(result.current.totalElements).toBe(2)
    expect(result.current.totalPages).toBe(1)
  })

  it("should handle loading state", () => {
    mockUseRemoteData.mockReturnValue({
      ...mockRemoteDataReturn,
      loading: true,
    })

    const { result } = renderHookWithProviders(() => useRoadEvents())

    expect(result.current.loading).toBe(true)
  })

  it("should handle error state", () => {
    const mockError = new Error("Failed to fetch road events")
    mockUseRemoteData.mockReturnValue({
      ...mockRemoteDataReturn,
      error: mockError,
    })

    const { result } = renderHookWithProviders(() => useRoadEvents())

    expect(result.current.error).toBe(mockError)
  })

  it("should use custom options", () => {
    renderHookWithProviders(() =>
      useRoadEvents({
        searchQuery: "construction",
        sortBy: "lastUpdated",
        page: 2,
        size: 20,
      })
    )

    const fetcher = mockUseRemoteData.mock.calls[0][0]
    expect(typeof fetcher).toBe("function")
  })

  it("should debounce search query", () => {
    mockUseDebounce.mockReturnValue(["debounced query", false])

    renderHookWithProviders(() =>
      useRoadEvents({
        searchQuery: "test query",
        debounceMs: 500,
      })
    )

    expect(mockUseDebounce).toHaveBeenCalledWith("test query", 500)
  })

  it("should call refetch when requested", () => {
    const mockRefetch = vi.fn()
    mockUseRemoteData.mockReturnValue({
      ...mockRemoteDataReturn,
      refetch: mockRefetch,
    })

    const { result } = renderHookWithProviders(() => useRoadEvents())

    result.current.refetch()

    expect(mockRefetch).toHaveBeenCalled()
  })

  it("should handle enabled option", () => {
    renderHookWithProviders(() => useRoadEvents({ enabled: false }))

    expect(mockUseRemoteData).toHaveBeenCalledWith(
      expect.any(Function),
      expect.objectContaining({
        enabled: false,
      })
    )
  })

  it("returns deleteRoadEvent function", () => {
    const { result } = renderHookWithProviders(() => useRoadEvents())
    expect(typeof result.current.deleteRoadEvent).toBe("function")
  })

  it("should debounce filter arrays", () => {
    mockUseDebounce.mockReturnValue(["", false])

    renderHookWithProviders(() =>
      useRoadEvents({
        statuses: ["ACTIVE"],
        workZoneTypes: ["STATIC"],
        debounceMs: 500,
      })
    )

    // useDebounce is called for: search query, statuses, workZoneTypes
    expect(mockUseDebounce).toHaveBeenCalledWith(["ACTIVE"], 500)
    expect(mockUseDebounce).toHaveBeenCalledWith(["STATIC"], 500)
  })
})
