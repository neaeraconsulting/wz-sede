import { render, screen, fireEvent } from "@testing-library/react"
import { describe, test, expect, vi } from "vitest"
import { BrowserRouter } from "react-router-dom"
import { ProjectDisplay } from "../../../../../components/road-events/form/project/ProjectDisplay"
import type { ProjectGetDto, RoadEventGetDto } from "@client-api"

const renderWithRouter = (ui: React.ReactElement) => {
  return render(<BrowserRouter>{ui}</BrowserRouter>)
}

describe("ProjectDisplay", () => {
  const mockProject: ProjectGetDto = {
    id: 1,
    name: "Highway 101 Resurfacing",
    number: "PRJ-2024-001",
    description: "Complete resurfacing project",
    status: "ACTIVE",
    startAt: new Date("2024-01-01"),
    endAt: new Date("2024-12-31"),
    devices: [],
    districts: [],
    createdAt: new Date(),
    updatedAt: new Date(),
    roadEvent: {} as unknown as RoadEventGetDto,
  }

  test("should display project name", () => {
    const onClear = vi.fn()
    renderWithRouter(<ProjectDisplay project={mockProject} onClear={onClear} />)

    expect(
      screen.getByRole("link", { name: "Highway 101 Resurfacing" })
    ).toHaveAttribute("href", "/projects/1/edit")
  })

  test("should display project number when available", () => {
    const onClear = vi.fn()
    renderWithRouter(<ProjectDisplay project={mockProject} onClear={onClear} />)

    expect(screen.getByText("Project Number: PRJ-2024-001")).toBeInTheDocument()
  })

  test("should display project description when available", () => {
    const onClear = vi.fn()
    renderWithRouter(<ProjectDisplay project={mockProject} onClear={onClear} />)

    expect(screen.getByText("Complete resurfacing project")).toBeInTheDocument()
  })

  test("should not display project number when not available", () => {
    const projectWithoutNumber = {
      ...mockProject,
      number: undefined,
    } as unknown as ProjectGetDto
    const onClear = vi.fn()
    renderWithRouter(
      <ProjectDisplay project={projectWithoutNumber} onClear={onClear} />
    )

    expect(screen.queryByText(/Project Number:/)).not.toBeInTheDocument()
  })

  test("should not display description when not available", () => {
    const projectWithoutDescription = { ...mockProject, description: undefined }
    const onClear = vi.fn()
    renderWithRouter(
      <ProjectDisplay project={projectWithoutDescription} onClear={onClear} />
    )

    expect(
      screen.queryByText("Complete resurfacing project")
    ).not.toBeInTheDocument()
  })

  test("should call onClear when remove button is clicked", () => {
    const onClear = vi.fn()
    renderWithRouter(<ProjectDisplay project={mockProject} onClear={onClear} />)

    const removeButton = screen.getByText("Remove")
    fireEvent.click(removeButton)

    expect(onClear).toHaveBeenCalledTimes(1)
  })

  test("should render remove button", () => {
    const onClear = vi.fn()
    renderWithRouter(<ProjectDisplay project={mockProject} onClear={onClear} />)

    expect(screen.getByText("Remove")).toBeInTheDocument()
  })
})
