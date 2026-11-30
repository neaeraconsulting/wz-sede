import { act, renderHook, waitFor } from "@testing-library/react"
import { useForm, UseFormSetValue } from "react-hook-form"
import { beforeEach, describe, expect, it, vi } from "vitest"
import { useRouteSearch } from "../../../hooks/gis/useRouteSearch"
import { RoadSubEventFormValues } from "../../../components/road-sub-events/shared/formTypes"
import { RouteCandidate } from "../../../utils/geometry/types"

const routeCandidateState = vi.hoisted(() => ({
  search: {
    candidates: [] as RouteCandidate[],
    isLoading: false,
    error: null as string | null,
  },
  area: {
    candidates: [] as RouteCandidate[],
    isLoading: false,
    error: null as string | null,
  },
}))

const mapState = vi.hoisted(() => ({
  context: null as {
    mainMap: {
      view: {
        extent: {
          clone: () => unknown
        }
      }
    }
  } | null,
}))

const candidate = (partial: Partial<RouteCandidate>): RouteCandidate =>
  ({
    id: 1,
    objectId: 1,
    routeId: "ML34I",
    fullName: "US 26",
    startMilepost: 99,
    endMilepost: 100,
    geometry: null,
    ...partial,
  }) as RouteCandidate

vi.mock("@arcgis/core/geometry/Polyline", () => ({
  default: class Polyline {},
}))

vi.mock("@arcgis/core/geometry/Extent", () => ({
  default: class Extent {},
}))

vi.mock("../../../hooks/gis/useRouteCandidates", () => ({
  useRouteCandidates: vi.fn(({ geometry }) =>
    geometry ? routeCandidateState.area : routeCandidateState.search
  ),
}))

vi.mock("../../../hooks/useDebounce", () => ({
  useDebounce: <T,>(value: T) => [value, false],
}))

vi.mock("../../../context/MapContext", () => ({
  useMapState: () => mapState,
}))

vi.mock("../../../hooks/useRemoteData", () => ({
  useRemoteData: vi.fn(() => ({
    data: undefined,
    loading: false,
    error: null,
    refetch: vi.fn(),
    reset: vi.fn(),
  })),
}))

vi.mock("../../../utils/geometry/GeoJson", () => ({
  polylineToGeoJSON: vi.fn(),
}))

vi.mock("../../../utils/geometry/lrsMeasureToGeometry", () => ({
  locateRouteGeometry: vi.fn(),
}))

const renderUseRouteSearch = ({
  initialRoute = "ML34I",
  initialStartMp = 0,
  initialEndMp = 10,
}: {
  initialRoute?: string | null
  initialStartMp?: number
  initialEndMp?: number
} = {}) => {
  const setValue = vi.fn()

  const hook = renderHook(() => {
    const form = useForm<RoadSubEventFormValues>({
      defaultValues: {
        route: initialRoute ?? undefined,
        milePostStart: initialStartMp,
        milePostEnd: initialEndMp,
        commonRouteNames: ["OLD NAME"],
      },
    })

    return useRouteSearch({
      initialRoute,
      initialStartMp,
      initialEndMp,
      setValue: setValue as unknown as UseFormSetValue<RoadSubEventFormValues>,
      control: form.control,
    })
  })

  return {
    ...hook,
    setValue,
  }
}

describe("useRouteSearch", () => {
  beforeEach(() => {
    routeCandidateState.search = {
      candidates: [],
      isLoading: false,
      error: null,
    }
    routeCandidateState.area = {
      candidates: [],
      isLoading: false,
      error: null,
    }
    mapState.context = null
    vi.clearAllMocks()
  })

  it("clears common route names when the route search input changes", () => {
    const { result, setValue } = renderUseRouteSearch()

    setValue.mockClear()

    act(() => {
      result.current.handleInputChange("ML34")
    })

    expect(setValue).toHaveBeenCalledWith("commonRouteNames", [])
  })

  it("clears common route names when starting an area search", () => {
    const extent = { clone: vi.fn(() => ({ id: "extent" })) }
    mapState.context = {
      mainMap: {
        view: {
          extent,
        },
      },
    }
    const { result, setValue } = renderUseRouteSearch()

    setValue.mockClear()

    act(() => {
      result.current.handleSearchArea()
    })

    expect(extent.clone).toHaveBeenCalled()
    expect(setValue).toHaveBeenCalledWith("commonRouteNames", [])
  })

  it("sets UNKNOWN when a completed selected-route candidate search finds no names", async () => {
    const { setValue } = renderUseRouteSearch()

    await waitFor(() => {
      expect(setValue).toHaveBeenCalledWith("commonRouteNames", ["UNKNOWN"])
    })
  })

  it("regression 18361: only assigns common route names from candidates overlapping the sub-event milepost range", async () => {
    routeCandidateState.search = {
      candidates: [
        candidate({
          fullName: "I25BUS",
          startMilepost: 0,
          endMilepost: 5,
        }),
        candidate({
          fullName: "US14A",
          startMilepost: 45,
          endMilepost: 50,
        }),
        candidate({
          fullName: "US 26",
          startMilepost: 99,
          endMilepost: 100,
        }),
        candidate({
          fullName: "SHOSHONI",
          startMilepost: 99.4,
          endMilepost: 99.5,
        }),
        candidate({
          fullName: "MAINST",
          startMilepost: 150,
          endMilepost: 151,
        }),
      ],
      isLoading: false,
      error: null,
    }

    const { setValue } = renderUseRouteSearch({
      initialStartMp: 99.42,
      initialEndMp: 99.47,
    })

    await waitFor(() => {
      expect(setValue).toHaveBeenCalledWith("commonRouteNames", [
        "US 26",
        "SHOSHONI",
      ])
    })

    expect(setValue).not.toHaveBeenCalledWith(
      "commonRouteNames",
      expect.arrayContaining(["I25BUS", "US14A", "MAINST"])
    )
  })
})
