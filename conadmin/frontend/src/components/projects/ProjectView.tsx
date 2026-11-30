import { JSX } from "react"
import { useParams } from "react-router-dom"
import { NotificationHistoryButton } from "../shared/NotificationHistory/NotificationHistoryButton"
import { ListNotificationHistoryRecordTypeEnum as NotificationRecordType } from "@client-api"
import { useProject } from "../../hooks/useProject"
import { enumToTitleCase } from "../../utils/textFormatting"
import DetailField from "../shared/DetailField"
import ResourceViewPage from "../shared/ResourceViewPage"
import ProjectCardContact from "./ProjectCardContact"
import { RoadEventReadOnlyDetails } from "../road-events/RoadEventReadOnlyDetails"
import { DevicesFormSection } from "../field-devices/DevicesFormSection"
import FieldDevicesLayers from "../mapping/FieldDevicesLayers"

const ProjectView = (): JSX.Element => {
  const { projectId } = useParams<"projectId">()
  const parsedProjectId = projectId ? Number(projectId) : undefined

  const { projectData, isLoading, error } = useProject({
    projectId: parsedProjectId,
  })

  return (
    <ResourceViewPage
      backTo="/projects"
      backLabel="Back to Project List"
      title="View Project"
      isLoading={isLoading}
      error={error}
      errorTitle="Error loading project"
      errorMessage="Oops, something went wrong while loading the project."
      headerActions={
        parsedProjectId &&
        projectData && (
          <NotificationHistoryButton
            recordId={String(parsedProjectId)}
            recordName={projectData.name ?? "Project"}
            recordType={NotificationRecordType.Project}
          />
        )
      }>
      {projectData && (
        <div className="flex flex-col gap-4">
          <div className="grid grid-cols-1 gap-3 md:grid-cols-2">
            <DetailField label="Project Number" inline>
              {projectData.number}
            </DetailField>
            <DetailField label="Project Name" inline>
              {projectData.name}
            </DetailField>
            <DetailField label="Start Date" inline>
              {projectData.roadEvent.startDate?.toLocaleString()}
            </DetailField>
            <DetailField label="End Date" inline>
              {projectData.roadEvent.endDate?.toLocaleString()}
            </DetailField>
            <DetailField label="Status" inline>
              {enumToTitleCase(projectData.status)}
            </DetailField>
            <DetailField label="Districts" inline>
              {projectData.districts?.length
                ? projectData.districts.join(", ")
                : undefined}
            </DetailField>
            <DetailField label="Description" className="md:col-span-2">
              {projectData.description}
            </DetailField>
            <DetailField label="TMC Notes" className="md:col-span-2">
              {projectData.notes}
            </DetailField>
            <DetailField label="Hyperlink" className="md:col-span-2">
              {projectData.hyperlink && (
                <a
                  href={projectData.hyperlink}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="font-normal text-blue-800 hover:underline dark:text-blue-300">
                  {projectData.hyperlink}
                </a>
              )}
            </DetailField>
          </div>

          <div>
            <h3 className="mb-2 text-sm font-medium">Contacts</h3>
            {(projectData.contacts?.length ?? 0) > 0 ? (
              <div className="flex flex-wrap gap-3">
                {(projectData.contacts ?? []).map((c) => (
                  <div key={c.id} className="bg-page rounded-lg p-2">
                    <ProjectCardContact contact={c} />
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-muted-foreground text-sm">
                No contacts added.
              </p>
            )}
          </div>

          <div>
            <h3 className="mb-2 text-sm font-medium">Contractor</h3>
            {projectData.contractor ? (
              <div className="bg-page inline-flex flex-col gap-2 rounded-lg p-2">
                <p className="text-sm font-semibold">
                  {projectData.contractor.name}
                </p>
                <DetailField label="Phone" inline>
                  {projectData.contractor.phone}
                </DetailField>

                <DetailField label="Address">
                  {[projectData.contractor.addr1, projectData.contractor.addr2]
                    .filter(Boolean)
                    .join(" ")}{" "}
                  {[projectData.contractor.city, projectData.contractor.state]
                    .filter(Boolean)
                    .join(", ") ||
                    projectData.contractor.zip ||
                    undefined}
                  {projectData.contractor.zip &&
                  (projectData.contractor.city || projectData.contractor.state)
                    ? ` ${projectData.contractor.zip}`
                    : ""}
                </DetailField>
              </div>
            ) : (
              <p className="text-muted-foreground text-sm">
                No contractor assigned.
              </p>
            )}
          </div>

          <div>
            <h3 className="mb-2 text-sm font-medium">Road Event</h3>
            <RoadEventReadOnlyDetails
              roadEvent={projectData.roadEvent}
              showDevices={false}
              showProjectManagedFields={false}
            />
          </div>

          <DevicesFormSection devices={projectData.devices ?? []} />
          <FieldDevicesLayers
            devices={projectData.devices ?? []}
            highlightedDeviceId={null}
            setHighlightedDeviceId={() => {}}
          />
        </div>
      )}
    </ResourceViewPage>
  )
}

export default ProjectView
