import { Routes, Route, Navigate, useLocation } from "react-router-dom"
import PendingRoadEventList from "../pending-road-events/PendingRoadEventList"
import PendingRoadEventEdit from "../pending-road-events/PendingRoadEventEdit"
import PendingRoadEventView from "../pending-road-events/PendingRoadEventView"
import { PendingRoadEventsProvider } from "../../providers/PendingRoadEventsProvider"
import {
  RoadEventGetDto as RoadEvent,
  RoadEventUpdateSourceGetDto as RoadEventUpdateSource,
} from "@client-api"
import { roadEventGetDtoToPutDto } from "../../utils/mappers"
import { ProjectProvider } from "../../providers/ProjectProvider"
import { useUser } from "../../hooks/useUser"

interface LocationState {
  pendingRoadEvent: RoadEvent
  existingRoadEvent?: RoadEvent
  updateSource: RoadEventUpdateSource
}

const PendingRoadEventsPage = () => {
  const { canEdit } = useUser()
  const location = useLocation()
  const state = location.state as LocationState | undefined
  const { pendingRoadEvent, existingRoadEvent, updateSource } = state || {}

  // Key to force remount when navigating between different pending road events
  const editKey =
    (pendingRoadEvent &&
      `${pendingRoadEvent.externalId}-${location.pathname}`) ??
    location.pathname

  const renderEditRoute = () => {
    if (!pendingRoadEvent) {
      return <Navigate to="/pending-road-events" replace />
    }

    if (!canEdit) {
      return (
        <PendingRoadEventView
          key={editKey}
          pendingRoadEvent={pendingRoadEvent}
          existingRoadEvent={existingRoadEvent}
          updateSource={updateSource}
        />
      )
    }

    const mappedPendingRoadEvent = roadEventGetDtoToPutDto(pendingRoadEvent)

    return (
      <PendingRoadEventEdit
        key={editKey}
        pendingRoadEvent={mappedPendingRoadEvent}
        existingRoadEvent={existingRoadEvent}
        updateSource={updateSource}
      />
    )
  }

  return (
    <ProjectProvider>
      <PendingRoadEventsProvider>
        <Routes>
          <Route index element={<PendingRoadEventList />} />
          <Route path="edit" element={renderEditRoute()} />
          <Route
            path="*"
            element={<Navigate to="/pending-road-events" replace />}
          />
        </Routes>
      </PendingRoadEventsProvider>
    </ProjectProvider>
  )
}

export default PendingRoadEventsPage
