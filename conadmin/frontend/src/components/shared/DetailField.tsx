import React from "react"

export interface DetailFieldProps {
  label: string
  children?: React.ReactNode
  emptyText?: string
  className?: string
  /** Render label and value on the same line, for short values. */
  inline?: boolean
}

/**
 * Generic read-only label/value pair, styled to match the app's existing
 * summary conventions (see ReportSummaryContent, ProjectCard TMC Notes).
 * Used by view pages to display resource data without an editable form.
 */
const DetailField: React.FC<DetailFieldProps> = ({
  label,
  children,
  emptyText = "—",
  className = "",
  inline = false,
}) => {
  const isEmpty =
    children === undefined ||
    children === null ||
    children === "" ||
    (Array.isArray(children) && children.length === 0)

  const value = isEmpty ? emptyText : children

  if (inline) {
    return (
      <div className={`flex flex-wrap items-baseline gap-1 ${className}`}>
        <span className="text-xs italic">{label}:</span>
        <span className="text-sm font-semibold">{value}</span>
      </div>
    )
  }

  return (
    <div className={className}>
      <p className="text-xs italic">{label}:</p>
      <p className="font-semibold">{value}</p>
    </div>
  )
}

export default DetailField
