import React from "react"
import { Link } from "react-router-dom"
import { BiChevronLeft } from "react-icons/bi"
import { FaRobot } from "react-icons/fa6"
import Loader from "./Loader"
import StateMessage from "./StateMessage"
import { Button } from "./Button"

export interface ResourceViewPageProps {
  backTo: string
  backLabel: string
  title: string
  headerActions?: React.ReactNode
  isLoading: boolean
  error?: unknown
  errorTitle?: string
  errorMessage?: string
  children: React.ReactNode
}

/**
 * Generic, read-only page shell for a single resource's "view" page:
 * back link, title + header actions, loading/error handling, and a
 * sticky footer with a Back button. Each resource's view page (Project,
 * Road Event, etc.) supplies its own content and lives at its own URL.
 */
const ResourceViewPage: React.FC<ResourceViewPageProps> = ({
  backTo,
  backLabel,
  title,
  headerActions,
  isLoading,
  error,
  errorTitle = "Error loading data",
  errorMessage = "Oops, something went wrong while loading this record.",
  children,
}) => {
  return (
    <div className="page w-full">
      <div className="bg-surface sticky top-0 mt-1 p-2 pb-0">
        <Link to={backTo} className="group/link mb-4 flex items-center">
          <BiChevronLeft className="text-sm transition duration-300 group-hover/link:-translate-x-1" />
          {backLabel}
        </Link>
        <div className="me-2 mb-1 flex items-center justify-between">
          <h1>{title}</h1>
          {headerActions}
        </div>
      </div>

      <div className="flex-1 overflow-y-auto p-4 pb-0">
        <Loader isLoading={isLoading} />
        {!!error && (
          <StateMessage
            icon={FaRobot}
            variant="error"
            title={errorTitle}
            message={errorMessage}
            className="mx-2 mt-4"
          />
        )}
        {!error && !isLoading && children}
      </div>

      <div className="border-divider-color bg-surface sticky bottom-0 flex items-center justify-end border-t p-4">
        <Button
          type="button"
          variant="secondary"
          onClick={() => window.history.back()}>
          Back
        </Button>
      </div>
    </div>
  )
}

export default ResourceViewPage
