import { screen, waitFor } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { describe, it, expect, beforeEach, vi } from "vitest"
import { renderWithProviders, setMockParams } from "../../test-utils"
import { makeProject } from "../../fixtures"
import type { ProjectPutDto } from "@client-api"
import ProjectEdit from "../../../components/projects/ProjectEdit"
import { useProject } from "../../../hooks/useProject"

vi.mock("../../../hooks/useProject", () => ({
  useProject: vi.fn(),
}))

const mockUseProject = useProject as ReturnType<typeof vi.fn>

vi.mock("../../../components/projects/form/ProjectForm", () => ({
  ProjectForm: ({
    initialValues,
    onSubmit,
    onDelete,
  }: {
    initialValues: ProjectPutDto
    onSubmit: (data: ProjectPutDto) => void
    onDelete?: () => void
  }) => (
    <div data-testid="ProjectForm-mock">
      <button
        onClick={() => onSubmit({ ...initialValues, name: "Updated Project" })}>
        Submit
      </button>
      {onDelete && (
        <button onClick={onDelete} data-testid="delete-trigger">
          Delete
        </button>
      )}
    </div>
  ),
}))

vi.mock("../../../components/shared/StateMessage", () => ({
  default: () => <span data-testid="state-message-mock" />,
}))

vi.mock("../../../components/shared/Loader", () => ({
  default: ({ isLoading }: { isLoading: boolean }) =>
    isLoading ? <span data-testid="loader-mock" /> : null,
}))

vi.mock("../../../components/shared/Alert", () => ({
  Alert: ({ message, details }: { message: string; details?: string }) => (
    <div data-testid="alert-mock">
      {message} {details}
    </div>
  ),
}))

describe("ProjectEdit", () => {
  const mockUpdate = vi.fn()
  const mockReload = vi.fn()

  beforeEach(() => {
    vi.clearAllMocks()
    mockUpdate.mockResolvedValue({ success: true })

    // Default mock return value
    mockUseProject.mockReturnValue({
      project: undefined,
      isLoading: false,
      error: null,
      update: mockUpdate,
      updateError: null,
      isUpdating: false,
    })
  })

  it("renders the page title and back link", () => {
    renderWithProviders(<ProjectEdit />)
    expect(screen.getByText("Back to Project List")).toBeInTheDocument()
    expect(
      screen.getByRole("heading", { name: "Edit Project" })
    ).toBeInTheDocument()
  })

  it("shows loader when loading", () => {
    mockUseProject.mockReturnValue({
      project: undefined,
      isLoading: true,
      error: null,
      update: mockUpdate,
      updateError: null,
      isUpdating: false,
    })

    renderWithProviders(<ProjectEdit />)
    expect(screen.getByTestId("loader-mock")).toBeInTheDocument()
  })

  it("shows error message when project fails to load", () => {
    mockUseProject.mockReturnValue({
      project: undefined,
      isLoading: false,
      error: new Error("Failed to load"),
      update: mockUpdate,
      updateError: null,
      isUpdating: false,
    })

    renderWithProviders(<ProjectEdit />)
    expect(screen.getByTestId("state-message-mock")).toBeInTheDocument()
  })

  it("renders ProjectForm with project data", () => {
    const mockProject = makeProject({ id: 2, name: "Test Project" })

    mockUseProject.mockReturnValue({
      project: mockProject,
      isLoading: false,
      error: null,
      update: mockUpdate,
      updateError: null,
      isUpdating: false,
    })

    renderWithProviders(<ProjectEdit />)
    expect(screen.getByTestId("ProjectForm-mock")).toBeInTheDocument()
  })

  it("calls update and reload on successful form submission", async () => {
    const mockProject = makeProject({ id: 2, name: "Test Project" })
    setMockParams({ projectId: "2" })

    mockUseProject.mockReturnValue({
      project: mockProject,
      isLoading: false,
      error: null,
      update: mockUpdate,
      updateError: null,
      isUpdating: false,
    })

    renderWithProviders(<ProjectEdit />, {
      projectsCtx: { reload: mockReload },
    })

    await userEvent.click(screen.getByRole("button", { name: "Submit" }))

    await waitFor(() => {
      expect(mockUpdate).toHaveBeenCalledWith({
        ...mockProject,
        name: "Updated Project",
      })
      expect(mockReload).toHaveBeenCalled()
    })
  })

  it("shows error alert when update fails", () => {
    const mockProject = makeProject({ id: 2, name: "Test Project" })

    mockUseProject.mockReturnValue({
      project: mockProject,
      isLoading: false,
      error: null,
      update: mockUpdate,
      updateError: new Error("Update failed"),
      isUpdating: false,
    })

    renderWithProviders(<ProjectEdit />)

    const alert = screen.getByTestId("alert-mock")
    expect(alert).toBeInTheDocument()
    expect(alert.textContent).toContain("Failed to update project")
    expect(alert.textContent).toContain("Update failed")
  })

  it("does not reload when update fails", async () => {
    const mockProject = makeProject({ id: 2, name: "Test Project" })
    mockUpdate.mockResolvedValue({
      success: false,
      error: new Error("Update failed"),
    })

    mockUseProject.mockReturnValue({
      project: mockProject,
      isLoading: false,
      error: null,
      update: mockUpdate,
      updateError: null,
      isUpdating: false,
    })

    renderWithProviders(<ProjectEdit />, {
      projectsCtx: { reload: mockReload },
    })

    await userEvent.click(screen.getByRole("button", { name: "Submit" }))

    await waitFor(() => {
      expect(mockUpdate).toHaveBeenCalled()
    })

    expect(mockReload).not.toHaveBeenCalled()
  })

  it("renders delete button in form", () => {
    const mockProject = makeProject({ id: 2, name: "Test Project" })

    mockUseProject.mockReturnValue({
      project: mockProject,
      isLoading: false,
      error: null,
      update: mockUpdate,
      updateError: null,
      isUpdating: false,
    })

    renderWithProviders(<ProjectEdit />)
    expect(screen.getByTestId("delete-trigger")).toBeInTheDocument()
  })
})
