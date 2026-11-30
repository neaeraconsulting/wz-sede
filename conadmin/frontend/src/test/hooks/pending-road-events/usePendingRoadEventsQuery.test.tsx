import { describe, it, expect, vi, beforeEach } from "vitest"
import { usePendingRoadEventsQuery } from "../../../hooks/pending-road-events/usePendingRoadEventsQuery"
import { renderHookWithProviders } from "../../test-utils"
import {
  makeFakeRoadEventUpdateSource,
  makePendingRoadEvent,
  makeRoadEvent,
} from "../../fixtures"

vi.mock("../../../hooks/useRemoteData", () => ({
  useRemoteData: vi.fn(),
}))

import { useRemoteData } from "../../../hooks/useRemoteData"
const mockUseRemoteData = vi.mocked(useRemoteData)

describe("usePendingRoadEventsQuery", () => {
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
  })

  it("filters matching pending events without throwing on null entries", () => {
    const matchingEvent = makePendingRoadEvent({
      pending: makeRoadEvent({
        id: 1,
        name: "Bridge deck repair",
        status: "ACTIVE",
        workZoneType: "STATIC",
        workTypes: [{ code: "MAINTENANCE", architecturalChange: false }],
      }),
      source: makeFakeRoadEventUpdateSource({
        sourceType: "REPORT_SUMMARY",
      }),
    })
    const nonMatchingEvent = makePendingRoadEvent({
      pending: makeRoadEvent({
        id: 2,
        name: "Culvert replacement",
        status: "INACTIVE",
        workZoneType: "MOVING",
      }),
      source: makeFakeRoadEventUpdateSource({
        sourceType: "RECORDING_SUMMARY",
      }),
    })

    mockUseRemoteData.mockReturnValue({
      ...mockRemoteDataReturn,
      data: [null, nonMatchingEvent, matchingEvent],
    })

    const { result } = renderHookWithProviders(() =>
      usePendingRoadEventsQuery({
        searchQuery: "bridge",
        statuses: ["ACTIVE"],
        workZoneTypes: ["STATIC"],
        workTypes: ["MAINTENANCE"],
        updateSourceTypes: ["REPORT_SUMMARY"],
      })
    )

    expect(result.current.pendingRoadEvents).toEqual([matchingEvent])
    expect(result.current.totalCount).toBe(1)
  })
})
