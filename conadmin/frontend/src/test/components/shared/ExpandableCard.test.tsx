import { render, screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import userEvent from "@testing-library/user-event"
import ExpandableCard from "../../../components/shared/ExpandableCard"

// Mock react-icons
vi.mock("react-icons/io5", () => ({
  IoChevronDown: ({
    className,
    onClick,
  }: {
    className?: string
    onClick?: () => void
  }) => (
    <span data-testid="chevron-icon" className={className} onClick={onClick} />
  ),
}))

describe("ExpandableCard", () => {
  const defaultProps = {
    summary: <div>Summary Content</div>,
    children: <div>Card Body Content</div>,
  }

  // Helper to get the content wrapper (the div with gridTemplateRows style)
  const getContentWrapper = (container: HTMLElement) => {
    return container.querySelector('div[style*="grid-template-rows"]')
  }

  // Helper to get the summary container
  const getSummaryContainer = () => {
    const summary = screen.getByText("Summary Content")
    // Find the parent div with cursor-pointer class
    let element = summary.parentElement
    while (element && !element.className.includes("cursor-pointer")) {
      element = element.parentElement
    }
    return element
  }

  describe("Rendering", () => {
    it("renders summary content", () => {
      render(<ExpandableCard {...defaultProps} />)
      expect(screen.getByText("Summary Content")).toBeInTheDocument()
    })

    it("renders children content", () => {
      render(<ExpandableCard {...defaultProps} />)
      expect(screen.getByText("Card Body Content")).toBeInTheDocument()
    })

    it("renders actions when provided", () => {
      const actions = <button>Action Button</button>
      render(<ExpandableCard {...defaultProps} actions={actions} />)
      expect(screen.getByText("Action Button")).toBeInTheDocument()
    })

    it("renders footer when provided", () => {
      const footer = <div>Footer Content</div>
      render(<ExpandableCard {...defaultProps} footer={footer} />)
      expect(screen.getByText("Footer Content")).toBeInTheDocument()
    })

    it("renders chevron icon", () => {
      render(<ExpandableCard {...defaultProps} />)
      expect(screen.getByTestId("chevron-icon")).toBeInTheDocument()
    })

    it("applies custom className", () => {
      const { container } = render(
        <ExpandableCard {...defaultProps} className="custom-class" />
      )
      expect(container.firstChild).toHaveClass("custom-class")
    })
  })

  describe("Uncontrolled Mode", () => {
    it("starts closed by default", () => {
      const { container } = render(<ExpandableCard {...defaultProps} />)
      const contentWrapper = getContentWrapper(container)

      expect(contentWrapper).toHaveStyle("grid-template-rows: 0fr")
    })

    it("toggles open when clicking summary", async () => {
      const user = userEvent.setup()
      const { container } = render(<ExpandableCard {...defaultProps} />)

      const contentWrapper = getContentWrapper(container)

      // Initially closed
      expect(contentWrapper).toHaveStyle("grid-template-rows: 0fr")

      // Click to open
      await user.click(screen.getByText("Summary Content"))

      // Now open
      expect(contentWrapper).toHaveStyle("grid-template-rows: 1fr")
    })

    it("toggles closed when clicking summary while open", async () => {
      const user = userEvent.setup()
      const { container } = render(<ExpandableCard {...defaultProps} />)

      const contentWrapper = getContentWrapper(container)

      // Click to open
      await user.click(screen.getByText("Summary Content"))
      expect(contentWrapper).toHaveStyle("grid-template-rows: 1fr")

      // Click to close
      await user.click(screen.getByText("Summary Content"))
      expect(contentWrapper).toHaveStyle("grid-template-rows: 0fr")
    })

    it("toggles when clicking chevron icon", async () => {
      const user = userEvent.setup()
      const { container } = render(<ExpandableCard {...defaultProps} />)

      const contentWrapper = getContentWrapper(container)
      const chevron = screen.getByTestId("chevron-icon")

      // Initially closed
      expect(contentWrapper).toHaveStyle("grid-template-rows: 0fr")

      // Click chevron to open
      await user.click(chevron)
      expect(contentWrapper).toHaveStyle("grid-template-rows: 1fr")

      // Click chevron to close
      await user.click(chevron)
      expect(contentWrapper).toHaveStyle("grid-template-rows: 0fr")
    })

    it("does not toggle when clicking actions", async () => {
      const user = userEvent.setup()
      const onActionClick = vi.fn()
      const actions = <button onClick={onActionClick}>Action Button</button>

      const { container } = render(
        <ExpandableCard {...defaultProps} actions={actions} />
      )

      const contentWrapper = getContentWrapper(container)

      // Click action button
      await user.click(screen.getByText("Action Button"))

      // Should not toggle (still closed)
      expect(contentWrapper).toHaveStyle("grid-template-rows: 0fr")

      // Action should have been called
      expect(onActionClick).toHaveBeenCalledTimes(1)
    })
  })

  describe("Controlled Mode", () => {
    it("uses controlled open state when provided", () => {
      const { container } = render(
        <ExpandableCard {...defaultProps} open={true} />
      )

      const contentWrapper = getContentWrapper(container)
      expect(contentWrapper).toHaveStyle("grid-template-rows: 1fr")
    })

    it("calls onToggle when clicking summary in controlled mode", async () => {
      const user = userEvent.setup()
      const onToggle = vi.fn()

      render(
        <ExpandableCard {...defaultProps} open={false} onToggle={onToggle} />
      )

      await user.click(screen.getByText("Summary Content"))

      expect(onToggle).toHaveBeenCalledWith(true)
    })

    it("calls onToggle with false when clicking to close", async () => {
      const user = userEvent.setup()
      const onToggle = vi.fn()

      render(
        <ExpandableCard {...defaultProps} open={true} onToggle={onToggle} />
      )

      await user.click(screen.getByText("Summary Content"))

      expect(onToggle).toHaveBeenCalledWith(false)
    })

    it("calls onToggle when clicking chevron in controlled mode", async () => {
      const user = userEvent.setup()
      const onToggle = vi.fn()

      render(
        <ExpandableCard {...defaultProps} open={false} onToggle={onToggle} />
      )

      await user.click(screen.getByTestId("chevron-icon"))

      expect(onToggle).toHaveBeenCalledWith(true)
    })

    it("does not change state in controlled mode without updating prop", async () => {
      const user = userEvent.setup()

      const { container } = render(
        <ExpandableCard {...defaultProps} open={false} />
      )

      const contentWrapper = getContentWrapper(container)

      // Click summary
      await user.click(screen.getByText("Summary Content"))

      // Should still be closed (controlled state not updated)
      expect(contentWrapper).toHaveStyle("grid-template-rows: 0fr")
    })
  })

  describe("Accessibility", () => {
    it("shows cursor pointer on summary", () => {
      render(<ExpandableCard {...defaultProps} />)
      const summaryContainer = getSummaryContainer()
      expect(summaryContainer).toHaveClass("cursor-pointer")
    })

    it("shows cursor pointer when card is open", async () => {
      const user = userEvent.setup()
      render(<ExpandableCard {...defaultProps} />)

      // Open the card
      await user.click(screen.getByText("Summary Content"))

      const summaryContainer = getSummaryContainer()

      // Should still have cursor pointer
      expect(summaryContainer).toHaveClass("cursor-pointer")
    })

    it("prevents text selection on summary", () => {
      render(<ExpandableCard {...defaultProps} />)
      const summaryContainer = getSummaryContainer()
      expect(summaryContainer).toHaveClass("select-none")
    })
  })

  describe("Chevron Animation", () => {
    it("rotates chevron when expanded", async () => {
      const user = userEvent.setup()
      render(<ExpandableCard {...defaultProps} />)

      const chevron = screen.getByTestId("chevron-icon")

      // Initially not rotated
      expect(chevron).not.toHaveClass("rotate-180")

      // Click to expand
      await user.click(screen.getByText("Summary Content"))

      // Should be rotated
      expect(chevron).toHaveClass("rotate-180")
    })

    it("removes rotation when collapsed", async () => {
      const user = userEvent.setup()
      render(<ExpandableCard {...defaultProps} />)

      const chevron = screen.getByTestId("chevron-icon")

      // Expand
      await user.click(screen.getByText("Summary Content"))
      expect(chevron).toHaveClass("rotate-180")

      // Collapse
      await user.click(screen.getByText("Summary Content"))
      expect(chevron).not.toHaveClass("rotate-180")
    })
  })
})
