import { describe, it, expect, vi, beforeEach } from "vitest"
import { renderHook, act } from "@testing-library/react"
import { RoadEventsProvider } from "../../providers/RoadEventsProvider"
import { useRoadEventsContext } from "../../context/RoadEventsContext"
import { makeRoadEvent } from "../fixtures"
import { RoadEventGetDtoStatusEnum as RoadEventStatusEnum } from "@client-api"
import { ReactNode } from "react"

vi.mock("../../hooks/useRoadEvents", () => ({
  useRoadEvents: vi.fn(),
}))

import { useRoadEvents } from "../../hooks/useRoadEvents"
const mockUseRoadEvents = vi.mocked(useRoadEvents)

describe("RoadEventsProvider", () => {
  const mockUseRoadEventsReturn = {
    roadEvents: [],
    totalElements: 0,
    totalPages: 0,
    currentPage: 0,
    pageSize: 10,
    loading: false,
    error: null,
    refetch: vi.fn(),
    deleteRoadEvent: vi.fn(),
  }

  beforeEach(() => {
    vi.clearAllMocks()
    mockUseRoadEvents.mockReturnValue(mockUseRoadEventsReturn)
  })

  const wrapper = ({ children }: { children: ReactNode }) => (
    <RoadEventsProvider>{children}</RoadEventsProvider>
  )

  it("should update search query", () => {
    const { result } = renderHook(() => useRoadEventsContext(), {
      wrapper,
    })

    act(() => {
      result.current.setSearchQuery("construction")
    })

    expect(mockUseRoadEvents).toHaveBeenLastCalledWith(
      expect.objectContaining({
        searchQuery: "construction",
      })
    )
  })

  it("should call reload function", () => {
    const mockRefetch = vi.fn()
    mockUseRoadEvents.mockReturnValue({
      ...mockUseRoadEventsReturn,
      refetch: mockRefetch,
    })

    const { result } = renderHook(() => useRoadEventsContext(), {
      wrapper,
    })

    act(() => {
      result.current.reload()
    })

    expect(mockRefetch).toHaveBeenCalled()
  })

  it("should provide road events data", () => {
    const mockRoadEvents = [
      makeRoadEvent({
        id: 1,
        name: "Road Work",
        status: RoadEventStatusEnum.Active,
      }),
      makeRoadEvent({
        id: 2,
        name: "Traffic Incident",
        status: RoadEventStatusEnum.Inactive,
      }),
    ]

    mockUseRoadEvents.mockReturnValue({
      ...mockUseRoadEventsReturn,
      roadEvents: mockRoadEvents,
      totalElements: 2,
      totalPages: 1,
    })

    const { result } = renderHook(() => useRoadEventsContext(), {
      wrapper,
    })

    expect(result.current.roadEvents).toEqual(mockRoadEvents)
    expect(result.current.totalElements).toBe(2)
    expect(result.current.totalPages).toBe(1)
  })

  it("should handle error state", () => {
    const mockError = new Error("Failed to fetch road events")
    mockUseRoadEvents.mockReturnValue({
      ...mockUseRoadEventsReturn,
      error: mockError,
    })

    const { result } = renderHook(() => useRoadEventsContext(), {
      wrapper,
    })

    expect(result.current.error).toBe("Failed to fetch road events")
  })

  it("should update multiple states and call useRoadEvents with correct params", () => {
    const { result } = renderHook(() => useRoadEventsContext(), {
      wrapper,
    })

    act(() => {
      result.current.setSearchQuery("incident")
      result.current.setSortBy("status")
      result.current.setPage(1)
    })

    expect(mockUseRoadEvents).toHaveBeenLastCalledWith(
      expect.objectContaining({
        searchQuery: "incident",
        sortBy: "status",
        page: 1,
        size: 10,
      })
    )
  })

  it("should pass filter state to useRoadEvents", () => {
    const { result } = renderHook(() => useRoadEventsContext(), {
      wrapper,
    })

    act(() => {
      result.current.setStatuses(["ACTIVE"])
      result.current.setWorkZoneTypes(["STATIC"])
    })

    expect(mockUseRoadEvents).toHaveBeenLastCalledWith(
      expect.objectContaining({
        statuses: ["ACTIVE"],
        workZoneTypes: ["STATIC"],
      })
    )
  })
})
