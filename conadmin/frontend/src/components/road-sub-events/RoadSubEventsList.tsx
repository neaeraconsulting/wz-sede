import { useState, useRef, useEffect } from "react"
import { createPortal } from "react-dom"
import RoadSubEventCard from "./RoadSubEventCard"
import { Button } from "../shared/Button"
import { RoadSubEventPutDto as RoadSubEventFormData } from "@client-api"
import { PiPlus } from "react-icons/pi"
import { SubEventFormStatus } from "../../utils/road-sub-event/types"
import {
  getSubEventFormId,
  type RouteDefaults,
} from "../../utils/road-sub-event/formUtils"
import ScrollIndicator from "./ScrollIndicator"
import RoadSubEventFormLayers from "../mapping/RoadSubEventFormLayers"

const SCROLL_THRESHOLD = 10

export interface RoadSubEventsListProps {
  subEvents: RoadSubEventFormData[]
  subEventStatuses: Map<string, SubEventFormStatus>
  onChange: (
    subEventKey: string,
    status: SubEventFormStatus,
    updatedData?: RoadSubEventFormData
  ) => void
  onAddNew: (routeDefaults?: RouteDefaults) => void
  invalidSubEventKeys?: Set<string>
}

const RoadSubEventsList: React.FC<RoadSubEventsListProps> = ({
  subEvents,
  subEventStatuses,
  onChange,
  onAddNew,
  invalidSubEventKeys = new Set(),
}: RoadSubEventsListProps) => {
  const mapContainer = document.querySelector(".esri-view")?.parentElement
  const scrollContainerRef = useRef<HTMLDivElement>(null)
  const prevSubEventsLengthRef = useRef(subEvents.length)

  const [openCardKey, setOpenCardKey] = useState<string | null>(null)
  const [showTopShadow, setShowTopShadow] = useState(false)
  const [showBottomShadow, setShowBottomShadow] = useState(false)

  const hasOpenCard = openCardKey !== null
  const lastSubEvent = subEvents[subEvents.length - 1]
  const lastRouteDefaults: RouteDefaults | undefined = lastSubEvent?.route
    ? {
        route: lastSubEvent.route,
        commonRouteNames: lastSubEvent.commonRouteNames ?? [],
        milePostStart: lastSubEvent.milePostStart,
        milePostEnd: lastSubEvent.milePostEnd,
      }
    : undefined

  const updateShadowVisibility = () => {
    const container = scrollContainerRef.current
    if (!container) return

    const { scrollTop, scrollHeight, clientHeight } = container
    setShowTopShadow(scrollTop > SCROLL_THRESHOLD)
    setShowBottomShadow(
      scrollTop < scrollHeight - clientHeight - SCROLL_THRESHOLD
    )
  }

  const scrollToBottom = () => {
    scrollContainerRef.current?.scrollTo({
      top: scrollContainerRef.current.scrollHeight,
      behavior: "smooth",
    })
  }

  const handleCardToggle = (open: boolean, subEventKey: string) => {
    setOpenCardKey(open ? subEventKey : null)
  }

  const handleMapSelect = (subEventKey: string) => {
    setOpenCardKey(subEventKey)
  }

  const handleSave = (eventKey: string, updatedData: RoadSubEventFormData) => {
    onChange(eventKey, SubEventFormStatus.edited, updatedData)
  }

  useEffect(() => {
    updateShadowVisibility()
  }, [subEvents])

  useEffect(() => {
    if (subEvents.length > prevSubEventsLengthRef.current) {
      scrollToBottom()
    }
    prevSubEventsLengthRef.current = subEvents.length
  }, [subEvents.length])

  if (!mapContainer) return null

  return (
    <>
      <RoadSubEventFormLayers
        subEvents={subEvents}
        hidden={hasOpenCard}
        onSelect={handleMapSelect}
      />
      {createPortal(
        <div className="absolute top-0 left-0 z-10 w-full">
          <div className="relative">
            <ScrollIndicator visible={showTopShadow && !hasOpenCard} />

            <div
              ref={scrollContainerRef}
              onScroll={updateShadowVisibility}
              className={`overflow-y-auto p-2 transition-all delay-300 duration-150 ${
                hasOpenCard
                  ? "max-h-[calc(60vh-theme(spacing.24))]"
                  : "max-h-[calc(400px-theme(spacing.20))]"
              }`}
              style={{ scrollBehavior: "smooth" }}>
              {subEvents?.map((event, index) => {
                const eventKey = getSubEventFormId(event, index)
                const isOpen = openCardKey === eventKey
                const shouldHide = hasOpenCard && !isOpen
                const isInvalid = invalidSubEventKeys.has(eventKey)

                return (
                  <div
                    key={eventKey}
                    className={`rse-card-wrapper ${shouldHide ? "rse-card-hidden" : "rse-card-visible"}`}>
                    <RoadSubEventCard
                      subEvent={event}
                      subEventKey={eventKey}
                      onDelete={() =>
                        onChange(eventKey, SubEventFormStatus.deleted)
                      }
                      onSave={(updatedData) =>
                        handleSave(eventKey, updatedData)
                      }
                      onUndo={() =>
                        onChange(eventKey, SubEventFormStatus.unchanged)
                      }
                      status={
                        subEventStatuses.get(eventKey) ||
                        SubEventFormStatus.unchanged
                      }
                      onCardToggle={handleCardToggle}
                      isOpen={isOpen}
                      isInvalid={isInvalid}
                    />
                  </div>
                )
              })}
            </div>

            <ScrollIndicator
              visible={showBottomShadow && !hasOpenCard}
              isTopIndicator={false}
            />
          </div>

          <div className={hasOpenCard ? "hidden" : "mx-4 mt-2"}>
            <Button onClick={() => onAddNew(lastRouteDefaults)} className="p-1">
              <PiPlus className="mr-1" />
              Add New Event
            </Button>
          </div>
        </div>,
        mapContainer
      )}
    </>
  )
}

export default RoadSubEventsList
