import { Routes, Route, Navigate, useParams } from "react-router-dom"
import ProjectCreate from "../projects/ProjectCreate"
import ProjectEdit from "../projects/ProjectEdit"
import ProjectView from "../projects/ProjectView"
import ProjectList from "../projects/ProjectList"
import { ProjectsProvider } from "../../providers/ProjectsProvider"
import { ProjectProvider } from "../../providers/ProjectProvider"
import MapLayerContainer from "../mapping/generic/MapLayerContainer"
import ProjectIndexLayers from "../mapping/ProjectIndexLayers"
import { useUser } from "../../hooks/useUser"

// Edit requires edit permission; anyone navigating to an edit URL directly is redirected
// to the equivalent view page instead.
const ProjectEditRoute = () => {
  const { canEdit } = useUser()
  const { projectId } = useParams<"projectId">()

  if (!canEdit) {
    return <Navigate to={`/projects/${projectId}`} replace />
  }

  return <ProjectEdit />
}

const ProjectsPage = () => {
  const { canEdit } = useUser()

  return (
    <ProjectsProvider>
      <ProjectProvider>
        <Routes>
          <Route index element={<ProjectList />} />
          <Route
            path="new"
            element={canEdit ? <ProjectCreate /> : <Navigate to=".." replace />}
          />
          <Route path=":projectId/edit" element={<ProjectEditRoute />} />
          <Route path=":projectId" element={<ProjectView />} />
          <Route path="*" element={<Navigate to="." replace />} />
        </Routes>
        <MapLayerContainer>
          <Routes>
            <Route index element={<ProjectIndexLayers />} />
          </Routes>
        </MapLayerContainer>
      </ProjectProvider>
    </ProjectsProvider>
  )
}

export default ProjectsPage
