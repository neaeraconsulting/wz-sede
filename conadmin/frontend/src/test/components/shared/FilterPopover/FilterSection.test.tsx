import { render, screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import userEvent from "@testing-library/user-event"
import { FilterSection } from "../../../../components/shared/FilterPopover/FilterSection"

describe("FilterSection", () => {
  const defaultItems = [
    { value: "active", label: "Active" },
    { value: "inactive", label: "Inactive" },
    { value: "pending", label: "Pending" },
  ]

  it("renders the section title", () => {
    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set()}
        onChange={vi.fn()}
      />
    )

    expect(screen.getByText("Status")).toBeInTheDocument()
  })

  it("renders all filter options", () => {
    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set()}
        onChange={vi.fn()}
      />
    )

    expect(screen.getByRole("checkbox", { name: "Active" })).toBeInTheDocument()
    expect(
      screen.getByRole("checkbox", { name: "Inactive" })
    ).toBeInTheDocument()
    expect(
      screen.getByRole("checkbox", { name: "Pending" })
    ).toBeInTheDocument()
  })

  it("renders the All checkbox", () => {
    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set()}
        onChange={vi.fn()}
      />
    )

    expect(screen.getByRole("checkbox", { name: "All" })).toBeInTheDocument()
  })

  it("shows selected items as checked", () => {
    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set(["active", "pending"])}
        onChange={vi.fn()}
      />
    )

    expect(screen.getByRole("checkbox", { name: "Active" })).toBeChecked()
    expect(screen.getByRole("checkbox", { name: "Inactive" })).not.toBeChecked()
    expect(screen.getByRole("checkbox", { name: "Pending" })).toBeChecked()
  })

  it("calls onChange when toggling an item", async () => {
    const user = userEvent.setup()
    const onChange = vi.fn()

    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set(["active"])}
        onChange={onChange}
      />
    )

    await user.click(screen.getByRole("checkbox", { name: "Inactive" }))

    expect(onChange).toHaveBeenCalledWith(new Set(["active", "inactive"]))
  })

  it("removes item from selection when unchecking", async () => {
    const user = userEvent.setup()
    const onChange = vi.fn()

    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set(["active", "inactive"])}
        onChange={onChange}
      />
    )

    await user.click(screen.getByRole("checkbox", { name: "Active" }))

    expect(onChange).toHaveBeenCalledWith(new Set(["inactive"]))
  })

  it("selects all items when clicking All checkbox", async () => {
    const user = userEvent.setup()
    const onChange = vi.fn()

    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set()}
        onChange={onChange}
      />
    )

    await user.click(screen.getByRole("checkbox", { name: "All" }))

    expect(onChange).toHaveBeenCalledWith(
      new Set(["active", "inactive", "pending"])
    )
  })

  it("deselects all items when clicking All checkbox with all selected", async () => {
    const user = userEvent.setup()
    const onChange = vi.fn()

    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set(["active", "inactive", "pending"])}
        onChange={onChange}
      />
    )

    await user.click(screen.getByRole("checkbox", { name: "All" }))

    expect(onChange).toHaveBeenCalledWith(new Set())
  })

  it("shows All checkbox as checked when all items are selected", () => {
    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set(["active", "inactive", "pending"])}
        onChange={vi.fn()}
      />
    )

    expect(screen.getByRole("checkbox", { name: "All" })).toBeChecked()
  })

  it("clears all selections when Clear button is clicked", async () => {
    const user = userEvent.setup()
    const onChange = vi.fn()

    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set(["active", "pending"])}
        onChange={onChange}
      />
    )

    await user.click(
      screen.getByRole("button", { name: "Clear Status filters" })
    )

    expect(onChange).toHaveBeenCalledWith(new Set())
  })

  it("disables Clear button when no items are selected", () => {
    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set()}
        onChange={vi.fn()}
      />
    )

    expect(
      screen.getByRole("button", { name: "Clear Status filters" })
    ).toBeDisabled()
  })

  it("enables Clear button when items are selected", () => {
    render(
      <FilterSection
        title="Status"
        items={defaultItems}
        selected={new Set(["active"])}
        onChange={vi.fn()}
      />
    )

    expect(
      screen.getByRole("button", { name: "Clear Status filters" })
    ).toBeEnabled()
  })
})
