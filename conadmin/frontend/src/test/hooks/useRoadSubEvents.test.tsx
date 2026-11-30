import { act } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import { useRoadSubEvents } from "../../hooks/useRoadSubEvents"
import { makeRoadSubEventFormData } from "../fixtures"
import {
  SubEventFormStatus,
  SubEventDecision,
} from "../../utils/road-sub-event/types"
import { TEMP_SUB_EVENT_ID_PREFIX as PREFIX } from "../../utils/road-sub-event/formUtils"
import { renderHookWithProviders } from "../test-utils"

function renderUseRoadSubEvents(
  options: Parameters<typeof useRoadSubEvents>[0] = {}
) {
  const { result } = renderHookWithProviders(() => useRoadSubEvents(options))

  return {
    getState: () => result.current,
  }
}

describe("useRoadSubEvents", () => {
  it("initializes with empty state by default", () => {
    const { getState } = renderUseRoadSubEvents()

    expect(getState().roadSubEvents).toEqual([])
    expect(getState().subEventStatuses.size).toBe(0)
    expect(getState().subEventDecisions).toBeNull()
  })

  it("initializes from provided sub-events", () => {
    const initialSubEvents = [
      makeRoadSubEventFormData({ id: 1 }),
      makeRoadSubEventFormData({ id: 2 }),
    ]

    const { getState } = renderUseRoadSubEvents({
      initialSubEvents,
    })

    expect(getState().roadSubEvents).toEqual(initialSubEvents)
    expect(getState().subEventStatuses.get("1")).toBe(
      SubEventFormStatus.unchanged
    )
    expect(getState().subEventStatuses.get("2")).toBe(
      SubEventFormStatus.unchanged
    )
  })

  it("enables decision tracking when requested", () => {
    const initialSubEvents = [makeRoadSubEventFormData({ id: 1 })]

    const { getState } = renderUseRoadSubEvents({
      initialSubEvents,
      enableDecisionTracking: true,
    })

    expect(getState().subEventDecisions?.get("1")).toBe(SubEventDecision.None)
    expect(getState().validateDecisions).not.toBeNull()
    expect(getState().handleDecision).not.toBeNull()
  })

  it("adds new sub-events with default values", () => {
    const { getState } = renderUseRoadSubEvents()

    act(() => {
      getState().handleAdd()
    })

    const subEvents = getState().roadSubEvents
    expect(subEvents).toHaveLength(1)
    expect(subEvents[0]).toMatchObject({
      layerType: "BASE",
      milePostEnd: undefined,
      milePostStart: undefined,
      route: "",
    })
  })

  it("updates specific sub-events by key", () => {
    const initialSubEvents = [
      makeRoadSubEventFormData({ id: 1, route: "Route 1" }),
      makeRoadSubEventFormData({ id: 2, route: "Route 2" }),
    ]
    const { getState } = renderUseRoadSubEvents({ initialSubEvents })

    act(() => {
      getState().handleUpdate("1", { ...initialSubEvents[0], route: "Updated" })
    })

    expect(getState().roadSubEvents[0].route).toBe("Updated")
    expect(getState().roadSubEvents[1].route).toBe("Route 2")
  })

  it("tracks status changes (edited, deleted)", () => {
    const initialSubEvents = [makeRoadSubEventFormData({ id: 1 })]
    const { getState } = renderUseRoadSubEvents({ initialSubEvents })

    act(() => {
      getState().handleStatusChange("1", SubEventFormStatus.edited)
    })

    expect(getState().subEventStatuses.get("1")).toBe(SubEventFormStatus.edited)
  })

  it("keeps deleted sub-events with existing IDs in the list", () => {
    const initialSubEvents = [makeRoadSubEventFormData({ id: 1 })]
    const { getState } = renderUseRoadSubEvents({ initialSubEvents })

    act(() => {
      getState().handleStatusChange("1", SubEventFormStatus.deleted)
    })

    expect(getState().roadSubEvents).toHaveLength(1)
    expect(getState().subEventStatuses.get("1")).toBe(
      SubEventFormStatus.deleted
    )
  })

  it("removes temporary sub-events when deleted", () => {
    const { getState } = renderUseRoadSubEvents()

    act(() => {
      getState().handleAdd()
    })

    const tempKey = String(getState().roadSubEvents[0].id)

    act(() => {
      getState().handleStatusChange(tempKey, SubEventFormStatus.deleted)
    })

    expect(getState().roadSubEvents).toHaveLength(0)
    expect(getState().subEventStatuses.has(tempKey)).toBe(false)
  })

  it("handles decision tracking when enabled", () => {
    const initialSubEvents = [makeRoadSubEventFormData({ id: 1 })]
    const { getState } = renderUseRoadSubEvents({
      initialSubEvents,
      enableDecisionTracking: true,
    })

    act(() => {
      getState().handleDecision?.("1", SubEventDecision.Accepted)
    })

    expect(getState().subEventDecisions?.get("1")).toBe(
      SubEventDecision.Accepted
    )
  })

  it("excludes deleted sub-events from submission", () => {
    const initialSubEvents = [
      makeRoadSubEventFormData({ id: 1 }),
      makeRoadSubEventFormData({ id: 2 }),
    ]
    const { getState } = renderUseRoadSubEvents({ initialSubEvents })

    act(() => {
      getState().handleStatusChange("2", SubEventFormStatus.deleted)
    })

    const prepared = getState().prepareForSubmission()
    expect(prepared).toHaveLength(1)
    expect(prepared[0].id).toBe(1)
  })

  it("validates all sub-events have decisions when tracking is enabled", () => {
    const initialSubEvents = [
      makeRoadSubEventFormData({ id: 1 }),
      makeRoadSubEventFormData({ id: 2 }),
    ]
    const { getState } = renderUseRoadSubEvents({
      initialSubEvents,
      enableDecisionTracking: true,
    })

    act(() => {
      getState().handleDecision?.("1", SubEventDecision.Accepted)
    })

    const result = getState().validateDecisions?.()
    expect(result).toContain("1/2 reviewed")

    act(() => {
      getState().handleDecision?.("2", SubEventDecision.Rejected)
    })

    expect(getState().validateDecisions?.()).toBe(true)
  })

  it("invokes onChange callback when sub-events change", () => {
    const onChange = vi.fn()
    const { getState } = renderUseRoadSubEvents({ onChange })

    act(() => {
      getState().handleAdd()
    })

    expect(onChange).toHaveBeenCalled()
    expect(onChange.mock.calls[onChange.mock.calls.length - 1][0]).toHaveLength(
      1
    )
  })

  it("handles sub-events without IDs using temporary keys", () => {
    const initialSubEvents = [
      makeRoadSubEventFormData({ id: 1 }),
      makeRoadSubEventFormData({ id: undefined }),
    ]
    const { getState } = renderUseRoadSubEvents({ initialSubEvents })

    expect(getState().subEventStatuses.has("1")).toBe(true)
    expect(getState().subEventStatuses.has(`${PREFIX}1`)).toBe(true)
  })
})
