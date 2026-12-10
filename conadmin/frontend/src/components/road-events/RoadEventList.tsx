import { JSX, useRef, useEffect } from "react"
import { useRoadEventsContext } from "../../context/RoadEventsContext"
import RoadEventCard from "./RoadEventCard"
import Loader from "../shared/Loader"
import StateMessage from "../shared/StateMessage"
import { PiWarningFill } from "react-icons/pi"
import { Button } from "../shared/Button"
import { FaEraser, FaPlus } from "react-icons/fa6"
import { useNavigate } from "react-router-dom"
import { GiSadCrab } from "react-icons/gi"
import SearchBox from "../shared/SearchBox"
import SimplePagination from "../shared/SimplePagination"
import TabNavigation from "../shared/TabNavigation"
import type { RoadEventSortOption } from "../../hooks/useRoadEvents"
import { RoadEventFilterPopover } from "./RoadEventFilterPopover"
import { SortSelect } from "../shared/SortSelect"
import { useUser } from "../../hooks/useUser"

const RoadEventList = (): JSX.Element => {
  const { canEdit } = useUser()
  const navigate = useNavigate()
  const cardRefs = useRef<Map<number, HTMLDivElement>>(new Map())

  const {
    roadEvents,
    isLoading,
    error,
    searchQuery,
    setSearchQuery,
    sortBy,
    setSortBy,
    currentPage,
    setPage,
    setPageSize,
    totalElements,
    totalPages,
    pageSize,
    highlightedRoadEventId,
    statuses,
    setStatuses,
    workZoneTypes,
    setWorkZoneTypes,
    reload,
  } = useRoadEventsContext()

  // Refetch data when this component mounts (e.g. returning from edit/create)
  useEffect(() => {
    reload()
  }, [reload])

  useEffect(() => {
    if (highlightedRoadEventId) {
      cardRefs.current
        .get(highlightedRoadEventId)
        ?.scrollIntoView({ behavior: "smooth", block: "center" })
    }
  }, [highlightedRoadEventId])

  if (error && !isLoading) {
    console.error("Error loading road events:", error)
  }

  return (
    <div className="page w-full">
      <div className="p-4">
        <div className="mb-2 flex items-center justify-between">
          <h1>Road Events</h1>
        </div>
        <div className="mt-2 flex items-center">
          <SearchBox
            placeholder="Search road events..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e)}
            className="shadow"
          />
          <div className="ms-4">
            <RoadEventFilterPopover
              statuses={statuses}
              workZoneTypes={workZoneTypes}
              onFiltersChange={(filters) => {
                setStatuses(filters.statuses)
                setWorkZoneTypes(filters.workZoneTypes)
                setPage(0)
              }}
            />
          </div>
          <SortSelect<RoadEventSortOption>
            value={sortBy}
            onChange={setSortBy}
            options={[
              { value: "lastUpdated", label: "Recently Updated" },
              { value: "name", label: "Name" },
              { value: "startDate", label: "Start Date" },
              { value: "endDate", label: "End Date" },
              { value: "status", label: "Status" },
            ]}
          />
        </div>
        <TabNavigation />
      </div>
      <div className="h-full flex-1 overflow-auto p-4 pt-1">
        <Loader isLoading={isLoading} />
        {error && (
          <StateMessage
            variant="error"
            icon={PiWarningFill}
            title="Something Went Wrong!"
            message="This is awkward... Please try again later."
          />
        )}
        {!error &&
          !isLoading &&
          roadEvents.length === 0 &&
          (searchQuery || statuses.length > 0 || workZoneTypes.length > 0 ? (
            <StateMessage
              icon={GiSadCrab}
              variant="info"
              title="No Road Events Match Your Filters!"
              message="Try adjusting your search or filter criteria and try again.">
              <Button
                icon={<FaEraser />}
                onClick={() => {
                  setSearchQuery("")
                  setStatuses([])
                  setWorkZoneTypes([])
                }}
                className="mt-4">
                Clear Filters
              </Button>
            </StateMessage>
          ) : (
            <StateMessage
              icon={GiSadCrab}
              variant="info"
              title="No Road Events Found!"
              message="No smart road events are currently available.">
              {canEdit && (
                <Button
                  icon={<FaPlus />}
                  onClick={() => navigate("/road-events/new")}
                  className="mt-4">
                  Create New Road Event
                </Button>
              )}
            </StateMessage>
          ))}

        <ul className="space-y-2">
          {!isLoading &&
            roadEvents.map((roadEvent) => (
              <RoadEventCard
                key={roadEvent.id}
                ref={(card) => {
                  if (card && roadEvent.id)
                    cardRefs.current.set(roadEvent.id, card)
                }}
                roadEvent={roadEvent}
              />
            ))}
        </ul>
      </div>
      {!error && (
        <div className="sticky bottom-0 z-20 px-4 pb-3">
          <SimplePagination
            currentPage={currentPage}
            totalPages={totalPages}
            totalCount={totalElements}
            pageSize={pageSize}
            onPageChange={setPage}
            onPageSizeChange={setPageSize}
            pageSizeOptions={[10, 25, 50, 100]}
            itemLabel="road events"
          />
        </div>
      )}
    </div>
  )
}

export default RoadEventList
