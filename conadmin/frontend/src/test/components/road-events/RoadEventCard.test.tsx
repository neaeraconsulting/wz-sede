import { screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import RoadEventCard from "../../../components/road-events/RoadEventCard"
import { makeRoadEvent } from "../../fixtures"
import { renderWithProviders } from "../../test-utils"

vi.mock("../../../components/road-events/RoadEventStatusCircle", () => ({
  default: () => <span data-testid="status-circle" />,
}))
vi.mock("../../../components/road-events/RoadEventCardFooter", () => ({
  default: () => <span data-testid="card-footer" />,
}))
vi.mock("../../../components/shared/ExpandableCard", () => ({
  default: ({
    summary,
    actions,
    children,
  }: {
    summary: React.ReactNode
    actions: React.ReactNode
    children: React.ReactNode
  }) => (
    <div>
      {summary}
      {actions}
      {children}
    </div>
  ),
}))

describe("RoadEventCard authorization", () => {
  it("shows edit and delete actions to an editor", () => {
    renderWithProviders(
      <RoadEventCard roadEvent={makeRoadEvent({ id: 12 })} />,
      { roadEventsCtx: { highlightedRoadEventId: 12 } }
    )

    expect(screen.getByRole("button", { name: "Edit" })).toBeInTheDocument()
    expect(screen.getByRole("button", { name: /delete/i })).toBeInTheDocument()
  })

  it("shows only the view action to a read-only user", () => {
    renderWithProviders(
      <RoadEventCard roadEvent={makeRoadEvent({ id: 12 })} />,
      {
        roadEventsCtx: { highlightedRoadEventId: 12 },
        userCtx: { canEdit: false, roles: [] },
      }
    )

    expect(screen.getByRole("button", { name: "View" })).toBeInTheDocument()
    expect(
      screen.queryByRole("button", { name: "Edit" })
    ).not.toBeInTheDocument()
    expect(
      screen.queryByRole("button", { name: /delete/i })
    ).not.toBeInTheDocument()
  })
})
