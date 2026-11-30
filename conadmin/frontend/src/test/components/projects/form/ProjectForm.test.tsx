import { screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import { ProjectForm } from "../../../../components/projects/form/ProjectForm"
import { makeFieldDevice } from "../../../fixtures"
import { renderWithProviders } from "../../../test-utils"
import { FieldDeviceDto as FieldDevice } from "@client-api/src"

describe("ProjectForm", () => {
  const mockOnSubmit = vi.fn()
  vi.mock("../../../../components/field-devices/FieldDeviceCard", () => ({
    default: ({ device }: { device: FieldDevice }) => (
      <div data-testid="field-device-card">{device.name}</div>
    ),
  }))

  it("renders device cards when devices are provided", () => {
    const devices = [
      makeFieldDevice({ id: "1", name: "Device 1" }),
      makeFieldDevice({ id: "2", name: "Device 2" }),
    ]

    renderWithProviders(
      <ProjectForm onSubmit={mockOnSubmit} devices={devices} />
    )

    expect(screen.getByText("Device 1")).toBeInTheDocument()
    expect(screen.getByText("Device 2")).toBeInTheDocument()
    expect(screen.getAllByTestId("field-device-card")).toHaveLength(2)
  })

  it("shows warning message when no devices are provided", () => {
    renderWithProviders(<ProjectForm onSubmit={mockOnSubmit} />)

    expect(screen.getByText("No devices assigned.")).toBeInTheDocument()
  })

  it("shows warning message when devices array is empty", () => {
    renderWithProviders(<ProjectForm onSubmit={mockOnSubmit} devices={[]} />)

    expect(screen.getByText("No devices assigned.")).toBeInTheDocument()
    expect(screen.queryByTestId("field-device-card")).not.toBeInTheDocument()
  })
})
