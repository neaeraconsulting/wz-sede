import { render, screen } from "@testing-library/react"
import { describe, it, expect } from "vitest"
import RecordingSummaryContent from "../../../../components/pending-road-events/update-source/RecordingSummaryContent"
import { RecordingSummaryGetDto as RecordingSummary } from "@client-api/src"

describe("RecordingSummaryContent", () => {
  const mockRecordingSummary: RecordingSummary = {
    id: 1,
    name: "Road Inspection Recording 42",
    description: "Video recording of road conditions on US-101",
    timestamp: new Date("2025-01-15T10:00:00Z"),
    positionAccuracyMeters: 5,
    lengthMeters: 500,
    contactInfo: {
      firstName: "Jane",
      lastName: "Smith",
      email: "jane.smith@example.com",
      phoneCountryCode: 1,
      phoneAreaCode: 555,
      phoneNumber: "987-6543",
    },
  }

  it("renders recording summary details", () => {
    render(<RecordingSummaryContent recordingSummary={mockRecordingSummary} />)

    expect(screen.getByText("Road Inspection Recording 42")).toBeInTheDocument()
    expect(
      screen.getByText("Video recording of road conditions on US-101")
    ).toBeInTheDocument()
  })

  it("renders length and position accuracy", () => {
    render(<RecordingSummaryContent recordingSummary={mockRecordingSummary} />)

    expect(screen.getByText("Length: 500 meters")).toBeInTheDocument()
    expect(screen.getByText("Position Accuracy: 5 meters")).toBeInTheDocument()
  })

  it("renders contact information", () => {
    render(<RecordingSummaryContent recordingSummary={mockRecordingSummary} />)

    expect(screen.getByText("Jane Smith")).toBeInTheDocument()
    expect(screen.getByText("+1 (555) 987-6543")).toBeInTheDocument()
  })

  it("renders recording without optional fields", () => {
    const minimalRecording: RecordingSummary = {
      id: 1,
      name: "Minimal Recording",
      description: undefined,
      timestamp: new Date("2025-01-15T10:00:00Z"),
      positionAccuracyMeters: undefined,
      lengthMeters: undefined,
      contactInfo: {
        firstName: "John",
        lastName: "Doe",
        email: "john@example.com",
      },
    }

    render(<RecordingSummaryContent recordingSummary={minimalRecording} />)

    expect(screen.getByText("Minimal Recording")).toBeInTheDocument()
    expect(screen.getByText("No description available")).toBeInTheDocument()
    expect(screen.queryByText(/Length:/)).not.toBeInTheDocument()
    expect(screen.queryByText(/Position Accuracy:/)).not.toBeInTheDocument()
  })
})
