import { useMemo, useCallback } from "react"
import { EntityMapLayers } from "./generic/EntityMapLayers"
import { buildRoadEventLayerData } from "../../utils/geometry/GeoJson"
import { RoadEventGetDto } from "@client-api"
import { useLegendSection } from "../../context/MapContext"
import { ROAD_EVENT_LEGEND } from "../../utils/mapping/LegendConfig"
import type { PendingRoadEventListItem } from "../../hooks/pending-road-events/usePendingRoadEventsQuery"

interface PendingRoadEventIndexLayersProps {
  pendingRoadEvents: PendingRoadEventListItem[]
  highlightedPendingRoadEventId: number | null
  setHighlightedPendingRoadEventId: (id: number | null) => void
}

const PendingRoadEventIndexLayers: React.FC<
  PendingRoadEventIndexLayersProps
> = ({
  pendingRoadEvents,
  highlightedPendingRoadEventId,
  setHighlightedPendingRoadEventId,
}: PendingRoadEventIndexLayersProps) => {
  useLegendSection("pending-road-events", ROAD_EVENT_LEGEND)

  const isRoadEvent = (
    event: RoadEventGetDto | undefined
  ): event is RoadEventGetDto => Boolean(event)

  // This is to ensure we have a unique identifier for each pending road event
  const validPendingEvents = useMemo(() => {
    return pendingRoadEvents
      .map((re) => re?.pending)
      .filter(isRoadEvent)
      .map((event) => ({
        ...event,
        id: event.externalId,
      }))
  }, [pendingRoadEvents])

  const buildLayerDataForPending = useCallback(
    (entities: RoadEventGetDto[]) => {
      return buildRoadEventLayerData(entities)
    },
    []
  )

  return (
    <EntityMapLayers
      entities={validPendingEvents}
      highlightedEntityId={highlightedPendingRoadEventId}
      setHighlightedEntityId={setHighlightedPendingRoadEventId}
      buildLayerData={buildLayerDataForPending}
      entityIdAttribute="roadEventId"
      baseTitle="Pending Road Events"
      mileMarkersTitle="Pending Road Event Mile Markers"
      getEntityName={(roadEvent) =>
        roadEvent.name ?? roadEvent.externalId ?? "Unnamed Pending Road Event"
      }
      highlightedEntityFallbackName="Highlighted Pending Road Event"
    />
  )
}

export default PendingRoadEventIndexLayers
