import { render, screen } from "@testing-library/react"
import { describe, it, expect, vi } from "vitest"
import { PendingRoadSubEventCard } from "../../../../components/pending-road-events/road-sub-events/PendingRoadSubEventCard"
import { makeRoadSubEventFormData } from "../../../fixtures"
import { SubEventDecision } from "../../../../utils/road-sub-event/types"

// Mock child components
vi.mock("../../../../components/shared/ExpandableCard", () => ({
  default: ({
    summary,
    actions,
  }: {
    summary: React.ReactNode
    actions: React.ReactNode
  }) => (
    <div data-testid="expandable-card-mock">
      <div data-testid="card-summary">{summary}</div>
      <div data-testid="card-actions">{actions}</div>
    </div>
  ),
}))

vi.mock("../../../../components/shared/Pill", () => ({
  Pill: ({
    children,
    variant,
  }: {
    children: React.ReactNode
    variant: string
  }) => <span data-testid={`pill-${variant}`}>{children}</span>,
}))

vi.mock("../../../../utils/road-sub-event/displayUtils", () => ({
  getTypeIcon: () => <span data-testid="type-icon" />,
  getTypeLabel: () => "Test Type",
}))

describe("PendingRoadSubEventCard", () => {
  const mockOnDecision = vi.fn()
  const mockOnCardToggle = vi.fn()

  it("renders card with NEW pill when no id is present", () => {
    const subEvent = makeRoadSubEventFormData({ id: undefined, route: "I-80" })

    render(
      <PendingRoadSubEventCard
        subEvent={subEvent}
        subEventKey="1"
        status={SubEventDecision.None}
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    expect(screen.getByTestId("pill-new")).toBeInTheDocument()
    expect(screen.getByText("NEW")).toBeInTheDocument()
  })

  it("renders card with EDITED pill when id is present", () => {
    const subEvent = makeRoadSubEventFormData({ id: 1, route: "I-80" })

    render(
      <PendingRoadSubEventCard
        subEvent={subEvent}
        subEventKey="1"
        status={SubEventDecision.None}
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    expect(screen.getByTestId("pill-change")).toBeInTheDocument()
    expect(screen.getByText("EDITED")).toBeInTheDocument()
  })

  it("displays type icon and label", () => {
    const subEvent = makeRoadSubEventFormData({ id: 1 })

    render(
      <PendingRoadSubEventCard
        subEvent={subEvent}
        subEventKey="1"
        status={SubEventDecision.None}
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    expect(screen.getByTestId("type-icon")).toBeInTheDocument()
    expect(screen.getByText("Test Type")).toBeInTheDocument()
  })

  it("displays formatted location with route and mile posts", () => {
    const subEvent = makeRoadSubEventFormData({
      id: 1,
      route: "I-80",
      milePostStart: 10,
      milePostEnd: 15,
      cardinalDirection: "Northbound",
    })

    render(
      <PendingRoadSubEventCard
        subEvent={subEvent}
        subEventKey="1"
        status={SubEventDecision.None}
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    expect(screen.getByText(/I-80 10 to 15 Northbound/)).toBeInTheDocument()
  })

  it("displays 'Location TBD' when no location data is available", () => {
    const subEvent = makeRoadSubEventFormData({
      id: 1,
      route: undefined,
      milePostStart: undefined,
      milePostEnd: undefined,
      cardinalDirection: undefined,
    })

    render(
      <PendingRoadSubEventCard
        subEvent={subEvent}
        subEventKey="1"
        status={SubEventDecision.None}
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    expect(screen.getByText(/Location Not Set/)).toBeInTheDocument()
  })

  it("renders ACCEPT and REJECT buttons", () => {
    const subEvent = makeRoadSubEventFormData({ id: 1 })

    render(
      <PendingRoadSubEventCard
        subEvent={subEvent}
        subEventKey="1"
        status={SubEventDecision.None}
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    expect(screen.getByText(/ACCEPT/)).toBeInTheDocument()
    expect(screen.getByText(/REJECT/)).toBeInTheDocument()
  })

  it("calls onAccept when ACCEPT button is clicked", () => {
    const subEvent = makeRoadSubEventFormData({ id: 123 })

    render(
      <PendingRoadSubEventCard
        subEvent={subEvent}
        subEventKey="123"
        status={SubEventDecision.None}
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    screen.getByText(/ACCEPT/).click()
    expect(mockOnDecision).toHaveBeenCalledWith(
      "123",
      SubEventDecision.Accepted,
      undefined
    )
  })

  it("calls onReject when REJECT button is clicked", () => {
    const subEvent = makeRoadSubEventFormData({ id: 456 })

    render(
      <PendingRoadSubEventCard
        subEvent={subEvent}
        subEventKey="456"
        status={SubEventDecision.None}
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    screen.getByText(/REJECT/).click()
    expect(mockOnDecision).toHaveBeenCalledWith(
      "456",
      SubEventDecision.Rejected,
      undefined
    )
  })

  it("renders within an ExpandableCard", () => {
    const subEvent = makeRoadSubEventFormData({ id: 1 })

    render(
      <PendingRoadSubEventCard
        subEvent={subEvent}
        subEventKey="1"
        status={SubEventDecision.None}
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    expect(screen.getByTestId("expandable-card-mock")).toBeInTheDocument()
  })
})
