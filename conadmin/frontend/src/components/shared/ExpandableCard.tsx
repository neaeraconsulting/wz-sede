import React, { useState } from "react"
import { IoChevronDown } from "react-icons/io5"

export interface ExpandableCardProps {
  summary: React.ReactNode
  actions?: React.ReactNode
  children?: React.ReactNode
  footer?: React.ReactNode
  footerClassName?: string
  className?: string
  onToggle?: (open: boolean) => void
  open?: boolean
}

const ExpandableCard: React.FC<ExpandableCardProps> = ({
  summary,
  actions,
  children,
  footer,
  className = "",
  onToggle,
  open: controlledOpen,
}) => {
  // Internal state for uncontrolled mode
  const [internalOpen, setInternalOpen] = useState(false)

  // Use controlled state if provided, otherwise use internal state
  const isControlled = controlledOpen !== undefined
  const open = isControlled ? controlledOpen : internalOpen

  const handleToggle = () => {
    const newOpen = !open
    if (isControlled) {
      onToggle?.(newOpen)
    } else {
      setInternalOpen(newOpen)
    }
  }

  return (
    <div
      className={`bg-page rounded-md shadow-lg transition-all duration-300 ease-in-out ${className}`}>
      {summary ? (
        <div
          onClick={handleToggle}
          className={`flex cursor-pointer list-none flex-col px-3 py-2 transition-all duration-300 select-none`}>
          <div className="flex flex-row-reverse flex-wrap items-center justify-between">
            <div
              className="ms-auto flex items-center gap-2"
              onClick={(e) => e.stopPropagation()}>
              {actions}
              <IoChevronDown
                onClick={handleToggle}
                className={`cursor-pointer transition-transform duration-300 ease-in-out ${
                  open ? "rotate-180" : ""
                }`}
              />
            </div>
            <div className="me-auto flex gap-2">{summary}</div>
          </div>
        </div>
      ) : null}

      <div
        className="grid transition-all duration-300 ease-in-out"
        style={{
          gridTemplateRows: open ? "1fr" : "0fr",
        }}>
        <div className="overflow-hidden">
          <div className="p-3">{children}</div>
        </div>
      </div>
      {footer}
    </div>
  )
}

export default ExpandableCard
