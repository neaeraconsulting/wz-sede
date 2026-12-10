import { render, screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import userEvent from "@testing-library/user-event"
import { Popover } from "../../../components/shared/Popover"

describe("Popover", () => {
  it("opens popover when trigger is clicked", async () => {
    const user = userEvent.setup()

    render(
      <Popover trigger={<button>Open Menu</button>}>
        <div>Popover content</div>
      </Popover>
    )

    const trigger = screen.getByRole("button", { name: "Open Menu" })
    await user.click(trigger)

    expect(screen.getByText("Popover content")).toBeInTheDocument()
  })

  it("closes popover when trigger is clicked again", async () => {
    const user = userEvent.setup()

    render(
      <Popover trigger={<button>Open Menu</button>}>
        <div>Popover content</div>
      </Popover>
    )

    const trigger = screen.getByRole("button", { name: "Open Menu" })
    await user.click(trigger)
    expect(screen.getByText("Popover content")).toBeInTheDocument()

    await user.click(trigger)
    expect(screen.queryByText("Popover content")).not.toBeInTheDocument()
  })

  it("calls onOpenChange when popover state changes", async () => {
    const user = userEvent.setup()
    const onOpenChange = vi.fn()

    render(
      <Popover trigger={<button>Open Menu</button>} onOpenChange={onOpenChange}>
        <div>Popover content</div>
      </Popover>
    )

    const trigger = screen.getByRole("button", { name: "Open Menu" })
    await user.click(trigger)

    expect(onOpenChange).toHaveBeenCalledWith(true)
  })

  it("respects controlled open state", () => {
    const { rerender } = render(
      <Popover trigger={<button>Open Menu</button>} open={false}>
        <div>Popover content</div>
      </Popover>
    )

    expect(screen.queryByText("Popover content")).not.toBeInTheDocument()

    rerender(
      <Popover trigger={<button>Open Menu</button>} open={true}>
        <div>Popover content</div>
      </Popover>
    )

    expect(screen.getByText("Popover content")).toBeInTheDocument()
  })

  it("renders children inside the popover content", async () => {
    const user = userEvent.setup()

    render(
      <Popover trigger={<button>Open Menu</button>}>
        <div>
          <h3>Title</h3>
          <p>Description</p>
        </div>
      </Popover>
    )

    const trigger = screen.getByRole("button", { name: "Open Menu" })
    await user.click(trigger)

    expect(screen.getByText("Title")).toBeInTheDocument()
    expect(screen.getByText("Description")).toBeInTheDocument()
  })
})
