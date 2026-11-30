import React, { useMemo } from "react"
import { RoadEventGetDto } from "@client-api"
import { roadSubEventGetDtoToPutDto } from "../../utils/mappers"
import { RoadSubEventSummary } from "../road-sub-events/shared/RoadSubEventSummary"
import { DevicesFormSection } from "../field-devices/DevicesFormSection"
import DetailField from "../shared/DetailField"
import { enumToTitleCase, formatTownsText } from "../../utils/textFormatting"
import RoadSubEventFormLayers from "../mapping/RoadSubEventFormLayers"
import FieldDevicesLayers from "../mapping/FieldDevicesLayers"

const DAYS_OF_WEEK = [
  { key: "sunday", label: "Sunday" },
  { key: "monday", label: "Monday" },
  { key: "tuesday", label: "Tuesday" },
  { key: "wednesday", label: "Wednesday" },
  { key: "thursday", label: "Thursday" },
  { key: "friday", label: "Friday" },
  { key: "saturday", label: "Saturday" },
] as const

const laneTypeLabel = (laneType: string) =>
  enumToTitleCase(laneType).replace("Lane Type ", "")

const laneStatusLabel = (laneStatus: string) =>
  enumToTitleCase(laneStatus).replace("Lane Status ", "")

interface RoadEventReadOnlyDetailsProps {
  roadEvent: RoadEventGetDto
  showDevices?: boolean
  /** Show fields that the project form represents at the project level. */
  showProjectManagedFields?: boolean
}

/**
 * Read-only presentation of a road event's full details: schedule, work
 * zone info, type of work, sub events (including delay and lane info), and
 * assigned field devices. Shared between ProjectView and RoadEventView so
 * neither has to reuse the interactive (and much more complex) form tree
 * just to display data.
 */
export const RoadEventReadOnlyDetails: React.FC<
  RoadEventReadOnlyDetailsProps
> = ({ roadEvent, showDevices = true, showProjectManagedFields = true }) => {
  const workTypes = roadEvent.workTypes ?? []
  const recurrence = roadEvent.roadEventRecurrence
  const activeDays = recurrence
    ? DAYS_OF_WEEK.filter((day) => recurrence[day.key]).map((day) => day.label)
    : []

  const subEvents = useMemo(
    () => roadEvent.roadSubEvents ?? [],
    [roadEvent.roadSubEvents]
  )
  const mappedSubEvents = useMemo(
    () => subEvents.map(roadSubEventGetDtoToPutDto),
    [subEvents]
  )

  return (
    <div className="flex flex-col gap-4">
      <RoadSubEventFormLayers subEvents={mappedSubEvents} />
      {showDevices && (
        <FieldDevicesLayers
          devices={roadEvent.devices ?? []}
          highlightedDeviceId={null}
          setHighlightedDeviceId={() => {}}
        />
      )}
      <div className="grid grid-cols-1 gap-3 md:grid-cols-2">
        {showProjectManagedFields && (
          <>
            <DetailField label="Start Date" inline>
              {roadEvent.startDate?.toLocaleString()}
            </DetailField>
            <DetailField label="End Date" inline>
              {roadEvent.endDate?.toLocaleString()}
            </DetailField>
            <DetailField label="Status" inline>
              {enumToTitleCase(roadEvent.status)}
            </DetailField>
          </>
        )}
        <DetailField label="Work Zone Type" inline>
          {enumToTitleCase(roadEvent.workZoneType)}
        </DetailField>
        <DetailField label="Towns" className="md:col-span-2">
          {formatTownsText(roadEvent.towns ?? [])}
        </DetailField>
        {showProjectManagedFields && (
          <DetailField label="Description" className="md:col-span-2">
            {roadEvent.description}
          </DetailField>
        )}
      </div>

      <div>
        <h3 className="mb-2 text-sm font-medium">Type of Work</h3>
        {workTypes.length > 0 ? (
          <ul className="space-y-1">
            {workTypes.map((workType, idx) => (
              <li key={idx} className="text-sm">
                {enumToTitleCase(workType.code ?? null)}
                {workType.architecturalChange && (
                  <span className="text-muted-foreground italic">
                    {" "}
                    (Architectural Change)
                  </span>
                )}
              </li>
            ))}
          </ul>
        ) : (
          <p className="text-muted-foreground text-sm">
            No type of work specified.
          </p>
        )}
      </div>

      <div>
        <h3 className="mb-2 text-sm font-medium">Schedule</h3>
        {recurrence ? (
          <div className="grid grid-cols-1 gap-3 md:grid-cols-2">
            <DetailField label="Recurrence Start Date" inline>
              {recurrence.startDate?.toLocaleDateString()}
            </DetailField>
            <DetailField label="Recurrence End Date" inline>
              {recurrence.endDate?.toLocaleDateString()}
            </DetailField>
            <DetailField label="Start Time" inline>
              {recurrence.startTime}
            </DetailField>
            <DetailField label="End Time" inline>
              {recurrence.endTime}
            </DetailField>
            <DetailField label="Days of Week" className="md:col-span-2">
              {activeDays.length > 0 ? activeDays.join(", ") : undefined}
            </DetailField>
          </div>
        ) : (
          <p className="text-muted-foreground text-sm">
            No recurring schedule.
          </p>
        )}
      </div>

      <div>
        <h3 className="mb-2 text-sm font-medium">Road Sub Events</h3>
        {subEvents.length > 0 ? (
          <ul className="space-y-2">
            {subEvents.map((subEvent, idx) => {
              const delay = subEvent.delayCode
              const lanes = subEvent.baseLayer?.lanes ?? []

              return (
                <li key={subEvent.id} className="bg-page rounded-lg p-2">
                  <RoadSubEventSummary subEvent={mappedSubEvents[idx]} />
                  {(delay || subEvent.baseLayer) && (
                    <div className="mt-2 flex flex-wrap gap-x-4 gap-y-1">
                      <DetailField label="Delay" inline>
                        {delay?.shortDesc ?? delay?.description}
                      </DetailField>
                      {subEvent.baseLayer && (
                        <DetailField label="Lanes" inline>
                          {lanes.length > 0
                            ? lanes
                                .map(
                                  (lane) =>
                                    `${laneTypeLabel(lane.laneType)} (${laneStatusLabel(lane.laneStatus)})`
                                )
                                .join(", ")
                            : undefined}
                        </DetailField>
                      )}
                    </div>
                  )}
                </li>
              )
            })}
          </ul>
        ) : (
          <p className="text-muted-foreground text-sm">No road sub events.</p>
        )}
      </div>

      {showDevices && <DevicesFormSection devices={roadEvent.devices ?? []} />}
    </div>
  )
}
