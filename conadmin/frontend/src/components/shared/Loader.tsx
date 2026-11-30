import React from "react"

interface LoaderProps {
  isLoading: boolean
  compact?: boolean
  className?: string
  srText?: string
}

const Loader: React.FC<LoaderProps> = ({
  isLoading,
  compact = false,
  className = "",
  srText = "Loading",
}) => {
  if (!isLoading) return null
  const dotSize = compact ? "h-1 w-1" : "h-3 w-3"
  const padding = compact ? "p-0" : "p-5"
  const space = compact ? "space-x-1" : "space-x-2"

  return (
    <div
      role="status"
      aria-live="polite"
      className={`flex items-center justify-center ${padding} ${className}`}>
      <span className="sr-only">{srText}</span>
      <div className={`flex animate-pulse ${space}`}>
        <div className={`${dotSize} rounded-full bg-gray-500`} />
        <div className={`${dotSize} rounded-full bg-gray-500`} />
        <div className={`${dotSize} rounded-full bg-gray-500`} />
      </div>
    </div>
  )
}

export default Loader
