import { JSX, useState, useRef, useEffect } from "react"
import Loader from "../shared/Loader"
import StateMessage from "../shared/StateMessage"
import { PiSealCheckDuotone, PiWarningFill } from "react-icons/pi"
import { GiSadCrab } from "react-icons/gi"
import { FaEraser } from "react-icons/fa6"
import SearchBox from "../shared/SearchBox"
import TabNavigation from "../shared/TabNavigation"
import PendingRoadEventCard from "./PendingRoadEventCard"
import { Button } from "../shared/Button"
import {
  usePendingRoadEventQueryParams,
  PendingRoadEventSortOption,
} from "../../hooks/pending-road-events/usePendingRoadEventQueryParams"
import { usePendingRoadEventsQuery } from "../../hooks/pending-road-events/usePendingRoadEventsQuery"
import { PendingRoadEventFilterPopover } from "./PendingRoadEventFilterPopover"
import PendingRoadEventIndexLayers from "../mapping/PendingRoadEventIndexLayers"
import { SortSelect } from "../shared/SortSelect"

const PendingRoadEventList = (): JSX.Element => {
  const { params, update, reset } = usePendingRoadEventQueryParams()
  const [highlightedPendingRoadEventId, setHighlightedPendingRoadEventId] =
    useState<number | null>(null)
  const cardRefs = useRef<Map<number, HTMLDivElement>>(new Map())

  useEffect(() => {
    if (highlightedPendingRoadEventId) {
      cardRefs.current
        .get(highlightedPendingRoadEventId)
        ?.scrollIntoView({ behavior: "smooth", block: "center" })
    }
  }, [highlightedPendingRoadEventId])

  const { pendingRoadEvents, loading, error, refetch } =
    usePendingRoadEventsQuery({
      searchQuery: params.search,
      sortBy: params.sort,
      statuses: params.statuses,
      workZoneTypes: params.workZoneTypes,
      workTypes: params.workTypes,
      updateSourceTypes: params.updateSourceTypes,
    })

  const hasFiltersOrSearch =
    params.search ||
    params.statuses.length > 0 ||
    params.workZoneTypes.length > 0 ||
    params.workTypes.length > 0 ||
    params.updateSourceTypes.length > 0

  const onSearchChange = (v: string) => update({ search: v })
  const onSortChange = (v: PendingRoadEventSortOption) => update({ sort: v })
  const onFiltersChange = (f: {
    statuses: string[]
    workZoneTypes: string[]
    workTypes: string[]
    updateSourceTypes: string[]
  }) =>
    update({
      statuses: f.statuses,
      workZoneTypes: f.workZoneTypes,
      workTypes: f.workTypes,
      updateSourceTypes: f.updateSourceTypes,
    })

  return (
    <div className="page w-full">
      <PendingRoadEventIndexLayers
        pendingRoadEvents={pendingRoadEvents}
        highlightedPendingRoadEventId={highlightedPendingRoadEventId}
        setHighlightedPendingRoadEventId={setHighlightedPendingRoadEventId}
      />
      <div className="p-4">
        <div className="mb-2 flex items-center justify-between">
          <h1>Pending</h1>
        </div>
        <div className="mt-2 flex items-center">
          <SearchBox
            placeholder="Search pending road events..."
            value={params.search}
            onChange={onSearchChange}
            className="shadow"
          />
          <div className="ms-4">
            <PendingRoadEventFilterPopover
              statuses={params.statuses}
              workZoneTypes={params.workZoneTypes}
              workTypes={params.workTypes}
              updateSourceTypes={params.updateSourceTypes}
              onFiltersChange={onFiltersChange}
            />
          </div>
          <SortSelect<PendingRoadEventSortOption>
            value={params.sort}
            onChange={onSortChange}
            options={[
              { value: "lastUpdated", label: "Recently Updated" },
              { value: "name", label: "Name" },
              { value: "startDate", label: "Start Date" },
              { value: "endDate", label: "End Date" },
            ]}
          />
        </div>
        <TabNavigation />
      </div>
      <div className="h-full flex-1 overflow-auto p-4 pt-1">
        <Loader isLoading={loading} />
        {error && (
          <StateMessage
            variant="error"
            icon={PiWarningFill}
            title="Something Went Wrong!"
            message="This is awkward... Please try again later."
          />
        )}
        {!error &&
          !loading &&
          pendingRoadEvents.length === 0 &&
          (hasFiltersOrSearch ? (
            <StateMessage
              icon={GiSadCrab}
              variant="info"
              title="No Pending Road Events Match Your Search!"
              message="Try adjusting your filters or search and try again.">
              <Button icon={<FaEraser />} onClick={reset} className="mt-4">
                Clear Filters & Search
              </Button>
            </StateMessage>
          ) : (
            <StateMessage
              icon={PiSealCheckDuotone}
              variant="info"
              title="You're All Caught Up!"
              message="No pending road events need to be reviewed."
            />
          ))}

        <ul className="mb-5 space-y-2">
          {!loading &&
            pendingRoadEvents.map((pendingRoadEvent, index) =>
              pendingRoadEvent?.pending ? (
                <PendingRoadEventCard
                  key={pendingRoadEvent.pending.externalId}
                  ref={(card) => {
                    if (card && pendingRoadEvent.pending?.externalId)
                      cardRefs.current.set(
                        pendingRoadEvent.pending.externalId,
                        card
                      )
                  }}
                  pendingRoadEvent={pendingRoadEvent.pending}
                  existingRoadEvent={pendingRoadEvent.current}
                  updateSource={pendingRoadEvent.source}
                  highlightedPendingRoadEventId={highlightedPendingRoadEventId}
                  setHighlightedPendingRoadEventId={
                    setHighlightedPendingRoadEventId
                  }
                  onRejectSuccess={refetch}
                />
              ) : (
                <div
                  className="bg-page overflow-hidden rounded-md p-4 shadow-lg"
                  key={`invalid-pending-road-event-${index}`}>
                  <PiWarningFill className="me-2 inline text-xl text-yellow-500" />
                  Invalid Road Event Data
                </div>
              )
            )}
        </ul>
      </div>
    </div>
  )
}

export default PendingRoadEventList
