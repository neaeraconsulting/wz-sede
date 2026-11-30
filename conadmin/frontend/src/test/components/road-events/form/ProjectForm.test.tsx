import React from "react"
import { render, screen, fireEvent, waitFor } from "@testing-library/react"
import { describe, test, expect, vi, beforeEach } from "vitest"
import { BrowserRouter } from "react-router-dom"
import { ProjectForm } from "../../../../components/road-events/form/ProjectForm"
import { makeProject } from "../../../fixtures"

// Create mock projects using fixtures
const mockProjects = [
  makeProject({
    id: 100,
    name: "Highway 101 Resurfacing",
    number: "PRJ-2024-001",
    description: "Complete resurfacing of Highway 101 between exits 15 and 20",
  }),
  makeProject({
    id: 101,
    name: "Bridge Repair Project",
    number: "PRJ-2024-002",
    description: "Structural repairs to Main Street Bridge",
  }),
]

let mockSearchResults = mockProjects

vi.mock("../../../../hooks/useProjects", () => ({
  useProjects: ({ searchQuery }: { searchQuery: string }) => ({
    projects: searchQuery && searchQuery.length > 1 ? mockSearchResults : [],
    loading: false,
  }),
}))

// Mock scrollIntoView
Object.defineProperty(Element.prototype, "scrollIntoView", {
  value: vi.fn(),
  writable: true,
})

const renderWithRouter = (ui: React.ReactElement) => {
  return render(<BrowserRouter>{ui}</BrowserRouter>)
}

describe("ProjectForm", () => {
  beforeEach(() => {
    mockSearchResults = mockProjects
  })

  describe("Search functionality", () => {
    test("should show search input when no project is selected", () => {
      const onProjectChange = vi.fn()

      renderWithRouter(<ProjectForm onProjectChange={onProjectChange} />)

      expect(
        screen.getByPlaceholderText("Search projects by name or number...")
      ).toBeInTheDocument()
      expect(screen.getByLabelText("Search Projects")).toBeInTheDocument()
    })

    test("should display search results when user types", async () => {
      const onProjectChange = vi.fn()

      renderWithRouter(<ProjectForm onProjectChange={onProjectChange} />)

      const searchInput = screen.getByPlaceholderText(
        "Search projects by name or number..."
      )
      fireEvent.change(searchInput, { target: { value: "Highway" } })

      await waitFor(() => {
        expect(screen.getByText("Highway 101 Resurfacing")).toBeInTheDocument()
      })

      expect(screen.getByText(/PRJ-2024-001/)).toBeInTheDocument()
    })

    test("should NOT show create new project option", async () => {
      const onProjectChange = vi.fn()

      renderWithRouter(<ProjectForm onProjectChange={onProjectChange} />)

      const searchInput = screen.getByPlaceholderText(
        "Search projects by name or number..."
      )
      fireEvent.change(searchInput, { target: { value: "New Project" } })

      await waitFor(() => {
        expect(searchInput).toBeInTheDocument()
      })

      expect(screen.queryByText(/Create new project/i)).not.toBeInTheDocument()
    })
  })

  describe("Project selection", () => {
    test("should display selected project when currentProject is provided", () => {
      const onProjectChange = vi.fn()

      renderWithRouter(
        <ProjectForm
          currentProject={mockProjects[0]}
          onProjectChange={onProjectChange}
        />
      )

      expect(screen.getByText("Highway 101 Resurfacing")).toBeInTheDocument()
      expect(
        screen.getByText("Project Number: PRJ-2024-001")
      ).toBeInTheDocument()
    })

    test("should show search results that can be selected", async () => {
      const onProjectChange = vi.fn()

      renderWithRouter(<ProjectForm onProjectChange={onProjectChange} />)

      const searchInput = screen.getByPlaceholderText(
        "Search projects by name or number..."
      )
      fireEvent.change(searchInput, { target: { value: "Highway" } })

      await waitFor(() => {
        expect(screen.getByText("Highway 101 Resurfacing")).toBeInTheDocument()
      })

      const options = screen.getAllByRole("option")
      expect(options.length).toBeGreaterThan(0)

      const targetOption = options.find((opt) =>
        opt.textContent?.includes("Highway 101 Resurfacing")
      )
      expect(targetOption).toBeDefined()
    })

    test("should allow removing selected project", async () => {
      const onProjectChange = vi.fn()

      renderWithRouter(
        <ProjectForm
          currentProject={mockProjects[0]}
          onProjectChange={onProjectChange}
        />
      )

      expect(screen.getByText("Highway 101 Resurfacing")).toBeInTheDocument()

      const removeButton = screen.getByText("Remove")
      fireEvent.click(removeButton)

      expect(onProjectChange).toHaveBeenCalledWith(null)
    })
  })

  describe("Loading state", () => {
    test("should show loader when projectLoading is true", () => {
      const onProjectChange = vi.fn()

      renderWithRouter(
        <ProjectForm projectLoading={true} onProjectChange={onProjectChange} />
      )

      expect(screen.getByRole("status")).toBeInTheDocument()
    })

    test("should not show search input when loading", () => {
      const onProjectChange = vi.fn()

      renderWithRouter(
        <ProjectForm projectLoading={true} onProjectChange={onProjectChange} />
      )

      expect(
        screen.queryByPlaceholderText("Search projects by name or number...")
      ).not.toBeInTheDocument()
    })
  })

  describe("Project display", () => {
    test("should show project number when available", () => {
      const onProjectChange = vi.fn()

      renderWithRouter(
        <ProjectForm
          currentProject={mockProjects[0]}
          onProjectChange={onProjectChange}
        />
      )

      expect(
        screen.getByText("Project Number: PRJ-2024-001")
      ).toBeInTheDocument()
    })

    test("should show project description when available", () => {
      const onProjectChange = vi.fn()

      renderWithRouter(
        <ProjectForm
          currentProject={mockProjects[0]}
          onProjectChange={onProjectChange}
        />
      )

      expect(
        screen.getByText(
          "Complete resurfacing of Highway 101 between exits 15 and 20"
        )
      ).toBeInTheDocument()
    })

    test("should truncate long descriptions in search results", async () => {
      mockSearchResults = [
        makeProject({
          id: 100,
          name: "Highway 101 Resurfacing",
          description:
            "This is a very long description that should be truncated when displayed in the search results to keep the UI clean and readable",
        }),
      ]

      const onProjectChange = vi.fn()

      renderWithRouter(<ProjectForm onProjectChange={onProjectChange} />)

      const searchInput = screen.getByPlaceholderText(
        "Search projects by name or number..."
      )
      fireEvent.change(searchInput, { target: { value: "Highway" } })

      await waitFor(() => {
        expect(screen.getByText("Highway 101 Resurfacing")).toBeInTheDocument()
      })

      const descriptionElement = screen.getByText(/This is a very long/)
      expect(descriptionElement.textContent).toContain("...")
    })
  })
})
