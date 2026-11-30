import { describe, expect, it } from "vitest"
import { RouteCandidate } from "../../../utils/geometry/types"
import { getCommonRouteNames } from "../../../utils/road-sub-event/commonRouteNames"

const candidate = (partial: Partial<RouteCandidate>): RouteCandidate =>
  ({
    id: 1,
    objectId: 1,
    routeId: "ML34I",
    fullName: "I 90",
    startMilepost: 0,
    endMilepost: 10,
    geometry: null,
    ...partial,
  }) as RouteCandidate

describe("getCommonRouteNames", () => {
  it("returns unique names for the selected route when no milepost range is provided", () => {
    const result = getCommonRouteNames("ML34I", [
      candidate({ fullName: "I 90", startMilepost: 0, endMilepost: 10 }),
      candidate({ fullName: "I 90", startMilepost: 10, endMilepost: 20 }),
      candidate({ fullName: "US 14", startMilepost: 20, endMilepost: 30 }),
      candidate({ routeId: "ML25I", fullName: "I 25" }),
      candidate({ fullName: "" }),
    ])

    expect(result).toEqual(["I 90", "US 14"])
  })

  it("returns names for selected-route candidates that overlap the milepost range", () => {
    const result = getCommonRouteNames(
      "ML34I",
      [
        candidate({ fullName: "I 90", startMilepost: 0, endMilepost: 10 }),
        candidate({ fullName: "US 14", startMilepost: 10, endMilepost: 20 }),
        candidate({
          fullName: "WY 59",
          startMilepost: 20.01,
          endMilepost: 30,
        }),
        candidate({
          routeId: "ML25I",
          fullName: "I 25",
          startMilepost: 10,
          endMilepost: 20,
        }),
      ],
      5,
      20
    )

    expect(result).toEqual(["I 90", "US 14"])
  })

  it("handles reversed candidate and input milepost ranges", () => {
    const result = getCommonRouteNames(
      "ML34I",
      [
        candidate({ fullName: "I 90", startMilepost: 20, endMilepost: 10 }),
        candidate({ fullName: "US 14", startMilepost: 30, endMilepost: 21 }),
      ],
      18,
      12
    )

    expect(result).toEqual(["I 90"])
  })

  it("returns an empty array when no selected-route candidate overlaps the range", () => {
    const result = getCommonRouteNames(
      "ML34I",
      [
        candidate({ fullName: "I 90", startMilepost: 0, endMilepost: 10 }),
        candidate({ fullName: "US 14", startMilepost: 20, endMilepost: 30 }),
      ],
      10.01,
      19.99
    )

    expect(result).toEqual([])
  })
})
