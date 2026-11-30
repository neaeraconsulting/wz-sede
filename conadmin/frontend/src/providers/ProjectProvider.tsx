import { useState, ReactNode, useMemo, useCallback, useEffect } from "react"
import type { ProjectGetDto as Project } from "@client-api"
import { ProjectContext, ProjectContextValue } from "../context/ProjectContext"
import { useApi } from "../hooks/useApi"

interface Props {
  children: ReactNode
}

export const ProjectProvider = ({ children }: Props) => {
  const { projectApi, fieldDeviceApi } = useApi()
  const [projectId, setProjectId] = useState<number>()
  const [project, setProject] = useState<Project>()
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadProject = useCallback(() => {
    setIsLoading(true)
    setError(null)

    if (!projectId) {
      setIsLoading(false)
      return
    }

    projectApi
      .getProjectById({ id: projectId })
      .then((project) => setProject(project))
      .catch((err) => {
        console.error("Error loading project:", err)
        setError(err.message ?? "Failed to load project")
        setProject(undefined)
        return
      })
      .finally(() => setIsLoading(false))
  }, [projectApi, projectId])

  const assignDevice = useCallback(
    async (projectId: number, deviceId: string) => {
      await fieldDeviceApi.assignDeviceToProject({ deviceId, projectId })
    },
    [fieldDeviceApi]
  )

  const removeDevice = useCallback(
    async (projectId: number, deviceId: string) => {
      await fieldDeviceApi.unassignDeviceFromProject({ deviceId, projectId })
    },
    [fieldDeviceApi]
  )

  useEffect(() => {
    loadProject()
  }, [loadProject])

  const contextValue = useMemo<ProjectContextValue>(
    () => ({
      projectId,
      setProjectId,
      project,
      isLoading,
      error,
      reload: loadProject,
      assignDevice,
      removeDevice,
    }),
    [
      projectId,
      project,
      isLoading,
      error,
      loadProject,
      assignDevice,
      removeDevice,
    ]
  )

  return (
    <ProjectContext.Provider value={contextValue}>
      {children}
    </ProjectContext.Provider>
  )
}
