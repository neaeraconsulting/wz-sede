import { createContext, useContext, useEffect } from "react"
import { IconType } from "react-icons"

export interface MapContextValue {
  mainMap: HTMLArcgisMapElement
  view: __esri.MapView
  center: [number, number]
  zoom: number
  isReady: boolean
  zoomToAll?: () => Promise<void>
}

export interface LegendItem {
  label: string
  Icon?: IconType
  color?: string
  borderColor?: string
  swatch?: "line"
}

export interface LegendSection {
  title: string
  items: LegendItem[]
  grid?: boolean
}

export interface MapState {
  isReady: boolean
  context: MapContextValue | null
  zoomToAll?: () => Promise<void>
  legendSections: Map<string, LegendSection>
  registerLegend: (id: string, section: LegendSection) => void
  unregisterLegend: (id: string) => void
}

export const MapStateContext = createContext<MapState>({
  isReady: false,
  context: null,
  zoomToAll: undefined,
  legendSections: new Map(),
  registerLegend: () => {},
  unregisterLegend: () => {},
})

export function useMapContext(): MapContextValue {
  const { context, isReady } = useContext(MapStateContext)
  if (!isReady || !context) {
    throw new Error(
      "useMapContext must be used inside a <MapProvider> with a ready map. " +
        "Use useMapState() to check loading status first."
    )
  }
  return context
}

export function useMapState(): MapState {
  return useContext(MapStateContext)
}

/**
 * Register a legend section from a layer component.
 * Automatically unregisters on unmount.
 */
export function useLegendSection(id: string, section: LegendSection) {
  const { registerLegend, unregisterLegend } = useContext(MapStateContext)

  useEffect(() => {
    registerLegend(id, section)
    return () => unregisterLegend(id)
  }, [id, section, registerLegend, unregisterLegend])
}
