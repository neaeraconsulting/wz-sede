import { screen, waitFor } from "@testing-library/react"
import { describe, it, expect, vi, beforeEach } from "vitest"
import { userEvent } from "@testing-library/user-event"
import PendingRoadEventCard from "../../../components/pending-road-events/PendingRoadEventCard"
import { renderWithProviders } from "../../test-utils"
import { makeRoadEvent, makeFakeRoadEventUpdateSource } from "../../fixtures"

// Mock child components
vi.mock("../../../components/shared/ExpandableCard", () => ({
  default: ({
    summary,
    actions,
    children,
    footer,
  }: {
    summary: React.ReactNode
    actions: React.ReactNode
    children: React.ReactNode
    footer: React.ReactNode
  }) => (
    <div data-testid="expandable-card-mock">
      <div data-testid="summary">{summary}</div>
      <div data-testid="actions">{actions}</div>
      <div data-testid="children">{children}</div>
      <div data-testid="footer">{footer}</div>
    </div>
  ),
}))

vi.mock("../../../components/road-events/RoadEventStatusCircle", () => ({
  default: () => <span data-testid="status-circle-mock" />,
}))

vi.mock("../../../components/road-events/RoadEventCardFooter", () => ({
  default: () => <span data-testid="card-footer-mock" />,
}))

describe("PendingRoadEventCard", () => {
  const mockRejectPendingRoadEvent = vi.fn()
  const mockSetHighlightedPendingRoadEventId = vi.fn()
  const defaultContextValue = {
    pendingRoadEvents: [],
    isLoading: false,
    error: null,
    totalElements: 0,
    totalPages: 0,
    currentPage: 0,
    pageSize: 10,
    setPage: vi.fn(),
    reload: vi.fn(),
    rejectPendingRoadEvent: mockRejectPendingRoadEvent,
  }
  const defaultHighlightProps = {
    highlightedPendingRoadEventId: null as number | null,
    setHighlightedPendingRoadEventId: mockSetHighlightedPendingRoadEventId,
  }

  beforeEach(() => {
    vi.clearAllMocks()
  })

  it("renders road event details", () => {
    const pendingRoadEvent = makeRoadEvent({
      name: "Test Road Event",
      description: "Test Description",
    })
    const updateSource = makeFakeRoadEventUpdateSource()

    renderWithProviders(
      <PendingRoadEventCard
        pendingRoadEvent={pendingRoadEvent}
        updateSource={updateSource}
        {...defaultHighlightProps}
      />,
      {
        pendingRoadEventsCtx: defaultContextValue,
      }
    )

    expect(screen.getByText("Test Road Event")).toBeInTheDocument()
    expect(screen.getByText("Test Description")).toBeInTheDocument()
  })

  it("displays 'New' pill when no existing road event is provided", () => {
    const pendingRoadEvent = makeRoadEvent()
    const updateSource = makeFakeRoadEventUpdateSource()

    renderWithProviders(
      <PendingRoadEventCard
        pendingRoadEvent={pendingRoadEvent}
        updateSource={updateSource}
        {...defaultHighlightProps}
      />,
      {
        pendingRoadEventsCtx: defaultContextValue,
      }
    )

    expect(screen.getByText("New")).toBeInTheDocument()
  })

  it("displays 'Change' pill when existing road event is provided", () => {
    const pendingRoadEvent = makeRoadEvent({ id: 1 })
    const existingRoadEvent = makeRoadEvent({ id: 2 })
    const updateSource = makeFakeRoadEventUpdateSource()

    renderWithProviders(
      <PendingRoadEventCard
        pendingRoadEvent={pendingRoadEvent}
        existingRoadEvent={existingRoadEvent}
        updateSource={updateSource}
        {...defaultHighlightProps}
      />,
      {
        pendingRoadEventsCtx: defaultContextValue,
      }
    )

    expect(screen.getByText("Change")).toBeInTheDocument()
  })

  it("renders Reject and Review buttons", () => {
    const pendingRoadEvent = makeRoadEvent()
    const updateSource = makeFakeRoadEventUpdateSource()

    renderWithProviders(
      <PendingRoadEventCard
        pendingRoadEvent={pendingRoadEvent}
        updateSource={updateSource}
        {...defaultHighlightProps}
      />,
      {
        pendingRoadEventsCtx: defaultContextValue,
      }
    )

    expect(screen.getByRole("button", { name: /reject/i })).toBeInTheDocument()
    expect(screen.getByRole("button", { name: /review/i })).toBeInTheDocument()
  })

  it("shows only the view action to a read-only user", () => {
    renderWithProviders(
      <PendingRoadEventCard
        pendingRoadEvent={makeRoadEvent()}
        updateSource={makeFakeRoadEventUpdateSource()}
        {...defaultHighlightProps}
      />,
      {
        pendingRoadEventsCtx: defaultContextValue,
        userCtx: { canEdit: false, roles: [] },
      }
    )

    expect(screen.getByRole("button", { name: "View" })).toBeInTheDocument()
    expect(
      screen.queryByRole("button", { name: /reject/i })
    ).not.toBeInTheDocument()
    expect(
      screen.queryByRole("button", { name: "Review" })
    ).not.toBeInTheDocument()
  })

  describe("Rejection functionality", () => {
    it("opens confirmation dialog when Reject button is clicked", async () => {
      const user = userEvent.setup()
      const pendingRoadEvent = makeRoadEvent({ name: "Test Event" })
      const updateSource = makeFakeRoadEventUpdateSource({ requestId: "123" })

      renderWithProviders(
        <PendingRoadEventCard
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
          {...defaultHighlightProps}
        />,
        {
          pendingRoadEventsCtx: defaultContextValue,
        }
      )

      const rejectButton = screen.getByRole("button", { name: /reject/i })
      await user.click(rejectButton)

      expect(screen.getByText("Reject Road Event")).toBeInTheDocument()
      expect(
        screen.getByText(/Are you sure you want to reject "Test Event"/)
      ).toBeInTheDocument()
    })

    it("calls rejectPendingRoadEvent when rejection is confirmed", async () => {
      const user = userEvent.setup()
      mockRejectPendingRoadEvent.mockResolvedValue(undefined)
      const pendingRoadEvent = makeRoadEvent({ name: "Test Event" })
      const updateSource = makeFakeRoadEventUpdateSource({ requestId: "123" })

      renderWithProviders(
        <PendingRoadEventCard
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
          {...defaultHighlightProps}
        />,
        {
          pendingRoadEventsCtx: defaultContextValue,
        }
      )

      const rejectButton = screen.getByRole("button", { name: /reject/i })
      await user.click(rejectButton)

      const confirmButton = screen.getByRole("button", { name: /^reject$/i })
      await user.click(confirmButton)

      await waitFor(() => {
        expect(mockRejectPendingRoadEvent).toHaveBeenCalledWith("123")
      })
    })

    it("shows 'loading' label during rejection", async () => {
      const user = userEvent.setup()
      // Make the rejection hang so we can check the loading state
      mockRejectPendingRoadEvent.mockImplementation(() => new Promise(() => {}))
      const pendingRoadEvent = makeRoadEvent({ name: "Test Event" })
      const updateSource = makeFakeRoadEventUpdateSource({ requestId: "123" })

      renderWithProviders(
        <PendingRoadEventCard
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
          {...defaultHighlightProps}
        />,
        {
          pendingRoadEventsCtx: defaultContextValue,
        }
      )

      const rejectButton = screen.getByRole("button", { name: /reject/i })
      await user.click(rejectButton)

      const confirmButton = screen.getByRole("button", { name: /^reject$/i })
      await user.click(confirmButton)

      await waitFor(() => {
        expect(
          screen.getByRole("button", { name: /loading.../i })
        ).toBeInTheDocument()
      })
    })

    it("calls onRejectSuccess after successful rejection", async () => {
      const user = userEvent.setup()
      mockRejectPendingRoadEvent.mockResolvedValue(undefined)
      const mockOnRejectSuccess = vi.fn()
      const pendingRoadEvent = makeRoadEvent({ name: "Test Event" })
      const updateSource = makeFakeRoadEventUpdateSource({ requestId: "123" })

      renderWithProviders(
        <PendingRoadEventCard
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
          onRejectSuccess={mockOnRejectSuccess}
          {...defaultHighlightProps}
        />,
        { pendingRoadEventsCtx: defaultContextValue }
      )

      await user.click(screen.getByRole("button", { name: /reject/i }))
      await user.click(screen.getByRole("button", { name: /^reject$/i }))

      await waitFor(() => {
        expect(mockOnRejectSuccess).toHaveBeenCalledOnce()
      })
    })

    it("does not call onRejectSuccess when requestId is missing", async () => {
      const user = userEvent.setup()
      const consoleErrorSpy = vi
        .spyOn(console, "error")
        .mockImplementation(() => {})
      const mockOnRejectSuccess = vi.fn()
      const pendingRoadEvent = makeRoadEvent({ name: "Test Event" })
      const updateSource = makeFakeRoadEventUpdateSource({
        requestId: undefined,
      })

      renderWithProviders(
        <PendingRoadEventCard
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
          onRejectSuccess={mockOnRejectSuccess}
          {...defaultHighlightProps}
        />,
        { pendingRoadEventsCtx: defaultContextValue }
      )

      await user.click(screen.getByRole("button", { name: /reject/i }))
      await user.click(screen.getByRole("button", { name: /^reject$/i }))

      await waitFor(() => {
        expect(consoleErrorSpy).toHaveBeenCalledWith(
          "Missing requestId for pending road event"
        )
      })
      expect(mockOnRejectSuccess).not.toHaveBeenCalled()

      consoleErrorSpy.mockRestore()
    })

    it("closes dialog after successful rejection", async () => {
      const user = userEvent.setup()
      mockRejectPendingRoadEvent.mockResolvedValue(undefined)
      const pendingRoadEvent = makeRoadEvent({ name: "Test Event" })
      const updateSource = makeFakeRoadEventUpdateSource({ requestId: "123" })

      renderWithProviders(
        <PendingRoadEventCard
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
          {...defaultHighlightProps}
        />,
        {
          pendingRoadEventsCtx: defaultContextValue,
        }
      )

      const rejectButton = screen.getByRole("button", { name: /reject/i })
      await user.click(rejectButton)

      const confirmButton = screen.getByRole("button", { name: /^reject$/i })
      await user.click(confirmButton)

      await waitFor(() => {
        expect(screen.queryByText("Reject Road Event")).not.toBeInTheDocument()
      })
    })

    it("handles missing requestId gracefully", async () => {
      const user = userEvent.setup()
      const consoleErrorSpy = vi
        .spyOn(console, "error")
        .mockImplementation(() => {})
      const pendingRoadEvent = makeRoadEvent({ name: "Test Event" })
      const updateSource = makeFakeRoadEventUpdateSource({
        requestId: undefined,
      })

      renderWithProviders(
        <PendingRoadEventCard
          pendingRoadEvent={pendingRoadEvent}
          updateSource={updateSource}
          {...defaultHighlightProps}
        />,
        {
          pendingRoadEventsCtx: defaultContextValue,
        }
      )

      const rejectButton = screen.getByRole("button", { name: /reject/i })
      await user.click(rejectButton)

      const confirmButton = screen.getByRole("button", { name: /^reject$/i })
      await user.click(confirmButton)

      await waitFor(() => {
        expect(consoleErrorSpy).toHaveBeenCalledWith(
          "Missing requestId for pending road event"
        )
      })

      expect(mockRejectPendingRoadEvent).not.toHaveBeenCalled()

      consoleErrorSpy.mockRestore()
    })
  })
})
