import { screen } from "@testing-library/react"
import { describe, it, expect, vi } from "vitest"
import userEvent from "@testing-library/user-event"

vi.mock("../../../hooks/lookups/useFieldDevices", () => ({
  useFieldDevices: vi.fn(() => ({
    options: [],
    fieldDevices: [],
    loading: false,
  })),
}))

vi.mock("../../../components/shared/forms/combo-box/ComboBox", () => ({
  ComboBox: ({ labelText }: { labelText: string }) => (
    <div data-testid="combo-box-mock">{labelText}</div>
  ),
}))

import { AssignDeviceToRoadEventDialog } from "../../../components/field-devices/AssignDeviceToRoadEventDialog"
import { renderWithProviders } from "../../test-utils"
import { useFieldDevices } from "../../../hooks/lookups/useFieldDevices"

const mockUseFieldDevices = useFieldDevices as ReturnType<typeof vi.fn>

describe("AssignDeviceToRoadEventDialog", () => {
  const mockOnOpenChange = vi.fn()

  it("renders dialog title when open", () => {
    renderWithProviders(
      <AssignDeviceToRoadEventDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        roadEventId={42}
      />
    )
    expect(screen.getByText("Assign Device to Road Event")).toBeInTheDocument()
  })

  it("renders search devices combo box when no device selected", () => {
    renderWithProviders(
      <AssignDeviceToRoadEventDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        roadEventId={42}
      />
    )
    expect(screen.getByTestId("combo-box-mock")).toBeInTheDocument()
    expect(screen.getByText("Search Devices")).toBeInTheDocument()
  })

  it("renders cancel and assign buttons", () => {
    renderWithProviders(
      <AssignDeviceToRoadEventDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        roadEventId={42}
      />
    )
    expect(screen.getByRole("button", { name: /cancel/i })).toBeInTheDocument()
    expect(
      screen.getByRole("button", { name: /assign device/i })
    ).toBeInTheDocument()
  })

  it("disables assign button when no device is selected", () => {
    renderWithProviders(
      <AssignDeviceToRoadEventDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        roadEventId={42}
      />
    )
    expect(
      screen.getByRole("button", { name: /assign device/i })
    ).toBeDisabled()
  })

  it("calls onOpenChange when cancel button is clicked", async () => {
    const user = userEvent.setup()
    renderWithProviders(
      <AssignDeviceToRoadEventDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        roadEventId={42}
      />
    )

    await user.click(screen.getByRole("button", { name: /cancel/i }))

    expect(mockOnOpenChange).toHaveBeenCalledWith(false)
  })

  it("does not render when open is false", () => {
    renderWithProviders(
      <AssignDeviceToRoadEventDialog
        open={false}
        onOpenChange={mockOnOpenChange}
        roadEventId={42}
      />
    )
    expect(
      screen.queryByText("Assign Device to Road Event")
    ).not.toBeInTheDocument()
  })

  it("fetches devices only when dialog is open and no device is selected", () => {
    renderWithProviders(
      <AssignDeviceToRoadEventDialog
        open={true}
        onOpenChange={mockOnOpenChange}
        roadEventId={42}
      />
    )

    expect(mockUseFieldDevices).toHaveBeenCalledWith(
      expect.objectContaining({ enabled: true })
    )
  })
})
