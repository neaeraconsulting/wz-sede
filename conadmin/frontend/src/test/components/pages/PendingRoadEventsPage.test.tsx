import { screen } from "@testing-library/react"
import { describe, it, expect, vi } from "vitest"
import { Routes, Route } from "react-router-dom"
import PendingRoadEventsPage from "../../../components/pages/PendingRoadEventsPage"
import { makeRoadEvent, makeFakeRoadEventUpdateSource } from "../../fixtures"
import { renderWithProviders } from "../../test-utils"

// Mock all child components
vi.mock("../../../components/pending-road-events/PendingRoadEventList", () => ({
  default: () => <div data-testid="pending-road-event-list">List View</div>,
}))

vi.mock("../../../components/pending-road-events/PendingRoadEventEdit", () => ({
  default: () => <div data-testid="pending-road-event-edit">Edit View</div>,
}))

vi.mock("../../../components/pending-road-events/PendingRoadEventView", () => ({
  default: () => (
    <div data-testid="pending-road-event-view">Read-only View</div>
  ),
}))

vi.mock("../../../components/mapping/generic/MapLayerContainer", () => ({
  default: ({ children }: { children: React.ReactNode }) => (
    <div data-testid="map-layer-container">{children}</div>
  ),
}))

describe("PendingRoadEventsPage", () => {
  it("renders list view at index route", () => {
    renderWithProviders(
      <Routes>
        <Route
          path="/pending-road-events/*"
          element={<PendingRoadEventsPage />}
        />
      </Routes>,
      { initialRoute: "/pending-road-events" }
    )

    expect(screen.getByTestId("pending-road-event-list")).toBeInTheDocument()
  })

  it("renders edit view when state is provided", () => {
    const mockState = {
      pendingRoadEvent: makeRoadEvent({ id: 1 }),
      updateSource: makeFakeRoadEventUpdateSource(),
    }

    renderWithProviders(
      <Routes>
        <Route
          path="/pending-road-events/*"
          element={<PendingRoadEventsPage />}
        />
      </Routes>,
      {
        initialRoute: "/pending-road-events/edit",
        initialRouteState: mockState,
      }
    )

    expect(screen.getByTestId("pending-road-event-edit")).toBeInTheDocument()
  })

  it("redirects to list when edit route has no state", () => {
    renderWithProviders(
      <Routes>
        <Route
          path="/pending-road-events/*"
          element={<PendingRoadEventsPage />}
        />
      </Routes>,
      { initialRoute: "/pending-road-events/edit" }
    )

    // When redirected, should show the list view
    expect(screen.getByTestId("pending-road-event-list")).toBeInTheDocument()
  })

  it("renders the read-only view for a read-only user", () => {
    renderWithProviders(
      <Routes>
        <Route
          path="/pending-road-events/*"
          element={<PendingRoadEventsPage />}
        />
      </Routes>,
      {
        initialRoute: "/pending-road-events/edit",
        initialRouteState: {
          pendingRoadEvent: makeRoadEvent({ id: 1 }),
          updateSource: makeFakeRoadEventUpdateSource(),
        },
        userCtx: { canEdit: false, roles: [] },
      }
    )

    expect(screen.getByTestId("pending-road-event-view")).toBeInTheDocument()
    expect(
      screen.queryByTestId("pending-road-event-edit")
    ).not.toBeInTheDocument()
  })
})
