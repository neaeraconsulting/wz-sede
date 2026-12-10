import { useCallback, useMemo, useState } from "react"
import { useRemoteData } from "./useRemoteData"
import type { ProjectPutDto } from "@client-api"
import { projectGetDtoToPutDto } from "../utils/mappers"
import { useApi } from "./useApi"

interface UseProjectOptions {
  projectId?: number
}

export const useProject = (options?: UseProjectOptions) => {
  const { projectId } = options || {}
  const { projectApi } = useApi()

  // Fetch project data if projectId is provided
  const projectFetcher = useCallback(
    async (signal: AbortSignal) => {
      if (!projectId) throw new Error("No project ID provided")
      return projectApi.getProjectById({ id: projectId }, { signal })
    },
    [projectApi, projectId]
  )

  const {
    data: projectData,
    loading: isLoading,
    error: loadError,
  } = useRemoteData(projectFetcher, { enabled: !!projectId })

  const project = useMemo(
    () => (projectData ? projectGetDtoToPutDto(projectData) : undefined),
    [projectData]
  )

  // Create project state
  const [createError, setCreateError] = useState<Error | null>(null)
  const [isCreating, setIsCreating] = useState(false)

  // Update project state
  const [updateError, setUpdateError] = useState<Error | null>(null)
  const [isUpdating, setIsUpdating] = useState(false)

  const create = useCallback(
    async (data: ProjectPutDto) => {
      setCreateError(null)
      setIsCreating(true)

      try {
        await projectApi.addProject({ projectPutDto: data })
        return { success: true }
      } catch (e) {
        const error = e instanceof Error ? e : new Error("Unknown error")
        setCreateError(error)
        return { success: false, error }
      } finally {
        setIsCreating(false)
      }
    },
    [projectApi]
  )

  const update = useCallback(
    async (data: ProjectPutDto) => {
      if (!projectId) {
        const error = new Error("No project ID provided for update")
        setUpdateError(error)
        return { success: false, error }
      }

      setUpdateError(null)
      setIsUpdating(true)

      try {
        await projectApi.updateProject({
          projectPutDto: { ...data, id: projectId },
        })
        return { success: true }
      } catch (e) {
        const error = e instanceof Error ? e : new Error("Unknown error")
        setUpdateError(error)
        return { success: false, error }
      } finally {
        setIsUpdating(false)
      }
    },
    [projectApi, projectId]
  )

  return {
    // Fetched project data
    project,
    projectData, // Raw ProjectGetDto for display purposes
    isLoading,
    error: loadError,

    // Create operations
    create,
    createError,
    isCreating,

    // Update operations
    update,
    updateError,
    isUpdating,
  }
}
