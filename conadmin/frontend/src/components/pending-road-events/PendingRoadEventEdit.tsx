import React, { useState, useRef, useEffect, useCallback } from "react"
import { Link, useNavigate } from "react-router-dom"
import { BiChevronLeft } from "react-icons/bi"
import UpdateSourceCard from "./update-source/UpdateSourceCard"
import { PendingRoadEventForm } from "./form/PendingRoadEventForm"
import {
  RoadEventPutDto as RoadEventFormData,
  RoadEventGetDto as RoadEvent,
  RoadEventUpdateSourceGetDto as RoadEventUpdateSource,
  RoadSubEventPutDto as RoadSubEvent,
  ProjectGetDto,
} from "@client-api"
import {
  createNewSubEventDraft,
  type RouteDefaults,
} from "../../utils/road-sub-event/formUtils"
import { validateRoadSubEvent } from "../../utils/road-sub-event/validation"
import { fetchCommonRouteNamesByRoute } from "../../hooks/gis/useRouteCandidates"
import { Pill } from "../shared/Pill"
import { Alert } from "../shared/Alert"
import { PendingRoadSubEventsList } from "./road-sub-events/PendingRoadSubEventsList"
import { SubEventDecision } from "../../utils/road-sub-event/types"
import { usePendingRoadEventsContext } from "../../context/PendingRoadEventsContext"
import { useProject } from "../../hooks/useProject"
import { useRoadEvent } from "../../hooks/useRoadEvent"
import { NotificationHistoryButton } from "../shared/NotificationHistory/NotificationHistoryButton"
import { ListNotificationHistoryRecordTypeEnum as NotificationRecordType } from "@client-api"

export interface PendingRoadEventEditProps {
  pendingRoadEvent: RoadEventFormData
  existingRoadEvent?: RoadEvent
  updateSource?: RoadEventUpdateSource
}

const PendingRoadEventEdit: React.FC<PendingRoadEventEditProps> = ({
  pendingRoadEvent,
  existingRoadEvent,
  updateSource,
}) => {
  const [isSubmitting, setIsSubmitting] = useState(false)
  const { approvePendingRoadEvent, reload } = usePendingRoadEventsContext()
  const navigate = useNavigate()
  const [subEventStatuses, setSubEventStatuses] = useState<
    Map<string, SubEventDecision>
  >(new Map())
  const [roadEventFormData, setRoadEventFormData] =
    useState<RoadEventFormData>(pendingRoadEvent)
  const [validationError, setValidationError] = useState<string | null>(null)
  const [approvalError, setApprovalError] = useState<string | null>(null)
  const [invalidSubEventKeys, setInvalidSubEventKeys] = useState<Set<string>>(
    new Set()
  )
  const alertRef = useRef<HTMLDivElement>(null)

  // Project management for existing road events
  const [selectedProjectId, setSelectedProjectId] = useState<
    number | undefined
  >(existingRoadEvent?.projectId)

  const { projectData: currentProject, isLoading: projectLoading } = useProject(
    {
      projectId: existingRoadEvent?.projectId,
    }
  )

  const { assignToProject, unassignFromProject } = useRoadEvent({
    roadEventId: existingRoadEvent?.id,
  })

  const handleProjectChange = useCallback((project: ProjectGetDto | null) => {
    setSelectedProjectId(project?.id)
  }, [])

  useEffect(() => {
    if (validationError || approvalError) alertRef.current?.scrollIntoView()
  }, [validationError, approvalError])

  // Pre-populate commonRouteNames for all sub events on mount so validation
  // can pass even for cards the reviewer never opens (If the commonRouteName can be found)
  useEffect(() => {
    const subEvents = pendingRoadEvent.roadSubEvents
    const uniqueRoutes = [
      ...new Set(subEvents.map((se) => se.route).filter(Boolean)),
    ] as string[]
    if (uniqueRoutes.length === 0) return

    fetchCommonRouteNamesByRoute(uniqueRoutes).then((namesByRoute) => {
      setRoadEventFormData((prev) => ({
        ...prev,
        roadSubEvents: prev.roadSubEvents.map((se) => ({
          ...se,
          commonRouteNames: namesByRoute[se.route ?? ""] ?? se.commonRouteNames,
        })),
      }))
    })
    // Skip dependencies to only run on mount - we don't want to overwrite if the route changes due to reviewer edits
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  async function handleSubmit(data: RoadEventFormData): Promise<void> {
    if (!updateSource?.requestId) return

    setIsSubmitting(true)
    setApprovalError(null)

    // Filter out rejected sub-events using roadEventFormData (source of truth for
    // sub-event edits, including lanes and delays updated via PendingRoadSubEventForm)
    const acceptedSubEvents = roadEventFormData.roadSubEvents.filter(
      (subEvent, index) => {
        const key = subEvent.id ? String(subEvent.id) : `index-${index}`
        const decision = subEventStatuses.get(key)
        return decision !== SubEventDecision.Rejected
      }
    )

    const submissionData = {
      ...data,
      roadSubEvents: acceptedSubEvents,
    }

    const result = await approvePendingRoadEvent(
      updateSource.requestId,
      submissionData
    )

    if (result.success) {
      // Handle project assignment changes for existing road events
      const originalProjectId = existingRoadEvent?.projectId
      const roadEventId = existingRoadEvent?.id

      if (roadEventId && selectedProjectId !== originalProjectId) {
        try {
          if (selectedProjectId) {
            // Assign to new project
            await assignToProject(roadEventId, selectedProjectId)
          } else if (originalProjectId) {
            // Unassign from project (was assigned, now cleared)
            await unassignFromProject(roadEventId)
          }
        } catch {
          // Log but don't block - the road event was approved successfully
          console.error("Failed to update project assignment")
        }
      }

      setIsSubmitting(false)
      reload()
      navigate("/pending-road-events")
    } else {
      setIsSubmitting(false)
      setApprovalError(result.error || "Failed to approve road event")
    }
  }

  const handleRoadSubEventUpdate = (
    updatedSubEvent: RoadSubEvent,
    subEventKey: string
  ) => {
    const subEventIdx = roadEventFormData.roadSubEvents.findIndex(
      (se, index) => {
        const key = se.id ? String(se.id) : `index-${index}`
        return key === subEventKey
      }
    )

    if (subEventIdx !== -1) {
      const allSubEvents = [...roadEventFormData.roadSubEvents]
      allSubEvents[subEventIdx] = updatedSubEvent
      setRoadEventFormData({
        ...roadEventFormData,
        roadSubEvents: allSubEvents,
      })
    }
  }

  const handleSubEventDecision = (
    subEventKey: string,
    decision: SubEventDecision,
    updatedData?: RoadSubEvent
  ) => {
    setSubEventStatuses((prev) => {
      const newMap = new Map(prev)
      newMap.set(subEventKey, decision)
      return newMap
    })
    if (updatedData) handleRoadSubEventUpdate(updatedData, subEventKey)
    // Clear validation and approval errors when a decision is made
    setValidationError(null)
    setApprovalError(null)
    setInvalidSubEventKeys((prev) => {
      if (!prev.has(subEventKey)) return prev
      const next = new Set(prev)
      next.delete(subEventKey)
      return next
    })
  }

  const handleAddNewSubEvent = (routeDefaults?: RouteDefaults) => {
    const newSubEvent = createNewSubEventDraft(routeDefaults)
    setRoadEventFormData({
      ...roadEventFormData,
      roadSubEvents: [
        ...roadEventFormData.roadSubEvents,
        newSubEvent as RoadSubEvent,
      ],
    })
  }

  // Validate that all sub events have been accepted or rejected, and that accepted ones have valid data
  const validateSubEvents = (): string | true => {
    setValidationError(null)
    setApprovalError(null)
    const totalSubEvents = roadEventFormData.roadSubEvents.length

    if (totalSubEvents === 0) {
      return true
    }

    const decidedSubEvents = roadEventFormData.roadSubEvents.filter(
      (subEvent, index) => {
        const key = subEvent.id ? String(subEvent.id) : `index-${index}`
        const decision = subEventStatuses.get(key)
        return (
          decision === SubEventDecision.Accepted ||
          decision === SubEventDecision.Rejected
        )
      }
    ).length

    if (decidedSubEvents < totalSubEvents) {
      const errorMessage = `Please review all ${totalSubEvents} road sub event${totalSubEvents > 1 ? "s" : ""} and mark each as accepted or rejected (${decidedSubEvents}/${totalSubEvents} reviewed)`
      setValidationError(errorMessage)
      return errorMessage
    }

    // Validate field data for all non-rejected sub events
    const newInvalidKeys = new Set<string>()
    roadEventFormData.roadSubEvents.forEach((subEvent, index) => {
      const key = subEvent.id ? String(subEvent.id) : `index-${index}`
      const decision = subEventStatuses.get(key)
      if (decision === SubEventDecision.Rejected) return
      const errors = validateRoadSubEvent(subEvent)
      if (errors.length > 0) {
        newInvalidKeys.add(key)
      }
    })
    setInvalidSubEventKeys(newInvalidKeys)

    if (newInvalidKeys.size > 0) {
      const count = newInvalidKeys.size
      const errorMessage = `${count} road sub event${count > 1 ? "s have" : " has"} missing required fields. Please open and complete them.`
      setValidationError(errorMessage)
      return errorMessage
    }

    return true
  }

  return (
    <div className="page w-full">
      <div className="bg-surface sticky top-0 mt-1 p-2 pb-0">
        <Link
          to="/pending-road-events"
          className="group/link mb-4 flex items-center">
          <BiChevronLeft className="text-sm transition duration-300 group-hover/link:-translate-x-1" />
          Back to Pending Road Event List
        </Link>
        <div className="me-2 mb-4 flex items-center justify-between">
          <h1>Reviewing {existingRoadEvent ? "Updated" : "New"} Road Event</h1>
          <div className="flex items-center gap-2">
            {existingRoadEvent?.id && (
              <NotificationHistoryButton
                recordId={String(existingRoadEvent.id)}
                recordName={existingRoadEvent.name ?? "Road Event"}
                recordType={NotificationRecordType.RoadEvent}
              />
            )}
            {existingRoadEvent ? (
              <Pill variant="change">
                <span className="text-lg">Change</span>
              </Pill>
            ) : (
              <Pill variant="new">
                <span className="text-lg">New</span>
              </Pill>
            )}
          </div>
        </div>
      </div>
      <div className="flex-1 overflow-y-auto p-4 pb-0">
        {validationError && (
          <Alert ref={alertRef} variant="danger" message={validationError} />
        )}
        {approvalError && (
          <Alert
            ref={alertRef}
            variant="error"
            message="Failed to approve road event"
            details={approvalError}
          />
        )}
        {updateSource && <UpdateSourceCard updateSource={updateSource} />}

        {roadEventFormData?.roadSubEvents &&
          roadEventFormData.roadSubEvents.length > 0 && (
            <PendingRoadSubEventsList
              subEvents={roadEventFormData.roadSubEvents}
              subEventStatuses={subEventStatuses}
              onDecision={handleSubEventDecision}
              onAddNew={handleAddNewSubEvent}
              invalidSubEventKeys={invalidSubEventKeys}
            />
          )}

        {roadEventFormData && (
          <PendingRoadEventForm
            pendingRoadEvent={roadEventFormData}
            existingRoadEvent={existingRoadEvent}
            onSubmit={handleSubmit}
            isSubmitting={isSubmitting}
            validateSubEvents={validateSubEvents}
            currentProject={currentProject}
            projectLoading={projectLoading}
            onProjectChange={handleProjectChange}
          />
        )}
      </div>
    </div>
  )
}

export default PendingRoadEventEdit
