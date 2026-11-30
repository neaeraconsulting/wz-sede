import { Routes, Route, Navigate, useParams } from "react-router-dom"
import RoadEventList from "../road-events/RoadEventList"
import RoadEventEditPage from "../road-events/RoadEventEdit"
import RoadEventView from "../road-events/RoadEventView"
import RoadEventIndexLayers from "../mapping/RoadEventIndexLayers"
import { RoadEventsProvider } from "../../providers/RoadEventsProvider"
import MapLayerContainer from "../mapping/generic/MapLayerContainer"
import { ProjectProvider } from "../../providers/ProjectProvider"
import { useUser } from "../../hooks/useUser"

// Edit requires edit permission; anyone navigating to an edit URL directly is redirected
// to the equivalent view page instead.
const RoadEventEditRoute = () => {
  const { canEdit } = useUser()
  const { id } = useParams<{ id: string }>()

  if (!canEdit) {
    return <Navigate to={`/road-events/view/${id}`} replace />
  }

  return <RoadEventEditPage />
}

const RoadEventsPage = () => {
  return (
    <ProjectProvider>
      <RoadEventsProvider>
        <Routes>
          <Route index element={<RoadEventList />} />
          <Route path="edit/:id" element={<RoadEventEditRoute />} />
          <Route path="view/:id" element={<RoadEventView />} />
          <Route path="*" element={<Navigate to="." replace />} />
        </Routes>
        <MapLayerContainer>
          <Routes>
            <Route index element={<RoadEventIndexLayers />} />
          </Routes>
        </MapLayerContainer>
      </RoadEventsProvider>
    </ProjectProvider>
  )
}

export default RoadEventsPage
