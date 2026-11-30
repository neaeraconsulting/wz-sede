import { screen, fireEvent, waitFor } from "@testing-library/react"
import { describe, it, expect, vi, beforeEach } from "vitest"
import { PendingRoadSubEventForm } from "../../../../components/pending-road-events/road-sub-events/PendingRoadSubEventForm"
import { makeRoadSubEventFormData } from "../../../fixtures"
import { SubEventDecision } from "../../../../utils/road-sub-event/types"
import { RoadSubEventPutDtoLayerTypeEnum as LayerType } from "@client-api"
import { useRouteSearch } from "../../../../hooks/gis/useRouteSearch"
import { useMapState } from "../../../../context/MapContext"
import { renderWithProviders } from "../../../test-utils"

// Mock hooks
vi.mock("../../../../hooks/gis/useRouteSearch")
vi.mock("../../../../context/MapContext")

// Mock console.log to suppress form submission output
const consoleLogSpy = vi.spyOn(console, "log").mockImplementation(() => {})

// Mock form components
vi.mock("../../../../components/shared/forms/FloatingLabelInput", () => ({
  default: ({ labelText }: { labelText: string }) => (
    <input aria-label={labelText} />
  ),
}))

vi.mock("../../../../components/shared/forms/FloatingLabelSelect", () => ({
  default: ({ labelText }: { labelText: string }) => (
    <select aria-label={labelText}></select>
  ),
}))

vi.mock("../../../../components/shared/forms/combo-box/ComboBox", () => ({
  ComboBox: ({ labelText }: { labelText: string }) => (
    <input aria-label={labelText} />
  ),
}))

vi.mock("../../../../components/shared/Button", () => ({
  Button: ({
    children,
    onClick,
    type,
  }: {
    children: React.ReactNode
    onClick?: () => void
    type?: string
  }) => (
    <button onClick={onClick} type={type as "button" | "submit" | "reset"}>
      {children}
    </button>
  ),
}))

vi.mock("../../../../components/shared/Pill", () => ({
  Pill: ({ children }: { children: React.ReactNode }) => (
    <span>{children}</span>
  ),
}))

vi.mock(
  "../../../../components/road-sub-events/shared/layers/BaseLayerForm",
  () => ({
    BaseLayerForm: () => <div data-testid="base-layer-form">Base Layer</div>,
  })
)

vi.mock(
  "../../../../components/road-sub-events/shared/layers/SpeedReductionLayerForm",
  () => ({
    SpeedReductionLayerForm: () => (
      <div data-testid="speed-reduction-layer-form">Speed Reduction</div>
    ),
  })
)

vi.mock(
  "../../../../components/road-sub-events/shared/layers/WorkerPresenceLayerForm",
  () => ({
    WorkerPresenceLayerForm: () => (
      <div data-testid="worker-presence-layer-form">Worker Presence</div>
    ),
  })
)

vi.mock("../../../../utils/road-sub-event/displayUtils", () => ({
  getTypeIcon: () => <span data-testid="type-icon" />,
  toRouteOptions: () => [],
}))

vi.mock("../../../../components/mapping/RouteSearchLayers", () => ({
  default: () => <div data-testid="route-search-layers" />,
}))

describe("PendingRoadSubEventForm", () => {
  const mockOnDecision = vi.fn()
  const mockOnCardToggle = vi.fn()

  beforeEach(() => {
    vi.clearAllMocks()
    consoleLogSpy.mockClear()

    // Set up default mock implementations for hooks
    vi.mocked(useRouteSearch).mockReturnValue({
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
    })

    vi.mocked(useMapState).mockReturnValue({
      isReady: false,
      context: null,
      zoomToAll: undefined,
      legendSections: new Map(),
      registerLegend: () => {},
      unregisterLegend: () => {},
    })
  })

  it("renders form with basic fields", async () => {
    const subEvent = makeRoadSubEventFormData({
      id: 1,
      route: "I-80",
      layerType: LayerType.Base,
    })

    renderWithProviders(
      <PendingRoadSubEventForm
        subEvent={subEvent}
        subEventKey="1"
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    await waitFor(() => {
      expect(screen.getByLabelText("Road Event Type")).toBeInTheDocument()
    })

    expect(screen.getByLabelText("Road Event Type")).toBeInTheDocument()
    expect(screen.getByLabelText("Route")).toBeInTheDocument()
    expect(screen.getByLabelText("Direction")).toBeInTheDocument()
    expect(screen.getByLabelText("Start MP")).toBeInTheDocument()
    expect(screen.getByLabelText("End MP")).toBeInTheDocument()
  })

  it("renders NEW pill", async () => {
    const subEvent = makeRoadSubEventFormData({ id: 1 })

    renderWithProviders(
      <PendingRoadSubEventForm
        subEvent={subEvent}
        subEventKey="1"
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    await waitFor(() => {
      expect(screen.getByText("NEW")).toBeInTheDocument()
    })
  })

  it("renders Accept and Reject buttons", async () => {
    const subEvent = makeRoadSubEventFormData({ id: 1 })

    renderWithProviders(
      <PendingRoadSubEventForm
        subEvent={subEvent}
        subEventKey="1"
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    await waitFor(() => {
      expect(screen.getByText("Accept")).toBeInTheDocument()
    })

    expect(screen.getByText("Reject")).toBeInTheDocument()
  })

  it("calls onDecision when Reject is clicked", async () => {
    const subEvent = makeRoadSubEventFormData({ id: 1 })

    renderWithProviders(
      <PendingRoadSubEventForm
        subEvent={subEvent}
        subEventKey="test-key"
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    await waitFor(() => {
      expect(screen.getByText("Reject")).toBeInTheDocument()
    })

    fireEvent.click(screen.getByText("Reject"))
    await waitFor(() => {
      expect(mockOnDecision).toHaveBeenCalledWith(
        "test-key",
        SubEventDecision.Rejected
      )
    })
  })

  it("calls onDecision when Accept is clicked", async () => {
    const subEvent = makeRoadSubEventFormData({ id: 1 })

    renderWithProviders(
      <PendingRoadSubEventForm
        subEvent={subEvent}
        subEventKey="test-key"
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    await waitFor(() => {
      expect(screen.getByText(/Accept/)).toBeInTheDocument()
    })

    fireEvent.click(screen.getByText(/Accept/))
    await waitFor(() => {
      expect(mockOnDecision).toHaveBeenCalledWith(
        "test-key",
        SubEventDecision.Accepted,
        expect.any(Object)
      )
    })
  })

  it("renders BaseLayerForm for Base layer type", async () => {
    const subEvent = makeRoadSubEventFormData({
      id: 1,
      layerType: LayerType.Base,
    })

    renderWithProviders(
      <PendingRoadSubEventForm
        subEvent={subEvent}
        subEventKey="1"
        onDecision={mockOnDecision}
        onCardToggle={mockOnCardToggle}
      />
    )

    await waitFor(() => {
      expect(screen.getByTestId("base-layer-form")).toBeInTheDocument()
    })
  })
})
