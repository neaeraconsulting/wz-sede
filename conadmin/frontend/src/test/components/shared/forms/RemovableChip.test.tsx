import { describe, it, expect, vi } from "vitest"
import { render, screen } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { RemovableChip } from "../../../../components/shared/forms/RemovableChip"

describe("RemovableChip", () => {
  it("renders label text", () => {
    render(<RemovableChip label="Cheyenne" onRemove={vi.fn()} />)
    expect(screen.getByText("Cheyenne")).toBeInTheDocument()
  })

  it("calls onRemove when clicked", async () => {
    const user = userEvent.setup()
    const onRemove = vi.fn()
    render(<RemovableChip label="Laramie" onRemove={onRemove} />)

    await user.click(screen.getByText("Laramie"))
    expect(onRemove).toHaveBeenCalledTimes(1)
  })

  it("matches snapshot", () => {
    const { container } = render(
      <RemovableChip label="Casper" onRemove={vi.fn()} />
    )
    expect(container).toMatchSnapshot()
  })
})
