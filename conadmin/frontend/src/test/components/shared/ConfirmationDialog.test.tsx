import { render, screen } from "@testing-library/react"
import { describe, expect, it, vi } from "vitest"
import userEvent from "@testing-library/user-event"
import { ConfirmationDialog } from "../../../components/shared/ConfirmationDialog"

describe("ConfirmationDialog", () => {
  const defaultProps = {
    open: true,
    onOpenChange: vi.fn(),
    title: "Confirm Action",
    description: "Are you sure you want to proceed?",
    onConfirm: vi.fn(),
  }

  describe("Rendering", () => {
    it("renders title when open", () => {
      render(<ConfirmationDialog {...defaultProps} />)
      expect(screen.getByText("Confirm Action")).toBeInTheDocument()
    })

    it("renders description when open", () => {
      render(<ConfirmationDialog {...defaultProps} />)
      expect(
        screen.getByText("Are you sure you want to proceed?")
      ).toBeInTheDocument()
    })

    it("renders description as ReactNode", () => {
      render(
        <ConfirmationDialog
          {...defaultProps}
          description={
            <div>
              <p>Custom description</p>
              <p>with multiple elements</p>
            </div>
          }
        />
      )
      expect(screen.getByText("Custom description")).toBeInTheDocument()
      expect(screen.getByText("with multiple elements")).toBeInTheDocument()
    })

    it("does not render when closed", () => {
      render(<ConfirmationDialog {...defaultProps} open={false} />)
      expect(screen.queryByText("Confirm Action")).not.toBeInTheDocument()
    })

    it("renders default button labels", () => {
      render(<ConfirmationDialog {...defaultProps} />)
      expect(screen.getByText("Confirm")).toBeInTheDocument()
      expect(screen.getByText("Cancel")).toBeInTheDocument()
    })

    it("renders custom button labels", () => {
      render(
        <ConfirmationDialog
          {...defaultProps}
          confirmLabel="Delete"
          cancelLabel="Go Back"
        />
      )
      expect(screen.getByText("Delete")).toBeInTheDocument()
      expect(screen.getByText("Go Back")).toBeInTheDocument()
    })

    it("renders loading state", () => {
      render(<ConfirmationDialog {...defaultProps} isLoading={true} />)
      expect(screen.getByText("Loading...")).toBeInTheDocument()
    })
  })

  describe("User Interactions", () => {
    it("calls onConfirm when confirm button is clicked", async () => {
      const user = userEvent.setup()
      const onConfirm = vi.fn()

      render(<ConfirmationDialog {...defaultProps} onConfirm={onConfirm} />)

      await user.click(screen.getByText("Confirm"))

      expect(onConfirm).toHaveBeenCalledTimes(1)
    })

    it("calls onOpenChange with false when cancel button is clicked", async () => {
      const user = userEvent.setup()
      const onOpenChange = vi.fn()

      render(
        <ConfirmationDialog {...defaultProps} onOpenChange={onOpenChange} />
      )

      await user.click(screen.getByText("Cancel"))

      expect(onOpenChange).toHaveBeenCalledWith(false)
    })

    it("calls onCancel when provided and cancel button is clicked", async () => {
      const user = userEvent.setup()
      const onCancel = vi.fn()
      const onOpenChange = vi.fn()

      render(
        <ConfirmationDialog
          {...defaultProps}
          onCancel={onCancel}
          onOpenChange={onOpenChange}
        />
      )

      await user.click(screen.getByText("Cancel"))

      expect(onCancel).toHaveBeenCalledTimes(1)
      expect(onOpenChange).toHaveBeenCalledWith(false)
    })

    it("disables buttons when loading", async () => {
      const user = userEvent.setup()
      const onConfirm = vi.fn()
      const onOpenChange = vi.fn()

      render(
        <ConfirmationDialog
          {...defaultProps}
          isLoading={true}
          onConfirm={onConfirm}
          onOpenChange={onOpenChange}
        />
      )

      const confirmButton = screen.getByText("Loading...")
      const cancelButton = screen.getByText("Cancel")

      expect(confirmButton).toBeDisabled()
      expect(cancelButton).toBeDisabled()

      await user.click(confirmButton)
      await user.click(cancelButton)

      expect(onConfirm).not.toHaveBeenCalled()
      expect(onOpenChange).not.toHaveBeenCalled()
    })
  })

  describe("Accessibility", () => {
    it("has proper dialog roles", () => {
      render(<ConfirmationDialog {...defaultProps} />)

      expect(screen.getByRole("dialog")).toBeInTheDocument()
    })

    it("title has proper heading role", () => {
      render(<ConfirmationDialog {...defaultProps} />)

      expect(
        screen.getByRole("heading", { name: "Confirm Action" })
      ).toBeInTheDocument()
    })

    it("confirm button has button role", () => {
      render(<ConfirmationDialog {...defaultProps} />)

      expect(
        screen.getByRole("button", { name: "Confirm" })
      ).toBeInTheDocument()
    })

    it("cancel button has button role", () => {
      render(<ConfirmationDialog {...defaultProps} />)

      expect(screen.getByRole("button", { name: "Cancel" })).toBeInTheDocument()
    })
  })

  describe("Dialog State Management", () => {
    it("handles open state changes correctly", () => {
      const { rerender } = render(<ConfirmationDialog {...defaultProps} />)

      expect(screen.getByText("Confirm Action")).toBeInTheDocument()

      rerender(<ConfirmationDialog {...defaultProps} open={false} />)

      expect(screen.queryByText("Confirm Action")).not.toBeInTheDocument()
    })
  })
})
