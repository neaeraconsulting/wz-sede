import { screen } from "@testing-library/react"
import { describe, it, expect, vi, beforeEach } from "vitest"
import { PendingRoadSubEventsList } from "../../../../components/pending-road-events/road-sub-events/PendingRoadSubEventsList"
import { makeRoadSubEventFormData } from "../../../fixtures"
import { RoadSubEventGetDto as RoadSubEvent } from "@client-api"
import { renderWithProviders } from "../../../test-utils/renderWithProviders"

// Mock child components
vi.mock(
  "../../../../components/pending-road-events/road-sub-events/PendingRoadSubEventCard",
  () => ({
    PendingRoadSubEventCard: ({
      subEvent,
      subEventKey,
    }: {
      subEvent: RoadSubEvent
      subEventKey: string
    }) => (
      <div data-testid="pending-sub-event-card">
        Sub Event {subEvent.id} (Key: {subEventKey})
      </div>
    ),
  })
)

vi.mock("../../../../components/shared/Button", () => ({
  Button: ({
    children,
    onClick,
  }: {
    children: React.ReactNode
    onClick: () => void
  }) => (
    <button onClick={onClick} data-testid="button-mock">
      {children}
    </button>
  ),
}))

vi.mock("react-icons/pi", () => ({
  PiPlus: () => <span data-testid="plus-icon">+</span>,
}))

describe("PendingRoadSubEventsList", () => {
  const mockOnDecision = vi.fn()
  const mockOnAddNew = vi.fn()

  beforeEach(() => {
    // Mock the DOM structure for the portal
    const mapContainer = document.createElement("div")
    const esriView = document.createElement("div")
    esriView.className = "esri-view"
    mapContainer.appendChild(esriView)
    document.body.appendChild(mapContainer)
  })

  it("renders a card for each sub-event", () => {
    const subEvents = [
      makeRoadSubEventFormData({ id: 1 }),
      makeRoadSubEventFormData({ id: 2 }),
      makeRoadSubEventFormData({ id: 3 }),
    ]

    renderWithProviders(
      <PendingRoadSubEventsList
        subEvents={subEvents}
        subEventStatuses={new Map()}
        onDecision={mockOnDecision}
        onAddNew={mockOnAddNew}
      />
    )

    const cards = screen.getAllByTestId("pending-sub-event-card")
    expect(cards).toHaveLength(3)
    expect(screen.getByText("Sub Event 1 (Key: 1)")).toBeInTheDocument()
    expect(screen.getByText("Sub Event 2 (Key: 2)")).toBeInTheDocument()
    expect(screen.getByText("Sub Event 3 (Key: 3)")).toBeInTheDocument()
  })

  it("renders Add New Event button", () => {
    const subEvents = [makeRoadSubEventFormData({ id: 1 })]

    renderWithProviders(
      <PendingRoadSubEventsList
        subEvents={subEvents}
        subEventStatuses={new Map()}
        onDecision={mockOnDecision}
        onAddNew={mockOnAddNew}
      />
    )

    expect(screen.getByText("Add New Event")).toBeInTheDocument()
    expect(screen.getByTestId("plus-icon")).toBeInTheDocument()
  })

  it("calls onAddNew when Add New Event button is clicked", () => {
    const subEvents = [makeRoadSubEventFormData({ id: 1 })]

    renderWithProviders(
      <PendingRoadSubEventsList
        subEvents={subEvents}
        subEventStatuses={new Map()}
        onDecision={mockOnDecision}
        onAddNew={mockOnAddNew}
      />
    )

    screen.getByText("Add New Event").click()
    expect(mockOnAddNew).toHaveBeenCalled()
  })

  it("renders empty list with only Add New Event button", () => {
    renderWithProviders(
      <PendingRoadSubEventsList
        subEvents={[]}
        subEventStatuses={new Map()}
        onDecision={mockOnDecision}
        onAddNew={mockOnAddNew}
      />
    )

    expect(
      screen.queryByTestId("pending-sub-event-card")
    ).not.toBeInTheDocument()
    expect(screen.getByText("Add New Event")).toBeInTheDocument()
  })

  it("returns null when map container is not found", () => {
    // Remove the map container
    document.body.innerHTML = ""

    const { container } = renderWithProviders(
      <PendingRoadSubEventsList
        subEvents={[makeRoadSubEventFormData({ id: 1 })]}
        subEventStatuses={new Map()}
        onDecision={mockOnDecision}
        onAddNew={mockOnAddNew}
      />
    )

    expect(container.firstChild).toBeNull()
  })
})
