import { screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import userEvent from "@testing-library/user-event"
import ProjectList from "../../../components/projects/ProjectList"
import { makeProject } from "../../fixtures"
import { renderWithProviders } from "../../test-utils"

// Child Mocks
vi.mock("../../../components/projects/ProjectStatusCircle", () => ({
  default: () => <span data-testid="status-circle-mock" />,
}))
vi.mock("../../../components/shared/StateMessage", () => ({
  default: () => <span data-testid="state-message-mock" />,
}))
vi.mock("../../../components/projects/ProjectCard", () => ({
  default: () => <span data-testid="project-card-mock" />,
}))
vi.mock("../../../components/shared/Loader", () => ({
  default: ({ isLoading }: { isLoading: boolean }) =>
    isLoading ? <span data-testid="loader-mock" /> : null,
}))
vi.mock("../../../components/projects/ProjectFilterPopover", () => ({
  ProjectFilterPopover: ({
    districtIds,
    statuses,
    onFiltersChange,
  }: {
    districtIds: number[]
    statuses: string[]
    onFiltersChange: (filters: {
      districts: number[]
      statuses: string[]
    }) => void
  }) => (
    <div data-testid="filter-popover-mock">
      <button
        data-testid="filter-test-button"
        onClick={() =>
          onFiltersChange({
            districts: [1, 2],
            statuses: ["ACTIVE"],
          })
        }>
        Apply Test Filters
      </button>
      <div data-testid="current-districts">{districtIds.join(",")}</div>
      <div data-testid="current-statuses">{statuses.join(",")}</div>
    </div>
  ),
}))

describe("ProjectList", () => {
  it("displays loading component", () => {
    renderWithProviders(<ProjectList />, {
      projectsCtx: {
        isLoading: true,
      },
    })
    expect(screen.getByTestId("loader-mock")).toBeInTheDocument()
  })

  it("does not display loading component when isLoading is false", () => {
    renderWithProviders(<ProjectList />, {
      projectsCtx: {
        isLoading: false,
      },
    })
    expect(screen.queryByTestId("loader-mock")).not.toBeInTheDocument()
  })

  it("renders project cards for each project", () => {
    const projectsCtx = {
      projects: [makeProject({ id: 1 }), makeProject({ id: 2 })],
    }

    renderWithProviders(<ProjectList />, {
      projectsCtx,
    })
    expect(screen.getAllByTestId("project-card-mock")).toHaveLength(2)
  })

  it("displays error message when there is an error", () => {
    const projectsCtx = {
      error: "Failed to load projects",
      isLoading: false,
    }

    renderWithProviders(<ProjectList />, {
      projectsCtx,
    })
    expect(screen.getAllByTestId("state-message-mock")).toHaveLength(1)
    expect(screen.queryByTestId("loader-mock")).not.toBeInTheDocument()
  })

  it("passes filter state to ProjectFilterPopover", () => {
    const projectsCtx = {
      districtIds: [1, 2],
      statuses: ["ACTIVE"],
    }

    renderWithProviders(<ProjectList />, {
      projectsCtx,
    })

    expect(screen.getByTestId("current-districts")).toHaveTextContent("1,2")
    expect(screen.getByTestId("current-statuses")).toHaveTextContent("ACTIVE")
  })

  it("calls setDistrictIds and setStatuses when filter popover changes filters", async () => {
    const user = userEvent.setup()
    const setDistrictIds = vi.fn()
    const setStatuses = vi.fn()
    const setPage = vi.fn()

    const projectsCtx = {
      districtIds: [],
      statuses: [],
      setDistrictIds,
      setStatuses,
      setPage,
    }

    renderWithProviders(<ProjectList />, {
      projectsCtx,
    })

    const filterButton = screen.getByTestId("filter-test-button")
    await user.click(filterButton)

    expect(setDistrictIds).toHaveBeenCalledWith([1, 2])
    expect(setStatuses).toHaveBeenCalledWith(["ACTIVE"])
    expect(setPage).toHaveBeenCalledWith(0)
  })

  it("does not offer project creation to a read-only user", () => {
    renderWithProviders(<ProjectList />, {
      userCtx: { canEdit: false, roles: [] },
    })

    expect(
      screen.queryByRole("button", { name: /new project/i })
    ).not.toBeInTheDocument()
    expect(
      screen.queryByRole("button", { name: /create new project/i })
    ).not.toBeInTheDocument()
  })
})
