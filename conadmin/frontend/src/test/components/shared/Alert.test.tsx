import { describe, it, expect } from "vitest"
import { render, screen } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { Alert } from "../../../components/shared/Alert"

describe("Alert", () => {
  describe("logic", () => {
    it("renders message correctly", () => {
      render(<Alert variant="info" message="Test message" />)
      expect(screen.getByText("Test message")).toBeInTheDocument()
    })

    it("shows details button when details prop is provided", () => {
      render(<Alert variant="info" message="Test" details="Error details" />)
      expect(screen.getByText("Show details")).toBeInTheDocument()
    })

    it("does not show details button when details prop is not provided", () => {
      render(<Alert variant="info" message="Test" />)
      expect(screen.queryByText("Show details")).not.toBeInTheDocument()
    })

    it("toggles details visibility when button is clicked", async () => {
      const user = userEvent.setup()
      render(<Alert variant="info" message="Test" details="Error details" />)

      // Details should not be visible initially
      expect(screen.queryByText("Error details")).not.toBeInTheDocument()

      // Click to show details
      await user.click(screen.getByText("Show details"))
      expect(screen.getByText("Error details")).toBeInTheDocument()

      // Click to hide details
      await user.click(screen.getByText("Show details"))
      expect(screen.queryByText("Error details")).not.toBeInTheDocument()
    })

    it("handles Error object as details", async () => {
      const user = userEvent.setup()
      const error = new Error("Something went wrong")
      render(<Alert variant="error" message="Test" details={error} />)

      await user.click(screen.getByText("Show details"))
      expect(screen.getByText("Something went wrong")).toBeInTheDocument()
    })

    it("handles string as details", async () => {
      const user = userEvent.setup()
      render(
        <Alert variant="error" message="Test" details="String error details" />
      )

      await user.click(screen.getByText("Show details"))
      expect(screen.getByText("String error details")).toBeInTheDocument()
    })
  })

  describe("snapshots", () => {
    it("renders info variant", () => {
      const { container } = render(
        <Alert variant="info" message="This is an info message" />
      )
      expect(container).toMatchSnapshot()
    })

    it("renders danger variant", () => {
      const { container } = render(
        <Alert variant="danger" message="This is a danger message" />
      )
      expect(container).toMatchSnapshot()
    })

    it("renders error variant", () => {
      const { container } = render(
        <Alert variant="error" message="This is an error message" />
      )
      expect(container).toMatchSnapshot()
    })

    it("renders success variant", () => {
      const { container } = render(
        <Alert variant="success" message="This is a success message" />
      )
      expect(container).toMatchSnapshot()
    })

    it("renders with string details collapsed", () => {
      const { container } = render(
        <Alert
          variant="error"
          message="Error occurred"
          details="Detailed error information"
        />
      )
      expect(container).toMatchSnapshot()
    })

    it("renders with Error object details collapsed", () => {
      const { container } = render(
        <Alert
          variant="error"
          message="Error occurred"
          details={new Error("Network timeout")}
        />
      )
      expect(container).toMatchSnapshot()
    })

    it("renders with details expanded", async () => {
      const user = userEvent.setup()
      const { container } = render(
        <Alert
          variant="danger"
          message="Danger message"
          details="Additional danger details"
        />
      )

      // Click to expand details
      await user.click(screen.getByText("Show details"))

      expect(container).toMatchSnapshot()
    })
  })

  describe("accessibility", () => {
    it("details button has correct type attribute", () => {
      render(<Alert variant="info" message="Test" details="Details" />)
      const button = screen.getByText("Show details")
      expect(button).toHaveAttribute("type", "button")
    })
  })
})
