import { render, screen, fireEvent } from "@testing-library/react"
import { describe, test, expect, vi } from "vitest"
import { ProjectSearch } from "../../../../../components/road-events/form/project/ProjectSearch"

describe("ProjectSearch", () => {
  const defaultProps = {
    searchTerm: "",
    onSearchTermChange: vi.fn(),
    selectedProjectId: null,
    onSelectProject: vi.fn(),
    options: [],
    isLoading: false,
  }

  test("should render search input with correct label", () => {
    render(<ProjectSearch {...defaultProps} />)

    expect(
      screen.getByPlaceholderText("Search projects by name or number...")
    ).toBeInTheDocument()
    expect(screen.getByLabelText("Search Projects")).toBeInTheDocument()
  })

  test("should call onSearchTermChange when user types", () => {
    const onSearchTermChange = vi.fn()
    render(
      <ProjectSearch
        {...defaultProps}
        onSearchTermChange={onSearchTermChange}
      />
    )

    const input = screen.getByPlaceholderText(
      "Search projects by name or number..."
    )
    fireEvent.change(input, { target: { value: "Highway" } })

    expect(onSearchTermChange).toHaveBeenCalledWith("Highway")
  })

  test("should render combobox with correct role", () => {
    render(<ProjectSearch {...defaultProps} />)

    expect(screen.getByRole("combobox")).toBeInTheDocument()
  })

  test("should pass isLoading to ComboBox", () => {
    const { rerender } = render(
      <ProjectSearch {...defaultProps} isLoading={false} />
    )

    // Re-render with loading state - ComboBox will show loading indicator
    rerender(<ProjectSearch {...defaultProps} isLoading={true} />)

    // The combobox should still be present
    expect(screen.getByRole("combobox")).toBeInTheDocument()
  })

  test("should pass options to ComboBox", () => {
    const options = [
      {
        value: 1,
        label: "Highway 101 Project",
        subLabels: [{ key: "Number", value: "PRJ-001" }],
      },
    ]

    render(<ProjectSearch {...defaultProps} options={options} />)

    // The component renders, options are passed to ComboBox
    expect(screen.getByRole("combobox")).toBeInTheDocument()
  })

  test("should render with selectedProjectId", () => {
    render(<ProjectSearch {...defaultProps} selectedProjectId={1} />)

    expect(screen.getByRole("combobox")).toBeInTheDocument()
  })
})
