import { useCallback, useEffect, useMemo, useState } from "react"
import { Control, UseFormSetValue, useWatch } from "react-hook-form"
import Polyline from "@arcgis/core/geometry/Polyline"
import Extent from "@arcgis/core/geometry/Extent"
import { useRouteCandidates } from "./useRouteCandidates"
import { useDebounce } from "../useDebounce"
import { useMapState } from "../../context/MapContext"
import { polylineToGeoJSON } from "../../utils/geometry/GeoJson"
import { toRouteOptions } from "../../utils/road-sub-event/displayUtils"
import { RouteCandidate } from "../../utils/geometry/types"
import { RoadSubEventFormValues } from "../../components/road-sub-events/shared/formTypes"
import { locateRouteGeometry } from "../../utils/geometry/lrsMeasureToGeometry"
import { useRemoteData } from "../useRemoteData"
import { getCommonRouteNames } from "../../utils/road-sub-event/commonRouteNames"

const UNKNOWN_ROUTE_NAMES = ["UNKNOWN"]

const routeNamesOrUnknown = (routeNames: string[]) =>
  routeNames.length ? routeNames : [...UNKNOWN_ROUTE_NAMES]

export interface UseRouteSearchOptions {
  initialRoute: string | null
  initialStartMp?: number
  initialEndMp?: number
  setValue: UseFormSetValue<RoadSubEventFormValues>
  control: Control<RoadSubEventFormValues>
}

export interface UseRouteSearchReturn {
  // State
  query: string
  setQuery: (query: string) => void
  selectedRouteId: string | null
  selectedGeometry: Polyline | null
  hoveredRouteId: string | null
  setHoveredRouteId: (id: string | null) => void
  areaSearchExtent: Extent | null
  // Loading/error
  searching: boolean
  areaSearching: boolean
  generatingRoute: boolean
  searchError: string | null
  areaSearchError: string | null
  milepostError: string | null
  // Data
  options: ReturnType<typeof toRouteOptions>
  displayCandidates: RouteCandidate[]
  // Handlers
  handleRouteSelect: (routeIdValue: string) => void
  handleSearchArea: () => void
  handleRouteClick: (candidate: RouteCandidate) => void
  handleInputChange: (txt: string) => void
}

/**
 * Hook that encapsulates all route search logic for road sub event forms.
 * Handles text search, area search, route geometry generation, and map integration.
 */
export function useRouteSearch({
  initialRoute,
  initialStartMp,
  initialEndMp,
  setValue,
  control,
}: UseRouteSearchOptions): UseRouteSearchReturn {
  const { context } = useMapState()

  // Local state
  const [query, setQuery] = useState(initialRoute || "")
  const [selectedRouteId, setSelectedRouteId] = useState<string | null>(
    initialRoute || null
  )
  const [selectedGeometry, setSelectedGeometry] = useState<Polyline | null>(
    null
  )
  const [hoveredRouteId, setHoveredRouteId] = useState<string | null>(null)
  const [milepostError, setMilepostError] = useState<string | null>(null)
  const [areaSearchExtent, setAreaSearchExtent] = useState<Extent | null>(null)

  // Watch form values
  const [startMp, endMp] = useWatch({
    control,
    name: ["milePostStart", "milePostEnd"],
  })

  // Debounced values. Fall back to initialStartMp/initialEndMp when useWatch
  // returns undefined on the first render so the geometry fetch starts immediately
  // when the form opens with pre-populated milepost defaults.
  const [debouncedQuery] = useDebounce(query, 300)
  const [debouncedStartMp] = useDebounce(startMp ?? initialStartMp, 500)
  const [debouncedEndMp] = useDebounce(endMp ?? initialEndMp, 500)
  const currentStartMp = startMp ?? initialStartMp
  const currentEndMp = endMp ?? initialEndMp

  const hasDebouncedGeometryInputs =
    selectedRouteId != null &&
    debouncedStartMp != null &&
    debouncedEndMp != null

  // Text search for route candidates
  const {
    candidates: searchCandidates,
    isLoading: searching,
    error: searchError,
  } = useRouteCandidates({
    enabled: debouncedQuery.length > 0 && !areaSearchExtent,
    roadName: debouncedQuery,
  })

  // Spatial search for routes in the visible area
  const {
    candidates: areaCandidates,
    isLoading: areaSearching,
    error: areaSearchError,
  } = useRouteCandidates({
    enabled: areaSearchExtent != null,
    roadName: "",
    geometry: areaSearchExtent,
  })

  const waitingForDebouncedMileposts =
    selectedRouteId != null &&
    currentStartMp != null &&
    currentEndMp != null &&
    (currentStartMp !== debouncedStartMp || currentEndMp !== debouncedEndMp)

  const fetchLocatedGeometry = useCallback(
    (signal: AbortSignal) =>
      locateRouteGeometry(
        selectedRouteId!,
        debouncedStartMp!,
        debouncedEndMp!,
        signal
      ),
    [selectedRouteId, debouncedStartMp, debouncedEndMp]
  )

  const {
    data: locatedGeometry,
    loading: locatingGeometry,
    error: locateGeometryError,
  } = useRemoteData(fetchLocatedGeometry, {
    enabled: hasDebouncedGeometryInputs && !waitingForDebouncedMileposts,
  })

  const generatingRoute = waitingForDebouncedMileposts || locatingGeometry

  // Update geometry when the measure lookup service comes back
  useEffect(() => {
    if (locatedGeometry) {
      setSelectedGeometry(locatedGeometry)
      setMilepostError(null)
    }
  }, [locatedGeometry])

  // Clear geometry when mileposts change but debounced values haven't updated yet
  useEffect(() => {
    if (waitingForDebouncedMileposts) {
      setSelectedGeometry(null)
    }
  }, [waitingForDebouncedMileposts])

  // Show error when geometry fetch completes with no results
  const geometryEnabled =
    hasDebouncedGeometryInputs && !waitingForDebouncedMileposts
  const noGeometryFound =
    geometryEnabled && !generatingRoute && locatedGeometry === null

  // Show milepost-related errors when generating route or when geometry fetch completes
  useEffect(() => {
    if (generatingRoute) {
      setMilepostError(null)
    } else if (locateGeometryError) {
      setMilepostError(locateGeometryError.message)
      setSelectedGeometry(null)
    } else if (noGeometryFound) {
      setMilepostError("No route found.")
      setSelectedGeometry(null)
    }
  }, [generatingRoute, locateGeometryError, noGeometryFound])

  // Keep geojson in sync with selected geometry
  useEffect(() => {
    if (!selectedGeometry) {
      setValue("geojson", undefined, {
        shouldDirty: true,
        shouldValidate: true,
      })
      return
    }

    polylineToGeoJSON(selectedGeometry).then((geojson) => {
      setValue("geojson", geojson, { shouldDirty: true, shouldValidate: true })
    })
  }, [selectedGeometry, setValue])

  const currentCandidates = useMemo(
    () => (areaSearchExtent ? areaCandidates : searchCandidates),
    [searchCandidates, areaCandidates, areaSearchExtent]
  )

  // Memoized options for ComboBox
  const options = useMemo(
    () => toRouteOptions(currentCandidates),
    [currentCandidates]
  )

  // Build candidates for map display
  const displayCandidates = useMemo((): RouteCandidate[] => {
    // If route selected with geometry, show that
    if (selectedRouteId && selectedGeometry) {
      return [
        {
          // Dummy candidate for selected route since we didn't get it from search
          id: 0,
          objectId: 0,
          routeId: selectedRouteId,
          fullName: query,
          startMilepost: startMp ?? 0,
          endMilepost: endMp ?? 0,
          geometry: selectedGeometry,
        },
      ]
    }
    // If area search is active, show area results
    if (areaSearchExtent) {
      return areaCandidates
    }
    // Otherwise show search results
    return searchCandidates
  }, [
    searchCandidates,
    areaCandidates,
    areaSearchExtent,
    selectedRouteId,
    selectedGeometry,
    startMp,
    endMp,
    query,
  ])

  // Helper to set mileposts from route bounds
  const setMilepostsFromRoute = useCallback(
    (routeMin: number, routeMax: number) => {
      if (startMp == null || startMp < routeMin || startMp > routeMax) {
        setValue("milePostStart", routeMin, { shouldDirty: true })
      }
      if (endMp == null || endMp < routeMin || endMp > routeMax) {
        setValue("milePostEnd", routeMax, { shouldDirty: true })
      }
    },
    [setValue, startMp, endMp]
  )

  const getRouteSelectionMilepostRange = useCallback(
    (candidate: RouteCandidate) => {
      const routeMin = Math.min(candidate.startMilepost, candidate.endMilepost)
      const routeMax = Math.max(candidate.startMilepost, candidate.endMilepost)

      const inRange = (v: number | undefined): v is number =>
        v != null && v >= routeMin && v <= routeMax

      const start = inRange(currentStartMp) ? currentStartMp : routeMin
      const end = inRange(currentEndMp) ? currentEndMp : routeMax

      return [start, end] as const
    },
    [currentStartMp, currentEndMp]
  )

  const selectCandidate = useCallback(
    (
      candidate: RouteCandidate,
      sourceCandidates: RouteCandidate[],
      updateRouteField = false
    ) => {
      setQuery(candidate.routeId)
      setSelectedRouteId(candidate.routeId)
      setSelectedGeometry(null)
      setAreaSearchExtent(null)
      setMilepostError(null)

      if (updateRouteField) {
        setValue("route", candidate.routeId)
      }

      const [effectiveStartMp, effectiveEndMp] =
        getRouteSelectionMilepostRange(candidate)
      const routeNames = getCommonRouteNames(
        candidate.routeId,
        sourceCandidates,
        effectiveStartMp,
        effectiveEndMp
      )
      setValue("commonRouteNames", routeNamesOrUnknown(routeNames))

      // Candidate-layer geometry is only for search display. Persisted route
      // geometry is regenerated by the measure lookup service after route and mileposts settle.
      setMilepostsFromRoute(candidate.startMilepost, candidate.endMilepost)
    },
    [getRouteSelectionMilepostRange, setMilepostsFromRoute, setValue]
  )

  useEffect(() => {
    if (
      !selectedRouteId ||
      debouncedQuery !== selectedRouteId ||
      searching ||
      searchError
    ) {
      return
    }

    const routeNames = getCommonRouteNames(
      selectedRouteId,
      searchCandidates,
      currentStartMp,
      currentEndMp
    )
    setValue("commonRouteNames", routeNamesOrUnknown(routeNames))
  }, [
    selectedRouteId,
    debouncedQuery,
    searching,
    searchError,
    searchCandidates,
    currentStartMp,
    currentEndMp,
    setValue,
  ])

  // Handle selecting a route from ComboBox
  const handleRouteSelect = useCallback(
    (routeIdValue: string) => {
      const match = currentCandidates.find((c) => c.routeId === routeIdValue)
      if (!match) return

      selectCandidate(match, currentCandidates)
    },
    [currentCandidates, selectCandidate]
  )

  // Handle area search button click
  const handleSearchArea = useCallback(() => {
    const view = context?.mainMap?.view
    if (view?.extent) {
      setSelectedRouteId(null)
      setSelectedGeometry(null)
      setQuery("")
      setValue("commonRouteNames", [])
      setAreaSearchExtent(view.extent.clone())
    }
  }, [context, setValue])

  // Handle clicking a route on the map
  const handleRouteClick = useCallback(
    (candidate: RouteCandidate) => {
      selectCandidate(candidate, currentCandidates, true)
    },
    [currentCandidates, selectCandidate]
  )

  // Handle input change in ComboBox
  const handleInputChange = useCallback(
    (txt: string) => {
      setQuery(txt)
      // Clear selection and area search when user starts typing again
      setSelectedRouteId(null)
      setSelectedGeometry(null)
      setAreaSearchExtent(null)
      setValue("commonRouteNames", [])
    },
    [setValue]
  )

  return {
    // State
    query,
    setQuery,
    selectedRouteId,
    selectedGeometry,
    hoveredRouteId,
    setHoveredRouteId,
    areaSearchExtent,
    // Loading/error
    searching,
    areaSearching,
    generatingRoute,
    searchError,
    areaSearchError,
    milepostError,
    // Data
    options,
    displayCandidates,
    // Handlers
    handleRouteSelect,
    handleSearchArea,
    handleRouteClick,
    handleInputChange,
  }
}
