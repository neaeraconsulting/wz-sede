import React from "react"
import type { ConstructionItemDTO, DelayCodeDTO } from "@client-api"
import { RxDividerVertical } from "react-icons/rx"
import { Pill } from "../shared/Pill"

const fmtDate = (value?: string) => {
  if (!value) return null
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? null : date.toLocaleString()
}

const statusPill = (item: ConstructionItemDTO) => {
  if (item.sectionDisabled) return <Pill variant="info">Disabled</Pill>
  const now = new Date()
  const completion = item.completionDate ? new Date(item.completionDate) : null
  const start = item.startDate ? new Date(item.startDate) : null
  if (completion && completion < now)
    return <Pill variant="info">Completed</Pill>
  if (start && start > now) return <Pill variant="primary">Scheduled</Pill>
  return <Pill variant="success">Active</Pill>
}

/** Compact, glanceable info shown under the title on the closed card. */
export const ConstructionEventSummary: React.FC<{
  item: ConstructionItemDTO
  delayCodes: Record<string, DelayCodeDTO>
}> = ({ item, delayCodes }) => {
  const delayLabels = item.delays
    .map((code) => delayCodes[String(code)]?.shortDesc)
    .filter(Boolean)
  const start = fmtDate(item.startDate)
  const end = fmtDate(item.completionDate)

  return (
    <div className="text-ink body2 mt-1 flex flex-wrap items-center gap-1">
      {statusPill(item)}
      {delayLabels.length > 0 && (
        <>
          <RxDividerVertical className="text-divider-color my-auto text-lg" />
          <span>{delayLabels.join(", ")}</span>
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
export const ConstructionEventDetails: React.FC<{
  item: ConstructionItemDTO
  delayCodes: Record<string, DelayCodeDTO>
  surfaceCodeDescriptions: Record<string, string>
}> = ({ item, delayCodes, surfaceCodeDescriptions }) => (
  <div className="space-y-3 text-sm">
    <p>{item.description || "No description available"}</p>

    <div className="grid grid-cols-2 gap-x-4 gap-y-1">
      <span className="text-muted-ink">Highways</span>
      <span>{item.highways.join(", ") || "—"}</span>
      <span className="text-muted-ink">Mileposts</span>
      <span>
        {item.fromMilepost} – {item.toMilepost}
      </span>
      <span className="text-muted-ink">Start</span>
      <span>{fmtDate(item.startDate) ?? "Not scheduled"}</span>
      <span className="text-muted-ink">Completion</span>
      <span>{fmtDate(item.completionDate) ?? "Not scheduled"}</span>
      <span className="text-muted-ink">Include?</span>
      <span>{item.include === false ? "No" : "Yes"}</span>
    </div>

    {item.delays.length > 0 && (
      <div className="flex flex-wrap gap-1">
        {item.delays.map((code) => (
          <Pill key={code} variant="warning">
            {delayCodes[String(code)]?.description ??
              delayCodes[String(code)]?.shortDesc ??
              `Code ${code}`}
          </Pill>
        ))}
      </div>
    )}

    {item.surface && item.surface.length > 0 && (
      <p className="text-muted-ink">
        Surface:{" "}
        <span className="text-ink">
          {item.surface
            .map((code) => surfaceCodeDescriptions[code] ?? code)
            .join(", ")}
        </span>
      </p>
    )}
  </div>
)
