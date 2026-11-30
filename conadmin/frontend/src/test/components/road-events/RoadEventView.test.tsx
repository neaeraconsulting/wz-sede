import { screen } from "@testing-library/react"
import { Route, Routes } from "react-router-dom"
import { beforeEach, describe, expect, it, vi } from "vitest"
import RoadEventView from "../../../components/road-events/RoadEventView"
import { makeProject, makeRoadEvent } from "../../fixtures"
import { renderWithProviders } from "../../test-utils"
import { useProject } from "../../../hooks/useProject"
import { useRoadEvent } from "../../../hooks/useRoadEvent"

vi.mock("../../../hooks/useProject")
vi.mock("../../../hooks/useRoadEvent")
vi.mock(
  "../../../components/shared/NotificationHistory/NotificationHistoryButton",
  () => ({
    NotificationHistoryButton: ({ recordId }: { recordId: string }) => (
      <button>History {recordId}</button>
    ),
  })
)
vi.mock("../../../components/road-events/RoadEventReadOnlyDetails", () => ({
  RoadEventReadOnlyDetails: () => <div data-testid="road-event-details" />,
}))

const mockUseProject = vi.mocked(useProject)
const mockUseRoadEvent = vi.mocked(useRoadEvent)

describe("RoadEventView", () => {
  beforeEach(() => {
    mockUseRoadEvent.mockReturnValue({
      roadEvent: makeRoadEvent({ id: 17, name: "I-25 Closure", projectId: 42 }),
      loading: false,
      error: null,
    } as ReturnType<typeof useRoadEvent>)
    mockUseProject.mockReturnValue({
      projectData: makeProject({ id: 42, name: "Bridge Project" }),
    } as ReturnType<typeof useProject>)
  })

  it("loads the requested event and links its assigned project", () => {
    renderWithProviders(
      <Routes>
        <Route path="/road-events/view/:id" element={<RoadEventView />} />
      </Routes>,
      { initialRoute: "/road-events/view/17" }
    )

    expect(mockUseRoadEvent).toHaveBeenCalledWith({
      roadEventId: 17,
      enabled: true,
    })
    expect(mockUseProject).toHaveBeenCalledWith({ projectId: 42 })
    expect(screen.getByText("I-25 Closure")).toBeInTheDocument()
    expect(
      screen.getByRole("link", { name: "Bridge Project" })
    ).toHaveAttribute("href", "/projects/42")
    expect(
      screen.getByRole("button", { name: "History 17" })
    ).toBeInTheDocument()
    expect(screen.getByTestId("road-event-details")).toBeInTheDocument()
  })
})
