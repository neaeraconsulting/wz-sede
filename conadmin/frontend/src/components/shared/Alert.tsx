import { useState, forwardRef } from "react"
import { BiChevronDown, BiChevronRight } from "react-icons/bi"
import { MdError, MdInfo, MdCheckCircle } from "react-icons/md"

type AlertVariant = "error" | "info" | "success" | "danger"

interface AlertProps {
  variant: AlertVariant
  message: string
  details?: Error | string
}

const variantConfig = {
  error: {
    icon: MdError,
    container:
      "border-red-300 bg-red-50 dark:border-red-600 dark:bg-red-900/20",
    icon_color: "text-red-500 dark:text-red-400",
    title_color: "text-red-800 dark:text-red-300",
    button_color:
      "text-red-700 hover:text-red-900 dark:text-red-400 dark:hover:text-red-200",
    details_bg: "bg-red-100 dark:bg-red-800/30",
    details_text: "text-red-800 dark:text-red-300",
  },
  danger: {
    icon: MdError,
    container:
      "border-red-400 bg-red-100 dark:border-red-500 dark:bg-red-900/30",
    icon_color: "text-red-600 dark:text-red-300",
    title_color: "text-red-900 dark:text-red-200",
    button_color:
      "text-red-800 hover:text-red-950 dark:text-red-300 dark:hover:text-red-100",
    details_bg: "bg-red-200 dark:bg-red-800/40",
    details_text: "text-red-900 dark:text-red-200",
  },
  info: {
    icon: MdInfo,
    container:
      "border-blue-300 bg-blue-50 dark:border-blue-600 dark:bg-blue-900/20",
    icon_color: "text-blue-500 dark:text-blue-400",
    title_color: "text-blue-800 dark:text-blue-300",
    button_color:
      "text-blue-700 hover:text-blue-900 dark:text-blue-400 dark:hover:text-blue-200",
    details_bg: "bg-blue-100 dark:bg-blue-800/30",
    details_text: "text-blue-800 dark:text-blue-300",
  },
  success: {
    icon: MdCheckCircle,
    container:
      "border-green-300 bg-green-50 dark:border-green-600 dark:bg-green-900/20",
    icon_color: "text-green-500 dark:text-green-400",
    title_color: "text-green-800 dark:text-green-300",
    button_color:
      "text-green-700 hover:text-green-900 dark:text-green-400 dark:hover:text-green-200",
    details_bg: "bg-green-100 dark:bg-green-800/30",
    details_text: "text-green-800 dark:text-green-300",
  },
}

export const Alert = forwardRef<HTMLDivElement, AlertProps>(
  ({ variant, message, details }, ref) => {
    const [showDetails, setShowDetails] = useState(false)
    const config = variantConfig[variant]
    const IconComponent = config.icon

    const detailsText =
      details instanceof Error ? details.message : String(details)

    return (
      <div
        ref={ref}
        tabIndex={-1}
        className={`mb-4 rounded-lg border p-4 outline-none ${config.container}`}>
        <div className="flex items-start">
          <IconComponent className={`mt-0.5 h-5 w-5 ${config.icon_color}`} />
          <div className="ml-3 flex-1">
            <h3 className={`text-sm font-medium ${config.title_color}`}>
              {message}
            </h3>
            {details && (
              <div className="mt-2">
                <button
                  type="button"
                  onClick={() => setShowDetails(!showDetails)}
                  className={`flex items-center text-xs ${config.button_color}`}>
                  {showDetails ? (
                    <BiChevronDown className="mr-1 h-3 w-3" />
                  ) : (
                    <BiChevronRight className="mr-1 h-3 w-3" />
                  )}
                  Show details
                </button>
                {showDetails && (
                  <div
                    className={`mt-2 rounded p-2 text-xs ${config.details_bg} ${config.details_text}`}>
                    <pre className="font-mono break-words whitespace-pre-wrap">
                      {detailsText}
                    </pre>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      </div>
    )
  }
)

Alert.displayName = "Alert"
