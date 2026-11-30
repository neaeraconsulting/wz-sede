import { describe, it, expect, vi, beforeEach } from "vitest"
import { render, screen } from "@testing-library/react"
import { GlobalMapProvider } from "../../providers/GlobalMapProvider"
import { useMapState } from "../../context/MapContext"

// Mock ArcGIS components
vi.mock("@arcgis/map-components/dist/components/arcgis-map", () => ({}))
vi.mock("@arcgis/map-components/dist/components/arcgis-zoom", () => ({}))
vi.mock("@arcgis/map-components/components/arcgis-layer-list", () => ({}))
vi.mock("@arcgis/map-components/components/arcgis-expand", () => ({}))
vi.mock("@arcgis/map-components/components/arcgis-fullscreen", () => ({}))
vi.mock("@arcgis/map-components/components/arcgis-home", () => ({}))
vi.mock("@arcgis/map-components/components/arcgis-locate", () => ({}))
vi.mock("@arcgis/map-components/components/arcgis-placement", () => ({}))

// Mock Calcite components
vi.mock("@esri/calcite-components", () => ({}))
vi.mock("@esri/calcite-components/components/calcite-button", () => ({}))
vi.mock("@esri/calcite-components/components/calcite-icon", () => ({}))

// Mock theme context
vi.mock("../../context/ThemeContext", () => ({
  useTheme: () => ({ theme: "light" }),
}))

// Mock MapLegend
vi.mock("../../components/mapping/MapLegend", () => ({
  MapLegend: () => null,
}))

// Mock Loader component
vi.mock("../../components/shared/Loader", () => ({
  default: ({ isLoading }: { isLoading: boolean }) => (
    <div data-testid="loader">{isLoading ? "Loading..." : "Ready"}</div>
  ),
}))

// Test component that uses the map context
const TestComponent = () => {
  const { isReady } = useMapState()
  return (
    <div data-testid="map-state">{isReady ? "Map Ready" : "Map Not Ready"}</div>
  )
}

describe("GlobalMapProvider", () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it("should render children", () => {
    render(
      <GlobalMapProvider>
        <div data-testid="child">Test Child</div>
      </GlobalMapProvider>
    )

    expect(screen.getByTestId("child")).toBeInTheDocument()
    expect(screen.getByText("Test Child")).toBeInTheDocument()
  })

  it("should provide map state context", () => {
    render(
      <GlobalMapProvider>
        <TestComponent />
      </GlobalMapProvider>
    )

    // Initially map should not be ready
    expect(screen.getByTestId("map-state")).toHaveTextContent("Map Not Ready")
  })

  it("should show loading state initially", () => {
    render(
      <GlobalMapProvider>
        <div>Content</div>
      </GlobalMapProvider>
    )

    expect(screen.getByTestId("loader")).toHaveTextContent("Loading...")
  })

  it("should render arcgis-map component", () => {
    const { container } = render(
      <GlobalMapProvider>
        <div>Content</div>
      </GlobalMapProvider>
    )

    // Check that arcgis-map element is in the DOM
    const arcgisMap = container.querySelector("arcgis-map")
    expect(arcgisMap).toBeInTheDocument()
  })

  it("should have correct basemap and initial settings", () => {
    const { container } = render(
      <GlobalMapProvider>
        <div>Content</div>
      </GlobalMapProvider>
    )

    const arcgisMap = container.querySelector("arcgis-map")
    expect(arcgisMap).toHaveAttribute("basemap", "streets-vector")
    expect(arcgisMap).toHaveAttribute("zoom", "6")
    expect(arcgisMap).toHaveAttribute(
      "center",
      "-107.32414511871119,43.11622818854866"
    )
  })

  it("should render map controls", () => {
    const { container } = render(
      <GlobalMapProvider>
        <div>Content</div>
      </GlobalMapProvider>
    )

    expect(container.querySelector("arcgis-fullscreen")).toBeInTheDocument()
    expect(container.querySelector("arcgis-zoom")).toBeInTheDocument()
    expect(container.querySelector("arcgis-expand")).toBeInTheDocument()
    expect(container.querySelector("arcgis-layer-list")).toBeInTheDocument()
  })
})
