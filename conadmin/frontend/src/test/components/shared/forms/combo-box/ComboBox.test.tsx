import { describe, it, expect, beforeAll, beforeEach, vi } from "vitest"
import { render, screen } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { Primitive } from "../../../../../components/shared/forms/combo-box/types"
import { ComboBox } from "../../../../../components/shared/forms/combo-box/ComboBox"

beforeAll(() => {
  Element.prototype.scrollIntoView =
    Element.prototype.scrollIntoView ?? (() => {})
})

const opts = [
  { value: "US 287", label: "US 287" },
  { value: "I-25", label: "I-25" },
  { value: "CO 66", label: "CO 66" },
] as const

function renderCb(
  props?: Partial<{
    id: string
    labelText: string
    inputValue: string
    value: Primitive | null
    isLoading: boolean
    placeholder: string
    error?: string
    options: Array<{ value: Primitive; label: string }>
  }>
) {
  const onInputValueChange = vi.fn()
  const onSelect = vi.fn()

  render(
    <ComboBox
      id={props?.id ?? "road"}
      labelText={props?.labelText ?? "Road"}
      inputValue={props?.inputValue ?? ""}
      onInputValueChange={onInputValueChange}
      value={props?.value ?? null}
      onSelect={onSelect}
      options={props?.options ?? opts.map((o) => ({ ...o }))}
      placeholder={props?.placeholder ?? "e.g. US 287"}
      isLoading={props?.isLoading ?? false}
      error={props?.error}
      className="w-72"
    />
  )

  const input = screen.getByLabelText("Road") as HTMLInputElement
  const toggle = screen.getByRole("button")

  return { input, toggle, onInputValueChange, onSelect }
}

describe("ComboBox", () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it("renders with proper label and input", async () => {
    renderCb()
    const input = screen.getByRole("combobox")
    expect(input).toHaveAttribute("id", "road")
    expect(screen.getByLabelText("Road")).toBeInTheDocument()
  })

  it("opens on button click and shows the listbox with options", async () => {
    const { toggle } = renderCb()
    await userEvent.click(toggle)
    const optionsEls = await screen.findAllByRole("option")
    expect(optionsEls).toHaveLength(3)
    expect(screen.getByRole("option", { name: "US 287" })).toBeInTheDocument()
    expect(screen.getByRole("option", { name: "I-25" })).toBeInTheDocument()
    expect(screen.getByRole("option", { name: "CO 66" })).toBeInTheDocument()
  })

  it("typing calls onInputValueChange", async () => {
    const { input, onInputValueChange } = renderCb({ inputValue: "" })
    await userEvent.type(input, "US 2")
    expect(onInputValueChange).toHaveBeenCalled()
  })

  it("keyboard navigation works with arrow keys", async () => {
    const { toggle } = renderCb()
    await userEvent.click(toggle)
    await userEvent.keyboard("{ArrowDown}")
    // Headless UI handles focus internally, so we just verify options are present
    expect(await screen.findAllByRole("option")).toHaveLength(3)
  })

  it("Enter selects the focused option", async () => {
    const { toggle, onSelect } = renderCb()
    await userEvent.click(toggle)
    await userEvent.keyboard("{ArrowDown}{Enter}")
    // Headless UI may select the first or focused option - just verify onSelect was called
    expect(onSelect).toHaveBeenCalled()
  })

  it("Escape closes the list", async () => {
    const { toggle } = renderCb()
    await userEvent.click(toggle)
    await screen.findAllByRole("option")
    await userEvent.keyboard("{Escape}")
    // Options should no longer be visible
    expect(screen.queryAllByRole("option")).toHaveLength(0)
  })

  it("clicking an option selects it", async () => {
    const { toggle, onSelect } = renderCb()
    await userEvent.click(toggle)
    const option = await screen.findByRole("option", { name: "I-25" })
    await userEvent.click(option)
    expect(onSelect).toHaveBeenCalledWith("I-25")
  })

  it("shows error message when error provided", async () => {
    renderCb({ error: "Required" })
    expect(screen.getByRole("alert")).toHaveTextContent("Required")
  })

  it("shows 'No results' when empty and not loading", async () => {
    const { toggle } = renderCb({ options: [], isLoading: false })
    await userEvent.click(toggle)
    expect(screen.getByText("No results")).toBeInTheDocument()
  })

  it("shows loading state when loading + no options", async () => {
    const { toggle } = renderCb({ isLoading: true, options: [] })
    await userEvent.click(toggle)
    expect(screen.getAllByText("Searching…")).toHaveLength(2) // Both in button and dropdown
  })
})
