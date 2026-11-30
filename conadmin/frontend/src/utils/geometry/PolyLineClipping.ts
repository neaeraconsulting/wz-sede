import Polyline from "@arcgis/core/geometry/Polyline"

type XYM = [number, number, number] // [x, y, m]

/**
 * Clip a polyline (with points [x,y,m]) to the inclusive milepost range
 * - Assumes line.hasM === true and M values are present at each vertex.
 * - Handles increasing or decreasing mileposts along the line. (direction doesn't matter)
 * - Works with multipart polylines (returns clipped parts as multiple paths).
 */
export function clipPolylineByMilepost(
  line: Polyline,
  startMilepost: number,
  endMilepost: number
): Polyline | null {
  if (!line?.paths?.length || !line.hasM) return null

  const milepostMin = Math.min(startMilepost, endMilepost)
  const milepostMax = Math.max(startMilepost, endMilepost)

  const outPaths: XYM[][] = []

  for (const rawPath of line.paths as unknown as XYM[][]) {
    const clipped = clipPathByMilepost(rawPath, milepostMin, milepostMax)
    if (clipped.length >= 2) outPaths.push(clipped)
  }

  if (outPaths.length === 0) return null

  return new Polyline({
    spatialReference: line.spatialReference,
    hasM: true,
    paths: outPaths,
  })
}

function clipPathByMilepost(
  path: XYM[],
  milepostMin: number,
  milepostMax: number
): XYM[] {
  // Need at least two points to form a segment
  if (path.length < 2) return []
  const clippedPoints: XYM[] = []

  // Walk through each point in the path
  for (let i = 0; i < path.length - 1; i++) {
    const startPoint = path[i]
    const endPoint = path[i + 1]

    const startMilepost = startPoint[2]
    const endMilepost = endPoint[2]

    // Segment's milepost range
    const segmentMilepostMin = Math.min(startMilepost, endMilepost)
    const segmentMilepostMax = Math.max(startMilepost, endMilepost)

    // Skip segments that fall completely outside the clip milepost range
    if (segmentMilepostMax < milepostMin || segmentMilepostMin > milepostMax) {
      continue
    }

    // Find the portion of this segment that falls within the milepost range
    const overlapMin = Math.max(segmentMilepostMin, milepostMin)
    const overlapMax = Math.min(segmentMilepostMax, milepostMax)

    const isIncreasing = endMilepost >= startMilepost
    const clippedStartMilepost = isIncreasing ? overlapMin : overlapMax
    const clippedEndMilepost = isIncreasing ? overlapMax : overlapMin

    // Use existing points or make new points at the clipped milepost boundaries
    const clippedStartPoint =
      startMilepost === clippedStartMilepost
        ? startPoint
        : findPointAtMilepost(startPoint, endPoint, clippedStartMilepost)

    const clippedEndPoint =
      endMilepost === clippedEndMilepost
        ? endPoint
        : findPointAtMilepost(startPoint, endPoint, clippedEndMilepost)

    // Append points, avoiding duplicate consecutive entries
    pushIfChanged(clippedPoints, clippedStartPoint)
    pushIfChanged(clippedPoints, clippedEndPoint)
  }

  return clippedPoints
}

// Find or create the point on the segment that matches the target milepost
function findPointAtMilepost(
  startPoint: XYM,
  endPoint: XYM,
  targetMilepost: number
): XYM {
  const [startX, startY, startMilepost] = startPoint
  const [endX, endY, endMilepost] = endPoint

  // Points have the same M value, just return start point.
  if (startMilepost === endMilepost) {
    return [startX, startY, targetMilepost]
  }

  // Figure out where the target milepost would fall along the segment.
  const fractionAlongSegment =
    (targetMilepost - startMilepost) / (endMilepost - startMilepost)

  // find the new points location
  const x = startX + (endX - startX) * fractionAlongSegment
  const y = startY + (endY - startY) * fractionAlongSegment

  return [x, y, targetMilepost]
}

function pushIfChanged(points: XYM[], point: XYM) {
  const lastPoint = points[points.length - 1]

  if (
    !lastPoint ||
    lastPoint[0] !== point[0] ||
    lastPoint[1] !== point[1] ||
    lastPoint[2] !== point[2]
  ) {
    points.push(point)
  }
}
