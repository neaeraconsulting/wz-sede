import { useEffect, useMemo, useRef } from "react"
import FeatureLayer from "@arcgis/core/layers/FeatureLayer"
import { ArcgisMap } from "@arcgis/map-components/components/arcgis-map"
import type { Feature } from "../../../utils/geometry/types"
import {
  diffGraphicsByObjectId,
  graphicsFromFeatures,
  inferFieldsFromFeatures,
  inferGeometryTypeFromFeatures,
} from "../../../utils/geometry/GeoJson"
import { MAP_DEFAULTS } from "../../../utils/mapping/MapConstants"

export type GeoJsonLayerProps = {
  mainMap: ArcgisMap
  features: Feature[]
  title: string
  renderer?: __esri.Renderer
  labelingInfo?: __esri.LabelClass[]
  onLayerCreated?: (layer: FeatureLayer) => void
  onLayerRemoved?: (layer: FeatureLayer) => void
}

const SR_WGS84 = { wkid: 4326 } as const

const GeoJsonLayer = ({
  mainMap,
  features,
  title,
  renderer,
  labelingInfo,
  onLayerCreated,
  onLayerRemoved,
}: GeoJsonLayerProps) => {
  const layerRef = useRef<FeatureLayer | null>(null)
  const geometryType = useMemo(
    () => inferGeometryTypeFromFeatures(features),
    [features]
  )
  const fields = useMemo(() => inferFieldsFromFeatures(features), [features])
  const graphics = useMemo(() => graphicsFromFeatures(features), [features])

  useEffect(() => {
    if (!mainMap?.map) return
    if (!geometryType) return

    let layer = layerRef.current
    if (!layer) {
      layer = new FeatureLayer({
        title,
        objectIdField: MAP_DEFAULTS.ESRI_OBJECTID_FIELD.name,
        fields: [MAP_DEFAULTS.ESRI_OBJECTID_FIELD, ...fields],
        geometryType,
        spatialReference: SR_WGS84,
        source: graphics,
        renderer,
        labelingInfo,
        outFields: ["*"],
      })

      mainMap.map.add(layer)
      layerRef.current = layer
      onLayerCreated?.(layer)
    }
  }, [
    mainMap,
    geometryType,
    fields,
    graphics,
    renderer,
    labelingInfo,
    title,
    onLayerCreated,
  ])

  useEffect(() => {
    return () => {
      const layer = layerRef.current
      if (layer && mainMap?.map) {
        onLayerRemoved?.(layer)
        mainMap.map.remove(layer)
        layerRef.current = null
      }
    }
  }, [mainMap, onLayerRemoved])

  useEffect(() => {
    const layer = layerRef.current
    if (!layer) return
    const nextFields = [MAP_DEFAULTS.ESRI_OBJECTID_FIELD, ...fields]
    layer.fields = nextFields as __esri.Field[]
  }, [fields])

  useEffect(() => {
    const layer = layerRef.current
    if (!layer) return
    if (renderer) layer.renderer = renderer
    layer.labelingInfo = labelingInfo ?? []
  }, [renderer, labelingInfo])

  useEffect(() => {
    const layer = layerRef.current
    if (!layer) return
    if (layer.title !== title) {
      layer.title = title
    }
  }, [title])

  useEffect(() => {
    const layer = layerRef.current
    if (!layer) return

    let cancelled = false

    ;(async () => {
      const current = await layer.queryFeatures({ outFields: ["*"] })
      if (cancelled) return

      const edits = diffGraphicsByObjectId(current.features, graphics)

      if (
        edits.addFeatures.length ||
        edits.updateFeatures.length ||
        edits.deleteFeatures.length
      ) {
        await layer.applyEdits(edits)
      }
    })()

    return () => {
      cancelled = true
    }
  }, [graphics])

  return null
}

export default GeoJsonLayer
