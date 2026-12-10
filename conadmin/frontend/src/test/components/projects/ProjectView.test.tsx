import { screen } from "@testing-library/react"
import { Route, Routes } from "react-router-dom"
import { beforeEach, describe, expect, it, vi } from "vitest"
import ProjectView from "../../../components/projects/ProjectView"
import { makeContact, makeProject, makeRoadEvent } from "../../fixtures"
import { renderWithProviders } from "../../test-utils"
import { useProject } from "../../../hooks/useProject"

vi.mock("../../../hooks/useProject")
vi.mock(
  "../../../components/shared/NotificationHistory/NotificationHistoryButton",
  () => ({
    NotificationHistoryButton: ({ recordId }: { recordId: string }) => (
      <button>History {recordId}</button>
    ),
  })
)
vi.mock("../../../components/road-events/RoadEventReadOnlyDetails", () => ({
  RoadEventReadOnlyDetails: ({
    showProjectManagedFields,
  }: {
    showProjectManagedFields?: boolean
  }) => (
    <div
      data-testid="road-event-details"
      data-show-project-managed-fields={String(showProjectManagedFields)}
    />
  ),
}))
vi.mock("../../../components/field-devices/DevicesFormSection", () => ({
  DevicesFormSection: () => <div data-testid="devices" />,
}))
vi.mock("../../../components/mapping/FieldDevicesLayers", () => ({
  default: () => <div data-testid="device-layers" />,
}))

const mockUseProject = vi.mocked(useProject)

describe("ProjectView", () => {
  beforeEach(() => {
    mockUseProject.mockReturnValue({
      projectData: makeProject({
        id: 42,
        name: "I-80 Bridge Project",
        number: "P-42",
        contacts: [],
      }),
      isLoading: false,
      error: null,
    } as ReturnType<typeof useProject>)
  })

  it("loads and renders the requested project as read-only", () => {
    const projectStart = new Date("2025-02-01T00:00:00Z")
    const projectEnd = new Date("2025-02-28T00:00:00Z")
    const roadEventStart = new Date("2025-03-01T00:00:00Z")
    const roadEventEnd = new Date("2025-03-31T00:00:00Z")
    mockUseProject.mockReturnValue({
      projectData: makeProject({
        id: 42,
        name: "I-80 Bridge Project",
        number: "P-42",
        description: "Project-owned description",
        startAt: projectStart,
        endAt: projectEnd,
        roadEvent: makeRoadEvent({
          startDate: roadEventStart,
          endDate: roadEventEnd,
          description: "Road-event description",
        }),
        contacts: [],
      }),
      isLoading: false,
      error: null,
    } as ReturnType<typeof useProject>)

    renderWithProviders(
      <Routes>
        <Route path="/projects/:projectId" element={<ProjectView />} />
      </Routes>,
      { initialRoute: "/projects/42" }
    )

    expect(mockUseProject).toHaveBeenCalledWith({ projectId: 42 })
    expect(screen.getByText("I-80 Bridge Project")).toBeInTheDocument()
    expect(screen.getByText("P-42")).toBeInTheDocument()
    expect(screen.getByText("Project-owned description")).toBeInTheDocument()
    expect(
      screen.getByText(roadEventStart.toLocaleString())
    ).toBeInTheDocument()
    expect(screen.getByText(roadEventEnd.toLocaleString())).toBeInTheDocument()
    expect(
      screen.queryByText(projectStart.toLocaleString())
    ).not.toBeInTheDocument()
    expect(
      screen.queryByText(projectEnd.toLocaleString())
    ).not.toBeInTheDocument()
    expect(
      screen.getByRole("button", { name: "History 42" })
    ).toBeInTheDocument()
    expect(screen.getByTestId("road-event-details")).toHaveAttribute(
      "data-show-project-managed-fields",
      "false"
    )
    expect(screen.getByTestId("devices")).toBeInTheDocument()
    expect(screen.getByTestId("device-layers")).toBeInTheDocument()
  })

  it("renders contacts, contractor details, districts, and an external link", () => {
    mockUseProject.mockReturnValue({
      projectData: makeProject({
        id: 42,
        districts: [1, 3],
        hyperlink: "https://example.test/project/42",
        contacts: [makeContact()],
        contractor: {
          id: 7,
          active: true,
          name: "Acme Construction",
          phone: "307-555-0100",
          addr1: "100 Main Street",
          city: "Cheyenne",
          state: "WY",
          zip: "82001",
        },
      }),
      isLoading: false,
      error: null,
    } as ReturnType<typeof useProject>)

    renderWithProviders(
      <Routes>
        <Route path="/projects/:projectId" element={<ProjectView />} />
      </Routes>,
      { initialRoute: "/projects/42" }
    )

    expect(screen.getByText("1, 3")).toBeInTheDocument()
    expect(screen.getByRole("link", { name: "John Doe" })).toHaveAttribute(
      "href",
      "mailto:x@x"
    )
    expect(screen.getByText("Acme Construction")).toBeInTheDocument()
    expect(screen.getByText("Address:").parentElement).toHaveTextContent(
      "100 Main Street Cheyenne, WY 82001"
    )
    expect(
      screen.getByRole("link", { name: "https://example.test/project/42" })
    ).toHaveAttribute("href", "https://example.test/project/42")
  })
})
