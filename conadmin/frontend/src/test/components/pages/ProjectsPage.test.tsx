import { AppRole } from "@client-api"
import { screen } from "@testing-library/react"
import { Route, Routes } from "react-router-dom"
import { describe, expect, it, vi } from "vitest"
import ProjectsPage from "../../../components/pages/ProjectsPage"
import { renderWithProviders } from "../../test-utils"

vi.mock("../../../providers/ProjectsProvider", () => ({
  ProjectsProvider: ({ children }: { children: React.ReactNode }) => children,
}))
vi.mock("../../../providers/ProjectProvider", () => ({
  ProjectProvider: ({ children }: { children: React.ReactNode }) => children,
}))
vi.mock("../../../components/projects/ProjectList", () => ({
  default: () => <div data-testid="project-list" />,
}))
vi.mock("../../../components/projects/ProjectCreate", () => ({
  default: () => <div data-testid="project-create" />,
}))
vi.mock("../../../components/projects/ProjectEdit", () => ({
  default: () => <div data-testid="project-edit" />,
}))
vi.mock("../../../components/projects/ProjectView", () => ({
  default: () => <div data-testid="project-view" />,
}))
vi.mock("../../../components/mapping/generic/MapLayerContainer", () => ({
  default: ({ children }: { children: React.ReactNode }) => children,
}))
vi.mock("../../../components/mapping/ProjectIndexLayers", () => ({
  default: () => null,
}))

const renderPage = (initialRoute: string, canEdit: boolean) =>
  renderWithProviders(
    <Routes>
      <Route path="/projects/*" element={<ProjectsPage />} />
    </Routes>,
    {
      initialRoute,
      userCtx: { canEdit, roles: canEdit ? [AppRole.Editor] : [] },
    }
  )

describe("ProjectsPage authorization routes", () => {
  it("allows an editor to open the edit route", () => {
    renderPage("/projects/42/edit", true)
    expect(screen.getByTestId("project-edit")).toBeInTheDocument()
  })

  it("redirects a read-only user from edit to the matching view", () => {
    renderPage("/projects/42/edit", false)
    expect(screen.getByTestId("project-view")).toBeInTheDocument()
    expect(screen.queryByTestId("project-edit")).not.toBeInTheDocument()
  })

  it("redirects a read-only user away from project creation", () => {
    renderPage("/projects/new", false)
    expect(screen.getByTestId("project-list")).toBeInTheDocument()
    expect(screen.queryByTestId("project-create")).not.toBeInTheDocument()
  })
})
