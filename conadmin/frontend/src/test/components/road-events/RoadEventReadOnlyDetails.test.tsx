import { render, screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import { RoadEventReadOnlyDetails } from "../../../components/road-events/RoadEventReadOnlyDetails"
import { makeRoadEvent, makeRoadSubEvent } from "../../fixtures"

vi.mock("../../../components/mapping/RoadSubEventFormLayers", () => ({
  default: () => <div data-testid="road-sub-event-layers" />,
}))
vi.mock("../../../components/mapping/FieldDevicesLayers", () => ({
  default: () => <div data-testid="field-device-layers" />,
}))
vi.mock("../../../components/field-devices/DevicesFormSection", () => ({
  DevicesFormSection: () => <div data-testid="devices" />,
}))
vi.mock(
  "../../../components/road-sub-events/shared/RoadSubEventSummary",
  () => ({
    RoadSubEventSummary: () => <div data-testid="road-sub-event-summary" />,
  })
)

describe("RoadEventReadOnlyDetails", () => {
  it("renders representative road-event details and empty fallbacks", () => {
    render(
      <RoadEventReadOnlyDetails
        roadEvent={makeRoadEvent({
          description: "Bridge rehabilitation",
          workTypes: [{ code: "BARRIER_WORK", architecturalChange: true }],
          roadEventRecurrence: {
            id: 1,
            createdAt: new Date("2025-01-01T00:00:00Z"),
            lastUpdatedAt: new Date("2025-01-01T00:00:00Z"),
            startTime: "08:00",
            endTime: "17:00",
            sunday: false,
            monday: true,
            tuesday: false,
            wednesday: true,
            thursday: false,
            friday: false,
            saturday: false,
          },
          roadSubEvents: [
            makeRoadSubEvent({
              id: 9,
              delayCode: { code: 1, shortDesc: "Up to 20 minutes" },
              baseLayer: {
                id: 1,
                createdAt: new Date("2025-01-01T00:00:00Z"),
                lastUpdatedAt: new Date("2025-01-01T00:00:00Z"),
                roadSurfaceType: "PAVED",
                vehicleImpact: "VEHICLE_IMPACT_SOME_LANES_CLOSED",
                lanes: [
                  {
                    id: 1,
                    laneType: "LANE_TYPE_GENERAL",
                    laneStatus: "LANE_STATUS_CLOSED",
                  },
                ],
              },
            }),
          ],
        })}
      />
    )

    expect(screen.getByText("Bridge rehabilitation")).toBeInTheDocument()
    expect(screen.getByText("Barrier Work")).toBeInTheDocument()
    expect(screen.getByText("(Architectural Change)")).toBeInTheDocument()
    expect(screen.getByText("Monday, Wednesday")).toBeInTheDocument()
    expect(screen.getByText("Up to 20 minutes")).toBeInTheDocument()
    expect(screen.getByText("General (Closed)")).toBeInTheDocument()
    expect(screen.getByTestId("road-sub-event-summary")).toBeInTheDocument()
    expect(screen.getByTestId("road-sub-event-layers")).toBeInTheDocument()
    expect(screen.getByTestId("field-device-layers")).toBeInTheDocument()
    expect(screen.getByTestId("devices")).toBeInTheDocument()
  })

  it("can omit project-level device presentation", () => {
    render(
      <RoadEventReadOnlyDetails
        roadEvent={makeRoadEvent({ roadSubEvents: [] })}
        showDevices={false}
      />
    )

    expect(screen.getByText("No type of work specified.")).toBeInTheDocument()
    expect(screen.getByText("No recurring schedule.")).toBeInTheDocument()
    expect(screen.getByText("No road sub events.")).toBeInTheDocument()
    expect(screen.queryByTestId("field-device-layers")).not.toBeInTheDocument()
    expect(screen.queryByTestId("devices")).not.toBeInTheDocument()
  })

  it("can omit fields represented by the parent project", () => {
    render(
      <RoadEventReadOnlyDetails
        roadEvent={makeRoadEvent({
          description: "Road-event description",
        })}
        showProjectManagedFields={false}
      />
    )

    expect(screen.queryByText("Start Date:")).not.toBeInTheDocument()
    expect(screen.queryByText("End Date:")).not.toBeInTheDocument()
    expect(screen.queryByText("Status:")).not.toBeInTheDocument()
    expect(screen.queryByText("Description:")).not.toBeInTheDocument()
    expect(screen.queryByText("Road-event description")).not.toBeInTheDocument()
    expect(screen.getByText("Work Zone Type:")).toBeInTheDocument()
    expect(screen.getByText("Towns:")).toBeInTheDocument()
  })
})
