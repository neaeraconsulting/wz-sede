import React from "react"

export type PillVariant =
  | "success"
  | "primary"
  | "danger"
  | "info"
  | "warning"
  | "new"
  | "change"

export interface PillProps {
  variant: PillVariant
  children: React.ReactNode
  className?: string
}

const variantStyles: Record<PillVariant, string> = {
  success: "bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200",
  primary: "bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200",
  danger: "bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-200",
  warning:
    "bg-orange-100 text-orange-800 dark:bg-orange-900 dark:text-orange-200",
  info: "bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-200 border border-gray-400",
  new: "bg-orange-surface text-orange-content font-bold",
  change: "bg-blue-surface text-blue-content font-bold",
}

export const Pill: React.FC<PillProps> = ({
  variant,
  children,
  className = "",
}) => {
  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium shadow-xl ${variantStyles[variant]} ${className}`}>
      {children}
    </span>
  )
}
