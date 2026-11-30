import { useState, ReactNode } from "react"
import type { ProjectGetDto as Project } from "@client-api"
import {
  ProjectsContext,
  ProjectsContextValue,
} from "../context/ProjectsContext"
import { useProjects, type ProjectSortOption } from "../hooks/useProjects"

interface Props {
  children: ReactNode
}

export const ProjectsProvider = ({ children }: Props) => {
  const [searchQuery, setSearchQuery] = useState("")
  const [sortBy, setSortBy] = useState<ProjectSortOption>("lastUpdated")
  const [page, setPage] = useState(0)
  const [pageSize, setPageSize] = useState(100)
  const [districtIds, setDistrictIds] = useState<number[]>([])
  const [statuses, setStatuses] = useState<string[]>([])
  const [workZoneTypes, setWorkZoneTypes] = useState<string[]>([])
  const [highlightedProjectId, setHighlightedProjectId] = useState<
    Project["id"] | null
  >(null)

  const {
    projects,
    totalElements,
    totalPages,
    currentPage,
    pageSize: currentPageSize,
    loading,
    error,
    refetch,
    deleteProject,
  } = useProjects({
    searchQuery,
    sortBy,
    page,
    size: pageSize,
    districtIds,
    statuses,
    workZoneTypes,
  })

  const handlePageSizeChange = (size: number) => {
    setPageSize(size)
    setPage(0)
  }

  const value: ProjectsContextValue = {
    projects,
    isLoading: loading,
    error: error?.message || null,
    totalElements,
    totalPages,
    currentPage,
    pageSize: currentPageSize,
    searchQuery,
    sortBy,
    setSearchQuery,
    setSortBy,
    setPage,
    setPageSize: handlePageSizeChange,
    districtIds,
    statuses,
    workZoneTypes,
    setDistrictIds,
    setStatuses,
    setWorkZoneTypes,
    reload: refetch,
    highlightedProjectId,
    setHighlightedProjectId,
    deleteProject,
  }

  return (
    <ProjectsContext.Provider value={value}>
      {children}
    </ProjectsContext.Provider>
  )
}
