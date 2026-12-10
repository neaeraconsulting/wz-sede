import { RouteCandidate } from "../geometry/types"

export const getCommonRouteNames = (
  routeId: string,
  candidates: RouteCandidate[],
  startMp?: number,
  endMp?: number
): string[] => {
  // When mileposts are present, names should come from route candidates whose
  // milepost span overlaps the user-selected range.
  const hasMilepostRange = Number.isFinite(startMp) && Number.isFinite(endMp)
  const rangeStart = hasMilepostRange ? Math.min(startMp!, endMp!) : null
  const rangeEnd = hasMilepostRange ? Math.max(startMp!, endMp!) : null
  const names = new Set<string>()

  for (const candidate of candidates) {
    if (candidate.routeId !== routeId || !candidate.fullName) continue

    // Route selection can happen before both mileposts are known. In that case,
    // keep every known name for the route instead of guessing by range.
    if (!hasMilepostRange) {
      names.add(candidate.fullName)
      continue
    }

    const candidateStart = Math.min(
      candidate.startMilepost,
      candidate.endMilepost
    )
    const candidateEnd = Math.max(
      candidate.startMilepost,
      candidate.endMilepost
    )
    // Ranges overlap when each starts before the other ends. This includes
    // candidates that fully contain the selected range and partial overlaps.
    if (
      Number.isFinite(candidateStart) &&
      Number.isFinite(candidateEnd) &&
      candidateStart <= rangeEnd! &&
      candidateEnd >= rangeStart!
    ) {
      names.add(candidate.fullName)
    }
  }

  return Array.from(names)
}
