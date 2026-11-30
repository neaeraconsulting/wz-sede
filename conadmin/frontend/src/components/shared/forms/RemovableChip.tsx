import React from "react"
import { BiX } from "react-icons/bi"

export interface RemovableChipProps {
  label: string
  onRemove: (e: React.MouseEvent) => void
}

export const RemovableChip: React.FC<RemovableChipProps> = ({
  label,
  onRemove,
}) => {
  const handleClick = (e: React.MouseEvent) => {
    e.stopPropagation()
    e.preventDefault()
    onRemove(e)
  }

  return (
    <span
      onClick={handleClick}
      className="inline-flex cursor-pointer items-center gap-1 rounded bg-blue-100 px-1 py-0.5 text-sm text-blue-800 transition-colors hover:bg-blue-200 dark:bg-blue-900 dark:text-blue-200 dark:hover:bg-blue-800">
      {label}
      <BiX className="h-3 w-3" />
    </span>
  )
}
