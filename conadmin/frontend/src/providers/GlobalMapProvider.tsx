import React, {
  useEffect,
  useRef,
  useState,
  useMemo,
  ReactNode,
  useCallback,
} from "react"
import "@arcgis/map-components/dist/components/arcgis-map"
import "@arcgis/map-components/dist/components/arcgis-zoom"
import "@arcgis/map-components/components/arcgis-layer-list"
import "@arcgis/map-components/components/arcgis-expand"
import "@arcgis/map-components/components/arcgis-fullscreen"
import "@arcgis/map-components/components/arcgis-home"
import "@arcgis/map-components/components/arcgis-locate"
import "@arcgis/map-components/components/arcgis-placement"
import "@esri/calcite-components"
import "@esri/calcite-components/components/calcite-button"
import "@esri/calcite-components/components/calcite-icon"

import Loader from "../components/shared/Loader"
import { MapLegend } from "../components/mapping/MapLegend"
import { useTheme } from "../context/ThemeContext"
import { MapStateContext, LegendSection } from "../context/MapContext"
import { MAP_DEFAULTS } from "../utils/mapping/MapConstants"

interface GlobalMapProviderProps {
  children?: ReactNode
}

export const GlobalMapProvider: React.FC<GlobalMapProviderProps> = ({
  children,
}) => {
  const mapRef = useRef<HTMLArcgisMapElement>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [transitionComplete, setTransitionComplete] = useState(false)
  const [mapReady, setMapReady] = useState(false)
  const { theme } = useTheme()
  const [basemap, setBasemap] = useState<string>(MAP_DEFAULTS.BASEMAP)
  const [legendSections, setLegendSections] = useState<
    Map<string, LegendSection>
  >(() => new Map())

  useEffect(() => {
    setBasemap(
      theme === "dark" ? MAP_DEFAULTS.BASEMAP_DARK : MAP_DEFAULTS.BASEMAP
    )
  }, [theme])

  const onViewReady = () => {
    setIsLoading(false)
    setTimeout(() => {
      setTransitionComplete(true)
      setMapReady(true)
    }, 1000)
  }

  const zoomToAll = useCallback(async () => {
    if (!mapRef.current?.map || !mapRef.current?.view) return

    const { map } = mapRef.current
    const { view } = mapRef.current

    await Promise.all(map.layers.map((layer) => layer.when()))
    const exts = map.layers
      .map((layer) => layer.fullExtent)
      .filter((e): e is __esri.Extent => !!e)

    if (exts.length === 0) {
      view
        .goTo({
          center: MAP_DEFAULTS.CENTER,
          zoom: MAP_DEFAULTS.ZOOM,
        })
        .catch(() => {})
      return
    }

    const [first, ...rest] = exts
    const combined = rest.reduce((acc, ext) => acc.union(ext), first)
    view.goTo(combined).catch(() => {})
  }, [])

  const registerLegend = useCallback((id: string, section: LegendSection) => {
    setLegendSections((prev) => {
      const next = new Map(prev)
      next.set(id, section)
      return next
    })
  }, [])

  const unregisterLegend = useCallback((id: string) => {
    setLegendSections((prev) => {
      if (!prev.has(id)) return prev
      const next = new Map(prev)
      next.delete(id)
      return next
    })
  }, [])

  const mapState = useMemo(
    () => ({
      isReady: mapReady,
      legendSections,
      registerLegend,
      unregisterLegend,
      context:
        mapReady && mapRef.current?.map && mapRef.current?.view
          ? {
              mainMap: mapRef.current,
              view: mapRef.current.view,
              center: mapRef.current.view.center as unknown as [number, number],
              zoom: mapRef.current.view.zoom,
              isReady: true,
              zoomToAll,
            }
          : null,
    }),
    [mapReady, legendSections, registerLegend, unregisterLegend, zoomToAll]
  )

  return (
    <MapStateContext.Provider value={mapState}>
      <div className="flex h-screen flex-col overflow-hidden">
        <div className="flex flex-1 overflow-hidden">
          <div className="flex flex-1">{children}</div>
          <div className="relative h-full flex-1">
            {!transitionComplete && (
              <div
                className={
                  "absolute inset-0 flex items-center justify-center " +
                  "z-100 bg-white transition-opacity duration-1000 dark:bg-neutral-800" +
                  (isLoading ? " opacity-100" : " opacity-0")
                }>
                <Loader isLoading={isLoading} />
              </div>
            )}

            <arcgis-map
              ref={mapRef}
              basemap={basemap}
              zoom={MAP_DEFAULTS.ZOOM}
              center={MAP_DEFAULTS.CENTER.join(",")}
              onarcgisViewReadyChange={onViewReady}>
              <arcgis-zoom position="top-right" slot="top-right" />
              <arcgis-home position="top-left" slot="top-left" />
              <arcgis-placement position="top-right" slot="top-right">
                <arcgis-fullscreen />
                <div className="esri-widget esri-component">
                  <calcite-button
                    title="Zoom to fit all features in view"
                    alignment="center"
                    iconStart="extent"
                    onClick={zoomToAll}
                    scale="m"
                    kind="neutral"
                    className="esri-widget--button"
                    loading={!mapReady}
                  />
                </div>
              </arcgis-placement>
              <arcgis-expand
                expandIcon="information"
                collapseIcon="information"
                label="Map Information"
                position="bottom-right"
                slot="bottom-right"
                expanded={false}
                closeOnEsc={true}>
                <arcgis-layer-list />
              </arcgis-expand>
            </arcgis-map>
            <MapLegend />
          </div>
        </div>
      </div>
    </MapStateContext.Provider>
  )
}
