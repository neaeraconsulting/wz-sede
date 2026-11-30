import React, { useState, useMemo } from "react"
import type { ProjectGetDto } from "@client-api"
import { useProjects } from "../../../hooks/useProjects"
import { ProjectSearch } from "./project/ProjectSearch"
import { ProjectDisplay } from "./project/ProjectDisplay"
import Loader from "../../shared/Loader"
import { toProjectOptions } from "../../../utils/road-sub-event/displayUtils"

interface ProjectFormProps {
  currentProject?: ProjectGetDto
  projectLoading?: boolean
  onProjectChange: (project: ProjectGetDto | null) => void
}

export const ProjectForm: React.FC<ProjectFormProps> = ({
  currentProject,
  projectLoading = false,
  onProjectChange,
}) => {
  // Local UI state
  const [searchTerm, setSearchTerm] = useState("")
  // Track user's explicit selection (null means cleared, undefined means no change yet)
  const [userSelection, setUserSelection] = useState<
    ProjectGetDto | null | undefined
  >(undefined)

  // Search for projects (only those without a road event assigned)
  const { projects: searchResults, loading } = useProjects({
    withoutRoadEvent: true,
    searchQuery: searchTerm,
    enabled: !userSelection,
  })

  // Determine which project to display:
  const displayProject = useMemo(() => {
    // User has explicitly made a choice (selected or cleared)
    if (userSelection !== undefined) return userSelection
    // Fall back to the original project from parent
    return currentProject ?? null
  }, [userSelection, currentProject])

  const projectOptions = useMemo(
    () => toProjectOptions(searchResults),
    [searchResults]
  )

  // Handlers
  const handleSearchChange = (value: string) => setSearchTerm(value)

  const handleSelectProject = (selectedProjectId: number) => {
    const project = searchResults.find((r) => r.id === selectedProjectId)
    if (!project) return

    setUserSelection(project)
    onProjectChange(project)
    setSearchTerm("")
  }

  const handleClearProject = () => {
    setUserSelection(null)
    onProjectChange(null)
    setSearchTerm("")
  }

  const showProjectDisplay = !!displayProject

  return (
    <div>
      <div className="mb-2 flex items-center justify-between">
        <h3 className="text-sm font-medium">Project</h3>
      </div>
      <div className="bg-page relative my-2 rounded-lg p-4">
        <Loader isLoading={projectLoading} />
        {!projectLoading && !showProjectDisplay && (
          <ProjectSearch
            searchTerm={searchTerm}
            onSearchTermChange={handleSearchChange}
            selectedProjectId={null}
            onSelectProject={handleSelectProject}
            options={projectOptions}
            isLoading={loading}
          />
        )}
        {!projectLoading && showProjectDisplay && displayProject && (
          <ProjectDisplay
            project={displayProject}
            onClear={handleClearProject}
          />
        )}
      </div>
    </div>
  )
}
