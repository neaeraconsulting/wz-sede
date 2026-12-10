import { render, screen } from "@testing-library/react"
import { MemoryRouter } from "react-router-dom"
import { describe, expect, it, vi } from "vitest"
import PendingRoadEventView from "../../../components/pending-road-events/PendingRoadEventView"
import { makeRoadEvent, makeFakeRoadEventUpdateSource } from "../../fixtures"

vi.mock("../../../components/road-events/RoadEventReadOnlyDetails", () => ({
  RoadEventReadOnlyDetails: () => <div data-testid="road-event-details" />,
}))
vi.mock(
  "../../../components/pending-road-events/update-source/UpdateSourceCard",
  () => ({ default: () => <div data-testid="update-source" /> })
)

describe("PendingRoadEventView", () => {
  it("renders the pending event, update source, and existing-event link", () => {
    render(
      <MemoryRouter>
        <PendingRoadEventView
          pendingRoadEvent={makeRoadEvent({ name: "Pending Closure" })}
          existingRoadEvent={makeRoadEvent({ id: 22, name: "Current Closure" })}
          updateSource={makeFakeRoadEventUpdateSource()}
        />
      </MemoryRouter>
    )

    expect(screen.getByText("Pending Closure")).toBeInTheDocument()
    expect(
      screen.getByRole("link", { name: "Current Closure" })
    ).toHaveAttribute("href", "/road-events/view/22")
    expect(screen.getByTestId("update-source")).toBeInTheDocument()
    expect(screen.getByTestId("road-event-details")).toBeInTheDocument()
  })
})
