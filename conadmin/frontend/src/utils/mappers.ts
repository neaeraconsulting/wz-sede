import {
  ProjectPutDto as ProjectFormData,
  ProjectGetDto as Project,
  ProjectContactGetDto,
  ProjectContactPutDto,
  ContractorGetDto,
  ContractorPutDto,
  RoadEventGetDto,
  RoadEventPutDto,
  RoadSubEventGetDto,
  RoadSubEventPutDto,
  WorkTypeDto,
  EventRecurrenceGetDto,
  EventRecurrencePutDto,
} from "@client-api"

// Convert from ProjectGetDto to ProjectPutDto for form initial values
export function projectGetDtoToPutDto(project: Project): ProjectFormData {
  // Override ProjectStart and end dates to use the road event's start and end dates, since those are what the form edits
  const [updatedStart, updatedEnd] = [
    project?.roadEvent?.startDate || project.startAt,
    project?.roadEvent?.endDate || project.endAt,
  ]
  return {
    id: project.id,
    name: project.name ?? "",
    number: project.number,
    description: project.description,
    notes: project.notes,
    hyperlink: project.hyperlink,
    startAt: updatedStart,
    endAt: updatedEnd,
    status: project.status,
    districtIds: project.districts || [],
    contacts: project.contacts?.map(projectContactGetDtoToPutDto) ?? [],
    contractor: project.contractor
      ? contractorGetDtoToPutDto(project.contractor)
      : undefined,
    roadEvent: roadEventGetDtoToPutDto(project.roadEvent),
  }
}

// Convert ProjectContactGetDto to ProjectContactPutDto
export function projectContactGetDtoToPutDto(
  contact: ProjectContactGetDto
): ProjectContactPutDto {
  return {
    id: contact.id,
    contact: contact.contact,
    contactType: contact.contactType,
  }
}

// Convert ContractorGetDto to ContractorPutDto
export function contractorGetDtoToPutDto(
  contractor: ContractorGetDto
): ContractorPutDto {
  return {
    ...contractor,
  }
}

// Convert RoadEventGetDto to RoadEventPutDto
export function roadEventGetDtoToPutDto(
  roadEvent: RoadEventGetDto
): RoadEventPutDto {
  return {
    id: roadEvent?.id,
    externalId: roadEvent?.externalId,
    name: roadEvent?.name || "",
    description: roadEvent?.description,
    startDate: roadEvent?.startDate,
    endDate: roadEvent?.endDate,
    status: roadEvent?.status,
    workZoneType: roadEvent?.workZoneType,
    geojson: roadEvent?.geojson,
    roadEventRecurrence: roadEvent?.roadEventRecurrence
      ? eventRecurrenceGetDtoToPutDto(roadEvent.roadEventRecurrence)
      : undefined,
    roadSubEvents:
      roadEvent?.roadSubEvents?.map(roadSubEventGetDtoToPutDto) ?? [],
    workTypes: roadEvent?.workTypes?.map(workTypeGetDtoToPutDto) ?? [],
    townIds:
      roadEvent?.towns
        ?.map((t) => t.id)
        .filter((id): id is number => id != null) ?? [],
  }
}

// Convert RoadSubEventGetDto to RoadSubEventPutDto
export function roadSubEventGetDtoToPutDto(
  roadSubEvent: RoadSubEventGetDto
): RoadSubEventPutDto {
  return {
    id: roadSubEvent.id,
    externalId: roadSubEvent.externalId,
    route: roadSubEvent.route ?? "",
    commonRouteNames: roadSubEvent.commonRouteNames ?? [],
    milePostStart: roadSubEvent.milePostStart,
    milePostEnd: roadSubEvent.milePostEnd,
    startLocationType: roadSubEvent.startLocationType,
    endLocationType: roadSubEvent.endLocationType,
    geojson: roadSubEvent.geojson,
    cardinalDirection: roadSubEvent.cardinalDirection,
    eventType: roadSubEvent.eventType,
    disabled: roadSubEvent.disabled,
    disabledAt: roadSubEvent.disabledAt,
    layerType: roadSubEvent.layerType,
    baseLayer: roadSubEvent.baseLayer,
    speedReductionLayer: roadSubEvent.speedReductionLayer,
    workerPresenceLayer: roadSubEvent.workerPresenceLayer,
    delayCode: roadSubEvent.delayCode?.code,
    eventRecurrence: roadSubEvent.eventRecurrence
      ? eventRecurrenceGetDtoToPutDto(roadSubEvent.eventRecurrence)
      : undefined,
  }
}

// Convert WorkTypeGetDto to WorkTypePutDto
export function workTypeGetDtoToPutDto(workType: WorkTypeDto): WorkTypeDto {
  return { ...workType }
}

// Convert EventRecurrenceGetDto to EventRecurrencePutDto
export function eventRecurrenceGetDtoToPutDto(
  recurrence: EventRecurrenceGetDto
): EventRecurrencePutDto {
  return { ...recurrence }
}
