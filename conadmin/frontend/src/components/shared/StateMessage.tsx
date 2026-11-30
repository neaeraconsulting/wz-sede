import React from "react"
import { IconType } from "react-icons"

type Variant = "error" | "warning" | "info" | "empty" | "success"

interface StateMessageProps {
  variant?: Variant
  icon: IconType
  title: string
  message?: string
  children?: React.ReactNode
  className?: string
}

const colorMap: Record<Variant, string> = {
  error: "text-red-700 dark:text-red-400",
  warning: "text-yellow-700 dark:text-yellow-400",
  info: "text-sky-700 dark:text-blue-400",
  empty: "text-gray-700 dark:text-gray-400",
  success: "text-green-700 dark:text-green-400",
}

const StateMessage: React.FC<StateMessageProps> = ({
  variant = "info",
  icon: Icon,
  title,
  message,
  children,
  className = "",
}) => {
  return (
    <div
      aria-live="polite"
      className={`flex flex-col items-center justify-center p-5 ${colorMap[variant]} ${className}`}>
      <Icon className="text-7xl" />
      <h2 className="mt-4 text-center text-4xl font-bold">{title}</h2>
      {message && <p>{message}</p>}
      {children}
    </div>
  )
}

export default StateMessage
