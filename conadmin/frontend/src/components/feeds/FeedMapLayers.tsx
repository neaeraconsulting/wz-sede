import { useCallback, useEffect, useMemo, useRef } from "react"
import FeatureLayer from "@arcgis/core/layers/FeatureLayer"
import SimpleRenderer from "@arcgis/core/renderers/SimpleRenderer"
import GeoJsonLayer from "../mapping/generic/GeoJsonLayer"
import { useMapState } from "../../context/MapContext"
import { toArcGISGeometry } from "../../utils/geometry/GeoJson"
import type { Feature } from "../../utils/geometry/types"
import type { FeedItem } from "./types"

const pointRenderer = (selected = false) =>
  new SimpleRenderer({
    symbol: {
      type: "simple-marker",
      color: selected ? "#f97316" : "#2e65a8",
      size: selected ? 15 : 9,
      outline: { color: "#ffffff", width: selected ? 2 : 1 },
    },
  })

const lineRenderer = (selected = false) =>
  new SimpleRenderer({
    symbol: {
      type: "simple-line",
      color: selected ? "#f97316" : "#2e65a8",
      width: selected ? 6 : 3,
    },
  })

interface FeedMapLayersProps {
  items: FeedItem[]
  selectedId: string | null
  onSelect: (id: string) => void
  title: string
}

const toFeature = (item: FeedItem): Feature => ({
  type: "Feature",
  geometry: item.geometry,
  properties: { feedItemId: item.id, title: item.title },
})

const FeedMapLayers = ({
  items,
  selectedId,
  onSelect,
  title,
}: FeedMapLayersProps) => {
  const { isReady, context } = useMapState()
  const layersRef = useRef<Set<FeatureLayer>>(new Set())

  const selectedItem = useMemo(
    () => items.find((item) => item.id === selectedId) ?? null,
    [items, selectedId]
  )
  const baseFeatures = useMemo(
    () => items.filter((item) => item.id !== selectedId).map(toFeature),
    [items, selectedId]
  )
  const selectedFeatures = useMemo(
    () => (selectedItem ? [toFeature(selectedItem)] : []),
    [selectedItem]
  )
  const isPoint =
    (selectedItem?.geometry ?? items[0]?.geometry)?.type === "Point"

  const registerLayer = useCallback((layer: FeatureLayer) => {
    layersRef.current.add(layer)
  }, [])
  const unregisterLayer = useCallback((layer: FeatureLayer) => {
    layersRef.current.delete(layer)
  }, [])

  useEffect(() => {
    const view = context?.view
    if (!view) return

    const handle = view.on("click", async (event) => {
      const layers = Array.from(layersRef.current)
      if (!layers.length) return
      const response = await view.hitTest(event, { include: layers })
      const result = response.results.find(
        (candidate) => "graphic" in candidate && candidate.graphic
      )
      if (result && "graphic" in result) {
        const id = result.graphic.attributes?.feedItemId
        if (typeof id === "string") onSelect(id)
      }
    })

    return () => handle.remove()
  }, [context?.view, onSelect])

  useEffect(() => {
    if (!selectedItem || !context?.view) return
    const target = toArcGISGeometry(selectedItem.geometry)
    context.view
      .goTo(isPoint ? { target, zoom: 13 } : { target }, { duration: 450 })
      .catch(() => {})
  }, [context?.view, isPoint, selectedItem])

  if (!isReady || !context) return null

  return (
    <>
      {baseFeatures.length > 0 && (
        <GeoJsonLayer
          mainMap={context.mainMap}
          features={baseFeatures}
          title={title}
          renderer={isPoint ? pointRenderer() : lineRenderer()}
          onLayerCreated={registerLayer}
          onLayerRemoved={unregisterLayer}
        />
      )}
      {selectedFeatures.length > 0 && (
        <GeoJsonLayer
          mainMap={context.mainMap}
          features={selectedFeatures}
          title={`Selected: ${selectedItem?.title ?? "Feed item"}`}
          renderer={isPoint ? pointRenderer(true) : lineRenderer(true)}
          onLayerCreated={registerLayer}
          onLayerRemoved={unregisterLayer}
        />
      )}
    </>
  )
}

export default FeedMapLayers
