import React from "react"
import { ComboBox } from "../../../shared/forms/combo-box/ComboBox"
import type { ComboBoxOption } from "../../../shared/forms/combo-box/types"

interface ProjectSearchProps {
  searchTerm: string
  onSearchTermChange: (value: string) => void
  selectedProjectId: number | null
  onSelectProject: (projectId: number) => void
  options: ComboBoxOption<number>[]
  isLoading: boolean
}

export const ProjectSearch: React.FC<ProjectSearchProps> = ({
  searchTerm,
  onSearchTermChange,
  selectedProjectId,
  onSelectProject,
  options,
  isLoading,
}) => {
  return (
    <div>
      <ComboBox
        id="project-search"
        labelText="Search Projects"
        placeholder="Search projects by name or number..."
        inputValue={searchTerm}
        onInputValueChange={onSearchTermChange}
        value={selectedProjectId}
        onSelect={onSelectProject}
        options={options}
        isLoading={isLoading}
        loadingText="Searching projects..."
        noResultsText="No projects found"
        background="page"
      />
    </div>
  )
}
