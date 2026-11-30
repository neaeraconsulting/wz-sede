import { createContext, useContext } from "react"
import type { ProjectGetDto as Project } from "@client-api"
import type { ProjectSortOption } from "../hooks/useProjects"

export type ProjectsContextValue = {
  projects: Project[]
  isLoading: boolean
  error: string | null
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
  searchQuery: string
  sortBy: ProjectSortOption
  setSearchQuery: (query: string) => void
  setSortBy: (sort: ProjectSortOption) => void
  setPage: (page: number) => void
  setPageSize: (size: number) => void
  districtIds: number[]
  statuses: string[]
  workZoneTypes: string[]
  setDistrictIds: (ids: number[]) => void
  setStatuses: (statuses: string[]) => void
  setWorkZoneTypes: (workZoneTypes: string[]) => void
  reload: () => void
  highlightedProjectId: Project["id"] | null
  setHighlightedProjectId: (id: Project["id"] | null) => void
  deleteProject: (id: number) => Promise<void>
}

export const ProjectsContext = createContext<ProjectsContextValue | undefined>(
  undefined
)

export function useProjectsContext(): ProjectsContextValue {
  const ctx = useContext(ProjectsContext)
  if (!ctx) {
    throw new Error(
      "useProjectsContext must be used within a <ProjectsProvider>"
    )
  }
  return ctx
}
