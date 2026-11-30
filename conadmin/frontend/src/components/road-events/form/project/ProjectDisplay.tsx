import React from "react"
import { Link } from "react-router-dom"
import { Button } from "../../../shared/Button"
import type { ProjectGetDto } from "@client-api"
import { FiExternalLink } from "react-icons/fi"

interface ProjectDisplayProps {
  project: ProjectGetDto
  onClear: () => void
}

export const ProjectDisplay: React.FC<ProjectDisplayProps> = ({
  project,
  onClear,
}) => {
  return (
    <div className="flex items-center justify-between">
      <div>
        <Link
          to={`/projects/${project.id}/edit`}
          target="_blank"
          rel="noopener noreferrer"
          className="inline-flex items-center gap-1.5 text-sm font-medium hover:underline"
          title="Open project in new tab">
          {project.name}
          <FiExternalLink className="h-3.5 w-3.5" />
        </Link>
        {project.number && (
          <p className="text-muted-ink mt-1 text-xs">
            Project Number: {project.number}
          </p>
        )}
        {project.description && (
          <p className="text-muted-ink mt-1 text-xs">{project.description}</p>
        )}
      </div>

      <Button type="button" variant="primary" size="md" onClick={onClear}>
        Remove
      </Button>
    </div>
  )
}
