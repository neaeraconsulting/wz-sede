import { JSX, useCallback, useState } from "react"
import { ProjectForm } from "./form/ProjectForm"
import { Link, useNavigate } from "react-router-dom"
import { BiChevronLeft } from "react-icons/bi"
import { useProjectsContext } from "../../context/ProjectsContext"
import { Alert } from "../shared/Alert"
import type { ProjectPutDto } from "@client-api"
import { useProject } from "../../hooks/useProject"

const ProjectCreate = (): JSX.Element => {
  const { reload } = useProjectsContext()
  const navigate = useNavigate()
  const [validationError, setValidationError] = useState<string | null>(null)

  const { create, createError } = useProject()

  const handleCreate = useCallback(
    async (data: ProjectPutDto) => {
      const result = await create(data)
      if (result.success) {
        reload()
        navigate("/projects")
      }
    },
    [create, reload, navigate]
  )

  return (
    <div className="page w-full">
      <div className="sticky top-0 mt-1 p-2 pb-0">
        <Link to="/projects" className="group/link mb-4 flex items-center">
          <BiChevronLeft className="text-sm transition duration-300 group-hover/link:-translate-x-1" />
          Back to Project List
        </Link>
        <h1 className="mb-1 text-2xl font-semibold dark:text-white">
          New Project
        </h1>
        {validationError && <Alert variant="error" message={validationError} />}
      </div>
      <div className="flex-1 overflow-y-auto p-4 pb-0">
        {createError && (
          <Alert
            variant="error"
            message="Failed to create project"
            details={createError.toString()}
          />
        )}
        <ProjectForm
          setValidationError={setValidationError}
          onSubmit={handleCreate}
        />
      </div>
    </div>
  )
}
export default ProjectCreate
