import React, { useState } from "react"
import { createPortal } from "react-dom"
import { RoadSubEventPutDto } from "@client-api"
import { PendingRoadSubEventCard } from "./PendingRoadSubEventCard"
import { PiPlus } from "react-icons/pi"
import { Button } from "../../shared/Button"
import { SubEventDecision } from "../../../utils/road-sub-event/types"
import RoadSubEventFormLayers from "../../mapping/RoadSubEventFormLayers"
import { type RouteDefaults } from "../../../utils/road-sub-event/formUtils"

export interface PendingRoadSubEventsListProps {
  subEvents: RoadSubEventPutDto[]
  subEventStatuses: Map<string, SubEventDecision>
  onDecision: (
    subEventKey: string,
    decision: SubEventDecision,
    updatedData?: RoadSubEventPutDto
  ) => void
  onAddNew: (routeDefaults?: RouteDefaults) => void
  invalidSubEventKeys?: Set<string>
}

export const PendingRoadSubEventsList: React.FC<
  PendingRoadSubEventsListProps
> = ({
  subEvents,
  subEventStatuses,
  onDecision,
  onAddNew,
  invalidSubEventKeys,
}) => {
  // Find the map container
  const mapContainer = document.querySelector(".esri-view")?.parentElement
  const [openCardKey, setOpenCardKey] = useState<string | null>(null)

  const lastSubEvent = subEvents[subEvents.length - 1]
  const lastRouteDefaults: RouteDefaults | undefined = lastSubEvent?.route
    ? {
        route: lastSubEvent.route,
        commonRouteNames: lastSubEvent.commonRouteNames ?? [],
        milePostStart: lastSubEvent.milePostStart,
        milePostEnd: lastSubEvent.milePostEnd,
      }
    : undefined

  const handleCardToggle = (open: boolean, subEventKey: string) => {
    setOpenCardKey(open ? subEventKey : null)
  }

  // Hide form layers when editing a card (route search layers will be shown instead)
  const isEditing = openCardKey !== null

  return (
    <>
      <RoadSubEventFormLayers subEvents={subEvents} hidden={isEditing} />
      {mapContainer &&
        createPortal(
          <div className="absolute top-0 z-10 flex max-h-[calc(100vh-8rem)] w-full flex-col overflow-hidden p-4">
            {subEvents.map((subEvent, index) => {
              const subEventKey = subEvent.id
                ? String(subEvent.id)
                : `index-${index}`
              const isOpen = openCardKey === subEventKey
              const shouldHide = openCardKey !== null && !isOpen

              return (
                <div
                  key={subEventKey}
                  className={`rse-card-wrapper ${shouldHide ? "rse-card-hidden" : "rse-card-visible"}`}>
                  <PendingRoadSubEventCard
                    subEvent={subEvent}
                    subEventKey={subEventKey}
                    status={
                      subEventStatuses.get(subEventKey) || SubEventDecision.None
                    }
                    onDecision={onDecision}
                    onCardToggle={handleCardToggle}
                    isInvalid={invalidSubEventKeys?.has(subEventKey) ?? false}
                  />
                </div>
              )
            })}
            <div
              className={`rse-card-wrapper ${openCardKey !== null ? "rse-card-hidden" : "rse-card-visible"}`}>
              <Button onClick={() => onAddNew(lastRouteDefaults)}>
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
