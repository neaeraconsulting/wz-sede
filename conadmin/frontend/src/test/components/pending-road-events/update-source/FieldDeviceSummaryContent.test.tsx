import { render, screen } from "@testing-library/react"
import { describe, it, expect } from "vitest"
import FieldDeviceSummaryContent from "../../../../components/pending-road-events/update-source/FieldDeviceSummaryContent"
import { FieldDeviceSummaryGetDto as FieldDeviceSummary } from "@client-api/src"

describe("FieldDeviceSummaryContent", () => {
  const mockDevice: FieldDeviceSummary = {
    id: 1,
    fieldDeviceId: "FD-2025-001",
    externalDeviceId: 5001,
    updateDate: new Date("2025-01-15T10:00:00Z"),
  }

  it("renders single field device", () => {
    render(<FieldDeviceSummaryContent deviceSummaries={[mockDevice]} />)

    expect(screen.getByText("1 Field Device:")).toBeInTheDocument()
    expect(screen.getByText("FD-2025-001")).toBeInTheDocument()
  })

  it("renders multiple field devices with correct pluralization", () => {
    const mockDevices: FieldDeviceSummary[] = [
      mockDevice,
      { ...mockDevice, id: 2, fieldDeviceId: "FD-2025-002" },
    ]

    render(<FieldDeviceSummaryContent deviceSummaries={mockDevices} />)

    expect(screen.getByText("2 Field Devices:")).toBeInTheDocument()
    expect(screen.getByText("FD-2025-001")).toBeInTheDocument()
    expect(screen.getByText("FD-2025-002")).toBeInTheDocument()
  })

  it("renders device without update date", () => {
    const deviceNoDate: FieldDeviceSummary = {
      ...mockDevice,
      updateDate: undefined,
    }

    render(<FieldDeviceSummaryContent deviceSummaries={[deviceNoDate]} />)

    expect(screen.getByText("FD-2025-001")).toBeInTheDocument()
    expect(screen.queryByText(/Updated:/)).not.toBeInTheDocument()
  })

  it("renders empty device list", () => {
    render(<FieldDeviceSummaryContent deviceSummaries={[]} />)

    expect(screen.getByText("0 Field Devices:")).toBeInTheDocument()
  })
})
