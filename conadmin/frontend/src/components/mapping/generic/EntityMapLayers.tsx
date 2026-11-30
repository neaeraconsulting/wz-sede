import { useCallback, useEffect, useMemo, useRef } from "react"
import GeoJsonLayer from "./GeoJsonLayer"
import { useMapState } from "../../../context/MapContext"
import {
  blankRenderer,
  fieldDeviceIndexRenderer,
  roadSubEventLayerTypeRenderer,
} from "../../../utils/mapping/Renderers"
import {
  mileMarkerLabel,
  fadedMileMarkerLabel,
} from "../../../utils/mapping/Symbols"
import FeatureLayer from "@arcgis/core/layers/FeatureLayer"
import { Feature } from "../../../utils/geometry/types"
import { FieldDeviceDto } from "@client-api"
import { buildFieldDeviceFeatures } from "../../../utils/geometry/GeoJson"

const baseRenderer = roadSubEventLayerTypeRenderer()
const fadedBaseRenderer = roadSubEventLayerTypeRenderer({ faded: true })
const highlightedRenderer = roadSubEventLayerTypeRenderer()

interface EntityMapLayersProps<
  T extends { id: number | string },
  TId = number | string,
> {
  entities: T[]
  highlightedEntityId: TId | null
  setHighlightedEntityId: (id: TId | null) => void
  buildLayerData: (entities: T[]) => {
    events?: Feature[] | null
    milePosts?: Feature[] | null
  }
  entityIdAttribute: string
  baseTitle: string
  mileMarkersTitle: string
  getEntityName: (entity: T) => string
  highlightedEntityFallbackName?: string
  devices?: FieldDeviceDto[]
  getEntityDeviceIds?: (entity: T) => string[]
}

export const EntityMapLayers = <
  T extends { id: number | string },
  TId = number | string,
>({
  entities,
  highlightedEntityId,
  setHighlightedEntityId,
  buildLayerData,
  entityIdAttribute,
  baseTitle,
  mileMarkersTitle,
  getEntityName,
  highlightedEntityFallbackName = "Highlighted Item",
  devices,
  getEntityDeviceIds,
}: EntityMapLayersProps<T, TId>) => {
  const { isReady, context } = useMapState()

  const clickableLayersRef = useRef<Set<FeatureLayer>>(new Set())
  const deviceLayersRef = useRef<Set<FeatureLayer>>(new Set())

  const registerLayer = useCallback((layer: FeatureLayer) => {
    clickableLayersRef.current.add(layer)
  }, [])

  const unregisterLayer = useCallback((layer: FeatureLayer) => {
    clickableLayersRef.current.delete(layer)
  }, [])

  const registerDeviceLayer = useCallback((layer: FeatureLayer) => {
    deviceLayersRef.current.add(layer)
  }, [])

  const unregisterDeviceLayer = useCallback((layer: FeatureLayer) => {
    deviceLayersRef.current.delete(layer)
  }, [])

  // Partition entities into base + highlighted
  const { baseEntities, highlightedEntity } = useMemo(() => {
    if (!highlightedEntityId) {
      return {
        baseEntities: entities,
        highlightedEntity: null as T | null,
      }
    }
    let highlighted: T | null = null
    const base: T[] = []

    for (const entity of entities) {
      if (entity.id === highlightedEntityId) highlighted = entity
      else base.push(entity)
    }

    return { baseEntities: base, highlightedEntity: highlighted }
  }, [entities, highlightedEntityId])

  // Build layer data for each group
  const baseLayerData = useMemo(
    () => buildLayerData(baseEntities),
    [baseEntities, buildLayerData]
  )

  const highlightedLayerData = useMemo(
    () => (highlightedEntity ? buildLayerData([highlightedEntity]) : null),
    [highlightedEntity, buildLayerData]
  )

  const baseFeatures = (baseLayerData.events ?? []) as Feature[]
  const baseMilePosts = (baseLayerData.milePosts ?? []) as Feature[]

  const highlightedFeatures = (highlightedLayerData?.events ?? []) as Feature[]
  const highlightedMilePosts = (highlightedLayerData?.milePosts ??
    []) as Feature[]

  // Partition devices into base + highlighted when an entity is selected
  const { baseDevices, highlightedDevices } = useMemo(() => {
    if (!devices?.length) return { baseDevices: [], highlightedDevices: [] }
    if (!highlightedEntity || !getEntityDeviceIds) {
      return { baseDevices: devices, highlightedDevices: [] }
    }
    const ids = new Set(getEntityDeviceIds(highlightedEntity))
    const base: FieldDeviceDto[] = []
    const highlighted: FieldDeviceDto[] = []
    for (const device of devices) {
      if (device.id && ids.has(device.id)) highlighted.push(device)
      else base.push(device)
    }
    return { baseDevices: base, highlightedDevices: highlighted }
  }, [devices, highlightedEntity, getEntityDeviceIds])

  const baseDeviceFeatures = useMemo(
    () => buildFieldDeviceFeatures(baseDevices),
    [baseDevices]
  )

  const highlightedDeviceFeatures = useMemo(
    () => buildFieldDeviceFeatures(highlightedDevices),
    [highlightedDevices]
  )

  const view = context?.view ?? null

  // Map click → highlight entity or owning entity of a device
  useEffect(() => {
    if (!view) return

    const handle = view.on("click", async (event) => {
      const entityLayers = Array.from(clickableLayersRef.current)
      const devLayers = Array.from(deviceLayersRef.current)
      const allLayers = [...entityLayers, ...devLayers]
      if (!allLayers.length) return

      const response = await view.hitTest(event, { include: allLayers })

      for (const result of response.results) {
        if (!("graphic" in result) || !result.graphic) continue

        // Device hit find and highlight its owning entity
        if (devLayers.includes(result.layer as FeatureLayer)) {
          const deviceId = result.graphic.attributes?.id
          if (deviceId != null && getEntityDeviceIds) {
            const owner = entities.find((e) =>
              getEntityDeviceIds(e).includes(deviceId)
            )
            setHighlightedEntityId((owner?.id ?? null) as TId | null)
          }
          return
        }

        // Entity hit
        const entityId = result.graphic.attributes?.[entityIdAttribute]
        if (entityId != null) {
          setHighlightedEntityId(entityId)
          return
        }
      }
    })

    return () => handle.remove()
  }, [
    view,
    setHighlightedEntityId,
    entityIdAttribute,
    entities,
    getEntityDeviceIds,
  ])

  if (!isReady || !context) return null
  const { mainMap } = context

  const faded = highlightedEntityId != null
  const baseSymbolRenderer = faded ? fadedBaseRenderer : baseRenderer
  const baseLabelingInfo = faded ? [fadedMileMarkerLabel] : [mileMarkerLabel]

  const highlightedTitle = highlightedEntity
    ? getEntityName(highlightedEntity)
    : highlightedEntityFallbackName

  return (
    <>
      {/* Base devices — faded when an entity is highlighted */}
      {baseDeviceFeatures.length > 0 && (
        <GeoJsonLayer
          mainMap={mainMap}
          features={baseDeviceFeatures}
          title="Field Devices"
          renderer={fieldDeviceIndexRenderer({ faded })}
          onLayerCreated={registerDeviceLayer}
          onLayerRemoved={unregisterDeviceLayer}
        />
      )}

      {/* Highlighted devices — full size/opacity */}
      {highlightedDeviceFeatures.length > 0 && (
        <GeoJsonLayer
          mainMap={mainMap}
          features={highlightedDeviceFeatures}
          title="Highlighted Field Devices"
          renderer={fieldDeviceIndexRenderer()}
          onLayerCreated={registerDeviceLayer}
          onLayerRemoved={unregisterDeviceLayer}
        />
      )}

      {baseFeatures.length > 0 && (
        <GeoJsonLayer
          mainMap={mainMap}
          features={baseFeatures}
          title={baseTitle}
          renderer={baseSymbolRenderer}
          onLayerCreated={registerLayer}
          onLayerRemoved={unregisterLayer}
        />
      )}

      {baseMilePosts.length > 0 && !highlightedEntityId && (
        <GeoJsonLayer
          mainMap={mainMap}
          features={baseMilePosts}
          title={mileMarkersTitle}
          renderer={blankRenderer}
          labelingInfo={baseLabelingInfo}
          onLayerCreated={registerLayer}
          onLayerRemoved={unregisterLayer}
        />
      )}

      {highlightedFeatures.length > 0 && (
        <GeoJsonLayer
          mainMap={mainMap}
          features={highlightedFeatures}
          title={highlightedTitle}
          renderer={highlightedRenderer}
          onLayerCreated={registerLayer}
          onLayerRemoved={unregisterLayer}
        />
      )}

      {highlightedMilePosts.length > 0 && (
        <GeoJsonLayer
          mainMap={mainMap}
          features={highlightedMilePosts}
          title={`${highlightedTitle} Mile Markers`}
          renderer={blankRenderer}
          labelingInfo={[mileMarkerLabel]}
          onLayerCreated={registerLayer}
          onLayerRemoved={unregisterLayer}
        />
      )}
    </>
  )
}
