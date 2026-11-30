import { screen, fireEvent } from "@testing-library/react"
import { describe, it, expect, beforeEach, vi } from "vitest"

// Mock hooks
vi.mock("../../../../hooks/gis/useRouteSearch", () => ({
  useRouteSearch: vi.fn(() => ({
    query: "",
    setQuery: vi.fn(),
    selectedRouteId: null,
    selectedGeometry: null,
    hoveredRouteId: null,
    setHoveredRouteId: vi.fn(),
    areaSearchExtent: null,
    searching: false,
    areaSearching: false,
    generatingRoute: false,
    searchError: null,
    areaSearchError: null,
    milepostError: null,
    options: [],
    displayCandidates: [],
    handleRouteSelect: vi.fn(),
    handleSearchArea: vi.fn(),
    handleRouteClick: vi.fn(),
    handleInputChange: vi.fn(),
  })),
}))

vi.mock("../../../../context/MapContext", () => ({
  useMapState: vi.fn(() => ({
    isReady: true,
    context: {
      mainMap: { map: null },
      view: null,
      center: [0, 0],
      zoom: 10,
      isReady: true,
    },
  })),
}))

// Mock components
vi.mock("../../../../components/mapping/generic/GeoJsonLayer", () => ({
  default: () => <div data-testid="geojson-layer" />,
}))

vi.mock("../../../../components/mapping/RouteSearchLayers", () => ({
  default: () => <div data-testid="route-search-layers" />,
}))

vi.mock("@arcgis/core/renderers/SimpleRenderer.js", () => ({
  default: vi.fn(() => ({})),
}))

vi.mock("../../../../utils/mapping/Symbols", () => ({
  mileMarkerLabel: {},
}))

import { RoadSubEventForm } from "../../../../components/road-sub-events/RoadSubEventForm"
import { makeRoadSubEventFormData } from "../../../fixtures"
import { renderWithProviders } from "../../../test-utils"

describe("RoadSubEventForm", () => {
  const mockOnSave = vi.fn()
  const mockOnCardToggle = vi.fn()
  const baseEvent = makeRoadSubEventFormData({
    id: 1,
    milePostStart: 10,
    milePostEnd: 20,
    commonRouteNames: ["US-287"],
  })

  const renderForm = () =>
    renderWithProviders(
      <RoadSubEventForm
        subEvent={baseEvent}
        onSave={mockOnSave}
        onCardToggle={mockOnCardToggle}
      />
    )

  beforeEach(() => {
    vi.clearAllMocks()
  })

  it("renders all form fields", async () => {
    renderForm()

    expect(screen.getByLabelText(/road event type/i)).toBeInTheDocument()
    expect(screen.getByLabelText("Route")).toBeInTheDocument()
    expect(screen.getByLabelText(/start mp/i)).toBeInTheDocument()
    expect(screen.getByLabelText(/end mp/i)).toBeInTheDocument()
  })

  it("renders action buttons", () => {
    renderForm()

    expect(screen.getByText("Cancel")).toBeInTheDocument()
    expect(screen.getByText(/Update/i)).toBeInTheDocument()
  })

  it("calls onCardToggle when Cancel button is clicked", () => {
    renderForm()

    fireEvent.click(screen.getByText("Cancel"))
    expect(mockOnCardToggle).toHaveBeenCalledOnce()
  })

  it("pre-fills form fields with subEvent data", () => {
    renderForm()

    expect(screen.getByLabelText(/start mp/i)).toHaveValue(10)
    expect(screen.getByLabelText(/end mp/i)).toHaveValue(20)
  })
})
