import { AppRole } from "@client-api"
import { makeProject, makeContact, makeRoadEvent } from "../fixtures"
import { ProjectContextValue } from "../../context/ProjectContext"
import { ProjectsContextValue } from "../../context/ProjectsContext"
import { RoadSubEventContextValue } from "../../context/RoadSubEventContext"
import { PendingRoadEventsContextValue } from "../../context/PendingRoadEventsContext"
import { RoadEventsContextValue } from "../../context/RoadEventsContext"
import { UserContextValue } from "../../context/UserContext"

// Mock context values for testing purposes

export const userContextValue: UserContextValue = {
  isLoading: false,
  isAuthenticated: true,
  displayName: "Editor User",
  loginUrl: null,
  roles: [AppRole.Editor],
  hasRole: (role) => role === AppRole.Editor,
  canEdit: true,
  isSigningOut: false,
  signOut: async () => {},
}

export const projectsContextValue: ProjectsContextValue = {
  projects: [],
  isLoading: false,
  error: null,
  reload: () => {},
  totalElements: 0,
  totalPages: 0,
  currentPage: 0,
  pageSize: 0,
  searchQuery: "",
  sortBy: "name",
  setSearchQuery: () => {},
  setSortBy: () => {},
  setPage: () => {},
  setPageSize: () => {},
  districtIds: [],
  statuses: [],
  workZoneTypes: [],
  setDistrictIds: () => {},
  setStatuses: () => {},
  setWorkZoneTypes: () => {},
  highlightedProjectId: null,
  setHighlightedProjectId: () => {},
  deleteProject: async () => {},
}

export const projectContextValue: ProjectContextValue = {
  project: makeProject({
    contacts: [
      makeContact(),
      makeContact({
        id: 2,
        contact: {
          id: 2,
          firstName: "Y",
          lastName: "Y",
          email: "y@y",
          phone: "456",
        },
      }),
    ],
  }),
  isLoading: false,
  error: null,
  reload: () => {},
  setProjectId: () => {},
  assignDevice: async () => {},
  removeDevice: async () => {},
}

export const roadSubEventContextValue: RoadSubEventContextValue = {
  events: new Map(),
  deletedEvents: new Map(),
  addEvent: () => "mock-id",
  updateEvent: () => {},
  deleteEvent: () => {},
  undoDeleteEvent: () => {},
  getAllEvents: () => [],
  getFormState: () => [],
  clearEvents: () => {},
  setInitialEvents: () => {},
}

export const roadEventsContextValue: RoadEventsContextValue = {
  roadEvents: [
    makeRoadEvent(),
    makeRoadEvent({ id: 2, name: "Second Road Event" }),
  ],
  isLoading: false,
  error: null,
  totalElements: 2,
  totalPages: 1,
  currentPage: 0,
  pageSize: 10,
  searchQuery: "",
  sortBy: "name",
  setSearchQuery: () => {},
  setSortBy: () => {},
  setPage: () => {},
  setPageSize: () => {},
  reload: () => {},
  highlightedRoadEventId: null,
  statuses: [],
  workZoneTypes: [],
  setHighlightedRoadEventId: () => {},
  setStatuses: () => {},
  setWorkZoneTypes: () => {},
  deleteRoadEvent: async () => {},
}

export const pendingRoadEventsContextValue: PendingRoadEventsContextValue = {
  pendingRoadEvents: [],
  isLoading: false,
  error: null,
  totalElements: 0,
  totalPages: 0,
  currentPage: 0,
  pageSize: 0,
  setPage: () => {},
  reload: () => {},
  rejectPendingRoadEvent: async () => ({ success: true }),
  approvePendingRoadEvent: async () => ({ success: true }),
  highlightedPendingRoadEventId: null,
  setHighlightedPendingRoadEventId: () => {},
}
