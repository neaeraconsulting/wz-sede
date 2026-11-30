import { screen, waitFor } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { describe, it, expect, beforeEach, vi } from "vitest"
import { mockNavigate, renderWithProviders } from "../../test-utils"
import { ProjectControllerApi } from "@client-api"
import { makeProject } from "../../fixtures"

import ProjectCreate from "../../../components/projects/ProjectCreate"

// Mock children
vi.mock("../../../components/projects/form/ProjectForm", () => ({
  ProjectForm: ({
    onSubmit,
  }: {
    onSubmit: (data: Record<string, unknown>) => void
  }) => (
    <span
      data-testid="ProjectForm-mock"
      onClick={() => onSubmit({ name: "Test Project" })}
    />
  ),
}))

describe("ProjectCreate", () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it("renders the back link", () => {
    renderWithProviders(<ProjectCreate />)
    expect(screen.getByText("Back to Project List")).toBeInTheDocument()
  })

  it("renders the page title", () => {
    renderWithProviders(<ProjectCreate />)
    expect(
      screen.getByRole("heading", { name: "New Project" })
    ).toBeInTheDocument()
  })

  it("renders the ProjectForm", () => {
    renderWithProviders(<ProjectCreate />)
    expect(screen.getByTestId("ProjectForm-mock")).toBeInTheDocument()
  })

  it("calls createProject, reload and navigate on successful submit", async () => {
    vi.spyOn(ProjectControllerApi.prototype, "addProject").mockResolvedValue(
      makeProject()
    )
    const mockReload = vi.fn()
    renderWithProviders(<ProjectCreate />, {
      projectsCtx: {
        reload: mockReload,
      },
    })

    await userEvent.click(screen.getByTestId("ProjectForm-mock"))

    await waitFor(() => {
      expect(mockReload).toHaveBeenCalled()
      expect(mockNavigate).toHaveBeenCalledWith("/projects")
    })
  })

  it("Displays error state when createProject rejects", async () => {
    vi.spyOn(ProjectControllerApi.prototype, "addProject").mockRejectedValue(
      new Error("API error")
    )
    renderWithProviders(<ProjectCreate />)
    await userEvent.click(screen.getByTestId("ProjectForm-mock"))
    expect(
      await screen.findByText("Failed to create project")
    ).toBeInTheDocument()
  })
})
