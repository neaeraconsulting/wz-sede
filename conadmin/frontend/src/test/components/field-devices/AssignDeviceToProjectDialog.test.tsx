import { screen } from "@testing-library/react"
import { describe, it, expect, vi } from "vitest"
import userEvent from "@testing-library/user-event"

vi.mock("../../../hooks/lookups/useProjects", () => ({
  useProjects: vi.fn(() => ({
    options: [],
    projects: [],
    loading: false,
  })),
}))

vi.mock("../../../components/shared/forms/combo-box/ComboBox", () => ({
  ComboBox: ({ labelText }: { labelText: string }) => (
    <div data-testid="combo-box-mock">{labelText}</div>
  ),
}))

import { AssignDeviceToProjectDialog } from "../../../components/field-devices/AssignDeviceToProjectDialog"
import { renderWithProviders } from "../../test-utils"
import { makeFieldDevice } from "../../fixtures"
import { useProjects } from "../../../hooks/lookups/useProjects"

const mockUseProjects = useProjects as ReturnType<typeof vi.fn>

describe("AssignDeviceToProjectDialog", () => {
  const mockOnOpenChange = vi.fn()
  const testDevice = makeFieldDevice({ id: "device-123", name: "Test Device" })

  it("renders dialog title when open", () => {
    renderWithProviders(
      <AssignDeviceToProjectDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        device={testDevice}
      />
    )
    expect(screen.getByText("Assign Device to Project")).toBeInTheDocument()
  })

  it("renders device name", () => {
    renderWithProviders(
      <AssignDeviceToProjectDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        device={testDevice}
      />
    )
    expect(screen.getByText("Test Device")).toBeInTheDocument()
  })

  it("renders search projects combo box when no project selected", () => {
    renderWithProviders(
      <AssignDeviceToProjectDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        device={testDevice}
      />
    )
    expect(screen.getByTestId("combo-box-mock")).toBeInTheDocument()
    expect(screen.getByText("Search Projects")).toBeInTheDocument()
  })

  it("renders cancel and assign buttons", () => {
    renderWithProviders(
      <AssignDeviceToProjectDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        device={testDevice}
      />
    )
    expect(screen.getByRole("button", { name: /cancel/i })).toBeInTheDocument()
    expect(
      screen.getByRole("button", { name: /assign to project/i })
    ).toBeInTheDocument()
  })

  it("disables assign button when no project is selected", () => {
    renderWithProviders(
      <AssignDeviceToProjectDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        device={testDevice}
      />
    )
    const assignButton = screen.getByRole("button", {
      name: /assign to project/i,
    })
    expect(assignButton).toBeDisabled()
  })

  it("calls onOpenChange when cancel button is clicked", async () => {
    const user = userEvent.setup()
    renderWithProviders(
      <AssignDeviceToProjectDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        device={testDevice}
      />
    )

    const cancelButton = screen.getByRole("button", { name: /cancel/i })
    await user.click(cancelButton)

    expect(mockOnOpenChange).toHaveBeenCalledWith(false)
  })

  it("does not render when open is false", () => {
    renderWithProviders(
      <AssignDeviceToProjectDialog
        open={false}
        onOpenChange={mockOnOpenChange}
        device={testDevice}
      />
    )
    expect(
      screen.queryByText("Assign Device to Project")
    ).not.toBeInTheDocument()
  })

  it("fetches projects when dialog is opened", () => {
    renderWithProviders(
      <AssignDeviceToProjectDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        device={testDevice}
      />
    )

    expect(mockUseProjects).toHaveBeenCalledWith(
      expect.objectContaining({ enabled: true })
    )
  })
})
