import { describe, it, expect } from "vitest"
import { renderHook } from "@testing-library/react"
import {
  MapStateContext,
  useMapContext,
  useMapState,
  type MapState,
  type MapContextValue,
} from "../../context/MapContext"
import { ReactNode } from "react"

describe("MapContext", () => {
  const mockMapContextValue: MapContextValue = {
    mainMap: {} as HTMLArcgisMapElement,
    view: {} as __esri.MapView,
    center: [-107, 43],
    zoom: 6,
    isReady: true,
  }

  const readyMapState: MapState = {
    isReady: true,
    context: mockMapContextValue,
    legendSections: new Map(),
    registerLegend: () => {},
    unregisterLegend: () => {},
  }

  const notReadyMapState: MapState = {
    isReady: false,
    context: null,
    legendSections: new Map(),
    registerLegend: () => {},
    unregisterLegend: () => {},
  }

  describe("useMapState", () => {
    it("should return ready map state", () => {
      const wrapper = ({ children }: { children: ReactNode }) => (
        <MapStateContext.Provider value={readyMapState}>
          {children}
        </MapStateContext.Provider>
      )

      const { result } = renderHook(() => useMapState(), { wrapper })
      expect(result.current.isReady).toBe(true)
    })

    it("should return not ready state", () => {
      const wrapper = ({ children }: { children: ReactNode }) => (
        <MapStateContext.Provider value={notReadyMapState}>
          {children}
        </MapStateContext.Provider>
      )

      const { result } = renderHook(() => useMapState(), { wrapper })
      expect(result.current.isReady).toBe(false)
    })
  })

  describe("useMapContext", () => {
    it("should return context when ready", () => {
      const wrapper = ({ children }: { children: ReactNode }) => (
        <MapStateContext.Provider value={readyMapState}>
          {children}
        </MapStateContext.Provider>
      )

      const { result } = renderHook(() => useMapContext(), { wrapper })
      expect(result.current).toEqual(mockMapContextValue)
    })

    it("should throw error when not ready", () => {
      const wrapper = ({ children }: { children: ReactNode }) => (
        <MapStateContext.Provider value={notReadyMapState}>
          {children}
        </MapStateContext.Provider>
      )

      expect(() => {
        renderHook(() => useMapContext(), { wrapper })
      }).toThrow()
    })
  })
})
