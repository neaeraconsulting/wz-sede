import { render, screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import userEvent from "@testing-library/user-event"
import { FilterPopover } from "../../../../components/shared/FilterPopover"
import type { FilterSectionConfig } from "../../../../components/shared/FilterPopover"

describe("FilterPopover", () => {
  const sections: FilterSectionConfig[] = [
    {
      key: "status",
      title: "Status",
      options: [
        { value: "active", label: "Active" },
        { value: "inactive", label: "Inactive" },
        { value: "pending", label: "Pending" },
      ],
    },
    {
      key: "category",
      title: "Category",
      options: [
        { value: "a", label: "Category A" },
        { value: "b", label: "Category B" },
      ],
    },
  ]

  const defaultProps = {
    ariaLabel: "Filter items",
    sections,
    initialValues: {},
    onFiltersChange: vi.fn(),
  }

  it("renders the filter button", () => {
    render(<FilterPopover {...defaultProps} />)

    expect(screen.getByLabelText("Filter items")).toBeInTheDocument()
  })

  it("opens popover and displays filter sections when clicked", async () => {
    const user = userEvent.setup()

    render(<FilterPopover {...defaultProps} />)

    await user.click(screen.getByLabelText("Filter items"))

    expect(screen.getByText("Status")).toBeInTheDocument()
    expect(screen.getByText("Category")).toBeInTheDocument()
  })

  it("renders all options within sections", async () => {
    const user = userEvent.setup()

    render(<FilterPopover {...defaultProps} />)

    await user.click(screen.getByLabelText("Filter items"))

    expect(screen.getByRole("checkbox", { name: "Active" })).toBeInTheDocument()
    expect(
      screen.getByRole("checkbox", { name: "Inactive" })
    ).toBeInTheDocument()
    expect(
      screen.getByRole("checkbox", { name: "Category A" })
    ).toBeInTheDocument()
    expect(
      screen.getByRole("checkbox", { name: "Category B" })
    ).toBeInTheDocument()
  })

  it("calls onFiltersChange when a filter is selected", async () => {
    const user = userEvent.setup()
    const onFiltersChange = vi.fn()

    render(
      <FilterPopover {...defaultProps} onFiltersChange={onFiltersChange} />
    )

    await user.click(screen.getByLabelText("Filter items"))
    await user.click(screen.getByRole("checkbox", { name: "Active" }))

    expect(onFiltersChange).toHaveBeenCalledWith({
      status: ["active"],
      category: [],
    })
  })

  it("calls onFiltersChange with multiple selections", async () => {
    const user = userEvent.setup()
    const onFiltersChange = vi.fn()

    render(
      <FilterPopover {...defaultProps} onFiltersChange={onFiltersChange} />
    )

    await user.click(screen.getByLabelText("Filter items"))
    await user.click(screen.getByRole("checkbox", { name: "Active" }))
    await user.click(screen.getByRole("checkbox", { name: "Category A" }))

    expect(onFiltersChange).toHaveBeenLastCalledWith({
      status: ["active"],
      category: ["a"],
    })
  })

  it("initializes with filter values", async () => {
    const user = userEvent.setup()

    render(
      <FilterPopover
        {...defaultProps}
        initialValues={{
          status: ["active", "pending"],
          category: ["b"],
        }}
      />
    )

    await user.click(screen.getByLabelText("Filter items (3 active)"))

    expect(screen.getByRole("checkbox", { name: "Active" })).toBeChecked()
    expect(screen.getByRole("checkbox", { name: "Pending" })).toBeChecked()
    expect(screen.getByRole("checkbox", { name: "Inactive" })).not.toBeChecked()
    expect(screen.getByRole("checkbox", { name: "Category B" })).toBeChecked()
  })

  it("does not show badge when no filters are active", () => {
    render(<FilterPopover {...defaultProps} />)

    const badge = screen.queryByText((_content, element) => {
      return element?.classList.contains("bg-blue-600") ?? false
    })

    expect(badge).not.toBeInTheDocument()
  })

  it("shows badge with active filter count", () => {
    render(
      <FilterPopover
        {...defaultProps}
        initialValues={{
          status: ["active", "pending"],
          category: ["a"],
        }}
      />
    )

    const badge = screen.getByText("3", { selector: ".bg-blue-600" })
    expect(badge).toBeInTheDocument()
  })

  it("updates badge count when filters change", async () => {
    const user = userEvent.setup()

    render(<FilterPopover {...defaultProps} />)

    await user.click(screen.getByLabelText("Filter items"))
    await user.click(screen.getByRole("checkbox", { name: "Active" }))

    const badge = screen.getByText("1", { selector: ".bg-blue-600" })
    expect(badge).toBeInTheDocument()
  })

  it("updates aria label with active filter count", async () => {
    const user = userEvent.setup()

    render(<FilterPopover {...defaultProps} />)

    await user.click(screen.getByLabelText("Filter items"))
    await user.click(screen.getByRole("checkbox", { name: "Active" }))

    expect(screen.getByLabelText("Filter items (1 active)")).toBeInTheDocument()
  })

  it("clears section filters when clear button is clicked", async () => {
    const user = userEvent.setup()
    const onFiltersChange = vi.fn()

    render(
      <FilterPopover
        {...defaultProps}
        initialValues={{ status: ["active"], category: [] }}
        onFiltersChange={onFiltersChange}
      />
    )

    await user.click(screen.getByLabelText("Filter items (1 active)"))
    await user.click(
      screen.getByRole("button", { name: "Clear Status filters" })
    )

    expect(onFiltersChange).toHaveBeenCalledWith({
      status: [],
      category: [],
    })
  })

  it("hides sections with no options", async () => {
    const user = userEvent.setup()

    const sectionsWithEmpty: FilterSectionConfig[] = [
      {
        key: "status",
        title: "Status",
        options: [{ value: "active", label: "Active" }],
      },
      {
        key: "empty",
        title: "Empty Section",
        options: [],
      },
    ]

    render(
      <FilterPopover
        {...defaultProps}
        sections={sectionsWithEmpty}
        initialValues={{}}
      />
    )

    await user.click(screen.getByLabelText("Filter items"))

    expect(screen.getByText("Status")).toBeInTheDocument()
    expect(screen.queryByText("Empty Section")).not.toBeInTheDocument()
  })

  it("filters out invalid initial values", async () => {
    const user = userEvent.setup()

    render(
      <FilterPopover
        {...defaultProps}
        initialValues={{
          status: ["active", "invalid_value"],
          category: ["nonexistent"],
        }}
      />
    )

    await user.click(screen.getByLabelText("Filter items (1 active)"))

    expect(screen.getByRole("checkbox", { name: "Active" })).toBeChecked()
    expect(
      screen.getByRole("checkbox", { name: "Category A" })
    ).not.toBeChecked()
    expect(
      screen.getByRole("checkbox", { name: "Category B" })
    ).not.toBeChecked()
  })

  it("updates when initialValues prop changes", async () => {
    const user = userEvent.setup()

    const { rerender } = render(
      <FilterPopover {...defaultProps} initialValues={{ status: ["active"] }} />
    )

    await user.click(screen.getByLabelText("Filter items (1 active)"))
    expect(screen.getByRole("checkbox", { name: "Active" })).toBeChecked()

    rerender(
      <FilterPopover
        {...defaultProps}
        initialValues={{ status: ["inactive"] }}
      />
    )

    expect(screen.getByRole("checkbox", { name: "Active" })).not.toBeChecked()
    expect(screen.getByRole("checkbox", { name: "Inactive" })).toBeChecked()
  })
})
