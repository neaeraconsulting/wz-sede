import { describe, it, expect } from "vitest"
import {
  getSubEventFormId,
  isTemporarySubEventFormId,
  prepareRoadSubEventsForSubmission,
  TEMP_SUB_EVENT_ID_PREFIX as PREFIX,
} from "../../../utils/road-sub-event/formUtils"
import { SubEventFormStatus } from "../../../utils/road-sub-event/types"
import { makeRoadSubEventFormData } from "../../fixtures"
import {
  RoadSubEventPutDtoLayerTypeEnum as LayerType,
  BaseLayerPutDtoVehicleImpactEnum as VehicleImpact,
  BaseLayerPutDtoRoadSurfaceTypeEnum as RoadSurfaceType,
  LanePutDto,
} from "@client-api"

type SubEventForm = ReturnType<typeof makeRoadSubEventFormData>

const withStatuses = (
  subEvents: SubEventForm[],
  statusEntries: [string, SubEventFormStatus][]
): SubEventForm[] =>
  prepareRoadSubEventsForSubmission(subEvents, new Map(statusEntries))

describe("getSubEventFormId", () => {
  it.each<
    [
      description: string,
      id: number | undefined,
      index: number,
      expected: string,
    ]
  >([
    ["uses numeric ID when present", 123, 0, "123"],
    ["treats 0 as temp and uses index", 0, 5, `${PREFIX}5`],
    ["creates temporary ID when ID is undefined", undefined, 0, `${PREFIX}0`],
  ])("%s", (_desc, id, index, expected) => {
    const subEvent = makeRoadSubEventFormData({ id })
    expect(getSubEventFormId(subEvent, index)).toBe(expected)
  })

  it("uses index to generate unique temporary IDs", () => {
    const subEvent = makeRoadSubEventFormData({ id: undefined })
    expect(getSubEventFormId(subEvent, 0)).toBe(`${PREFIX}0`)
    expect(getSubEventFormId(subEvent, 1)).toBe(`${PREFIX}1`)
    expect(getSubEventFormId(subEvent, 42)).toBe(`${PREFIX}42`)
  })

  it("ignores index when ID exists", () => {
    const subEvent = makeRoadSubEventFormData({ id: 456 })
    expect(getSubEventFormId(subEvent, 0)).toBe("456")
    expect(getSubEventFormId(subEvent, 999)).toBe("456")
  })

  it("handles large IDs", () => {
    const subEvent = makeRoadSubEventFormData({ id: 999_999_999 })
    expect(getSubEventFormId(subEvent, 0)).toBe("999999999")
  })
})

describe("isTemporarySubEventFormId", () => {
  it.each<string>([`${PREFIX}0`, `${PREFIX}1`, `${PREFIX}42`])(
    "returns true for temporary ID %s",
    (id) => {
      expect(isTemporarySubEventFormId(id)).toBe(true)
    }
  )

  it.each<string>(["123", "1", "999999999", ""])(
    "returns false for non-temporary ID %s",
    (id) => {
      expect(isTemporarySubEventFormId(id)).toBe(false)
    }
  )
})

describe("prepareRoadSubEventsForSubmission", () => {
  describe("filtering deleted sub-events", () => {
    it("removes sub-events marked as deleted", () => {
      const subEvents = [
        makeRoadSubEventFormData({ id: 1, route: "US 287" }),
        makeRoadSubEventFormData({ id: 2, route: "US 36" }),
        makeRoadSubEventFormData({ id: 3, route: "I-25" }),
      ]

      const result = withStatuses(subEvents, [
        ["1", SubEventFormStatus.unchanged],
        ["2", SubEventFormStatus.deleted],
        ["3", SubEventFormStatus.edited],
      ])

      expect(result.map((se) => se.route)).toEqual(["US 287", "I-25"])
    })

    it("keeps all sub-events when none are deleted", () => {
      const subEvents = [
        makeRoadSubEventFormData({ id: 1 }),
        makeRoadSubEventFormData({ id: 2 }),
      ]

      const result = withStatuses(subEvents, [
        ["1", SubEventFormStatus.unchanged],
        ["2", SubEventFormStatus.edited],
      ])

      expect(result).toHaveLength(2)
    })

    it("removes all sub-events when all are deleted", () => {
      const subEvents = [
        makeRoadSubEventFormData({ id: 1 }),
        makeRoadSubEventFormData({ id: 2 }),
      ]

      const result = withStatuses(subEvents, [
        ["1", SubEventFormStatus.deleted],
        ["2", SubEventFormStatus.deleted],
      ])

      expect(result).toHaveLength(0)
    })

    it("handles temporary sub-events correctly", () => {
      const subEvents = [
        makeRoadSubEventFormData({ id: 1, route: "US 287" }),
        makeRoadSubEventFormData({ id: undefined, route: "US 36" }),
        makeRoadSubEventFormData({ id: undefined, route: "I-25" }),
      ]

      const result = prepareRoadSubEventsForSubmission(
        subEvents,
        new Map<string, SubEventFormStatus>([
          ["1", SubEventFormStatus.unchanged],
          [`${PREFIX}1`, SubEventFormStatus.deleted],
          [`${PREFIX}2`, SubEventFormStatus.new],
        ])
      )

      expect(result.map((se) => se.route)).toEqual(["US 287", "I-25"])
    })

    it("handles empty sub-events array", () => {
      const result = prepareRoadSubEventsForSubmission([], new Map())
      expect(result).toEqual([])
    })

    it("keeps sub-events not in status map", () => {
      const subEvents = [makeRoadSubEventFormData({ id: 1 })]
      const result = withStatuses(subEvents, [])
      expect(result).toHaveLength(1)
    })
  })

  describe("enforcing single layer type", () => {
    const baseLayer = {
      vehicleImpact: VehicleImpact.VehicleImpactUnknown,
      roadSurfaceType: RoadSurfaceType.Unknown,
      lanes: [] as LanePutDto[],
    } as const

    it("keeps only baseLayer for Base layer type", () => {
      const subEvent = makeRoadSubEventFormData({
        id: 1,
        layerType: LayerType.Base,
        baseLayer,
        speedReductionLayer: { reducedSpeedLimitMph: 45 },
        workerPresenceLayer: {
          areWorkersPresent: true,
          lastConfirmedDate: new Date(),
        },
      })

      const [result] = withStatuses(
        [subEvent],
        [["1", SubEventFormStatus.unchanged]]
      )

      expect(result.baseLayer).toBeDefined()
      expect(result.speedReductionLayer).toBeUndefined()
      expect(result.workerPresenceLayer).toBeUndefined()
    })

    it("keeps only speedReductionLayer for SpeedReduction layer type", () => {
      const subEvent = makeRoadSubEventFormData({
        id: 1,
        layerType: LayerType.SpeedReduction,
        baseLayer,
        speedReductionLayer: { reducedSpeedLimitMph: 45 },
        workerPresenceLayer: {
          areWorkersPresent: true,
          lastConfirmedDate: new Date(),
        },
      })

      const [result] = withStatuses(
        [subEvent],
        [["1", SubEventFormStatus.unchanged]]
      )

      expect(result.baseLayer).toBeUndefined()
      expect(result.speedReductionLayer).toBeDefined()
      expect(result.workerPresenceLayer).toBeUndefined()
    })

    it("keeps only workerPresenceLayer for WorkerPresence layer type", () => {
      const subEvent = makeRoadSubEventFormData({
        id: 1,
        layerType: LayerType.WorkerPresence,
        baseLayer,
        speedReductionLayer: { reducedSpeedLimitMph: 45 },
        workerPresenceLayer: {
          areWorkersPresent: true,
          lastConfirmedDate: new Date(),
        },
      })

      const [result] = withStatuses(
        [subEvent],
        [["1", SubEventFormStatus.unchanged]]
      )

      expect(result.baseLayer).toBeUndefined()
      expect(result.speedReductionLayer).toBeUndefined()
      expect(result.workerPresenceLayer).toBeDefined()
    })

    it("handles multiple sub-events with different layer types", () => {
      const subEvents = [
        makeRoadSubEventFormData({
          id: 1,
          layerType: LayerType.Base,
          speedReductionLayer: { reducedSpeedLimitMph: 45 },
        }),
        makeRoadSubEventFormData({
          id: 2,
          layerType: LayerType.SpeedReduction,
          baseLayer,
          speedReductionLayer: { reducedSpeedLimitMph: 55 },
        }),
        makeRoadSubEventFormData({
          id: 3,
          layerType: LayerType.WorkerPresence,
          baseLayer,
          workerPresenceLayer: {
            areWorkersPresent: false,
            lastConfirmedDate: new Date(),
          },
        }),
      ]

      const result = withStatuses(subEvents, [
        ["1", SubEventFormStatus.unchanged],
        ["2", SubEventFormStatus.edited],
        ["3", SubEventFormStatus.new],
      ])

      expect(result[0].speedReductionLayer).toBeUndefined()
      expect(result[1].baseLayer).toBeUndefined()
      expect(result[2].baseLayer).toBeUndefined()
    })
  })

  describe("removing temporary IDs", () => {
    it("removes temporary IDs from new sub-events before submission", () => {
      const subEvents = [
        makeRoadSubEventFormData({ id: 1, route: "US 287" }),
        makeRoadSubEventFormData({
          id: `${PREFIX}0` as unknown as number,
          route: "US 36",
        }),
        makeRoadSubEventFormData({
          id: `${PREFIX}1` as unknown as number,
          route: "I-25",
        }),
      ]

      const result = prepareRoadSubEventsForSubmission(
        subEvents,
        new Map<string, SubEventFormStatus>([
          ["1", SubEventFormStatus.unchanged],
          [`${PREFIX}0`, SubEventFormStatus.new],
          [`${PREFIX}1`, SubEventFormStatus.new],
        ])
      )

      expect(result[0].id).toBe(1) // Real ID preserved
      expect(result[1].id).toBeUndefined() // Temp ID removed
      expect(result[2].id).toBeUndefined() // Temp ID removed
    })

    it("preserves real IDs and only removes temporary ones", () => {
      const subEvents = [
        makeRoadSubEventFormData({ id: 123 }),
        makeRoadSubEventFormData({ id: `${PREFIX}5` as unknown as number }),
        makeRoadSubEventFormData({ id: 456 }),
      ]

      const result = prepareRoadSubEventsForSubmission(
        subEvents,
        new Map<string, SubEventFormStatus>([
          ["123", SubEventFormStatus.unchanged],
          [`${PREFIX}5`, SubEventFormStatus.new],
          ["456", SubEventFormStatus.edited],
        ])
      )

      expect(result[0].id).toBe(123)
      expect(result[1].id).toBeUndefined()
      expect(result[2].id).toBe(456)
    })
  })

  describe("combined behavior", () => {
    it("filters deleted and enforces layer types", () => {
      const subEvents = [
        makeRoadSubEventFormData({
          id: 1,
          layerType: LayerType.Base,
          speedReductionLayer: { reducedSpeedLimitMph: 45 },
        }),
        makeRoadSubEventFormData({
          id: 2,
          layerType: LayerType.SpeedReduction,
          baseLayer: {
            vehicleImpact: VehicleImpact.VehicleImpactUnknown,
            roadSurfaceType: RoadSurfaceType.Unknown,
            lanes: [],
          },
          speedReductionLayer: { reducedSpeedLimitMph: 55 },
        }),
        makeRoadSubEventFormData({
          id: 3,
          layerType: LayerType.WorkerPresence,
          workerPresenceLayer: {
            areWorkersPresent: true,
            lastConfirmedDate: new Date(),
          },
        }),
      ]

      const result = withStatuses(subEvents, [
        ["1", SubEventFormStatus.unchanged],
        ["2", SubEventFormStatus.deleted],
        ["3", SubEventFormStatus.edited],
      ])

      expect(result).toHaveLength(2)

      expect(result[0].id).toBe(1)
      expect(result[0].speedReductionLayer).toBeUndefined()

      expect(result[1].id).toBe(3)
      expect(result[1].baseLayer).toBeUndefined()
      expect(result[1].speedReductionLayer).toBeUndefined()
    })

    it("maintains order of non-deleted sub-events", () => {
      const subEvents = [
        makeRoadSubEventFormData({ id: 5, route: "Route A" }),
        makeRoadSubEventFormData({ id: 3, route: "Route B" }),
        makeRoadSubEventFormData({ id: 8, route: "Route C" }),
        makeRoadSubEventFormData({ id: 1, route: "Route D" }),
      ]

      const result = withStatuses(subEvents, [
        ["5", SubEventFormStatus.unchanged],
        ["3", SubEventFormStatus.deleted],
        ["8", SubEventFormStatus.edited],
        ["1", SubEventFormStatus.new],
      ])

      expect(result.map((se) => se.route)).toEqual([
        "Route A",
        "Route C",
        "Route D",
      ])
    })
  })
})
