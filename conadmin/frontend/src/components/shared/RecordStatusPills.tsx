import React from "react"
import { Pill } from "./Pill"

interface RecordStatusPillsProps {
  isNew: boolean
  isNewToProject: boolean
  hasChanges: boolean
  showPills?: boolean
}

export const RecordStatusPills: React.FC<RecordStatusPillsProps> = ({
  isNew,
  isNewToProject,
  hasChanges,
  showPills = true,
}) => {
  if (!showPills) return null

  return (
    <div className="absolute -top-3 left-3 flex gap-1">
      {isNew && <Pill variant="success">NEW</Pill>}
      {isNewToProject && <Pill variant="info">NEW TO PROJECT</Pill>}
      {hasChanges && <Pill variant="primary">EDITED</Pill>}
    </div>
  )
}
