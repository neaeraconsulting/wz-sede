import { describe, it, expect, vi, beforeEach } from "vitest"
import { usePendingRoadEvents } from "../../hooks/usePendingRoadEvents"
import { RoadEventControllerApi } from "@client-api"
import { renderHookWithProviders } from "../test-utils"
import { makePendingRoadEvent, makeRoadEvent } from "../fixtures"

vi.mock("../../hooks/useRemoteData", () => ({
  useRemoteData: vi.fn(),
}))

import { useRemoteData } from "../../hooks/useRemoteData"
const mockUseRemoteData = vi.mocked(useRemoteData)

describe("usePendingRoadEvents", () => {
  const mockRefetch = vi.fn()
  const mockRemoteDataReturn = {
    data: undefined,
    loading: false,
    error: null,
    refetch: mockRefetch,
    reset: vi.fn(),
  }

  beforeEach(() => {
    vi.clearAllMocks()
    vi.spyOn(RoadEventControllerApi.prototype, "getPendingRoadEvents")
    vi.spyOn(RoadEventControllerApi.prototype, "rejectPendingRoadEvent")
    mockUseRemoteData.mockReturnValue(mockRemoteDataReturn)
  })

  it("should return pending road events data when available", () => {
    const mockData = {
      pendingRoadEvents: [
        makePendingRoadEvent({
          pending: makeRoadEvent({ id: 1, name: "Pending Event 1" }),
        }),
        makePendingRoadEvent({
          pending: makeRoadEvent({ id: 2, name: "Pending Event 2" }),
        }),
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

    const { result } = renderHookWithProviders(() => usePendingRoadEvents())

    expect(result.current.pendingRoadEvents).toEqual(mockData.pendingRoadEvents)
    expect(result.current.totalElements).toBe(2)
    expect(result.current.totalPages).toBe(1)
  })

  it("should handle loading state", () => {
    mockUseRemoteData.mockReturnValue({
      ...mockRemoteDataReturn,
      loading: true,
    })

    const { result } = renderHookWithProviders(() => usePendingRoadEvents())

    expect(result.current.loading).toBe(true)
  })

  it("should handle error state", () => {
    const mockError = new Error("Failed to fetch pending road events")
    mockUseRemoteData.mockReturnValue({
      ...mockRemoteDataReturn,
      error: mockError,
    })

    const { result } = renderHookWithProviders(() => usePendingRoadEvents())

    expect(result.current.error).toBe(mockError)
  })

  it("should call refetch when requested", () => {
    const mockRefetch = vi.fn()
    mockUseRemoteData.mockReturnValue({
      ...mockRemoteDataReturn,
      refetch: mockRefetch,
    })

    const { result } = renderHookWithProviders(() => usePendingRoadEvents())

    result.current.refetch()

    expect(mockRefetch).toHaveBeenCalled()
  })

  it("should handle enabled option", () => {
    renderHookWithProviders(() => usePendingRoadEvents({ enabled: false }))

    expect(mockUseRemoteData).toHaveBeenCalledWith(
      expect.any(Function),
      expect.objectContaining({
        enabled: false,
      })
    )
  })

  describe("rejectPendingRoadEvent", () => {
    it("should call the API to reject a pending road event", async () => {
      const rejectSpy = vi
        .spyOn(RoadEventControllerApi.prototype, "rejectPendingRoadEvent")
        .mockResolvedValue(undefined)

      const { result } = renderHookWithProviders(() => usePendingRoadEvents())

      await result.current.rejectPendingRoadEvent("123")

      expect(rejectSpy).toHaveBeenCalledWith({ pendingRequestId: "123" })
    })

    it("should refetch data after successfully rejecting", async () => {
      vi.spyOn(
        RoadEventControllerApi.prototype,
        "rejectPendingRoadEvent"
      ).mockResolvedValue(undefined)

      const { result } = renderHookWithProviders(() => usePendingRoadEvents())

      const response = await result.current.rejectPendingRoadEvent("123")

      expect(response.success).toBe(true)
      expect(mockRefetch).toHaveBeenCalled()
    })

    it("should return error if rejection fails", async () => {
      vi.spyOn(
        RoadEventControllerApi.prototype,
        "rejectPendingRoadEvent"
      ).mockRejectedValue(new Error("Failed to reject"))

      const { result } = renderHookWithProviders(() => usePendingRoadEvents())

      const response = await result.current.rejectPendingRoadEvent("123")

      expect(response.success).toBe(false)
      expect(response.error).toBe("Failed to reject")
    })
  })
})
