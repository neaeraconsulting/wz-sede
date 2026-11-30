import { describe, it, expect } from "vitest"
import { render } from "@testing-library/react"
import { Combobox } from "@headlessui/react"
import { BaseComboBox } from "../../../../../components/shared/forms/combo-box/BaseComboBox"

// BaseComboBox must be rendered inside a Combobox context
const renderBase = (props: Partial<Parameters<typeof BaseComboBox>[0]> = {}) =>
  render(
    <Combobox value={null} onChange={() => {}}>
      <BaseComboBox
        id="test-id"
        labelText="Test Label"
        hasOptions={false}
        optionsContent={null}
        {...props}>
        <input data-testid="child-input" />
      </BaseComboBox>
    </Combobox>
  )

describe("BaseComboBox", () => {
  it("renders default state", () => {
    const { container } = renderBase()
    expect(container.firstChild).toMatchSnapshot()
  })

  it("renders with error state", () => {
    const { container } = renderBase({ error: "Required field" })
    expect(container.firstChild).toMatchSnapshot()
  })

  it("renders with required indicator", () => {
    const { container } = renderBase({ required: true })
    expect(container.firstChild).toMatchSnapshot()
  })

  it("renders loading state", () => {
    const { container } = renderBase({ isLoading: true, hasOptions: false })
    expect(container.firstChild).toMatchSnapshot()
  })

  it("renders with options content", () => {
    const { container } = renderBase({
      hasOptions: true,
      optionsContent: <div data-testid="options">Options here</div>,
    })
    expect(container.firstChild).toMatchSnapshot()
  })

  it("renders with footer", () => {
    const { container } = renderBase({
      hasOptions: true,
      optionsContent: <div>Options</div>,
      footer: <button>Add new</button>,
    })
    expect(container.firstChild).toMatchSnapshot()
  })

  it("renders page background variant", () => {
    const { container } = renderBase({ background: "page" })
    expect(container.firstChild).toMatchSnapshot()
  })
})
