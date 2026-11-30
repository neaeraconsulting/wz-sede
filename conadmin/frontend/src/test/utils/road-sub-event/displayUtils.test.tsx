import { describe, it, expect } from "vitest"
import { render } from "@testing-library/react"
import {
  toRouteOptions,
  toProjectOptions,
  getTypeIcon,
  getTypeLabel,
} from "../../../utils/road-sub-event/displayUtils"
import {
  RoadSubEventGetDtoLayerTypeEnum as RoadEventLayerTypeEnum,
  RoadSubEventGetDto as RoadSubEvent,
  ProjectGetDto as Project,
} from "@client-api"
import { RouteCandidate } from "../../../utils/geometry/types"

// Helper to create mock RouteCandidate without geometry
const createMockCandidate = (
  partial: Partial<RouteCandidate>
): RouteCandidate =>
  ({
    id: 1,
    objectId: 1,
    routeId: "",
    fullName: "",
    startMilepost: 0,
    endMilepost: 10,
    geometry: null,
    ...partial,
  }) as RouteCandidate

describe("toRouteOptions", () => {
  it("returns empty array when candidates is empty", () => {
    const result = toRouteOptions([])
    expect(result).toMatchSnapshot()
  })

  it("converts single candidate with milepost info", () => {
    const result = toRouteOptions([
      createMockCandidate({
        routeId: "070A",
        fullName: "Interstate 70",
        startMilepost: 100.5,
        endMilepost: 150.75,
        cityCounty: "DENVER",
      }),
    ])
    expect(result).toMatchSnapshot()
  })

  it("converts single candidate without cityCounty", () => {
    const result = toRouteOptions([
      createMockCandidate({
        routeId: "050B",
        fullName: "US Highway 50",
        startMilepost: 0,
        endMilepost: 25.5,
      }),
    ])
    expect(result).toMatchSnapshot()
  })

  it("uses routeId as label when fullName is missing", () => {
    const result = toRouteOptions([
      createMockCandidate({
        routeId: "115C",
        fullName: "",
        startMilepost: 5,
        endMilepost: 20,
      }),
    ])
    expect(result).toMatchSnapshot()
  })

  it("skips cityCounty when value is VARIOUS", () => {
    const result = toRouteOptions([
      createMockCandidate({
        routeId: "024D",
        fullName: "Colorado 24",
        startMilepost: 0,
        endMilepost: 100,
        cityCounty: "VARIOUS",
      }),
    ])
    expect(result).toMatchSnapshot()
  })

  it("deduplicates routes by routeId", () => {
    const result = toRouteOptions([
      createMockCandidate({
        id: 1,
        routeId: "025A",
        fullName: "Interstate 25 North",
        startMilepost: 0,
        endMilepost: 50,
      }),
      createMockCandidate({
        id: 2,
        routeId: "025A",
        fullName: "Interstate 25 South",
        startMilepost: 50,
        endMilepost: 100,
      }),
    ])
    // Should only contain the first occurrence
    expect(result).toHaveLength(1)
    expect(result).toMatchSnapshot()
  })

  it("skips candidates without routeId", () => {
    const result = toRouteOptions([
      createMockCandidate({
        routeId: "",
        fullName: "No Route ID",
      }),
      createMockCandidate({
        routeId: "024E",
        fullName: "US Highway 24",
        startMilepost: 10,
        endMilepost: 30,
      }),
    ])
    expect(result).toHaveLength(1)
    expect(result).toMatchSnapshot()
  })

  it("handles multiple unique routes", () => {
    const result = toRouteOptions([
      createMockCandidate({
        id: 1,
        routeId: "070A",
        fullName: "Interstate 70",
        startMilepost: 100,
        endMilepost: 200,
        cityCounty: "ARAPAHOE",
      }),
      createMockCandidate({
        id: 2,
        routeId: "050B",
        fullName: "US Highway 50",
        startMilepost: 0,
        endMilepost: 50,
        cityCounty: "PUEBLO",
      }),
      createMockCandidate({
        id: 3,
        routeId: "115C",
        fullName: "Colorado 115",
        startMilepost: 5,
        endMilepost: 25,
      }),
    ])
    expect(result).toHaveLength(3)
    expect(result).toMatchSnapshot()
  })
})

describe("toProjectOptions", () => {
  it("returns empty array when projects is empty", () => {
    const result = toProjectOptions([])
    expect(result).toEqual([])
    expect(result).toMatchSnapshot()
  })

  it("converts single project with all fields", () => {
    const projects: Project[] = [
      {
        id: 1,
        name: "Highway Expansion",
        number: "PRJ-001",
        description: "Major highway expansion project",
      } as Project,
    ]
    const result = toProjectOptions(projects)
    expect(result).toHaveLength(1)
    expect(result[0].value).toBe(1)
    expect(result[0].label).toBe("Highway Expansion")
    expect(result[0].subLabels).toEqual([
      { key: "Number", value: "PRJ-001" },
      { key: "Description", value: "Major highway expansion project" },
    ])
    expect(result).toMatchSnapshot()
  })

  it("truncates description longer than 60 characters", () => {
    const longDescription =
      "This is a very long description that exceeds sixty characters and should be truncated"
    const projects: Project[] = [
      {
        id: 4,
        name: "Large Project",
        number: "PRJ-004",
        description: longDescription,
      } as Project,
    ]
    const result = toProjectOptions(projects)
    expect(result).toHaveLength(1)
    expect(result[0].subLabels?.[1]?.value).toBe(
      "This is a very long description that exceeds sixty character..."
    )
    expect(result[0].subLabels?.[1]?.value?.length).toBe(63) // 60 chars + "..."
    expect(result).toMatchSnapshot()
  })

  it("uses 'Unnamed Project' when name is missing", () => {
    const projects: Project[] = [
      {
        id: 6,
        number: "PRJ-006",
        description: "Project without a name",
      } as Project,
    ]
    const result = toProjectOptions(projects)
    expect(result).toHaveLength(1)
    expect(result[0].label).toBe("Unnamed Project")
    expect(result).toMatchSnapshot()
  })

  it("converts multiple projects", () => {
    const projects: Project[] = [
      {
        id: 1,
        name: "Project One",
        number: "PRJ-001",
        description: "First project",
      } as Project,
      {
        id: 2,
        name: "Project Two",
        description: "Second project",
      } as Project,
      {
        id: 3,
        name: "Project Three",
        number: "PRJ-003",
      } as Project,
    ]
    const result = toProjectOptions(projects)
    expect(result).toHaveLength(3)
    expect(result[0].value).toBe(1)
    expect(result[1].value).toBe(2)
    expect(result[2].value).toBe(3)
    expect(result).toMatchSnapshot()
  })

  it("handles project with empty subLabels when no number or description", () => {
    const projects: Project[] = [
      {
        id: 7,
        name: "Minimal Project",
      } as Project,
    ]
    const result = toProjectOptions(projects)
    expect(result).toHaveLength(1)
    expect(result[0].subLabels).toEqual([])
    expect(result).toMatchSnapshot()
  })
})

describe("getTypeIcon", () => {
  it("returns correct icon for each layer type", () => {
    const baseIcon = getTypeIcon(RoadEventLayerTypeEnum.Base)
    const speedIcon = getTypeIcon(RoadEventLayerTypeEnum.SpeedReduction)
    const workerIcon = getTypeIcon(RoadEventLayerTypeEnum.WorkerPresence)

    expect(render(baseIcon).container.innerHTML).toContain("svg")
    expect(render(speedIcon).container.innerHTML).toContain("svg")
    expect(render(workerIcon).container.innerHTML).toContain("svg")
  })
})

describe("getTypeLabel", () => {
  it("returns correct label for each layer type", () => {
    const baseEvent = {
      layerType: RoadEventLayerTypeEnum.Base,
    } as RoadSubEvent

    const speedEvent = {
      layerType: RoadEventLayerTypeEnum.SpeedReduction,
      speedReductionLayer: { reducedSpeedLimitMph: 45 },
    } as RoadSubEvent

    const workerEvent = {
      layerType: RoadEventLayerTypeEnum.WorkerPresence,
    } as RoadSubEvent

    expect(getTypeLabel(baseEvent)).toBe("Vehicle Impact")
    expect(getTypeLabel(speedEvent)).toBe("45 mph")
    expect(getTypeLabel(workerEvent)).toBe("Workers Present")
  })
})
