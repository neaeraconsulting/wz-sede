import { JSX } from "react"
import { Link, useParams } from "react-router-dom"
import { NotificationHistoryButton } from "../shared/NotificationHistory/NotificationHistoryButton"
import { ListNotificationHistoryRecordTypeEnum as NotificationRecordType } from "@client-api"
import { useRoadEvent } from "../../hooks/useRoadEvent"
import { useProject } from "../../hooks/useProject"
import DetailField from "../shared/DetailField"
import ResourceViewPage from "../shared/ResourceViewPage"
import { RoadEventReadOnlyDetails } from "./RoadEventReadOnlyDetails"

const RoadEventView = (): JSX.Element => {
  const { id } = useParams<{ id: string }>()
  const roadEventId = id ? Number(id) : undefined

  const { roadEvent, loading, error } = useRoadEvent({
    roadEventId,
    enabled: !!roadEventId,
  })

  const { projectData: assignedProject } = useProject({
    projectId: roadEvent?.projectId,
  })

  return (
    <ResourceViewPage
      backTo="/road-events"
      backLabel="Back to Road Events List"
      title="View Road Event"
      isLoading={loading}
      error={error}
      errorTitle="Error loading road event"
      errorMessage="Oops, something went wrong while loading the road event."
      headerActions={
        roadEventId &&
        roadEvent && (
          <NotificationHistoryButton
            recordId={String(roadEventId)}
            recordName={roadEvent.name ?? "Road Event"}
            recordType={NotificationRecordType.RoadEvent}
          />
        )
      }>
      {roadEvent && (
        <div className="flex flex-col gap-4">
          <div className="grid grid-cols-1 gap-3 md:grid-cols-2">
            <DetailField label="Road Event Name" inline>
              {roadEvent.name}
            </DetailField>

            <DetailField label="Project" inline>
              {assignedProject && (
                <Link
                  to={`/projects/${assignedProject.id}`}
                  className="font-normal text-blue-800 hover:underline dark:text-blue-300">
                  {assignedProject.name}
                </Link>
              )}
            </DetailField>
          </div>

          <RoadEventReadOnlyDetails roadEvent={roadEvent} />
        </div>
      )}
    </ResourceViewPage>
  )
}

export default RoadEventView
