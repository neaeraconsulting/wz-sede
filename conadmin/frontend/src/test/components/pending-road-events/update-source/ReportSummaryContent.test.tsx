import { render, screen } from "@testing-library/react"
import { describe, it, expect } from "vitest"
import ReportSummaryContent from "../../../../components/pending-road-events/update-source/ReportSummaryContent"
import { ReportSummaryGetDto as ReportSummary } from "@client-api/src"

describe("ReportSummaryContent", () => {
  const mockReportSummary: ReportSummary = {
    id: 1,
    name: "Road Damage Report 42",
    description: "Report of road conditions on I-80 at mile marker 150",
    timestamp: new Date("2025-01-15T10:00:00Z"),
    contactInfo: {
      firstName: "Jane",
      lastName: "Doe",
      email: "jane.doe@example.com",
      phoneCountryCode: 1,
      phoneAreaCode: 555,
      phoneNumber: "123-4567",
    },
  }

  it("renders report summary details", () => {
    render(<ReportSummaryContent reportSummary={mockReportSummary} />)

    expect(screen.getByText("Road Damage Report 42")).toBeInTheDocument()
    expect(
      screen.getByText("Report of road conditions on I-80 at mile marker 150")
    ).toBeInTheDocument()
  })

  it("renders contact information", () => {
    render(<ReportSummaryContent reportSummary={mockReportSummary} />)

    expect(screen.getByText("Jane Doe")).toBeInTheDocument()
    expect(screen.getByText("+1 (555) 123-4567")).toBeInTheDocument()
  })

  it("renders report without contact info", () => {
    const reportNoContact: ReportSummary = {
      ...mockReportSummary,
      contactInfo: undefined,
    }

    render(<ReportSummaryContent reportSummary={reportNoContact} />)

    expect(screen.getByText("Road Damage Report 42")).toBeInTheDocument()
    expect(screen.queryByText("Submitted By:")).not.toBeInTheDocument()
  })
})
