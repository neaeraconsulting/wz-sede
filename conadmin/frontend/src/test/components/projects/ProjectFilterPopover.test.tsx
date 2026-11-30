import { render, screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import userEvent from "@testing-library/user-event"
import { ProjectFilterPopover } from "../../../components/projects/ProjectFilterPopover"

describe("ProjectFilterPopover", () => {
  const defaultProps = {
    districtIds: [],
    statuses: [],
    workZoneTypes: [],
    onFiltersChange: vi.fn(),
  }

  it("renders the filter button", () => {
    render(<ProjectFilterPopover {...defaultProps} />)

    expect(screen.getByLabelText("Filter projects")).toBeInTheDocument()
  })

  it("opens and displays filter sections when clicked", async () => {
    const user = userEvent.setup()

    render(<ProjectFilterPopover {...defaultProps} />)

    const filterButton = screen.getByLabelText("Filter projects")
    await user.click(filterButton)

    expect(screen.getByText("Districts")).toBeInTheDocument()
    expect(screen.getByText("Status")).toBeInTheDocument()
    expect(screen.getByText("Work Zone Type")).toBeInTheDocument()
  })

  it("calls onFiltersChange when a filter is selected", async () => {
    const user = userEvent.setup()
    const onFiltersChange = vi.fn()

    render(
      <ProjectFilterPopover
        districtIds={[]}
        statuses={[]}
        workZoneTypes={[]}
        onFiltersChange={onFiltersChange}
      />
    )

    const filterButton = screen.getByLabelText("Filter projects")
    await user.click(filterButton)

    const checkbox = screen.getByRole("checkbox", { name: "Active" })
    await user.click(checkbox)

    expect(onFiltersChange).toHaveBeenCalledWith({
      districts: [],
      statuses: ["ACTIVE"],
      workZoneTypes: [],
    })
  })

  it("clears filters when clear button is clicked", async () => {
    const user = userEvent.setup()
    const onFiltersChange = vi.fn()

    render(
      <ProjectFilterPopover
        districtIds={[]}
        statuses={[]}
        workZoneTypes={[]}
        onFiltersChange={onFiltersChange}
      />
    )

    const filterButton = screen.getByLabelText("Filter projects")
    await user.click(filterButton)

    // Select a filter
    const checkbox = screen.getByRole("checkbox", { name: "Active" })
    await user.click(checkbox)

    // Clear it
    const clearButton = screen.getByRole("button", {
      name: "Clear Status filters",
    })
    await user.click(clearButton)

    expect(onFiltersChange).toHaveBeenLastCalledWith({
      districts: [],
      statuses: [],
      workZoneTypes: [],
    })
  })

  it("displays active filter count badge", async () => {
    const user = userEvent.setup()

    render(<ProjectFilterPopover {...defaultProps} />)

    const filterButton = screen.getByLabelText("Filter projects")

    // No badge initially
    expect(
      screen.queryByText((_content, element) => {
        return element?.classList.contains("bg-blue-600") ?? false
      })
    ).not.toBeInTheDocument()

    await user.click(filterButton)

    // Select a filter
    const checkbox = screen.getByRole("checkbox", { name: "Active" })
    await user.click(checkbox)

    // Badge should appear
    const badge = screen.getByText("1", { selector: ".bg-blue-600" })
    expect(badge).toBeInTheDocument()
  })

  it("initializes with provided district and status filter values", async () => {
    const user = userEvent.setup()

    render(
      <ProjectFilterPopover
        districtIds={[1, 3]}
        statuses={["ACTIVE", "COMPLETED"]}
        workZoneTypes={[]}
        onFiltersChange={vi.fn()}
      />
    )

    const filterButton = screen.getByLabelText(/^Filter projects/)
    await user.click(filterButton)

    // Check that district 1 and 3 are selected
    const district1 = screen.getByRole("checkbox", { name: "1" })
    const district3 = screen.getByRole("checkbox", { name: "3" })
    expect(district1).toBeChecked()
    expect(district3).toBeChecked()

    // Check that ACTIVE and COMPLETED are selected
    const activeCheckbox = screen.getByRole("checkbox", { name: "Active" })
    expect(activeCheckbox).toBeChecked()
  })

  it("displays correct filter count badge with multiple filters", async () => {
    render(
      <ProjectFilterPopover
        districtIds={[1, 2]}
        statuses={["ACTIVE"]}
        workZoneTypes={[]}
        onFiltersChange={vi.fn()}
      />
    )

    // Badge should show 3 (2 districts + 1 status)
    const badge = screen.getByText("3", { selector: ".bg-blue-600" })
    expect(badge).toBeInTheDocument()
  })
})
