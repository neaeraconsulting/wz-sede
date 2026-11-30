import { JSX, useRef, useEffect } from "react"
import { useProjectsContext } from "../../context/ProjectsContext"
import ProjectCard from "./ProjectCard"
import Loader from "../shared/Loader"
import StateMessage from "../shared/StateMessage"
import { PiWarningFill } from "react-icons/pi"
import { Button } from "../shared/Button"
import { FaEraser, FaPlus } from "react-icons/fa6"
import { useNavigate } from "react-router-dom"
import { GiSadCrab } from "react-icons/gi"
import SearchBox from "../shared/SearchBox"
import SimplePagination from "../shared/SimplePagination"
import TabNavigation from "../shared/TabNavigation"
import type { ProjectSortOption } from "../../hooks/useProjects"
import { ProjectFilterPopover } from "./ProjectFilterPopover"
import { SortSelect } from "../shared/SortSelect"
import { useUser } from "../../hooks/useUser"

const ProjectList = (): JSX.Element => {
  const { canEdit } = useUser()
  const navigate = useNavigate()
  const cardRefs = useRef<Map<number, HTMLDivElement>>(new Map())

  const {
    projects,
    isLoading,
    error,
    searchQuery,
    setSearchQuery,
    sortBy,
    setSortBy,
    currentPage,
    setPage,
    setPageSize,
    totalElements,
    totalPages,
    pageSize,
    districtIds,
    setDistrictIds,
    statuses,
    setStatuses,
    workZoneTypes,
    setWorkZoneTypes,
    highlightedProjectId,
    reload,
  } = useProjectsContext()

  // Refetch data when this component mounts (e.g. returning from edit/create)
  useEffect(() => {
    reload()
  }, [reload])

  useEffect(() => {
    if (highlightedProjectId) {
      cardRefs.current
        .get(highlightedProjectId)
        ?.scrollIntoView({ behavior: "smooth", block: "center" })
    }
  }, [highlightedProjectId])

  if (error && !isLoading) {
    console.error("Error loading projects:", error)
  }

  return (
    <div className="page w-full">
      <div className="p-4">
        <div className="mb-2 flex items-center justify-between">
          <h1>All Projects</h1>
          {canEdit && (
            <Button icon={<FaPlus />} onClick={() => navigate("/projects/new")}>
              New Project
            </Button>
          )}
        </div>
        <div className="mt-2 flex items-center">
          <SearchBox
            placeholder="Search projects..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e)}
            className="shadow"
          />
          <div className="ms-4">
            <ProjectFilterPopover
              districtIds={districtIds}
              statuses={statuses}
              workZoneTypes={workZoneTypes}
              onFiltersChange={(filters) => {
                setDistrictIds(filters.districts)
                setStatuses(filters.statuses)
                setWorkZoneTypes(filters.workZoneTypes)
                setPage(0)
              }}
            />
          </div>
          <SortSelect<ProjectSortOption>
            value={sortBy}
            onChange={setSortBy}
            options={[
              { value: "lastUpdated", label: "Recently Updated" },
              { value: "name", label: "Name" },
              { value: "startDate", label: "Start Date" },
              { value: "completionDate", label: "Completion Date" },
            ]}
          />
        </div>
        <TabNavigation />
      </div>
      <div className="h-full flex-1 overflow-auto p-4 pt-1">
        <Loader isLoading={isLoading} />
        {error && (
          <StateMessage
            variant="error"
            icon={PiWarningFill}
            title="Something Went Wrong!"
            message="This is awkward... Please try again later."
          />
        )}
        {!error &&
          !isLoading &&
          projects.length === 0 &&
          // If the user has a search query or active filters, show a different message
          (searchQuery || statuses.length > 0 || workZoneTypes.length > 0 ? (
            <StateMessage
              icon={GiSadCrab}
              variant="info"
              title="No Projects Match Your Filters!"
              message="Try adjusting your search criteria and try again.">
              <Button
                icon={<FaEraser />}
                onClick={() => {
                  setSearchQuery("")
                  setStatuses([])
                  setWorkZoneTypes([])
                }}
                className="mt-4">
                Clear Filters
              </Button>
            </StateMessage>
          ) : (
            <StateMessage
              icon={GiSadCrab}
              variant="info"
              title="No Projects Found!"
              message={
                canEdit
                  ? "Yet... Create your first project to get started."
                  : "No projects are currently available."
              }>
              {canEdit && (
                <Button
                  icon={<FaPlus />}
                  onClick={() => navigate("/projects/new")}
                  className="mt-4">
                  Create New Project
                </Button>
              )}
            </StateMessage>
          ))}

        <ul className="space-y-2">
          {!isLoading &&
            projects.map((project) => (
              <ProjectCard
                key={project.id}
                ref={(card) => {
                  if (card && project.id) cardRefs.current.set(project.id, card)
                }}
                project={project}
              />
            ))}
        </ul>
      </div>
      {!error && (
        <div className="sticky bottom-0 z-20 px-4 pb-3">
          <SimplePagination
            currentPage={currentPage}
            totalPages={totalPages}
            totalCount={totalElements}
            pageSize={pageSize}
            onPageChange={setPage}
            onPageSizeChange={setPageSize}
            pageSizeOptions={[10, 25, 50, 100]}
            itemLabel="projects"
          />
        </div>
      )}
    </div>
  )
}

export default ProjectList
