import { screen } from "@testing-library/react"
import { describe, it, expect, vi } from "vitest"

vi.mock("../../../components/projects/ProjectStatusCircle", () => ({
  default: () => <div data-testid="status-circle-mock" />,
}))
vi.mock("../../../components/projects/ProjectCardFooter", () => ({
  default: () => <div data-testid="footer-mock" />,
}))
vi.mock("../../../components/projects/ProjectCardContact", () => ({
  default: () => <div data-testid="contactCreateDto-mock" />,
}))

import ProjectCard from "../../../components/projects/ProjectCard"
import {
  makeContact,
  makeProject,
  makeRoadEvent,
  makeRoadSubEvent,
} from "../../fixtures"
import { renderWithProviders } from "../../test-utils"

describe("ProjectCard (with all children mocked)", () => {
  it("renders the project name", () => {
    renderWithProviders(
      <ProjectCard project={makeProject({ name: "Mock Project" })} />
    )
    expect(screen.getByText("Mock Project")).toBeInTheDocument()
  })

  it("renders the project hyperlink", () => {
    renderWithProviders(
      <ProjectCard
        project={makeProject({
          hyperlink: "https://example.com",
        })}
      />
    )
    const link = screen.getByRole("link", {
      name: "https://example.com",
    })
    expect(link).toHaveAttribute("href", "https://example.com")
    expect(link).toHaveAttribute("target", "_blank")
    expect(link).toHaveAttribute("rel", "noopener noreferrer")
    expect(link).toHaveTextContent("https://example.com")
  })

  it("renders the project description", () => {
    renderWithProviders(
      <ProjectCard project={makeProject({ description: "Mock Description" })} />
    )
    expect(screen.getByText("Mock Description")).toBeInTheDocument()
  })

  it("renders the project description", () => {
    renderWithProviders(
      <ProjectCard project={makeProject({ description: "Mock Description" })} />
    )
    expect(screen.getByText("Mock Description")).toBeInTheDocument()
  })

  it("renders the project number", () => {
    renderWithProviders(
      <ProjectCard project={makeProject({ number: "NUM-123" })} />
    )
    expect(screen.getByText("NUM-123")).toBeInTheDocument()
  })

  it("renders the project notes", () => {
    renderWithProviders(
      <ProjectCard project={makeProject({ notes: "Mock Notes" })} />
    )
    expect(screen.getByText("Mock Notes")).toBeInTheDocument()
  })

  it("does NOT render the location icon/text when roadSubEvents is empty", () => {
    const { container } = renderWithProviders(
      <ProjectCard
        project={{
          ...makeProject({
            roadEvent: makeRoadEvent({
              roadSubEvents: [],
              externalId: 0,
              name: "",
            }),
          }),
        }}
      />
    )
    // the <FaLocationDot> icon has class "text-xs", and no <span> with location text
    expect(container.querySelector("svg.text-xs")).toBeNull()
    expect(screen.queryByText(/to/)).toBeNull()
  })

  it("renders the location icon correct text when 1 roadSubEvents is provided", () => {
    const project = makeProject({
      roadEvent: makeRoadEvent({
        roadSubEvents: [
          makeRoadSubEvent({
            route: "Road A",
            milePostStart: 1,
            milePostEnd: 2,
            cardinalDirection: "Northbound",
          }),
        ],
      }),
    })
    const { container } = renderWithProviders(<ProjectCard project={project} />)

    // icon is present
    expect(container.querySelector("svg.text-sm")).toBeInTheDocument()
    // and the location string shows up
    expect(screen.getByText("Road A 1 to 2 (Northbound)")).toBeInTheDocument()
  })

  it("renders the location icon and correct text when multiple roadSubEvents are provided", () => {
    const project = makeProject({
      roadEvent: makeRoadEvent({
        roadSubEvents: [
          makeRoadSubEvent({
            route: "Road A",
          }),
          makeRoadSubEvent({
            route: "Road B",
          }),
        ],
      }),
    })
    const { container } = renderWithProviders(<ProjectCard project={project} />)

    expect(container.querySelector("svg.text-sm")).toBeInTheDocument()
    expect(screen.getByText("Road A + 1 sections")).toBeInTheDocument()
  })

  // Ensure children are properly mounted
  it("mounts the mocked status circle", () => {
    renderWithProviders(<ProjectCard project={makeProject()} />)
    expect(screen.getByTestId("status-circle-mock")).toBeInTheDocument()
  })

  it("mounts the mocked footer", () => {
    renderWithProviders(<ProjectCard project={makeProject()} />)
    expect(screen.getByTestId("footer-mock")).toBeInTheDocument()
  })

  it("renders mocked contacts when provided", () => {
    renderWithProviders(
      <ProjectCard
        project={{
          ...makeProject(),
          contacts: [makeContact({ id: 1 }), makeContact({ id: 2 })],
        }}
      />
    )
    expect(screen.getAllByTestId("contactCreateDto-mock")).toHaveLength(2)
  })

  it("does not render contacts when none are provided", () => {
    renderWithProviders(<ProjectCard project={makeProject()} />)
    expect(
      screen.queryByTestId("contactCreateDto-mock")
    ).not.toBeInTheDocument()
  })

  it("renders delete button in expanded view", async () => {
    const { container } = renderWithProviders(
      <ProjectCard project={makeProject({ name: "Test Project" })} />
    )

    // Find and click the expand button (details element)
    const details = container.querySelector("details")
    if (details) {
      details.open = true
    }

    // Delete button should be visible when expanded
    expect(screen.getByRole("button", { name: /delete/i })).toBeInTheDocument()
  })

  it("shows only read-only actions to a read-only user", () => {
    renderWithProviders(<ProjectCard project={makeProject({ id: 123 })} />, {
      projectsCtx: { highlightedProjectId: 123 },
      userCtx: { canEdit: false, roles: [] },
    })

    expect(screen.getByRole("button", { name: "View" })).toBeInTheDocument()
    expect(
      screen.queryByRole("button", { name: "Edit" })
    ).not.toBeInTheDocument()
    expect(
      screen.queryByRole("button", { name: /delete/i })
    ).not.toBeInTheDocument()
  })
})
