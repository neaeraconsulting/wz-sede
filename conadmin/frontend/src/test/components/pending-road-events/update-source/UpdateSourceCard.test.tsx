import { render, screen } from "@testing-library/react"
import { describe, it, expect } from "vitest"
import UpdateSourceCard from "../../../../components/pending-road-events/update-source/UpdateSourceCard"
import { RoadEventUpdateSourceGetDto as UpdateSource } from "@client-api/src"

describe("UpdateSourceCard", () => {
  const mockDate = new Date("2025-01-15T10:00:00Z")

  it("renders field device summaries update source", () => {
    const updateSource: UpdateSource = {
      id: 1,
      requestId: "2025001",
      sourceType: "FIELD_DEVICE_SUMMARIES",
      createdAt: mockDate,
      fieldDeviceSummaries: [
        {
          id: 1,
          fieldDeviceId: "FD-2025-001",
          externalDeviceId: 5001,
          updateDate: mockDate,
        },
      ],
    }

    render(<UpdateSourceCard updateSource={updateSource} />)

    expect(screen.getByText("Field Device Summaries")).toBeInTheDocument()
    expect(screen.getByText("FD-2025-001")).toBeInTheDocument()
    expect(screen.getByText(mockDate.toLocaleString())).toBeInTheDocument()
  })

  it("renders report summary update source", () => {
    const updateSource: UpdateSource = {
      id: 1,
      requestId: "2025002",
      sourceType: "REPORT_SUMMARY",
      createdAt: mockDate,
      reportSummary: {
        id: 1,
        name: "Road Damage Report",
        description: "Report of road conditions",
        timestamp: mockDate,
        contactInfo: {
          firstName: "Jane",
          lastName: "Doe",
          email: "jane@example.com",
        },
      },
    }

    render(<UpdateSourceCard updateSource={updateSource} />)

    expect(screen.getByText("Report Summary")).toBeInTheDocument()
    expect(screen.getByText("Road Damage Report")).toBeInTheDocument()
    expect(screen.getByText("Jane Doe")).toBeInTheDocument()
  })

  it("renders recording summary update source", () => {
    const updateSource: UpdateSource = {
      id: 1,
      requestId: "2025003",
      sourceType: "RECORDING_SUMMARY",
      createdAt: mockDate,
      recordingSummary: {
        id: 1,
        name: "Road Inspection Recording",
        description: "Video recording",
        timestamp: mockDate,
        lengthMeters: 500,
        positionAccuracyMeters: 5,
        contactInfo: {
          firstName: "John",
          lastName: "Smith",
          email: "john@example.com",
        },
      },
    }

    render(<UpdateSourceCard updateSource={updateSource} />)

    expect(screen.getByText("Recording Summary")).toBeInTheDocument()
    expect(screen.getByText("Road Inspection Recording")).toBeInTheDocument()
    expect(screen.getByText("John Smith")).toBeInTheDocument()
    expect(screen.getByText("Length: 500 meters")).toBeInTheDocument()
  })

  it("renders most recent field device updateDate for FIELD_DEVICE_SUMMARIES", () => {
    const updateSource: UpdateSource = {
      id: 1,
      requestId: "2025005",
      sourceType: "FIELD_DEVICE_SUMMARIES",
      createdAt: mockDate,
      fieldDeviceSummaries: [
        {
          id: 1,
          fieldDeviceId: "FD-001",
          externalDeviceId: 1001,
          updateDate: new Date("2025-01-01T10:00:00Z"),
        },
        {
          id: 2,
          fieldDeviceId: "FD-002",
          externalDeviceId: 1002,
          updateDate: new Date("2025-01-20T12:00:00Z"),
        },
      ],
    }

    render(<UpdateSourceCard updateSource={updateSource} />)

    // The most recent updateDate is 2025-01-20T12:00:00Z
    const latest = new Date("2025-01-20T12:00:00Z").toLocaleString()
    expect(screen.getByText(latest)).toBeInTheDocument()
  })
})
