import React from "react"
import { Link } from "react-router-dom"
import {
  RoadEventGetDto as RoadEvent,
  RoadEventUpdateSourceGetDto as RoadEventUpdateSource,
} from "@client-api"
import ResourceViewPage from "../shared/ResourceViewPage"
import DetailField from "../shared/DetailField"
import UpdateSourceCard from "./update-source/UpdateSourceCard"
import { RoadEventReadOnlyDetails } from "../road-events/RoadEventReadOnlyDetails"

export interface PendingRoadEventViewProps {
  pendingRoadEvent: RoadEvent
  existingRoadEvent?: RoadEvent
  updateSource?: RoadEventUpdateSource
}

const PendingRoadEventView: React.FC<PendingRoadEventViewProps> = ({
  pendingRoadEvent,
  existingRoadEvent,
  updateSource,
}) => {
  return (
    <ResourceViewPage
      backTo="/pending-road-events"
      backLabel="Back to Pending List"
      title="View Pending Road Event"
      isLoading={false}>
      <div className="flex flex-col gap-4">
        <DetailField label="Road Event Name" inline>
          {pendingRoadEvent.name}
        </DetailField>

        {existingRoadEvent && (
          <DetailField label="Existing Road Event" inline>
            <Link
              to={`/road-events/view/${existingRoadEvent.id}`}
              className="font-normal text-blue-800 hover:underline dark:text-blue-300">
              {existingRoadEvent.name}
            </Link>
          </DetailField>
        )}

        {updateSource && (
          <div>
            <h3 className="mb-2 text-sm font-medium">Update Source</h3>
            <UpdateSourceCard updateSource={updateSource} />
          </div>
        )}

        <RoadEventReadOnlyDetails roadEvent={pendingRoadEvent} />
      </div>
    </ResourceViewPage>
  )
}

export default PendingRoadEventView
