import { createRef } from "react"
import { render, screen } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import type { FieldError } from "react-hook-form"
import FloatingLabelInput, {
  FloatingLabelInputProps,
} from "../../../../components/shared/forms/FloatingLabelInput"
import { describe, expect, it } from "vitest"

describe("FloatingLabelInput", () => {
  const defaultProps: FloatingLabelInputProps = {
    id: "test-input",
    labelText: "Test Label",
    placeholder: "Enter text",
  }

  it("renders input and label correctly", () => {
    render(<FloatingLabelInput {...defaultProps} />)

    const input = screen.getByPlaceholderText("Enter text")
    expect(input).toBeInTheDocument()
    expect(input).toHaveAttribute("id", "test-input")
    expect(input).not.toHaveAttribute("aria-invalid")

    const label = screen.getByText("Test Label")
    expect(label).toBeInTheDocument()
    expect(label).toHaveAttribute("for", "test-input")
  })

  it("applies required attributes when `required` is true", async () => {
    render(<FloatingLabelInput {...defaultProps} required />)

    const input = screen.getByPlaceholderText("Enter text")
    expect(input).toHaveAttribute("required")
    expect(input).toHaveAttribute("aria-required", "true")

    const asterisk = screen.getByText("*")
    expect(asterisk).toBeInTheDocument()
    expect(asterisk).toHaveAttribute("aria-hidden", "true")
  })

  it("displays error message and invalid styling when `error` is passed", () => {
    const error: FieldError = { type: "required", message: "Required field" }
    render(<FloatingLabelInput {...defaultProps} error={error} />)

    const input = screen.getByPlaceholderText("Enter text")
    expect(input).toHaveAttribute("aria-invalid", "true")
    expect(input).toHaveAttribute("data-invalid", "true")

    const label = screen.getByText("Test Label")
    expect(label).toHaveAttribute("data-invalid", "true")

    const errorMsg = screen.getByRole("alert")
    expect(errorMsg).toHaveTextContent("Required field")
  })

  it("forwards ref to the underlying input element", async () => {
    const ref = createRef<HTMLInputElement>()
    render(<FloatingLabelInput {...defaultProps} ref={ref} />)

    expect(ref.current).toBeInstanceOf(HTMLInputElement)

    ref.current?.focus()
    expect(ref.current).toHaveFocus()

    await userEvent.type(ref.current!, "hello")
    expect(ref.current).toHaveValue("hello")
  })
})
