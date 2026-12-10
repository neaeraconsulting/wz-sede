import React from "react"
import type { LiveMapPropertiesDTO } from "@client-api"
import { RxDividerVertical } from "react-icons/rx"
import { FiExternalLink } from "react-icons/fi"
import { Pill } from "../shared/Pill"

const fmtDate = (value?: string | Date) => {
  if (!value) return null
  const date = value instanceof Date ? value : new Date(value)
  return Number.isNaN(date.getTime()) ? null : date.toLocaleString()
}

const laneSummary = (properties: LiveMapPropertiesDTO) => {
  const lanes = properties.lanes ?? []
  if (lanes.length === 0) return null
  const closed = lanes.filter((lane) =>
    lane.laneStatus?.toLowerCase().includes("closed")
  ).length
  if (closed === 0)
    return `${lanes.length} lane${lanes.length === 1 ? "" : "s"} open`
  return `${closed} of ${lanes.length} lane${lanes.length === 1 ? "" : "s"} closed`
}

/** Compact, glanceable info shown under the title on the closed card. */
export const LiveMapEventSummary: React.FC<{
  properties: LiveMapPropertiesDTO
}> = ({ properties }) => {
  const lanes = laneSummary(properties)
  const start = fmtDate(properties.startDate)
  const end = fmtDate(properties.completionDate)

  return (
    <div className="text-ink body2 mt-1 flex flex-wrap items-center gap-1">
      {properties.areWorkersPresent && (
        <Pill variant="warning">Workers present</Pill>
      )}
      <span>{properties.delayCodeDescription}</span>
      {lanes && (
        <>
          <RxDividerVertical className="text-divider-color my-auto text-lg" />
          <span>{lanes}</span>
        </>
      )}
      {properties.reducedSpeedLimitMph != null && (
        <>
          <RxDividerVertical className="text-divider-color my-auto text-lg" />
          <span>{properties.reducedSpeedLimitMph} mph zone</span>
        </>
      )}
      {(start || end) && (
        <>
          <RxDividerVertical className="text-divider-color my-auto text-lg" />
          <span>
            {start ?? "TBD"} – {end ?? "TBD"}
          </span>
        </>
      )}
    </div>
  )
}

/** Full, structured view shown when the card is expanded. */
export const LiveMapEventDetails: React.FC<{
  properties: LiveMapPropertiesDTO
}> = ({ properties }) => {
  const { contact, contractor, lanes = [] } = properties
  const contactName = [contact?.firstName, contact?.lastName]
    .filter(Boolean)
    .join(" ")

  return (
    <div className="space-y-3 text-sm">
      <p>{properties.workDescription || "No work description available"}</p>

      <div className="grid grid-cols-2 gap-x-4 gap-y-1">
        <span className="text-muted-ink">Roads</span>
        <span>{properties.roads?.join(", ") || "—"}</span>
        <span className="text-muted-ink">Towns</span>
        <span>{properties.towns.join(", ") || "—"}</span>
        <span className="text-muted-ink">Start</span>
        <span>{fmtDate(properties.startDate) ?? "Not scheduled"}</span>
        <span className="text-muted-ink">Completion</span>
        <span>{fmtDate(properties.completionDate) ?? "Not scheduled"}</span>
        <span className="text-muted-ink">Last updated</span>
        <span>{fmtDate(properties.lastUpdated) ?? "Unknown"}</span>
        {properties.vehicleImpact && (
          <>
            <span className="text-muted-ink">Vehicle impact</span>
            <span>{properties.vehicleImpact}</span>
          </>
        )}
      </div>

      {lanes.length > 0 && (
        <div>
          <h5 className="text-muted-ink mb-1 text-xs">LANES</h5>
          <div className="flex flex-wrap gap-1">
            {lanes.map((lane, index) => (
              <Pill
                key={index}
                variant={
                  lane.laneStatus?.toLowerCase().includes("closed")
                    ? "danger"
                    : "success"
                }>
                {lane.laneType}: {lane.laneStatus}
              </Pill>
            ))}
          </div>
        </div>
      )}

      {(contact || contractor) && (
        <div className="grid grid-cols-2 gap-x-4 gap-y-1">
          {contact && (
            <>
              <span className="text-muted-ink">Engineer</span>
              <span>{contactName || "—"}</span>
            </>
          )}
          {contact?.phone && (
            <>
              <span className="text-muted-ink">Phone</span>
              <span>{contact.phone}</span>
            </>
          )}
          {contractor && (
            <>
              <span className="text-muted-ink">Contractor</span>
              <span>{contractor.name}</span>
            </>
          )}
        </div>
      )}

      {properties.hyperlink && (
        <a
          href={properties.hyperlink}
          target="_blank"
          rel="noopener noreferrer"
          className="inline-flex items-center gap-1 hover:underline">
          More project info <FiExternalLink />
        </a>
      )}
    </div>
  )
}
