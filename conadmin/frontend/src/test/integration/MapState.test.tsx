import { describe, it, expect, vi } from "vitest"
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

vi.mock("../../context/ThemeContext", () => ({
  useTheme: () => ({ theme: "light" }),
}))

vi.mock("../../components/mapping/MapLegend", () => ({
  MapLegend: () => null,
}))

vi.mock("../../components/shared/Loader", () => ({
  default: () => <div data-testid="loader">Loading</div>,
}))

const MapStateDisplay = () => {
  const { isReady, context } = useMapState()

  return (
    <div>
      <div data-testid="is-ready">{isReady ? "true" : "false"}</div>
      <div data-testid="has-context">{context ? "true" : "false"}</div>
    </div>
  )
}

describe("Map State Integration", () => {
  it("should integrate GlobalMapProvider with map hooks", () => {
    render(
      <GlobalMapProvider>
        <MapStateDisplay />
      </GlobalMapProvider>
    )

    // Initially should not be ready
    expect(screen.getByTestId("is-ready")).toHaveTextContent("false")
    expect(screen.getByTestId("has-context")).toHaveTextContent("false")
  })

  it("should provide layout structure", () => {
    const { container } = render(
      <GlobalMapProvider>
        <div data-testid="content">App Content</div>
      </GlobalMapProvider>
    )

    expect(screen.getByTestId("content")).toBeInTheDocument()
    expect(
      container.querySelector(".flex.h-screen.flex-col")
    ).toBeInTheDocument()
  })
})
