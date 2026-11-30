import { render, screen } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { useForm, FormProvider } from "react-hook-form"
import { describe, it, expect, vi, beforeEach } from "vitest"

import FloatingLabelSelect from "../../../../components/shared/forms/FloatingLabelSelect"

interface FormValues {
  foo: string
}

describe("FloatingLabelSelect (with Radix UI)", () => {
  const options = [
    { value: "A", label: "Option A" },
    { value: "B", label: "Option B" },
  ]
  let onSubmit: ReturnType<typeof vi.fn>

  beforeEach(() => {
    onSubmit = vi.fn()
  })

  const TestForm = ({ rules }: { rules?: Record<string, unknown> } = {}) => {
    const methods = useForm<FormValues>({ defaultValues: { foo: "" } })
    return (
      <FormProvider {...methods}>
        <form onSubmit={methods.handleSubmit(onSubmit)}>
          <FloatingLabelSelect
            name="foo"
            control={methods.control}
            id="foo"
            labelText="Foo Select"
            placeholder="Pick one"
            options={options}
            rules={rules}
            required
          />
          <button type="submit">Submit</button>
        </form>
      </FormProvider>
    )
  }

  it("renders trigger with placeholder", () => {
    render(<TestForm />)
    const trigger = screen.getByRole("combobox", { name: "Foo Select" })
    expect(trigger).toBeInTheDocument()
    expect(trigger).toHaveTextContent("Pick one")
  })

  //   TODO: This test isn't opening the radix select popover as expected, needs
  //   it("selects an option and submits correct value", async () => {
  //     render(<TestForm />)
  //     const trigger = screen.getByRole("combobox", { name: "Foo Select" })
  //     await userEvent.pointer({ target: trigger, keys: "[MouseLeft]" })

  //     const listbox = await screen.findByRole("listbox", {}, { timeout: 1000 })
  //     const optionB = within(listbox).getByText("Option B")
  //     await userEvent.click(optionB)

  //     // After selecting, trigger should display the selected label
  //     expect(trigger).toHaveTextContent("Option B")

  //     // Submit the form
  //     const submit = screen.getByRole("button", { name: /submit/i })
  //     await userEvent.click(submit)
  //     expect(onSubmit).toHaveBeenCalledWith(expect.objectContaining({ foo: "B" }))
  //   })

  it("shows validation error when not selected", async () => {
    render(<TestForm rules={{ required: "Required field" }} />)
    await userEvent.click(screen.getByRole("button", { name: /submit/i }))
    expect(await screen.findByText("Required field")).toBeInTheDocument()
  })
})
