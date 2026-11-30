import { createContext, useContext } from "react"
import type { ProjectGetDto as Project } from "@client-api"

export type ProjectContextValue = {
  setProjectId: (id: number | undefined) => void
  project: Project | undefined
  isLoading: boolean
  error: string | null
  reload: () => void
  assignDevice: (projectId: number, deviceId: string) => Promise<void>
  removeDevice: (projectId: number, deviceId: string) => Promise<void>
}

export const ProjectContext = createContext<ProjectContextValue | undefined>(
  undefined
)

export function useProjectContext(): ProjectContextValue {
  const ctx = useContext(ProjectContext)
  if (!ctx) {
    throw new Error("useProjectContext must be used within a <ProjectProvider>")
  }
  return ctx
}
