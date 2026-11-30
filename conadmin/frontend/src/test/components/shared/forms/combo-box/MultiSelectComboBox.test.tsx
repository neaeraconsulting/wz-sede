import { describe, it, expect, beforeAll, vi } from "vitest"
import { render, screen, within } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { MultiSelectComboBox } from "../../../../../components/shared/forms/combo-box/MultiSelectComboBox"

beforeAll(() => {
  Element.prototype.scrollIntoView =
    Element.prototype.scrollIntoView ?? (() => {})
})

const options = [
  { value: "boulder", label: "Boulder" },
  { value: "denver", label: "Denver" },
  { value: "fortcollins", label: "Fort Collins" },
]

const renderMulti = (
  props: Partial<Parameters<typeof MultiSelectComboBox>[0]> = {}
) => {
  const onInputValueChange = vi.fn()
  const onChange = vi.fn()

  render(
    <MultiSelectComboBox
      id="towns"
      labelText="Towns"
      inputValue={props.inputValue ?? ""}
      onInputValueChange={onInputValueChange}
      value={props.value ?? []}
      onChange={onChange}
      options={props.options ?? options}
      placeholder="Search towns..."
      {...props}
    />
  )

  const input = screen.getByRole("combobox")
  // Find the chevron button within the component (not chip remove buttons)
  const container = input.closest(".relative.w-full")!
  const toggle = within(container as HTMLElement).getByRole("button", {
    name: "",
  })

  return { onInputValueChange, onChange, input, toggle }
}

describe("MultiSelectComboBox", () => {
  it("renders with label", () => {
    renderMulti()
    expect(screen.getByLabelText("Towns")).toBeInTheDocument()
  })

  it("shows options on toggle click", async () => {
    const { toggle } = renderMulti()
    await userEvent.click(toggle)
    expect(await screen.findAllByRole("option")).toHaveLength(3)
  })

  it("calls onChange when option selected", async () => {
    const { toggle, onChange } = renderMulti()
    await userEvent.click(toggle)
    await userEvent.click(await screen.findByRole("option", { name: "Denver" }))
    expect(onChange).toHaveBeenCalledWith(["denver"])
  })

  it("renders chips for selected values", () => {
    renderMulti({
      value: ["boulder", "denver"],
      initialSelectedItems: [
        { value: "boulder", label: "Boulder" },
        { value: "denver", label: "Denver" },
      ],
    })
    expect(screen.getByText("Boulder")).toBeInTheDocument()
    expect(screen.getByText("Denver")).toBeInTheDocument()
  })

  it("removes chip on click", async () => {
    const { onChange } = renderMulti({
      value: ["boulder", "denver"],
      initialSelectedItems: [
        { value: "boulder", label: "Boulder" },
        { value: "denver", label: "Denver" },
      ],
    })

    await userEvent.click(screen.getByText("Boulder"))
    expect(onChange).toHaveBeenCalledWith(["denver"])
  })

  it("filters out selected options from dropdown", async () => {
    const { toggle } = renderMulti({
      value: ["boulder"],
      initialSelectedItems: [{ value: "boulder", label: "Boulder" }],
    })

    await userEvent.click(toggle)
    const opts = await screen.findAllByRole("option")
    expect(opts).toHaveLength(2)
    expect(screen.queryByRole("option", { name: "Boulder" })).toBeNull()
  })

  it("shows 'All options selected' when all selected", async () => {
    const { toggle } = renderMulti({
      value: ["boulder", "denver", "fortcollins"],
      initialSelectedItems: options,
    })

    await userEvent.click(toggle)
    expect(await screen.findByText("All options selected")).toBeInTheDocument()
  })

  it("shows error message", () => {
    renderMulti({ error: "Select at least one" })
    expect(screen.getByRole("alert")).toHaveTextContent("Select at least one")
  })

  it("calls onInputValueChange when typing", async () => {
    const { input, onInputValueChange } = renderMulti()
    await userEvent.type(input, "den")
    expect(onInputValueChange).toHaveBeenCalled()
  })
})
