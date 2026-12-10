import { useCallback, useEffect, useMemo, useRef } from "react"
import FeatureLayer from "@arcgis/core/layers/FeatureLayer"
import GeoJsonLayer from "./generic/GeoJsonLayer"
import { useMapState, useLegendSection } from "../../context/MapContext"
import { ROAD_EVENT_LEGEND } from "../../utils/mapping/LegendConfig"
import { mileMarkerLabel } from "../../utils/mapping/Symbols"
import {
  blankRenderer,
  roadSubEventLayerTypeRenderer,
} from "../../utils/mapping/Renderers"
import { buildLayerDataFromSubEvents } from "../../utils/geometry/GeoJson"
import { RoadSubEventPutDto, RoadSubEventGetDto } from "@client-api"
import { getSubEventFormId } from "../../utils/road-sub-event/formUtils"

interface RoadSubEventFormLayersProps {
  subEvents?: RoadSubEventPutDto[]
  hidden?: boolean
  onSelect?: (subEventKey: string) => void
}

const RoadSubEventFormLayers: React.FC<RoadSubEventFormLayersProps> = ({
  subEvents,
  hidden = false,
  onSelect,
}: RoadSubEventFormLayersProps) => {
  useLegendSection("sub-events", ROAD_EVENT_LEGEND)

  const { isReady, context } = useMapState()
  const layerRef = useRef<FeatureLayer | null>(null)

  const geoJsonMemo = useMemo(() => {
    if (!subEvents || hidden) return { events: null, milePosts: null }
    return buildLayerDataFromSubEvents(subEvents, {})
  }, [subEvents, hidden])

  const handleLayerCreated = useCallback((layer: FeatureLayer) => {
    layerRef.current = layer
  }, [])

  // Set up click handler on map view
  useEffect(() => {
    if (!context?.mainMap?.view || !onSelect || hidden) return

    const view = context.mainMap.view
    const handle = view.on("click", async (event) => {
      const layer = layerRef.current
      if (!layer) return

      const response = await view.hitTest(event, { include: [layer] })
      const result = response.results.find(
        (r) => r.type === "graphic" && r.layer === layer
      )

      if (result && result.type === "graphic") {
        const { subEventId, subEventIndex } = result.graphic.attributes ?? {}
        if (subEventIndex != null) {
          const subEventKey = getSubEventFormId(
            { id: subEventId } as RoadSubEventGetDto,
            subEventIndex
          )
          onSelect(subEventKey)
        }
      }
    })

    return () => handle.remove()
  }, [context, onSelect, hidden])

  if (!isReady || !context) return null

  const { mainMap } = context

  return (
    <>
      {geoJsonMemo.events && (
        <GeoJsonLayer
          mainMap={mainMap}
          features={geoJsonMemo.events}
          title="Road Sub Events"
          renderer={roadSubEventLayerTypeRenderer()}
          onLayerCreated={handleLayerCreated}
        />
      )}
      {geoJsonMemo.milePosts && (
        <GeoJsonLayer
          mainMap={mainMap}
          features={geoJsonMemo.milePosts}
          title="Mile Markers"
          renderer={blankRenderer}
          labelingInfo={[mileMarkerLabel]}
        />
      )}
    </>
  )
}

export default RoadSubEventFormLayers
