import { useMemo } from "react"
import { useLiveMapFeed } from "../../hooks/useLiveMapFeed"
import FeedBrowser from "./FeedBrowser"
import { LiveMapEventDetails, LiveMapEventSummary } from "./LiveMapEventCard"
import type { FeedItem } from "./types"

const LiveMapFeed = () => {
  const { features, loading, error, refresh } = useLiveMapFeed()
  const items = useMemo<FeedItem[]>(
    () =>
      features.map((feature, index) => {
        const properties = feature.properties
        const roads = properties.roads?.join(", ")
        const towns = properties.towns?.join(", ")
        return {
          id: String(properties.roadSubEventKey ?? `live-map-${index}`),
          title: properties.projectName || "Untitled road event",
          subtitle:
            [roads, towns].filter(Boolean).join(" • ") || "No route listed",
          geometry: feature.geometry,
          searchText: `${properties.projectName ?? ""} ${properties.workDescription ?? ""} ${roads ?? ""} ${towns ?? ""}`,
          summary: <LiveMapEventSummary properties={properties} />,
          details: <LiveMapEventDetails properties={properties} />,
        }
      }),
    [features]
  )

  return (
    <FeedBrowser
      feedName="511 Live Map feed"
      itemLabel="map event"
      items={items}
      loading={loading}
      error={error}
      refresh={refresh}
      rawPath="/api/road-events/feeds/511-live-map"
    />
  )
}

export default LiveMapFeed
