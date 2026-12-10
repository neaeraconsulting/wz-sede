import { render, renderHook, RenderOptions } from "@testing-library/react"
import { ReactElement } from "react"
import { AllProviders } from "./providers"
import { ProjectContextValue } from "../../context/ProjectContext"
import { PendingRoadEventsContextValue } from "../../context/PendingRoadEventsContext"
import { RoadEventsContextValue } from "../../context/RoadEventsContext"
import { ProjectsContextValue } from "../../context/ProjectsContext"
import { RoadSubEventContextValue } from "../../context/RoadSubEventContext"
import { UserContextValue } from "../../context/UserContext"

export function renderWithProviders(
  ui: ReactElement,
  options?: Omit<RenderOptions, "wrapper"> & {
    projectCtx?: Partial<ProjectContextValue>
    projectsCtx?: Partial<ProjectsContextValue>
    roadEventsCtx?: Partial<RoadEventsContextValue>
    pendingRoadEventsCtx?: Partial<PendingRoadEventsContextValue>
    roadSubEventCtx?: Partial<RoadSubEventContextValue>
    userCtx?: Partial<UserContextValue>
    initialRoute?: string
    initialRouteState?: unknown
  }
) {
  return render(ui, {
    wrapper: ({ children }) => (
      <AllProviders
        projectCtx={options?.projectCtx}
        projectsCtx={options?.projectsCtx}
        roadEventsCtx={options?.roadEventsCtx}
        pendingRoadEventsCtx={options?.pendingRoadEventsCtx}
        roadSubEventCtx={options?.roadSubEventCtx}
        userCtx={options?.userCtx}
        initialRoute={options?.initialRoute}
        initialRouteState={options?.initialRouteState}>
        {children}
      </AllProviders>
    ),
    ...options,
  })
}

export function renderHookWithProviders<T>(
  hook: () => T,
  options?: {
    initialRoute?: string
  }
) {
  return renderHook(hook, {
    wrapper: ({ children }) => (
      <AllProviders initialRoute={options?.initialRoute}>
        {children}
      </AllProviders>
    ),
  })
}
