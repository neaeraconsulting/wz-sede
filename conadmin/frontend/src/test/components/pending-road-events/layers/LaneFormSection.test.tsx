import { describe, it, expect } from "vitest"
import { render, screen, waitFor } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { useForm } from "react-hook-form"
import { LaneFormSection } from "../../../../components/road-sub-events/shared/layers/LaneFormSection"
import { RoadSubEventFormValues } from "../../../../components/road-sub-events/shared/formTypes"

const TestWrapper: React.FC = () => {
  const methods = useForm<RoadSubEventFormValues>({
    defaultValues: {
      baseLayer: {
        lanes: [],
      },
    },
  })

  return (
    <form>
      <LaneFormSection
        control={methods.control}
        errors={methods.formState.errors}
      />
    </form>
  )
}

describe("LaneFormSection", () => {
  it("renders lanes section heading", () => {
    render(<TestWrapper />)

    expect(screen.getByText("Lanes")).toBeInTheDocument()
  })

  it("renders add lane button", () => {
    render(<TestWrapper />)

    expect(screen.getByText("Add Lane")).toBeInTheDocument()
  })

  it("shows empty state message when no lanes", () => {
    render(<TestWrapper />)

    expect(screen.getByText(/No lanes added/)).toBeInTheDocument()
  })

  it("adds a lane when add button is clicked", async () => {
    render(<TestWrapper />)

    const addButton = screen.getByText("Add Lane")
    await userEvent.click(addButton)

    await waitFor(() => {
      expect(screen.getByLabelText("Lane Type")).toBeInTheDocument()
      expect(screen.getByLabelText("Lane Status")).toBeInTheDocument()
    })
  })

  it("removes a lane when remove button is clicked", async () => {
    render(<TestWrapper />)

    const addButton = screen.getByText("Add Lane")
    await userEvent.click(addButton)

    await waitFor(() => {
      expect(screen.getByLabelText("Lane Type")).toBeInTheDocument()
    })

    const removeButton = screen.getByRole("button", { name: "" })
    await userEvent.click(removeButton)

    await waitFor(() => {
      expect(screen.queryByLabelText("Lane Type")).not.toBeInTheDocument()
      expect(screen.getByText(/No lanes added/)).toBeInTheDocument()
    })
  })
})
