import {
  GeoJSONLineString,
  GeoJSONLineStringTypeEnum,
  FieldDeviceDto as FieldDevice,
  FieldDeviceDtoStatusEnum as FieldDeviceStatus,
  FieldDeviceDtoTypeEnum as FieldDeviceType,
  GeoJSONPoint,
  ProjectGetDtoStatusEnum as ProjectStatus,
  RoadEventGetDto as RoadEvent,
  RoadEventGetDtoStatusEnum as RoadEventStatusEnum,
  RoadSubEventGetDtoLayerTypeEnum,
} from "@client-api"
import Polyline from "@arcgis/core/geometry/Polyline"
import { describe, it, expect, vi } from "vitest"
import { Feature as GeoJsonFeature } from "../../../utils/geometry/types"
import {
  splitLineStringToPoints,
  buildFieldDeviceGeoJsonBuckets,
  toFeatureAndMilePosts,
  buildRoadEventLayerData,
  polylineToGeoJSON,
} from "../../../utils/geometry/GeoJson"
import {
  makeFieldDevice,
  makeRoadSubEvent,
  makeRoadEvent,
} from "../../fixtures"

describe("splitLineStringToPoints", () => {
  it("throws if fewer than two coordinates", () => {
    const short: GeoJSONLineString = {
      type: GeoJSONLineStringTypeEnum.LineString,
      coordinates: [[0, 0]],
    }
    expect(() => splitLineStringToPoints(short, { shared: {} })).toThrowError(
      "LineString must have at least two points"
    )
  })

  it("returns two point-features with no extra props", () => {
    const line: GeoJSONLineString = {
      type: GeoJSONLineStringTypeEnum.LineString,
      coordinates: [
        [1, 2],
        [3, 4],
      ],
    }

    const pts = splitLineStringToPoints(line, { shared: {} })
    expect(pts).toHaveLength(2)

    const [start, end] = pts
    expect(start).toEqual<GeoJsonFeature>({
      type: "Feature",
      properties: {},
      geometry: { type: "Point", coordinates: [1, 2] },
    })
    expect(end).toEqual<GeoJsonFeature>({
      type: "Feature",
      properties: {},
      geometry: { type: "Point", coordinates: [3, 4] },
    })
  })

  it("merges startPoint, endPoint, and shared props correctly", () => {
    const line: GeoJSONLineString = {
      type: GeoJSONLineStringTypeEnum.LineString,
      coordinates: [
        [5, 6],
        [7, 8],
        [9, 10],
      ],
    }
    const shared = { projectId: 42, status: "Foo" }
    const pts = splitLineStringToPoints(line, {
      startPoint: { foo: "bar" },
      endPoint: { baz: "qux" },
      shared,
    })

    expect(pts[0].properties).toEqual({ foo: "bar", ...shared })
    expect(pts[1].properties).toEqual({ baz: "qux", ...shared })
    expect(pts[0].geometry.coordinates).toEqual([5, 6])
    expect(pts[1].geometry.coordinates).toEqual([9, 10])
  })
})

describe("buildFieldDeviceGeoJsonBuckets", () => {
  it("returns all nulls when given an empty array", () => {
    const buckets = buildFieldDeviceGeoJsonBuckets([])
    expect(buckets).toEqual({
      ok: null,
      warning: null,
      error: null,
      unknown: null,
    })
  })

  it("buckets devices by status and preserves type", () => {
    const devices: FieldDevice[] = [
      makeFieldDevice({
        id: "1",
        status: FieldDeviceStatus.Ok,
        type: FieldDeviceType.Camera,
      }),
      makeFieldDevice({
        id: "2",
        status: FieldDeviceStatus.Warning,
        type: FieldDeviceType.ArrowBoard,
      }),
      makeFieldDevice({
        id: "3",
        status: FieldDeviceStatus.Error,
        type: FieldDeviceType.Unknown,
      }),
      makeFieldDevice({
        id: "4",
        status: FieldDeviceStatus.Unknown,
        type: FieldDeviceType.Camera,
      }),
    ]
    const { ok, warning, error, unknown } =
      buildFieldDeviceGeoJsonBuckets(devices)

    // OK bucket
    expect(ok).toHaveLength(1)
    expect(ok![0]).toEqual<GeoJsonFeature>({
      type: "Feature",
      properties: {
        id: "1",
        status: FieldDeviceStatus.Ok,
        fieldDeviceType: FieldDeviceType.Camera,
      },
      geometry: { type: "Point", coordinates: [0, 0] },
    })

    // Warning bucket
    expect(warning).toHaveLength(1)
    expect(warning![0].properties).toMatchObject({
      id: "2",
      status: FieldDeviceStatus.Warning,
      fieldDeviceType: FieldDeviceType.ArrowBoard,
    })

    // Error bucket
    expect(error).toHaveLength(1)
    expect(error![0].properties).toMatchObject({
      id: "3",
      status: FieldDeviceStatus.Error,
      fieldDeviceType: FieldDeviceType.Unknown,
    })

    // Unknown bucket
    expect(unknown).toHaveLength(1)
    expect(unknown![0].properties).toMatchObject({
      id: "4",
      status: FieldDeviceStatus.Unknown,
      fieldDeviceType: FieldDeviceType.Camera,
    })
  })

  it("defaults to Unknown type when device.type is missing", () => {
    const devices = [
      makeFieldDevice({
        id: "5",
        status: FieldDeviceStatus.Ok,
        type: undefined,
      }),
    ]

    const buckets = buildFieldDeviceGeoJsonBuckets(devices)
    expect(buckets.ok).toHaveLength(1)
    const feature = buckets.ok![0]
    expect(feature.properties!.id).toBe("5")
    expect(feature.properties!.status).toBe(FieldDeviceStatus.Ok)
    expect(feature.properties!.fieldDeviceType).toBe(FieldDeviceType.Unknown)
  })

  it("skips devices with invalid or missing geoJSON and logs a warning", () => {
    const warnSpy = vi.spyOn(console, "warn").mockImplementation(() => {})
    const devices = [
      makeFieldDevice({
        id: "6",
        status: FieldDeviceStatus.Ok,
        geoJSON: null as unknown as GeoJSONPoint,
      }),
      makeFieldDevice({
        id: "7",
        status: FieldDeviceStatus.Ok,
        geoJSON: {
          type: "LineString",
          coordinates: [],
        } as unknown as GeoJSONPoint,
      }),
      makeFieldDevice({
        id: "8",
        status: FieldDeviceStatus.Ok,
        geoJSON: {
          type: "Point",
          coordinates: [1, 1],
        },
      }),
    ]

    const buckets = buildFieldDeviceGeoJsonBuckets(devices)
    expect(warnSpy).toHaveBeenCalledTimes(2)
    expect(warnSpy).toHaveBeenCalledWith(
      expect.stringContaining("Field device 6 has invalid or missing geoJSON")
    )
    expect(warnSpy).toHaveBeenCalledWith(
      expect.stringContaining("Field device 7 has invalid or missing geoJSON")
    )
    expect(buckets.ok).toHaveLength(1)
    expect(buckets.ok![0].properties).toMatchObject({
      id: "8",
      status: FieldDeviceStatus.Ok,
    })
    warnSpy.mockRestore()
  })

  it("skips devices missing id or status and logs a warning", () => {
    const warnSpy = vi.spyOn(console, "warn").mockImplementation(() => {})
    const devices = [
      makeFieldDevice({
        id: null as unknown as string, // missing id
        status: FieldDeviceStatus.Ok,
      }),
      makeFieldDevice({
        id: "8",
        status: null as unknown as FieldDeviceStatus, // missing status
      }),
    ]

    const buckets = buildFieldDeviceGeoJsonBuckets(devices)
    expect(warnSpy).toHaveBeenCalledTimes(2)
    expect(warnSpy).toHaveBeenCalledWith(
      expect.stringContaining("Field device null is missing id or status")
    )
    expect(warnSpy).toHaveBeenCalledWith(
      expect.stringContaining("Field device 8 is missing id or status")
    )
    expect(buckets.ok).toBeNull()
    warnSpy.mockRestore()
  })
})

describe("toFeatureAndMilePosts", () => {
  it("returns a feature and milePosts for a LineString", () => {
    const line: GeoJSONLineString = {
      type: GeoJSONLineStringTypeEnum.LineString,
      coordinates: [
        [0, 0],
        [1, 1],
        [2, 2],
      ],
    }

    const event = makeRoadSubEvent({
      geojson: line,
      milePostStart: 100,
      milePostEnd: 200,
    })

    const props: GeoJsonFeature["properties"] = {
      projectId: 11,
      status: ProjectStatus.Active,
    }

    const result = toFeatureAndMilePosts(event, props)
    expect(result).not.toBeNull()

    const { feature, milePosts } = result!
    // feature mirrors input geometry and properties
    expect(feature).toEqual({
      type: "Feature",
      properties: props,
      geometry: line,
    })

    // two mileposts at start/end coords with merged props
    expect(milePosts).toHaveLength(2)
    expect(milePosts[0]).toEqual({
      type: "Feature",
      properties: { milePost: 100, ...props },
      geometry: { type: "Point", coordinates: [0, 0] },
    })
    expect(milePosts[1]).toEqual({
      type: "Feature",
      properties: { milePost: 200, ...props },
      geometry: { type: "Point", coordinates: [2, 2] },
    })
  })

  it("returns null for non-LineString geometries", () => {
    const event = makeRoadSubEvent({
      geojson: { type: "Point", coordinates: [5, 6] },
    })
    const props: GeoJsonFeature["properties"] = {}
    expect(toFeatureAndMilePosts(event, props)).toBeNull()
  })
})

describe("polylineToGeoJSON", () => {
  it("flattens multipart polylines into a single LineString", async () => {
    const polyline = new Polyline({
      spatialReference: { wkid: 4326 },
      hasM: true,
      hasZ: true,
      paths: [
        [
          [-106.83, 41.74, 0, 235.23],
          [-105.59, 41.31, 0, 328.48],
        ],
        [
          [-105.59, 41.31, 0, 328.48],
          [-105.1, 41.12, 0, 400],
        ],
      ],
    })

    await expect(polylineToGeoJSON(polyline)).resolves.toEqual({
      type: GeoJSONLineStringTypeEnum.LineString,
      coordinates: [
        [-106.83, 41.74],
        [-105.59, 41.31],
        [-105.1, 41.12],
      ],
    })
  })
})

describe("buildRoadEventLayerData", () => {
  it("returns null for both events and milePosts when given empty array", () => {
    const result = buildRoadEventLayerData([])
    expect(result.events).toBeNull()
    expect(result.milePosts).toBeNull()
  })

  it("processes road events and includes roadEventId in properties", () => {
    const roadEvents: RoadEvent[] = [
      makeRoadEvent({
        id: 999,
        externalId: 123,
        name: "Test Road Event",
        status: RoadEventStatusEnum.Active,
        roadSubEvents: [
          makeRoadSubEvent({
            geojson: {
              type: GeoJSONLineStringTypeEnum.LineString,
              coordinates: [
                [10, 20],
                [30, 40],
              ],
            },
            milePostStart: 50,
            milePostEnd: 60,
          }),
        ],
      }),
    ]

    const result = buildRoadEventLayerData(roadEvents)

    expect(result.events).toHaveLength(1)
    expect(result.events![0].properties).toEqual({
      roadEventId: 999,
      status: RoadEventStatusEnum.Active,
      layerType: RoadSubEventGetDtoLayerTypeEnum.Base,
      subEventId: 1,
      subEventIndex: 0,
    })

    expect(result.milePosts).toHaveLength(2)
    expect(result.milePosts![0].properties).toEqual({
      layerType: RoadSubEventGetDtoLayerTypeEnum.Base,
      milePost: 50,
      roadEventId: 999,
      status: RoadEventStatusEnum.Active,
      subEventId: 1,
      subEventIndex: 0,
    })
    expect(result.milePosts![1].properties).toEqual({
      layerType: RoadSubEventGetDtoLayerTypeEnum.Base,
      milePost: 60,
      roadEventId: 999,
      status: RoadEventStatusEnum.Active,
      subEventId: 1,
      subEventIndex: 0,
    })
  })

  it("handles multiple road events with multiple sub events", () => {
    const roadEvents: RoadEvent[] = [
      makeRoadEvent({
        id: 1,
        externalId: 123,
        name: "Event 1",
        roadSubEvents: [
          makeRoadSubEvent({
            geojson: {
              type: GeoJSONLineStringTypeEnum.LineString,
              coordinates: [
                [0, 0],
                [1, 1],
              ],
            },
          }),
        ],
      }),
      makeRoadEvent({
        id: 2,
        externalId: 456,
        name: "Event 2",
        roadSubEvents: [
          makeRoadSubEvent({
            geojson: {
              type: GeoJSONLineStringTypeEnum.LineString,
              coordinates: [
                [2, 2],
                [3, 3],
              ],
            },
          }),
        ],
      }),
    ]

    const result = buildRoadEventLayerData(roadEvents)

    expect(result.events).toHaveLength(2)
    expect(result.milePosts).toHaveLength(4)
  })
})
