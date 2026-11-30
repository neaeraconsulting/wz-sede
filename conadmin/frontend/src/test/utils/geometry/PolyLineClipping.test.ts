import { describe, it, expect } from "vitest"
import Polyline from "@arcgis/core/geometry/Polyline"
import { clipPolylineByMilepost } from "../../../utils/geometry/PolyLineClipping"

// Helper to create a mock polyline with M values
function createMockPolyline(
  paths: [number, number, number][][],
  hasM = true,
  spatialReference = { wkid: 4326 }
): Polyline {
  return {
    paths,
    hasM,
    spatialReference,
  } as unknown as Polyline
}

describe("clipPolylineByMilepost", () => {
  describe("edge cases", () => {
    it("returns null for null input", () => {
      expect(
        clipPolylineByMilepost(null as unknown as Polyline, 0, 10)
      ).toBeNull()
    })

    it("returns null for undefined input", () => {
      expect(
        clipPolylineByMilepost(undefined as unknown as Polyline, 0, 10)
      ).toBeNull()
    })

    it("returns null for polyline with empty paths", () => {
      const line = createMockPolyline([])
      expect(clipPolylineByMilepost(line, 0, 10)).toBeNull()
    })

    it("returns null for polyline without M values", () => {
      const line = createMockPolyline(
        [
          [
            [0, 0, 0],
            [10, 10, 10],
          ],
        ],
        false
      )
      expect(clipPolylineByMilepost(line, 0, 10)).toBeNull()
    })

    it("returns null when no segments fall within milepost range", () => {
      const line = createMockPolyline([
        [
          [0, 0, 100],
          [10, 10, 200],
        ],
      ])
      expect(clipPolylineByMilepost(line, 0, 50)).toBeNull()
    })

    it("returns null for path with only one point", () => {
      const line = createMockPolyline([[[0, 0, 5]]])
      expect(clipPolylineByMilepost(line, 0, 10)).toBeNull()
    })
  })

  describe("simple clipping scenarios", () => {
    it("returns full segment when range covers entire line", () => {
      const line = createMockPolyline([
        [
          [0, 0, 0],
          [10, 10, 10],
        ],
      ])

      const result = clipPolylineByMilepost(line, 0, 10)

      expect(result).not.toBeNull()
      expect(result!.paths).toEqual([
        [
          [0, 0, 0],
          [10, 10, 10],
        ],
      ])
    })

    it("clips segment at start when startMilepost is within segment", () => {
      const line = createMockPolyline([
        [
          [0, 0, 0],
          [10, 10, 10],
        ],
      ])

      const result = clipPolylineByMilepost(line, 5, 10)

      expect(result).not.toBeNull()
      expect(result!.paths).toEqual([
        [
          [5, 5, 5],
          [10, 10, 10],
        ],
      ])
    })

    it("clips segment at end when endMilepost is within segment", () => {
      const line = createMockPolyline([
        [
          [0, 0, 0],
          [10, 10, 10],
        ],
      ])

      const result = clipPolylineByMilepost(line, 0, 5)

      expect(result).not.toBeNull()
      expect(result!.paths).toEqual([
        [
          [0, 0, 0],
          [5, 5, 5],
        ],
      ])
    })

    it("clips segment at both ends", () => {
      const line = createMockPolyline([
        [
          [0, 0, 0],
          [10, 10, 10],
        ],
      ])

      const result = clipPolylineByMilepost(line, 3, 7)

      expect(result).not.toBeNull()
      expect(result!.paths).toEqual([
        [
          [3, 3, 3],
          [7, 7, 7],
        ],
      ])
    })
  })

  describe("milepost direction handling", () => {
    it("handles decreasing mileposts along the line", () => {
      const line = createMockPolyline([
        [
          [0, 0, 10],
          [10, 10, 0],
        ],
      ])

      const result = clipPolylineByMilepost(line, 3, 7)

      expect(result).not.toBeNull()
      expect(result!.paths).toEqual([
        [
          [3, 3, 7],
          [7, 7, 3],
        ],
      ])
    })

    it("handles swapped start/end milepost arguments", () => {
      const line = createMockPolyline([
        [
          [0, 0, 0],
          [10, 10, 10],
        ],
      ])

      const result = clipPolylineByMilepost(line, 7, 3)

      expect(result).not.toBeNull()
      expect(result!.paths).toEqual([
        [
          [3, 3, 3],
          [7, 7, 7],
        ],
      ])
    })
  })

  describe("multi-segment paths", () => {
    it("clips across multiple segments", () => {
      const line = createMockPolyline([
        [
          [0, 0, 0],
          [10, 0, 10],
          [10, 10, 20],
          [0, 10, 30],
        ],
      ])

      const result = clipPolylineByMilepost(line, 5, 25)

      expect(result).not.toBeNull()
      expect(result!.paths).toEqual([
        [
          [5, 0, 5],
          [10, 0, 10],
          [10, 10, 20],
          [5, 10, 25],
        ],
      ])
    })

    it("preserves points within the range", () => {
      const line = createMockPolyline([
        [
          [0, 0, 0],
          [5, 5, 5],
          [10, 10, 10],
        ],
      ])

      const result = clipPolylineByMilepost(line, 0, 10)

      expect(result).not.toBeNull()
      expect(result!.paths).toEqual([
        [
          [0, 0, 0],
          [5, 5, 5],
          [10, 10, 10],
        ],
      ])
    })
  })

  describe("multipart polylines", () => {
    it("clips multiple separate paths", () => {
      const line = createMockPolyline([
        [
          [0, 0, 0],
          [10, 0, 10],
        ],
        [
          [20, 0, 20],
          [30, 0, 30],
        ],
      ])

      const result = clipPolylineByMilepost(line, 5, 25)

      expect(result).not.toBeNull()
      expect(result!.paths).toHaveLength(2)
      expect(result!.paths[0]).toEqual([
        [5, 0, 5],
        [10, 0, 10],
      ])
      expect(result!.paths[1]).toEqual([
        [20, 0, 20],
        [25, 0, 25],
      ])
    })

    it("excludes paths entirely outside range", () => {
      const line = createMockPolyline([
        [
          [0, 0, 0],
          [10, 0, 10],
        ],
        [
          [20, 0, 100],
          [30, 0, 200],
        ],
      ])

      const result = clipPolylineByMilepost(line, 0, 50)

      expect(result).not.toBeNull()
      expect(result!.paths).toHaveLength(1)
      expect(result!.paths[0]).toEqual([
        [0, 0, 0],
        [10, 0, 10],
      ])
    })
  })

  describe("snapshots", () => {
    it("snapshot: complex multi-segment clip", () => {
      const line = createMockPolyline([
        [
          [0, 0, 0],
          [100, 0, 10],
          [100, 100, 20],
          [200, 100, 30],
          [200, 200, 40],
        ],
      ])

      const result = clipPolylineByMilepost(line, 15, 35)

      expect(result!.paths).toMatchSnapshot()
    })

    it("snapshot: multipart polyline with mixed directions", () => {
      const line = createMockPolyline([
        [
          [0, 0, 0],
          [50, 0, 25],
          [100, 0, 50],
        ],
        [
          [0, 100, 100],
          [50, 100, 75],
          [100, 100, 50],
        ],
      ])

      const result = clipPolylineByMilepost(line, 10, 90)

      expect(result!.paths).toMatchSnapshot()
    })
  })
})
