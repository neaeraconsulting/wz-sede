import { describe, it, expect, vi } from "vitest"
import { renderHook } from "@testing-library/react"
import {
  RoadEventsContext,
  useRoadEventsContext,
  type RoadEventsContextValue,
} from "../../context/RoadEventsContext"
import { makeRoadEvent } from "../fixtures"
import { roadEventsContextValue } from "../test-utils/provider-fixtures"
import { RoadEventGetDtoStatusEnum as RoadEventStatusEnum } from "@client-api"
import { ReactNode } from "react"

describe("RoadEventsContext", () => {
  const mockContextValue: RoadEventsContextValue = {
    roadEvents: [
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
    ],
    isLoading: false,
    error: null,
    totalElements: 2,
    totalPages: 1,
    currentPage: 0,
    pageSize: 10,
    searchQuery: "",
    sortBy: "name",
    setSearchQuery: vi.fn(),
    setSortBy: vi.fn(),
    setPage: vi.fn(),
    setPageSize: vi.fn(),
    reload: vi.fn(),
    highlightedRoadEventId: null,
    statuses: [],
    workZoneTypes: [],
    setHighlightedRoadEventId: vi.fn(),
    setStatuses: vi.fn(),
    setWorkZoneTypes: vi.fn(),
    deleteRoadEvent: vi.fn(),
  }

  it("should provide context value to children", () => {
    const wrapper = ({ children }: { children: ReactNode }) => (
      <RoadEventsContext.Provider value={mockContextValue}>
        {children}
      </RoadEventsContext.Provider>
    )

    const { result } = renderHook(() => useRoadEventsContext(), {
      wrapper,
    })

    expect(result.current).toEqual(mockContextValue)
    expect(result.current.roadEvents).toHaveLength(2)
    expect(result.current.totalElements).toBe(2)
  })

  it("should throw error when used outside provider", () => {
    const consoleErrorSpy = vi
      .spyOn(console, "error")
      .mockImplementation(() => {})

    expect(() => {
      renderHook(() => useRoadEventsContext())
    }).toThrow(
      "useRoadEventsContext must be used within a <RoadEventsProvider>"
    )

    consoleErrorSpy.mockRestore()
  })

  it("should handle search query state", () => {
    const searchContext = {
      ...mockContextValue,
      searchQuery: "construction",
    }

    const wrapper = ({ children }: { children: ReactNode }) => (
      <RoadEventsContext.Provider value={searchContext}>
        {children}
      </RoadEventsContext.Provider>
    )

    const { result } = renderHook(() => useRoadEventsContext(), {
      wrapper,
    })

    expect(result.current.searchQuery).toBe("construction")
  })

  it("should expose data properly", () => {
    const wrapper = ({ children }: { children: ReactNode }) => (
      <RoadEventsContext.Provider value={roadEventsContextValue}>
        {children}
      </RoadEventsContext.Provider>
    )

    const { result } = renderHook(() => useRoadEventsContext(), {
      wrapper,
    })

    expect(result.current.roadEvents).toHaveLength(2)
    expect(result.current.roadEvents[0]).toMatchObject({
      id: 1,
      name: "Mock Road Event",
      status: RoadEventStatusEnum.Active,
    })
  })
})
