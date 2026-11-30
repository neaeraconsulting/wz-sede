import { screen, waitFor } from "@testing-library/react"
import { describe, it, expect, vi, beforeEach } from "vitest"
import { PendingRoadEventForm } from "../../../../components/pending-road-events/form/PendingRoadEventForm"
import { renderWithProviders } from "../../../test-utils"
import { makeRoadEventFormData } from "../../../fixtures"
import userEvent from "@testing-library/user-event"
import {
  RoadEventPutDtoStatusEnum as RoadEventFormDataStatusEnum,
  RoadEventPutDtoWorkZoneTypeEnum as WorkZoneTypeEnum,
} from "@client-api"

// Mock child components
vi.mock(
  "../../../../components/pending-road-events/form/TypeOfWorkForm",
  () => ({
    TypeOfWorkForm: () => <div data-testid="type-of-work-form-mock" />,
  })
)

vi.mock("../../../../components/pending-road-events/form/ScheduleForm", () => ({
  ScheduleForm: () => <div data-testid="schedule-form-mock" />,
}))

describe("PendingRoadEventForm", () => {
  const mockOnSubmit = vi.fn()
  const user = userEvent.setup()

  beforeEach(() => {
    vi.clearAllMocks()
  })

  it("renders all form fields", () => {
    renderWithProviders(<PendingRoadEventForm onSubmit={mockOnSubmit} />)

    expect(screen.getByLabelText("Road Event Name")).toBeInTheDocument()
    expect(screen.getByText("Start Date")).toBeInTheDocument()
    expect(screen.getByText("End Date")).toBeInTheDocument()
    expect(screen.getByLabelText("Description")).toBeInTheDocument()
    expect(screen.getByText("Status")).toBeInTheDocument()
    expect(screen.getByText("Work Zone Type")).toBeInTheDocument()
  })

  it("renders approve and reject buttons", () => {
    renderWithProviders(<PendingRoadEventForm onSubmit={mockOnSubmit} />)

    expect(screen.getByRole("button", { name: /approve/i })).toBeInTheDocument()
    expect(screen.getByRole("button", { name: /reject/i })).toBeInTheDocument()
  })

  it("renders TypeOfWorkForm and ScheduleForm components", () => {
    renderWithProviders(<PendingRoadEventForm onSubmit={mockOnSubmit} />)

    expect(screen.getByTestId("type-of-work-form-mock")).toBeInTheDocument()
    expect(screen.getByTestId("schedule-form-mock")).toBeInTheDocument()
  })

  it("displays validation error when name is missing", async () => {
    renderWithProviders(<PendingRoadEventForm onSubmit={mockOnSubmit} />)

    const submitButton = screen.getByRole("button", { name: /approve/i })
    await user.click(submitButton)

    await waitFor(() => {
      expect(
        screen.getByText("Road event name is required")
      ).toBeInTheDocument()
    })
  })

  it("displays validation error when start date is missing", async () => {
    renderWithProviders(<PendingRoadEventForm onSubmit={mockOnSubmit} />)

    const nameInput = screen.getByLabelText("Road Event Name")
    await user.type(nameInput, "Test Road Event")

    const submitButton = screen.getByRole("button", { name: /approve/i })
    await user.click(submitButton)

    await waitFor(() => {
      expect(screen.getByText("Start date is required")).toBeInTheDocument()
    })
  })

  it("populates form with initial values", () => {
    const initialValues = makeRoadEventFormData({
      id: 1,
      name: "Test Road Event",
      description: "Test Description",
      status: RoadEventFormDataStatusEnum.Active,
      workZoneType: WorkZoneTypeEnum.Static,
    })

    renderWithProviders(
      <PendingRoadEventForm
        onSubmit={mockOnSubmit}
        pendingRoadEvent={initialValues}
      />
    )

    const nameInput = screen.getByLabelText(
      "Road Event Name"
    ) as HTMLInputElement
    expect(nameInput.value).toBe("Test Road Event")

    const descriptionInput = screen.getByLabelText(
      "Description"
    ) as HTMLTextAreaElement
    expect(descriptionInput.value).toBe("Test Description")
  })

  it("renders hidden id field when initial values have an id", () => {
    const initialValues = makeRoadEventFormData({ id: 123 })

    renderWithProviders(
      <PendingRoadEventForm
        onSubmit={mockOnSubmit}
        pendingRoadEvent={initialValues}
      />
    )

    const hiddenInput = document.querySelector(
      'input[type="hidden"]'
    ) as HTMLInputElement
    expect(hiddenInput).toBeInTheDocument()
    expect(hiddenInput.value).toBe("123")
  })

  it("does not render hidden id field when initial values have no id", () => {
    renderWithProviders(<PendingRoadEventForm onSubmit={mockOnSubmit} />)

    const hiddenInput = document.querySelector(
      'input[type="hidden"][name="id"]'
    )
    expect(hiddenInput).not.toBeInTheDocument()
  })

  it("disables submit button when isSubmitting is true", () => {
    renderWithProviders(
      <PendingRoadEventForm onSubmit={mockOnSubmit} isSubmitting={true} />
    )

    const submitButton = screen.getByRole("button", { name: /approving/i })
    expect(submitButton).toBeDisabled()
  })

  it("shows 'Approving...' text when isSubmitting is true", () => {
    renderWithProviders(
      <PendingRoadEventForm onSubmit={mockOnSubmit} isSubmitting={true} />
    )

    expect(screen.getByText("Approving...")).toBeInTheDocument()
  })

  it("shows 'Approve' text when isSubmitting is false", () => {
    renderWithProviders(
      <PendingRoadEventForm onSubmit={mockOnSubmit} isSubmitting={false} />
    )

    expect(screen.getByText("Approve")).toBeInTheDocument()
  })

  it("calls window.history.back when reject button is clicked", async () => {
    const mockHistoryBack = vi.fn()
    window.history.back = mockHistoryBack

    renderWithProviders(<PendingRoadEventForm onSubmit={mockOnSubmit} />)

    const rejectButton = screen.getByRole("button", { name: /reject/i })
    await user.click(rejectButton)

    expect(mockHistoryBack).toHaveBeenCalledOnce()
  })

  it("renders form with noValidate attribute", () => {
    renderWithProviders(<PendingRoadEventForm onSubmit={mockOnSubmit} />)

    const form = document.querySelector("form")
    expect(form).toHaveAttribute("noValidate")
  })
})
