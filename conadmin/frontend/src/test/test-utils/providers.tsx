import { ReactNode } from "react"
import { MemoryRouter } from "react-router-dom"
import { ApiProvider } from "../../providers/ApiProvider"
import {
  pendingRoadEventsContextValue,
  roadEventsContextValue,
  roadSubEventContextValue,
  projectsContextValue,
  projectContextValue,
  userContextValue,
} from "./provider-fixtures"
import {
  RoadSubEventContext,
  RoadSubEventContextValue,
} from "../../context/RoadSubEventContext"
import {
  RoadEventsContext,
  RoadEventsContextValue,
} from "../../context/RoadEventsContext"
import {
  PendingRoadEventsContext,
  PendingRoadEventsContextValue,
} from "../../context/PendingRoadEventsContext"
import {
  ProjectsContext,
  ProjectsContextValue,
} from "../../context/ProjectsContext"
import {
  ProjectContext,
  ProjectContextValue,
} from "../../context/ProjectContext"
import { UserContext, UserContextValue } from "../../context/UserContext"

interface ProvidersProps {
  children: ReactNode
  projectCtx?: Partial<ProjectContextValue>
  projectsCtx?: Partial<ProjectsContextValue>
  roadSubEventCtx?: Partial<RoadSubEventContextValue>
  roadEventsCtx?: Partial<RoadEventsContextValue>
  pendingRoadEventsCtx?: Partial<PendingRoadEventsContextValue>
  userCtx?: Partial<UserContextValue>
  initialRoute?: string
  initialRouteState?: unknown
}

export const AllProviders = ({
  children,
  projectCtx,
  projectsCtx,
  roadSubEventCtx,
  roadEventsCtx,
  pendingRoadEventsCtx,
  userCtx,
  initialRoute = "/",
  initialRouteState,
}: ProvidersProps) => {
  const initialEntries = initialRouteState
    ? [{ pathname: initialRoute, state: initialRouteState }]
    : [initialRoute]

  return (
    <ApiProvider>
      <UserContext.Provider value={{ ...userContextValue, ...userCtx }}>
        <MemoryRouter initialEntries={initialEntries}>
          <PendingRoadEventsContext.Provider
            value={{
              ...pendingRoadEventsContextValue,
              ...pendingRoadEventsCtx,
            }}>
            <RoadEventsContext.Provider
              value={{ ...roadEventsContextValue, ...roadEventsCtx }}>
              <RoadSubEventContext.Provider
                value={{ ...roadSubEventContextValue, ...roadSubEventCtx }}>
                <ProjectsContext.Provider
                  value={{ ...projectsContextValue, ...projectsCtx }}>
                  <ProjectContext.Provider
                    value={{ ...projectContextValue, ...projectCtx }}>
                    {children}
                  </ProjectContext.Provider>
                </ProjectsContext.Provider>
              </RoadSubEventContext.Provider>
            </RoadEventsContext.Provider>
          </PendingRoadEventsContext.Provider>
        </MemoryRouter>
      </UserContext.Provider>
    </ApiProvider>
  )
}
