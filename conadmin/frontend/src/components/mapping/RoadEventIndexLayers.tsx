import { FC, useMemo } from "react"
import { EntityMapLayers } from "./generic/EntityMapLayers"
import { useRoadEventsContext } from "../../context/RoadEventsContext"
import { buildRoadEventLayerData } from "../../utils/geometry/GeoJson"
import { useLegendSection } from "../../context/MapContext"
import { ROAD_EVENT_LEGEND } from "../../utils/mapping/LegendConfig"

const RoadEventIndexLayers: FC = () => {
  useLegendSection("road-events", ROAD_EVENT_LEGEND)

  const { roadEvents, highlightedRoadEventId, setHighlightedRoadEventId } =
    useRoadEventsContext()

  const devices = useMemo(
    () => roadEvents.flatMap((e) => e.devices ?? []),
    [roadEvents]
  )

  return (
    <EntityMapLayers
      entities={roadEvents}
      highlightedEntityId={highlightedRoadEventId}
      setHighlightedEntityId={setHighlightedRoadEventId}
      buildLayerData={buildRoadEventLayerData}
      entityIdAttribute="roadEventId"
      baseTitle="Road Events"
      mileMarkersTitle="Road Event Mile Markers"
      getEntityName={(roadEvent) =>
        roadEvent.name ?? roadEvent.externalId ?? "Unnamed Road Event"
      }
      highlightedEntityFallbackName="Highlighted Road Event"
      devices={devices}
      getEntityDeviceIds={(roadEvent) =>
        (roadEvent.devices?.map((d) => d.id).filter(Boolean) as string[]) ?? []
      }
    />
  )
}

export default RoadEventIndexLayers
