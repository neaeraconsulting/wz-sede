import React from "react"
import { FaSpaghettiMonsterFlying } from "react-icons/fa6"
import { IoMdRefresh } from "react-icons/io"
import StateMessage from "./StateMessage"
interface ErrorBoundaryProps {
  children: React.ReactNode
  fallback?: React.ReactNode
  canRefresh?: boolean
}

interface ErrorBoundaryState {
  hasError: boolean
  error?: Error
}
export default class ErrorBoundary extends React.Component<
  ErrorBoundaryProps,
  ErrorBoundaryState
> {
  static defaultProps: Partial<ErrorBoundaryProps> = {
    canRefresh: true,
  }

  state: ErrorBoundaryState = { hasError: false }

  static getDerivedStateFromError(error: Error): ErrorBoundaryState {
    return { hasError: true, error }
  }

  componentDidCatch(error: Error, info: React.ErrorInfo) {
    console.error("Uncaught error in component tree:", error, info)
  }

  render() {
    const { canRefresh, children, fallback } = this.props

    if (this.state.hasError) {
      return (
        fallback ?? (
          <StateMessage
            variant="error"
            icon={FaSpaghettiMonsterFlying}
            title="Something went wrong!"
            message={`Please try again ${canRefresh ? "" : "later "}or contact your administrator if the issue persists.`}
            className="mt-10">
            {canRefresh && (
              <button
                className="mt-4 flex cursor-pointer items-center gap-1 rounded border border-black px-3 py-2 font-semibold text-neutral-700 transition-colors duration-300 hover:border-transparent hover:bg-neutral-700 hover:text-white hover:shadow-lg dark:border-neutral-500 dark:text-neutral-300 dark:hover:bg-neutral-600 dark:hover:text-white dark:hover:shadow-neutral-600/15"
                onClick={() => window.location.reload()}>
                <IoMdRefresh className="text-2xl" />
                Refresh Page
              </button>
            )}
          </StateMessage>
        )
      )
    }

    return children
  }
}
