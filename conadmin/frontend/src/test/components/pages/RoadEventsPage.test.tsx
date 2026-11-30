import { AppRole } from "@client-api"
import { screen } from "@testing-library/react"
import { Route, Routes } from "react-router-dom"
import { describe, expect, it, vi } from "vitest"
import RoadEventsPage from "../../../components/pages/RoadEventsPage"
import { renderWithProviders } from "../../test-utils"

vi.mock("../../../providers/RoadEventsProvider", () => ({
  RoadEventsProvider: ({ children }: { children: React.ReactNode }) => children,
}))
vi.mock("../../../providers/ProjectProvider", () => ({
  ProjectProvider: ({ children }: { children: React.ReactNode }) => children,
}))
vi.mock("../../../components/road-events/RoadEventList", () => ({
  default: () => <div data-testid="road-event-list" />,
}))
vi.mock("../../../components/road-events/RoadEventEdit", () => ({
  default: () => <div data-testid="road-event-edit" />,
}))
vi.mock("../../../components/road-events/RoadEventView", () => ({
  default: () => <div data-testid="road-event-view" />,
}))
vi.mock("../../../components/mapping/generic/MapLayerContainer", () => ({
  default: ({ children }: { children: React.ReactNode }) => children,
}))
vi.mock("../../../components/mapping/RoadEventIndexLayers", () => ({
  default: () => null,
}))

const renderPage = (canEdit: boolean) =>
  renderWithProviders(
    <Routes>
      <Route path="/road-events/*" element={<RoadEventsPage />} />
    </Routes>,
    {
      initialRoute: "/road-events/edit/42",
      userCtx: { canEdit, roles: canEdit ? [AppRole.Editor] : [] },
    }
  )

describe("RoadEventsPage authorization routes", () => {
  it("allows an editor to open the edit route", () => {
    renderPage(true)
    expect(screen.getByTestId("road-event-edit")).toBeInTheDocument()
  })

  it("redirects a read-only user from edit to the matching view", () => {
    renderPage(false)
    expect(screen.getByTestId("road-event-view")).toBeInTheDocument()
    expect(screen.queryByTestId("road-event-edit")).not.toBeInTheDocument()
  })
})
