import {
  FieldDeviceDto as FieldDevice,
  FieldDeviceDtoStatusEnum as FieldDeviceStatus,
  FieldDeviceDtoTypeEnum as FieldDeviceType,
  ProjectGetDto as Project,
  RoadSubEventPutDto as RoadSubEventFormData,
  RoadSubEventGetDto as RoadSubEvent,
  ProjectContactGetDto as Contact,
  IpdProjectDbo as Ipd,
  RoadEventPutDto as ProjectFormData,
  RoadEventGetDto as RoadEvent,
  RoadEventUpdateSourceGetDto as RoadEventUpdateSource,
  RoadSubEventPutDtoLayerTypeEnum as RoadSubEventLayerTypeEnum,
  BaseLayerPutDto,
  SpeedReductionLayerPutDto,
  WorkerPresenceLayerPutDto,
  BaseLayerPutDtoRoadSurfaceTypeEnum,
  BaseLayerPutDtoVehicleImpactEnum,
  PendingRoadEventDto as PendingRoadEvent,
  ProjectGetDtoStatusEnum as ProjectStatusEnum,
  TownGetDto as Town,
  LanePutDtoLaneStatusEnum,
  LanePutDtoLaneTypeEnum,
} from "@client-api"

export function makeRoadSubEvent(
  overrides: Partial<RoadSubEvent> = {}
): RoadSubEvent {
  return {
    id: 1,
    route: "Road A",
    commonRouteNames: ["Common Road A"],
    milePostStart: 1,
    milePostEnd: 2,
    cardinalDirection: "Northbound",
    endLocationType: "ROAD_EVENT_END",
    startLocationType: "ROAD_EVENT_START",
    geojson: {
      type: "LineString",
      coordinates: [
        [0, 0],
        [1, 1],
      ],
    },
    layerType: RoadSubEventLayerTypeEnum.Base,
    createdAt: new Date(),
    // updatedAt: new Date(),
    ...overrides,
  }
}

export function makeRoadSubEventFormData(
  overrides: Partial<RoadSubEventFormData> = {}
): RoadSubEventFormData {
  return {
    id: 1,
    route: "Road A",
    commonRouteNames: ["Common Road A"],
    milePostStart: 1,
    milePostEnd: 2,
    cardinalDirection: "Northbound",
    endLocationType: "ROAD_EVENT_END",
    startLocationType: "ROAD_EVENT_START",
    geojson: {
      type: "LineString",
      coordinates: [
        [0, 0],
        [1, 1],
      ],
    },
    delayCode: 123,
    ...makeFakeLayerAndLayerTypeFormData(),
    ...overrides,
  }
}

export function makeContact(overrides: Partial<Contact> = {}): Contact {
  return {
    id: 1,
    contact: {
      id: 1,
      firstName: "John",
      lastName: "Doe",
      email: "x@x",
      phone: "123",
    },
    contactType: { id: 1, name: "CT" },
    ...overrides,
  }
}

export function makeProject(overrides: Partial<Project> = {}): Project {
  return {
    id: 123,
    status: ProjectStatusEnum.Active,
    name: "Mock Project",
    startAt: new Date("2025-04-01T00:00:00Z"),
    endAt: new Date("2025-04-30T00:00:00Z"),
    description: "Desc",
    hyperlink: "",
    notes: "Note",
    number: "NUM-123",
    updatedAt: new Date(),
    createdAt: new Date(),
    districts: [],
    roadEvent: makeRoadEvent(),
    contacts: [],
    ...overrides,
  }
}

// Mock data for IPD projects
export function makeIpdProject(overrides: Partial<Ipd> = {}): Ipd {
  return {
    contractorName: "Mock Contractor",
    engEstAmt: 1000000,
    estComplDat: new Date(),
    id: 1,
    origCntrctAmt: 950000,
    pdescription: "Project Description",
    pdetailedDescription: "Detailed Project Description",
    projectName: "Mock Project Name",
    projectNum: "IPD-123",
    reCity: "Mock City",
    reLead: "YES",
    reName: "Mock Name",
    rePhone: "123-456-7890",
    totCntrctAmt: 1200000,
    ...overrides,
  }
}

export const makeFieldDevice = (
  overrides: Partial<FieldDevice> = {}
): FieldDevice => {
  return {
    id: "1",
    name: "Device 1",
    type: FieldDeviceType.FlashingBeacon,
    status: FieldDeviceStatus.Ok,
    geoJSON: {
      type: "Point",
      coordinates: [0, 0],
    },
    createdAt: new Date(),
    lastUpdatedAt: new Date(),
    ...overrides,
  }
}

export function makeRoadEvent(overrides: Partial<RoadEvent> = {}): RoadEvent {
  return {
    id: 1,
    name: "Mock Road Event",
    description: "A mock road event for testing",
    externalId: 1001,
    bbox: undefined,
    status: "ACTIVE",
    workZoneType: "STATIC",
    startDate: new Date("2025-01-01T00:00:00Z"),
    endDate: new Date("2025-01-31T23:59:59Z"),
    lastUpdatedAt: new Date("2025-01-01T12:00:00Z"),
    createdAt: new Date("2025-01-01T00:00:00Z"),
    roadSubEvents: [],
    ...overrides,
  }
}

export function makePendingRoadEvent(
  overrides: Partial<PendingRoadEvent> = {}
): PendingRoadEvent {
  return {
    pending: makeRoadEvent({ id: 1, name: "Current Road Event" }),
    source: makeFakeRoadEventUpdateSource(),
    ...overrides,
  }
}

export function makeRoadEventFormData(
  overrides: Partial<ProjectFormData> = {}
): ProjectFormData {
  return {
    id: 1,
    name: "Mock Road Event",
    description: "A mock road event for testing",
    status: "ACTIVE",
    workZoneType: "STATIC",
    workTypes: [{ code: "MAINTENANCE", architecturalChange: false }],
    startDate: new Date("2025-01-01T00:00:00Z"),
    endDate: new Date("2025-01-31T23:59:59Z"),
    roadSubEvents: [],
    ...overrides,
  }
}

export const makeFakeRoadEventUpdateSource = (
  overrides: Partial<RoadEventUpdateSource> = {}
): RoadEventUpdateSource => {
  // Randomly select an update source type
  const sourceTypes = [
    "REPORT_SUMMARY",
    "RECORDING_SUMMARY",
    "FIELD_DEVICE_SUMMARIES",
  ] as const
  const randomSourceType =
    sourceTypes[Math.floor(Math.random() * sourceTypes.length)]

  // Base fields common to all types
  const baseSource: RoadEventUpdateSource = {
    id: Math.floor(Math.random() * 10000) + 1,
    requestId: Math.floor(Math.random() * 1000).toString(),
    sourceType: randomSourceType,
    createdAt: new Date(),
    reportSummary: undefined,
    recordingSummary: undefined,
    fieldDeviceSummaries: undefined,
  }

  // Add type-specific details based on the random source type
  switch (randomSourceType) {
    case "REPORT_SUMMARY":
      baseSource.reportSummary = {
        id: Math.floor(Math.random() * 1000) + 1,
        name: `Road Damage Report ${Math.floor(Math.random() * 100)}`,
        description: `Report of road conditions on I-${80 + Math.floor(Math.random() * 10)} at mile marker ${Math.floor(Math.random() * 200)}`,
        timestamp: new Date(),
        contactInfo: {
          firstName: "Jane",
          lastName: "Doe",
          email: "jane.doe@example.com",
          phoneCountryCode: 1,
          phoneAreaCode: 555,
          phoneNumber: "123-4567",
        },
      }
      break

    case "RECORDING_SUMMARY":
      baseSource.recordingSummary = {
        id: Math.floor(Math.random() * 1000) + 1,
        name: `Road Inspection Recording ${Math.floor(Math.random() * 100)}`,
        description: `Video recording of road conditions on US-${Math.floor(Math.random() * 500)}`,
        timestamp: new Date(),
        positionAccuracyMeters: Math.floor(Math.random() * 10) + 1,
        lengthMeters: Math.floor(Math.random() * 1000) + 100,
        contactInfo: {
          firstName: "Jane",
          lastName: "Doe",
          email: "jane.doe@example.com",
          phoneCountryCode: 1,
          phoneAreaCode: 555,
          phoneNumber: "123-4567",
        },
      }
      break

    case "FIELD_DEVICE_SUMMARIES": {
      // Create 1-3 random field device summaries
      const deviceCount = Math.floor(Math.random() * 3) + 1
      baseSource.fieldDeviceSummaries = Array.from(
        { length: deviceCount },
        (_, index) => ({
          id: Math.floor(Math.random() * 1000) + 1,
          externalDeviceId: Math.floor(Math.random() * 10000) + 5000,
          fieldDeviceId: `FD-${new Date().getFullYear()}-${String(Math.floor(Math.random() * 1000) + index).padStart(3, "0")}`,
          updateDate: new Date(),
        })
      )
      break
    }
  }

  return {
    ...baseSource,
    ...overrides,
  }
}

export const makeFakeLayerAndLayerTypeFormData = () => {
  const layerTypes = Object.values(RoadSubEventLayerTypeEnum)
  let baseLayer: BaseLayerPutDto | undefined = undefined
  let speedReductionLayer: SpeedReductionLayerPutDto | undefined = undefined
  let WorkerPresenceLayer: WorkerPresenceLayerPutDto | undefined = undefined
  const randomLayerType =
    layerTypes[Math.floor(Math.random() * layerTypes.length)]
  switch (randomLayerType) {
    case RoadSubEventLayerTypeEnum.Base:
      baseLayer = {
        id: 1,
        lanes: [
          {
            laneType: LanePutDtoLaneTypeEnum.LaneTypeGeneral,
            laneStatus: LanePutDtoLaneStatusEnum.LaneStatusClosed,
          },
          {
            laneType: LanePutDtoLaneTypeEnum.LaneTypeEntranceRamp,
            laneStatus: LanePutDtoLaneStatusEnum.LaneStatusOpen,
          },
        ],
        roadSurfaceType: BaseLayerPutDtoRoadSurfaceTypeEnum.Paved,
        vehicleImpact:
          BaseLayerPutDtoVehicleImpactEnum.VehicleImpactAllLanesClosed,
      }
      break
    case RoadSubEventLayerTypeEnum.SpeedReduction:
      speedReductionLayer = {
        id: 1,
        reducedSpeedLimitMph: 45,
      }
      break
    case RoadSubEventLayerTypeEnum.WorkerPresence:
      WorkerPresenceLayer = {
        id: 1,
        areWorkersPresent: true,
        lastConfirmedDate: new Date(),
      }
      break
  }

  return {
    layerType: randomLayerType,
    baseLayer,
    speedReductionLayer,
    workerPresenceLayer: WorkerPresenceLayer,
  }
}

export function makeTown(overrides: Partial<Town> = {}): Town {
  return {
    id: 1,
    name: "Cheyenne",
    ...overrides,
  }
}
