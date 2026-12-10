import { renderHook, act } from "@testing-library/react"
import { describe, it, expect } from "vitest"
import { RoadSubEventProvider } from "../../providers/RoadSubEventProvider"
import { useRoadSubEventContext } from "../../context/RoadSubEventContext"
import type { RoadSubEventPutDto as RoadSubEvent } from "@client-api"
import { RoadSubEventPutDtoCardinalDirectionEnum as RoadEventDirectionEnum } from "@client-api"
import { makeFakeLayerAndLayerTypeFormData } from "../fixtures"

const mockEvent: RoadSubEvent = {
  route: "ML287I",
  commonRouteNames: ["US-287"],
  milePostStart: 10.5,
  milePostEnd: 15.2,
  cardinalDirection: RoadEventDirectionEnum.Both,
  startLocationType: "ROAD_EVENT_START",
  endLocationType: "ROAD_EVENT_END",
  geojson: {
    type: "LineString",
    coordinates: [
      [0, 0],
      [1, 1],
    ],
  },
  ...makeFakeLayerAndLayerTypeFormData(),
}

const mockExistingEvent: RoadSubEvent = {
  id: 1,
  route: "MLI80D",
  commonRouteNames: ["I-80"],
  milePostStart: 5.0,
  milePostEnd: 8.0,
  cardinalDirection: RoadEventDirectionEnum.Eastbound,
  startLocationType: "ROAD_EVENT_START",
  endLocationType: "ROAD_EVENT_END",
  geojson: {
    type: "LineString",
    coordinates: [
      [0, 0],
      [1, 1],
    ],
  },
  ...makeFakeLayerAndLayerTypeFormData(),
}

describe("RoadSubEventProvider", () => {
  it("should add new events and return temp ID", () => {
    const { result } = renderHook(() => useRoadSubEventContext(), {
      wrapper: ({ children }) => (
        <RoadSubEventProvider>{children}</RoadSubEventProvider>
      ),
    })

    act(() => {
      const tempId = result.current.addEvent(mockEvent)
      expect(tempId).toMatch(/^new-\d+-[a-z0-9]+$/)
    })

    const events = result.current.getAllEvents()
    expect(events).toHaveLength(1)
    expect(events[0].route).toBe("ML287I")
  })

  it("should update existing events", () => {
    const { result } = renderHook(() => useRoadSubEventContext(), {
      wrapper: ({ children }) => (
        <RoadSubEventProvider initialEvents={[mockExistingEvent]}>
          {children}
        </RoadSubEventProvider>
      ),
    })

    act(() => {
      result.current.updateEvent(1, { route: "ML1234" })
    })

    const events = result.current.getAllEvents()
    expect(events[0].route).toBe("ML1234")
  })

  it("should exclude IDs for new events in getFormState", () => {
    const { result } = renderHook(() => useRoadSubEventContext(), {
      wrapper: ({ children }) => (
        <RoadSubEventProvider initialEvents={[mockExistingEvent]}>
          {children}
        </RoadSubEventProvider>
      ),
    })

    act(() => {
      result.current.addEvent(mockEvent)
    })

    const formState = result.current.getFormState()
    expect(formState).toHaveLength(2)

    // Existing event keeps ID, new event doesn't
    const existingInForm = formState.find((e) =>
      e.commonRouteNames?.includes("I-80")
    )
    const newInForm = formState.find((e) =>
      e.commonRouteNames?.includes("US-287")
    )
    expect(existingInForm?.id).toBe(1)
    expect(newInForm?.id).toBeUndefined()
  })
})
