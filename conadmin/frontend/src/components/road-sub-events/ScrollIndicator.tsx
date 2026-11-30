import React from "react"
import { FiChevronUp, FiChevronDown } from "react-icons/fi"

export interface ScrollIndicatorProps {
  visible: boolean
  isTopIndicator?: boolean
}

const ScrollIndicator: React.FC<ScrollIndicatorProps> = ({
  visible,
  isTopIndicator = true,
}: ScrollIndicatorProps) => {
  const Icon = isTopIndicator ? FiChevronUp : FiChevronDown
  const positionClass = isTopIndicator
    ? "top-0 bg-gradient-to-b"
    : "bottom-0 bg-gradient-to-t"

  return (
    <div
      className={`pointer-events-none absolute right-0 left-0 z-10 flex h-8 items-center justify-center from-black/15 to-transparent transition-opacity duration-300 ${positionClass} ${visible ? "opacity-100" : "opacity-0"}`}>
      <Icon className="text-ink/60 text-lg" />
    </div>
  )
}

export default ScrollIndicator
