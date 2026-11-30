import { useMemo } from "react"
import { EntityMapLayers } from "./generic/EntityMapLayers"
import { useProjectsContext } from "../../context/ProjectsContext"
import { buildProjectLayerData } from "../../utils/geometry/GeoJson"
import { useLegendSection } from "../../context/MapContext"
import { ROAD_EVENT_LEGEND } from "../../utils/mapping/LegendConfig"

const ProjectIndexLayers: React.FC = () => {
  useLegendSection("projects", ROAD_EVENT_LEGEND)

  const { projects, highlightedProjectId, setHighlightedProjectId } =
    useProjectsContext()

  const devices = useMemo(
    () => projects.flatMap((p) => p.devices ?? []),
    [projects]
  )

  return (
    <EntityMapLayers
      entities={projects}
      highlightedEntityId={highlightedProjectId}
      setHighlightedEntityId={setHighlightedProjectId}
      buildLayerData={buildProjectLayerData}
      entityIdAttribute="projectId"
      baseTitle="Projects"
      mileMarkersTitle="Project Mile Markers"
      getEntityName={(project) => project.name ?? "Unnamed Project"}
      highlightedEntityFallbackName="Highlighted Project"
      devices={devices}
      getEntityDeviceIds={(project) =>
        (project.devices?.map((d) => d.id).filter(Boolean) as string[]) ?? []
      }
    />
  )
}

export default ProjectIndexLayers
