import { useMemo } from "react"
import { useConstructionFeed } from "../../hooks/useConstructionFeed"
import FeedBrowser from "./FeedBrowser"
import {
  ConstructionEventDetails,
  ConstructionEventSummary,
} from "./ConstructionEventCard"
import type { FeedItem } from "./types"

const ConstructionFeed = () => {
  const {
    items: constructionItems,
    delayCodes,
    surfaceCodeDescriptions,
    loading,
    error,
    refresh,
  } = useConstructionFeed()

  const items = useMemo<FeedItem[]>(
    () =>
      constructionItems.map((item) => ({
        id: item.id,
        title: item.name || "Untitled construction event",
        subtitle:
          item.highways.join(", ") ||
          `Mileposts ${item.fromMilepost}–${item.toMilepost}`,
        geometry: item.geometry,
        searchText: `${item.name ?? ""} ${item.description} ${item.highways.join(" ")}`,
        summary: (
          <ConstructionEventSummary item={item} delayCodes={delayCodes} />
        ),
        details: (
          <ConstructionEventDetails
            item={item}
            delayCodes={delayCodes}
            surfaceCodeDescriptions={surfaceCodeDescriptions}
          />
        ),
      })),
    [constructionItems, delayCodes, surfaceCodeDescriptions]
  )

  return (
    <FeedBrowser
      feedName="Construction feed"
      itemLabel="construction event"
      items={items}
      loading={loading}
      error={error}
      refresh={refresh}
      rawPath="/api/road-events/feeds/construction"
    />
  )
}

export default ConstructionFeed
